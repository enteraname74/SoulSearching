package com.github.enteraname74.soulsearching.domain.usecase.music

import androidx.paging.PagingData
import com.github.enteraname74.soulsearching.domain.model.MonthMusicsPreview
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.domain.model.MusicFolderPreview
import com.github.enteraname74.soulsearching.domain.model.MusicListDetailId
import com.github.enteraname74.soulsearching.domain.repository.MusicRepository
import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration
import kotlin.uuid.Uuid

class CommonMusicUseCase(
    private val musicRepository: MusicRepository,
) {
    suspend fun deleteAll(ids: List<Uuid>) {
        musicRepository.deleteAll(
            ids = ids,
        )
    }

    suspend fun getAllIdsFromUnselectedFolders(): List<Uuid> =
        musicRepository.getAllIdsFromUnselectedFolders()

    fun getAllFromQuickAccess(): Flow<List<Music>> =
        musicRepository.getAllFromQuickAccess()

    @Deprecated("Avoid fetching all music from DB because of performance issue")
    fun getAll(): Flow<List<Music>> =
        musicRepository.getAll()

    suspend fun getAllLocalMusic(): List<Music> =
        musicRepository.getAllLocalMusic()

    suspend fun getAllSorted(): List<Music> =
        musicRepository.getAllSorted()

    suspend fun getAllSorted(page: Int, pageSize: Int): List<Music> =
        musicRepository.getAllSorted(page = page, pageSize = pageSize)

    fun getAllPaged(): Flow<PagingData<Music>> =
        musicRepository.getAllPaged()

    fun getAllPagedOfAlbum(albumId: Uuid): Flow<PagingData<Music>> =
        musicRepository.getAllPagedOfAlbum(albumId)

    fun getAllPagedByNameAscOfFolder(folder: String): Flow<PagingData<Music>> =
        musicRepository.getAllPagedByNameAscOfFolder(folder)

    fun getAllPagedByNameAscOfMonth(month: String): Flow<PagingData<Music>> =
        musicRepository.getAllPagedByNameAscOfMonth(month)

    fun getAllPagedByNameAscOfPlaylist(playlistId: Uuid): Flow<PagingData<Music>> =
        musicRepository.getAllPagedByNameAscOfPlaylist(playlistId)

    fun getAllPagedByNameAscOfArtist(artistId: Uuid): Flow<PagingData<Music>> =
        musicRepository.getAllPagedByNameAscOfArtist(artistId)

    fun getFromId(musicId: Uuid): Flow<Music?> =
        musicRepository.getFromId(musicId = musicId)

    fun getFromIds(ids: List<Uuid>): Flow<List<Music>> =
        musicRepository.getFromIds(ids)

    suspend fun getAllMusicFromMonth(month: String): List<Music> =
        musicRepository.getAllMusicFromMonth(month)

    suspend fun getAllMusicFromFolder(folder: String): List<Music> =
        musicRepository.getAllMusicFromFolder(folder)

    suspend fun getAllMusicFromFolder(folder: String, page: Int, pageSize: Int): List<Music> =
        musicRepository.getAllMusicFromFolder(folder = folder, page = page, pageSize = pageSize)

    suspend fun getAllMusicFromArtist(artistId: Uuid): List<Music> =
        musicRepository.getAllMusicFromArtist(artistId)

    suspend fun getAllMusicFromArtist(artistId: Uuid, page: Int, pageSize: Int): List<Music> =
        musicRepository.getAllMusicFromArtist(artistId = artistId, page = page, pageSize = pageSize)

    suspend fun getAllMusicFromPlaylist(playlistId: Uuid): List<Music> =
        musicRepository.getAllMusicFromPlaylist(playlistId)

    suspend fun getAllMusicFromPlaylist(playlistId: Uuid, page: Int, pageSize: Int): List<Music> =
        musicRepository.getAllMusicFromPlaylist(playlistId = playlistId, page = page, pageSize = pageSize)

    suspend fun getAllMusicsFromCollection(collectionId: Uuid): List<Music> =
        musicRepository.getAllMusicsFromCollection(collectionId)

    suspend fun getAllMusicsFromCollection(collectionId: Uuid, page: Int, pageSize: Int): List<Music> =
        musicRepository.getAllMusicsFromCollection(collectionId = collectionId, page = page, pageSize = pageSize)

    suspend fun getAllMusicFromAlbum(albumId: Uuid): List<Music> =
        musicRepository.getAllMusicFromAlbum(albumId)

    suspend fun getAllMusicFromAlbum(albumId: Uuid, page: Int, pageSize: Int): List<Music> =
        musicRepository.getAllMusicFromAlbum(albumId = albumId, page = page, pageSize = pageSize)

    fun searchFromAlbum(
        albumId: Uuid,
        search: String,
    ): Flow<List<Music>> =
        musicRepository.searchFromAlbum(
            albumId = albumId,
            search = search,
        )

    fun searchFromPlaylist(
        playlistId: Uuid,
        search: String
    ): Flow<List<Music>> =
        musicRepository.searchFromPlaylist(
            playlistId = playlistId,
            search = search,
        )

    fun searchFromArtist(
        artistId: Uuid,
        search: String
    ): Flow<List<Music>> =
        musicRepository.searchFromArtist(
            artistId = artistId,
            search = search,
        )

    fun searchFromFolder(
        folder: String,
        search: String
    ): Flow<List<Music>> =
        musicRepository.searchFromFolder(
            folder = folder,
            search = search,
        )

    fun searchFromMonth(
        month: String,
        search: String
    ): Flow<List<Music>> =
        musicRepository.searchFromMonth(
            month = month,
            search = search,
        )

    fun searchFromMusicListDetailId(
        musicListDetailId: MusicListDetailId,
        search: String,
    ): Flow<List<Music>> =
        when (musicListDetailId) {
            is MusicListDetailId.Album -> musicRepository.searchFromAlbum(
                albumId = musicListDetailId.albumId,
                search = search,
            )
            is MusicListDetailId.Artist -> musicRepository.searchFromArtist(
                artistId = musicListDetailId.artistId,
                search = search,
            )
            is MusicListDetailId.Folder -> musicRepository.searchFromFolder(
                folder = musicListDetailId.folder,
                search = search,
            )
            is MusicListDetailId.Month -> musicRepository.searchFromMonth(
                month = musicListDetailId.month,
                search = search,
            )
            is MusicListDetailId.Playlist -> musicRepository.searchFromPlaylist(
                playlistId = musicListDetailId.playlistId,
                search = search,
            )
            is MusicListDetailId.Collection -> musicRepository.searchFromCollection(
                collectionId = musicListDetailId.collectionId,
                search = search,
            )
        }

    fun observeMusicsFromMusicListDetailId(
        musicListDetailId: MusicListDetailId,
    ): Flow<PagingData<Music>> =
        when (musicListDetailId) {
            is MusicListDetailId.Album -> musicRepository.getAllPagedOfAlbum(musicListDetailId.albumId)
            is MusicListDetailId.Artist -> musicRepository.getAllPagedByNameAscOfArtist(musicListDetailId.artistId)
            is MusicListDetailId.Folder -> musicRepository.getAllPagedByNameAscOfFolder(musicListDetailId.folder)
            is MusicListDetailId.Month -> musicRepository.getAllPagedByNameAscOfMonth(musicListDetailId.month)
            is MusicListDetailId.Playlist -> musicRepository.getAllPagedByNameAscOfPlaylist(musicListDetailId.playlistId)
            is MusicListDetailId.Collection -> musicRepository.getAllPagedOfCollection(musicListDetailId.collectionId)
        }

    suspend fun getMusicsFromMusicListDetailId(
        musicListDetailId: MusicListDetailId,
    ): List<Music> =
        when (musicListDetailId) {
            is MusicListDetailId.Album -> musicRepository.getAllMusicFromAlbum(musicListDetailId.albumId)
            is MusicListDetailId.Artist -> musicRepository.getAllMusicFromArtist(musicListDetailId.artistId)
            is MusicListDetailId.Folder -> musicRepository.getAllMusicFromFolder(musicListDetailId.folder)
            is MusicListDetailId.Month -> musicRepository.getAllMusicFromMonth(musicListDetailId.month)
            is MusicListDetailId.Playlist -> musicRepository.getAllMusicFromPlaylist(musicListDetailId.playlistId)
            is MusicListDetailId.Collection -> musicRepository.getAllMusicsFromCollection(musicListDetailId.collectionId)
        }

    fun searchAll(
        search: String,
    ): Flow<List<Music>> =
        musicRepository.searchAll(search)

    fun availableSongsForPlaylist(
        playlistId: Uuid,
        search: String,
    ): Flow<PagingData<Music>> =
        musicRepository.availableSongsForPlaylist(playlistId, search)

    fun getAlbumDuration(albumId: Uuid): Flow<Duration> =
        musicRepository.getAlbumDuration(albumId)

    fun getArtistDuration(artistId: Uuid): Flow<Duration> =
        musicRepository.getArtistDuration(artistId)

    fun getPlaylistDuration(playlistId: Uuid): Flow<Duration> =
        musicRepository.getPlaylistDuration(playlistId)

    fun getCollectionDuration(collectionId: Uuid): Flow<Duration> =
        musicRepository.getCollectionDuration(collectionId)

    fun getMonthMusicsDuration(month: String): Flow<Duration> =
        musicRepository.getMonthMusicsDuration(month)

    fun getFolderMusicsDuration(folder: String): Flow<Duration> =
        musicRepository.getFolderMusicsDuration(folder)

    suspend fun upsertAll(allMusics: List<Music>) {
        musicRepository.upsertAll(allMusics)
    }

    suspend fun upsert(music: Music) {
        musicRepository.upsert(music = music)
    }

    suspend fun updateMusicsAlbum(newAlbumId: Uuid, legacyAlbumId: Uuid) {
        musicRepository.updateMusicsAlbum(newAlbumId, legacyAlbumId)
    }

    suspend fun cleanAllMusicCovers() {
        musicRepository.cleanAllMusicCovers()
    }

    suspend fun getAllMusicLocalPath(): List<String> =
        musicRepository.getAllMusicLocalPath()

    fun getAllMonthMusics(): Flow<List<MonthMusicsPreview>> =
        musicRepository.getAllMonthMusics()

    fun getMonthMusicPreview(month: String): Flow<MonthMusicsPreview?> =
        musicRepository.getMonthMusicPreview(month)

    fun getAllMusicFolders(): Flow<List<MusicFolderPreview>> =
        musicRepository.getAllMusicFolders()

    suspend fun getAllMusicFolders(page: Int, pageSize: Int): List<MusicFolderPreview> =
        musicRepository.getAllMusicFolders(page = page, pageSize = pageSize)

    fun getMusicFolderPreview(folder: String): Flow<MusicFolderPreview?> =
        musicRepository.getMusicFolderPreview(folder)

    suspend fun getSoulMixMusics(totalPerFolder: Int): List<Music> =
        musicRepository.getSoulMixMusics(totalPerFolder)

    suspend fun getFromPath(path: String): Music? =
        musicRepository.getFromPath(path)

    suspend fun getFromInformation(
        musicName: String,
        albumId: Uuid,
    ): Music? =
        musicRepository.getFromInformation(
            musicName = musicName,
            albumId = albumId,
        )

    suspend fun getIdsFromRemoteIds(remoteIds: List<String>): List<Uuid> =
        musicRepository.getIdsFromRemoteIds(remoteIds)

    fun observeDataChanged(): Flow<Unit> =
        musicRepository.observeDataChanged()

    fun getTotal(): Flow<Int> =
        musicRepository.getTotal()

    fun getTotalMusicFolders(): Flow<Int> =
        musicRepository.getTotalMusicFolders()
}
