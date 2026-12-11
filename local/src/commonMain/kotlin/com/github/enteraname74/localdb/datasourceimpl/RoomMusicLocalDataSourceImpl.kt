package com.github.enteraname74.localdb.datasourceimpl

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.map
import androidx.room3.useWriterConnection
import com.github.enteraname74.localdb.AppDatabase
import com.github.enteraname74.localdb.dao.MusicDao
import com.github.enteraname74.localdb.ext.toRoomMusicArtists
import com.github.enteraname74.localdb.model.RoomCompleteMusic
import com.github.enteraname74.localdb.model.toRoomAlbum
import com.github.enteraname74.localdb.model.toRoomArtist
import com.github.enteraname74.localdb.model.toRoomMusic
import com.github.enteraname74.localdb.utils.PagingUtils
import com.github.enteraname74.soulsearching.domain.model.Artist
import com.github.enteraname74.soulsearching.domain.model.MonthMusicsPreview
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.domain.model.MusicFolderPreview
import com.github.enteraname74.soulsearching.domain.model.SortDirection
import com.github.enteraname74.soulsearching.domain.model.SortType
import com.github.enteraname74.soulsearching.domain.repository.SettingsRepository
import com.github.enteraname74.soulsearching.domain.util.DateUtils
import com.github.enteraname74.soulsearching.repository.datasource.music.MusicLocalDataSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.Uuid

/**
 * Implementation of the MusicDataSource with Room's DAO.
 */
internal class RoomMusicLocalDataSourceImpl(
    private val appDatabase: AppDatabase,
    private val settingsRepository: SettingsRepository,
) : MusicLocalDataSource {
    private companion object {
        const val MUSIC_NAME_QUERY_CHUNK_SIZE = 500
    }

    override suspend fun upsert(music: Music) {
        appDatabase.useWriterConnection {
            val allArtist: Set<Artist> = (music.artists + music.album.artist).toSet()

            appDatabase.artistDao.upsertAll(allArtist.map { it.toRoomArtist() })
            appDatabase.albumDao.upsert(music.album.toRoomAlbum())
            appDatabase.musicDao.upsert(
                music.copy(
                    lastUpdatedMillis = DateUtils.now(),
                ).toRoomMusic()
            )

            // Update links
            appDatabase.musicArtistDao.deleteOfMusic(music.musicId)
            appDatabase.musicArtistDao.upsertAll(
                roomMusicArtists = music.toRoomMusicArtists()
            )
            appDatabase.albumDao.deleteAllEmpty()
            appDatabase.artistDao.deleteAllEmpty()
        }
    }

    override suspend fun upsertAll(musics: List<Music>) {
        appDatabase.useWriterConnection {
            val musicArtists: Set<Artist> = musics.flatMap { music ->
                music.artists
            }.toSet()
            val albumArtists: Set<Artist> = musics.map { music -> music.album.artist }.toSet()
            val allArtists: Set<Artist> = musicArtists + albumArtists

            appDatabase.artistDao.upsertAll(
                roomArtists = allArtists.map { it.toRoomArtist() }
            )

            appDatabase.albumDao.upsertAll(
                roomAlbums = musics.map { it.album.toRoomAlbum() }
            )
            appDatabase.musicDao.upsertAll(
                musics.map {
                    it.copy(
                        lastUpdatedMillis = DateUtils.now()
                    ).toRoomMusic()
                }
            )
            appDatabase.musicArtistDao.deleteOfMusics(
                musicIds = musics.map { it.musicId }
            )
            appDatabase.musicArtistDao.upsertAll(
                roomMusicArtists = musics.flatMap { it.toRoomMusicArtists() }
            )
            appDatabase.albumDao.deleteAllEmpty()
            appDatabase.artistDao.deleteAllEmpty()
        }
    }

    override suspend fun delete(music: Music) {
        appDatabase.useWriterConnection {
            appDatabase.musicDao.delete(roomMusic = music.toRoomMusic())
            appDatabase.albumDao.deleteAllEmpty()
            appDatabase.artistDao.deleteAllEmpty()
        }
    }

    override suspend fun deleteAll(ids: List<Uuid>) {
        appDatabase.useWriterConnection {
            appDatabase.musicDao.deleteAll(ids = ids)
            appDatabase.albumDao.deleteAllEmpty()
            appDatabase.artistDao.deleteAllEmpty()
        }
    }

    override suspend fun deleteAllFromUnselectedFolders() {
        appDatabase.useWriterConnection {
            appDatabase.musicDao.deleteFromUnselectedFolders()
            appDatabase.albumDao.deleteAllEmpty()
            appDatabase.artistDao.deleteAllEmpty()
        }
    }

    override suspend fun getAllIdsFromUnselectedFolders(): List<Uuid> =
        appDatabase.musicDao.getAllIdsFromUnselectedFolders()

    override fun getFromId(musicId: Uuid): Flow<Music?> {
        return appDatabase.musicDao.getFromId(
            musicId = musicId
        ).map { it?.toMusic() }
    }

    override suspend fun getFromRemoteId(remoteId: String): Music? =
        appDatabase.musicDao.getFromRemoteId(remoteId)?.toMusic()

    override suspend fun getIdsFromRemoteIds(remoteIds: List<String>): List<Uuid> =
        appDatabase.musicDao.getIdsFromRemoteIds(remoteIds)

    override suspend fun getRemoteIdsFromIds(ids: List<Uuid>): List<String> =
        appDatabase.musicDao.getRemoteIdsFromIds(ids)

    override fun getFromIds(ids: List<Uuid>): Flow<List<Music>> =
        appDatabase.musicDao.getFromIds(ids).map { list ->
            list
                .sortedBy { ids.indexOf(it.music.musicId) }
                .map { it.toMusic() }
        }

    override fun getAll(): Flow<List<Music>> {
        return appDatabase.musicDao.getAll().map { list ->
            list.map { it.toMusic() }
        }
    }

    override suspend fun getAllLocalMusic(): List<Music> =
        appDatabase.musicDao.getAllLocalMusic().map { it.toMusic() }

    override suspend fun getCloudOnlyMusicMatchingNames(musicNames: List<String>): List<Music> =
        musicNames
            .distinct()
            .chunked(MUSIC_NAME_QUERY_CHUNK_SIZE)
            .flatMap { names ->
                appDatabase.musicDao
                    .getCloudOnlyMusicMatchingNames(names)
                    .map { it.toMusic() }
            }

    override suspend fun getAllSorted(): List<Music> {
        val sortSettings = settingsRepository.getSettings().musicSortSetup
        val direction = sortSettings.direction
        val type = sortSettings.type

        return with(appDatabase.musicDao) {
            when (direction) {
                SortDirection.ASC -> {
                    when (type) {
                        SortType.Generic.AddedDate -> getAllByDateAsc()
                        SortType.Generic.Name -> getAllByNameAsc()
                        SortType.Generic.NbPlayed -> getAllByNbPlayedAsc()
                        SortType.Generic.ModifiedDate -> getAllByUserUpdatedAtAsc()
                        SortType.AlbumName -> getAllByAlbumNameAsc()
                        SortType.ArtistName -> getAllByArtistNameAsc()
                    }
                }

                SortDirection.DESC -> {
                    when (type) {
                        SortType.Generic.AddedDate -> getAllByDateDesc()
                        SortType.Generic.Name -> getAllByNameDesc()
                        SortType.Generic.NbPlayed -> getAllByNbPlayedDesc()
                        SortType.Generic.ModifiedDate -> getAllByUserUpdatedAtDesc()
                        SortType.AlbumName -> getAllByAlbumNameDesc()
                        SortType.ArtistName -> getAllByArtistNameDesc()
                    }
                }
            }
        }.map { it.toMusic() }
    }

    override suspend fun getAllSorted(page: Int, pageSize: Int): List<Music> {
        val sortSettings = settingsRepository.getSettings().musicSortSetup
        val direction = sortSettings.direction
        val type = sortSettings.type

        val (limit, offset) = androidAutoLimitAndOffset(page = page, pageSize = pageSize)

        return with(appDatabase.musicDao) {
            when (direction) {
                SortDirection.ASC -> {
                    when (type) {
                        SortType.Generic.AddedDate -> getAllByDateAsc(limit = limit, offset = offset)
                        SortType.Generic.Name -> getAllByNameAsc(limit = limit, offset = offset)
                        SortType.Generic.NbPlayed -> getAllByNbPlayedAsc(limit = limit, offset = offset)
                        SortType.Generic.ModifiedDate -> getAllByUserUpdatedAtAsc(limit = limit, offset = offset)
                        SortType.AlbumName -> getAllByAlbumNameAsc(limit = limit, offset = offset)
                        SortType.ArtistName -> getAllByArtistNameAsc(limit = limit, offset = offset)
                    }
                }

                SortDirection.DESC -> {
                    when (type) {
                        SortType.Generic.AddedDate -> getAllByDateDesc(limit = limit, offset = offset)
                        SortType.Generic.Name -> getAllByNameDesc(limit = limit, offset = offset)
                        SortType.Generic.NbPlayed -> getAllByNbPlayedDesc(limit = limit, offset = offset)
                        SortType.Generic.ModifiedDate -> getAllByUserUpdatedAtDesc(limit = limit, offset = offset)
                        SortType.AlbumName -> getAllByAlbumNameDesc(limit = limit, offset = offset)
                        SortType.ArtistName -> getAllByArtistNameDesc(limit = limit, offset = offset)
                    }
                }
            }
        }.map { it.toMusic() }
    }

    override fun getAllFromQuickAccess(): Flow<List<Music>> =
        appDatabase.musicDao.getAllFromQuickAccess().map { list ->
            list.map { it.toMusic() }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getAllPaged(): Flow<PagingData<Music>> =
        settingsRepository.observeSettings()
            .flatMapLatest { settings ->
                val sortDirection = settings.musicSortSetup.direction
                val sortType = settings.musicSortSetup.type

                Pager(
                    config = PagingConfig(
                        pageSize = PagingUtils.PAGE_SIZE,
                        enablePlaceholders = false,
                    ),
                    pagingSourceFactory = {
                        when (sortDirection) {
                            SortDirection.ASC -> {
                                when (sortType) {
                                    SortType.Generic.AddedDate -> appDatabase.musicDao.getAllPagedByDateAsc()
                                    SortType.Generic.Name -> appDatabase.musicDao.getAllPagedByNameAsc()
                                    SortType.Generic.NbPlayed -> appDatabase.musicDao.getAllPagedByNbPlayedAsc()
                                    SortType.Generic.ModifiedDate -> appDatabase.musicDao.getAllPagedByUserUpdatedAtAsc()
                                    SortType.AlbumName -> appDatabase.musicDao.getAllPagedByAlbumNameAsc()
                                    SortType.ArtistName -> appDatabase.musicDao.getAllPagedByArtistNameAsc()
                                }
                            }

                            SortDirection.DESC -> {
                                when (sortType) {
                                    SortType.Generic.AddedDate -> appDatabase.musicDao.getAllPagedByDateDesc()
                                    SortType.Generic.Name -> appDatabase.musicDao.getAllPagedByNameDesc()
                                    SortType.Generic.NbPlayed -> appDatabase.musicDao.getAllPagedByNbPlayedDesc()
                                    SortType.Generic.ModifiedDate -> appDatabase.musicDao.getAllPagedByUserUpdatedAtDesc()
                                    SortType.AlbumName -> appDatabase.musicDao.getAllPagedByAlbumNameDesc()
                                    SortType.ArtistName -> appDatabase.musicDao.getAllPagedByArtistNameDesc()
                                }
                            }
                        }
                    }
                ).flow.map { pagingData ->
                    pagingData.map { it.toMusic() }
                }
            }

    override suspend fun getAllRemoteIdsPossessedByUser(): List<String> =
        appDatabase.musicDao.getAllRemoteIdsPossessedByUser()

    override suspend fun getAllToSendToCloud(): List<Music> =
        appDatabase.musicDao.getAllToSendToCloud().map { it.toMusic() }

    override fun getAllPagedOfAlbum(albumId: Uuid): Flow<PagingData<Music>> =
        withPaging { getAllPagedOfAlbum(albumId) }

    override fun getAllPagedByNameAscOfFolder(folder: String): Flow<PagingData<Music>> =
        withPaging { getAllPagedByNameAscOfFolder(folder) }

    override fun getAllPagedByNameAscOfMonth(month: String): Flow<PagingData<Music>> =
        withPaging { getAllPagedByNameAscOfMonth(month) }

    override fun getAllPagedByNameAscOfPlaylist(playlistId: Uuid): Flow<PagingData<Music>> =
        withPaging { getAllPagedByNameAscOfPlaylist(playlistId) }

    override fun getAllPagedByNameAscOfArtist(artistId: Uuid): Flow<PagingData<Music>> =
        withPaging { getAllPagedByNameAscOfArtist(artistId) }

    override fun getAllPagedOfCollection(collectionId: Uuid): Flow<PagingData<Music>> =
        withPaging { getAllPagedOfCollection(collectionId) }

    override suspend fun getAllMusicFromAlbum(albumId: Uuid): List<Music> =
        appDatabase.musicDao.getAllMusicFromAlbum(
            albumId = albumId
        ).map { it.toMusic() }

    override suspend fun getAllMusicFromAlbum(
        albumId: Uuid,
        page: Int,
        pageSize: Int,
    ): List<Music> {
        val (limit, offset) = androidAutoLimitAndOffset(page = page, pageSize = pageSize)

        return appDatabase.musicDao.getAllMusicFromAlbum(
            albumId = albumId,
            limit = limit,
            offset = offset,
        ).map { it.toMusic() }
    }

    override fun searchFromAlbum(
        albumId: Uuid,
        search: String
    ): Flow<List<Music>> =
        appDatabase.musicDao.searchFromAlbum(
            albumId = albumId,
            search = search,
        ).map { list ->
            list.map { it.toMusic() }
        }

    override fun searchFromPlaylist(
        playlistId: Uuid,
        search: String
    ): Flow<List<Music>> =
        appDatabase.musicDao.searchFromPlaylist(
            playlistId = playlistId,
            search = search,
        ).map { list ->
            list.map { it.toMusic() }
        }

    override fun searchFromCollection(
        collectionId: Uuid,
        search: String,
    ): Flow<List<Music>> =
        appDatabase.musicDao.searchFromCollection(
            collectionId = collectionId,
            search = search,
        ).map { list ->
            list.map { it.toMusic() }
        }

    override fun searchFromArtist(
        artistId: Uuid,
        search: String
    ): Flow<List<Music>> =
        appDatabase.musicDao.searchFromArtist(
            artistId = artistId,
            search = search,
        ).map { list ->
            list.map { it.toMusic() }
        }

    override fun searchFromFolder(
        folder: String,
        search: String
    ): Flow<List<Music>> =
        appDatabase.musicDao.searchFromFolder(
            folder = folder,
            search = search,
        ).map { list ->
            list.map { it.toMusic() }
        }

    override fun searchFromMonth(
        month: String,
        search: String
    ): Flow<List<Music>> =
        appDatabase.musicDao.searchFromMonth(
            month = month,
            search = search,
        ).map { list ->
            list.map { it.toMusic() }
        }

    override fun searchAll(search: String): Flow<List<Music>> =
        appDatabase.musicDao.searchAll(search).map { list ->
            list.map { it.toMusic() }
        }

    override fun availableSongsForPlaylist(
        playlistId: Uuid,
        search: String,
    ): Flow<PagingData<Music>> =
        withPaging { appDatabase.musicDao.availableSongsForPlaylist(playlistId, search) }

    override suspend fun getAllMusicFromArtist(artistId: Uuid): List<Music> =
        appDatabase.musicDao.getAllMusicFromArtist(artistId).map { it.toMusic() }

    override suspend fun getAllMusicFromArtist(
        artistId: Uuid,
        page: Int,
        pageSize: Int,
    ): List<Music> {
        val (limit, offset) = androidAutoLimitAndOffset(page = page, pageSize = pageSize)

        return appDatabase.musicDao.getAllMusicFromArtist(
            artistId = artistId,
            limit = limit,
            offset = offset,
        ).map { it.toMusic() }
    }

    override suspend fun getAllMusicFromPlaylist(playlistId: Uuid): List<Music> =
        appDatabase.musicDao.getAllMusicFromPlaylist(playlistId).map { it.toMusic() }

    override suspend fun getAllMusicsFromCollection(collectionId: Uuid): List<Music> =
        appDatabase.musicDao.getAllFromCollection(collectionId).map { it.toMusic() }

    override suspend fun getAllMusicsFromCollection(
        collectionId: Uuid,
        page: Int,
        pageSize: Int,
    ): List<Music> {
        val (limit, offset) = androidAutoLimitAndOffset(page = page, pageSize = pageSize)

        return appDatabase.musicDao.getAllFromCollection(
            collectionId = collectionId,
            limit = limit,
            offset = offset,
        ).map { it.toMusic() }
    }

    override suspend fun getAllMusicFromPlaylist(
        playlistId: Uuid,
        page: Int,
        pageSize: Int,
    ): List<Music> {
        val (limit, offset) = androidAutoLimitAndOffset(page = page, pageSize = pageSize)

        return appDatabase.musicDao.getAllMusicFromPlaylist(
            playlistId = playlistId,
            limit = limit,
            offset = offset,
        ).map { it.toMusic() }
    }

    override suspend fun getAllMusicFromMonth(month: String): List<Music> =
        appDatabase.musicDao.getAllMusicFromMonth(month).map { it.toMusic() }

    override suspend fun getAllMusicFromFolder(folder: String): List<Music> =
        appDatabase.musicDao.getAllMusicFromFolder(folder).map { it.toMusic() }

    override suspend fun getAllMusicFromFolder(
        folder: String,
        page: Int,
        pageSize: Int,
    ): List<Music> {
        val (limit, offset) = androidAutoLimitAndOffset(page = page, pageSize = pageSize)

        return appDatabase.musicDao.getAllMusicFromFolder(
            folder = folder,
            limit = limit,
            offset = offset,
        ).map { it.toMusic() }
    }

    override fun getAlbumDuration(albumId: Uuid): Flow<Duration> =
        appDatabase.musicDao.getAlbumDuration(albumId).map { it.milliseconds }

    override fun getArtistDuration(artistId: Uuid): Flow<Duration> =
        appDatabase.musicDao.getArtistDuration(artistId).map { it.milliseconds }

    override fun getPlaylistDuration(playlistId: Uuid): Flow<Duration> =
        appDatabase.musicDao.getPlaylistDuration(playlistId).map { it.milliseconds }

    override fun getCollectionDuration(collectionId: Uuid): Flow<Duration> =
        appDatabase.musicDao.getCollectionDuration(collectionId).map { it.milliseconds }

    override fun getMonthMusicsDuration(month: String): Flow<Duration> =
        appDatabase.musicDao.getMonthMusicsDuration(month).map { it.milliseconds }

    override fun getFolderMusicsDuration(folder: String): Flow<Duration> =
        appDatabase.musicDao.getFolderMusicsDuration(folder).map { it.milliseconds }

    override suspend fun updateMusicsAlbum(newAlbumId: Uuid, legacyAlbumId: Uuid) {
        appDatabase.musicDao.updateMusicsAlbum(newAlbumId, legacyAlbumId)
    }

    override suspend fun cleanAllMusicCovers() {
        appDatabase.musicDao.cleanAllMusicCovers()
    }

    override suspend fun getAllMusicLocalPath(): List<String> =
        appDatabase.musicDao.getAllMusicLocalPath()

    override fun getAllMonthMusics(): Flow<List<MonthMusicsPreview>> =
        appDatabase.musicDao.getAllMonthMusics().map { list ->
            list.map { it.toMonthMusicsPreview() }
        }

    override fun getMonthMusicPreview(month: String): Flow<MonthMusicsPreview?> =
        appDatabase.musicDao.getMonthMusicPreview(month).map { it?.toMonthMusicsPreview() }

    override fun getAllMusicFolders(): Flow<List<MusicFolderPreview>> =
        appDatabase.musicDao.getAllMusicFoldersPreview().map { list ->
            list.map { it.toMusicFolderPreview() }
        }

    override suspend fun getAllMusicFolders(page: Int, pageSize: Int): List<MusicFolderPreview> {
        val (limit, offset) = androidAutoLimitAndOffset(page = page, pageSize = pageSize)

        return appDatabase.musicDao.getAllMusicFoldersPreview(
            limit = limit,
            offset = offset,
        ).map { it.toMusicFolderPreview() }
    }

    override fun getMusicFolderPreview(folder: String): Flow<MusicFolderPreview?> =
        appDatabase.musicDao.getMusicFolderPreview(folder).map { it?.toMusicFolderPreview() }

    override suspend fun getSoulMixMusics(totalPerFolder: Int): List<Music> {
        val folders: List<String> = appDatabase.musicDao.getAllMusicFolders()

        return buildList {
            folders.forEach { folder ->
                addAll(
                    appDatabase.musicDao.getSoulMixMusics(
                        totalPerFolder = totalPerFolder,
                        folder = folder,
                    ).map { it.toMusic() }
                )
            }
        }.shuffled()
    }

    override suspend fun getFromInformation(
        musicName: String,
        albumId: Uuid
    ): Music? =
        appDatabase.musicDao.getFromInformation(
            musicName = musicName,
            albumId = albumId,
        )?.toMusic()

    override suspend fun deleteAllRemoteFieldsOfIds(remoteIds: List<String>) {
        appDatabase.musicDao.deleteAllRemoteFieldsOfIds(remoteIds)
    }

    override suspend fun deleteAllRemoteFields() {
        appDatabase.musicDao.deleteAllRemoteFields()
    }

    override suspend fun deleteNotExisting() {
        appDatabase.musicDao.deleteNotExisting()
    }

    override suspend fun deleteSharedPlayedListMusics() {
        appDatabase.musicDao.deleteSharedPlayedListMusics()
    }

    override suspend fun getFromPath(path: String): Music? =
        appDatabase.musicDao.getFromPath(path)?.toMusic()

    override fun observeDataChanged(): Flow<Unit> =
        appDatabase.invalidationTracker.createFlow(
            "RoomMusic",
            "RoomAlbum",
            "RoomArtist",
            "RoomPlaylist",
            "RoomMusicPlaylist",
            "RoomCollection",
            "RoomCollectionArtist",
            "RoomCollectionAlbum",
            "RoomMusicArtist",
            emitInitialState = false,
        ).map { }

    private fun withPaging(
        source: MusicDao.() -> PagingSource<Int, RoomCompleteMusic>,
    ): Flow<PagingData<Music>> =
        Pager(
            config = PagingConfig(
                pageSize = PagingUtils.PAGE_SIZE,
                enablePlaceholders = false,
            ),
            pagingSourceFactory = {
                with(appDatabase.musicDao) {
                    source()
                }
            }
        ).flow.map { pagingData ->
            pagingData.map { it.toMusic() }
        }

    private fun androidAutoLimitAndOffset(page: Int, pageSize: Int): Pair<Int, Int> {
        val limit = pageSize.takeIf { it > 0 } ?: DEFAULT_ANDROID_AUTO_PAGE_SIZE
        val offset = page.coerceAtLeast(0) * limit

        return limit to offset
    }

    override suspend fun getAllRemoteToLocalIds(): Map<String, Uuid> =
        appDatabase.musicDao.getAllRemoteToLocalIds().associate { Pair(it.remoteId, it.musicId) }

    override fun getTotal(): Flow<Int> =
        appDatabase.musicDao.getTotal()

    override fun getTotalMusicFolders(): Flow<Int> =
        appDatabase.musicDao.getTotalMusicFolders()

    override suspend fun incrementNbPlayed(musicId: Uuid) {
        appDatabase.musicDao.incrementNbPlayed(
            musicId = musicId,
            lastUpdatedMillis = DateUtils.now(),
        )
    }
}

private const val DEFAULT_ANDROID_AUTO_PAGE_SIZE: Int = 50
