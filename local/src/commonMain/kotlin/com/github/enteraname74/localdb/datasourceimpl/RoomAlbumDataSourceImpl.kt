package com.github.enteraname74.localdb.datasourceimpl

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import androidx.room3.withWriteTransaction
import com.github.enteraname74.localdb.AppDatabase
import com.github.enteraname74.localdb.model.toRoomAlbum
import com.github.enteraname74.localdb.utils.PagingUtils
import com.github.enteraname74.soulsearching.domain.model.Album
import com.github.enteraname74.soulsearching.domain.model.AlbumPreview
import com.github.enteraname74.soulsearching.domain.model.AlbumWithMusics
import com.github.enteraname74.soulsearching.domain.model.SortDirection
import com.github.enteraname74.soulsearching.domain.model.SortType
import com.github.enteraname74.soulsearching.domain.repository.SettingsRepository
import com.github.enteraname74.soulsearching.domain.util.DateUtils
import com.github.enteraname74.soulsearching.repository.datasource.AlbumDataSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlin.math.max
import kotlin.uuid.Uuid

/**
 * Implementation of the AlbumDataSource with Room's DAO.
 */
internal class RoomAlbumDataSourceImpl(
    private val appDatabase: AppDatabase,
    private val settingsRepository: SettingsRepository,
) : AlbumDataSource {
    override suspend fun upsert(album: Album) {
        appDatabase.withWriteTransaction {
            val lastUpdatedAt = max(album.lastUpdateMillis ?: 0L, DateUtils.now())

            appDatabase.albumDao.upsert(
                roomAlbum = album.copy(
                    lastUpdateMillis = lastUpdatedAt,
                ).toRoomAlbum()
            )

            appDatabase.musicDao.updateLastUpdatedAtField(
                musicIds = appDatabase.musicDao.getMusicIdsOfAlbum(albumIds = listOf(album.albumId)),
                updatedAt = lastUpdatedAt,
            )
        }
    }

    override suspend fun upsertAll(albums: List<Album>) {
        appDatabase.withWriteTransaction {
            val lastUpdatedAt = max(albums.maxBy { it.lastUpdateMillis ?: 0L }.lastUpdateMillis ?: 0L, DateUtils.now())

            appDatabase.albumDao.upsertAll(albums.map { it.copy(lastUpdateMillis = lastUpdatedAt).toRoomAlbum() })

            appDatabase.musicDao.updateLastUpdatedAtField(
                musicIds = appDatabase.musicDao.getMusicIdsOfAlbum(albumIds = albums.map { it.albumId }),
                updatedAt = lastUpdatedAt,
            )
        }
    }

    override suspend fun delete(album: Album) {
        appDatabase.albumDao.delete(
            roomAlbum = album.toRoomAlbum()
        )
    }

    override suspend fun deleteAll(ids: List<Uuid>) {
        appDatabase.albumDao.deleteAll(
            ids = ids,
        )
    }

    override suspend fun deleteAllEmpty() {
        appDatabase.albumDao.deleteAllEmpty()
    }

    override suspend fun getAlbumNamesContainingSearch(search: String): List<String> =
        appDatabase.albumDao.getAlbumNamesContainingSearch(search)

    override fun getAlbumsOfArtist(artistId: Uuid): Flow<List<Album>> {
        return appDatabase.albumDao.getAllAlbumsFromArtist(
            artistId = artistId
        ).map { list ->
            list.map {
                it.toAlbum()
            }
        }
    }

    override fun getAlbumsWithMusicsOfArtist(artistId: Uuid): Flow<List<AlbumWithMusics>> =
        appDatabase.albumDao.getAllAlbumsWithMusicsFromArtist(
            artistId = artistId
        ).map { list ->
            list.map {
                it.toAlbumWithMusics()
            }
        }

    override fun getAlbumPreviewsOfArtist(artistId: Uuid): Flow<List<AlbumPreview>> =
        appDatabase.albumDao.getAlbumPreviewsFromArtist(artistId).map { previews ->
            previews.map { it.toAlbumPreview() }
        }

    override fun getFromId(albumId: Uuid): Flow<Album?> {
        return appDatabase.albumDao.getFromId(
            albumId = albumId
        ).map { it?.toAlbum() }
    }

    override suspend fun getFromRemoteId(remoteId: Uuid): Album? =
        appDatabase.albumDao.getFromRemoteId(remoteId)?.toAlbum()

    override fun getFromIds(albumIds: List<Uuid>): Flow<List<AlbumWithMusics>> =
        appDatabase.albumDao.getFromIds(albumIds).map { list ->
            list
                .sortedBy { albumIds.indexOf(it.roomAlbum.albumId) }
                .map { it.toAlbumWithMusics() }
        }

    override fun getAlbumWithMusics(albumId: Uuid): Flow<AlbumWithMusics?> {
        return appDatabase.albumDao.getAlbumWithMusics(
            albumId = albumId
        ).map { it?.toAlbumWithMusics() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getAllPaged(): Flow<PagingData<AlbumPreview>> =
        settingsRepository.observeSettings().flatMapLatest { settings ->
            val sortDirection = settings.albumSortSetup.direction
            val sortType = settings.albumSortSetup.type

            Pager(
                config = PagingConfig(
                    pageSize = PagingUtils.PAGE_SIZE,
                    enablePlaceholders = false,
                ),
                pagingSourceFactory = {
                    when (sortDirection) {
                        SortDirection.ASC -> {
                            when (sortType) {
                                SortType.Generic.AddedDate -> appDatabase.albumDao.getAllPagedByDateAsc()
                                SortType.Generic.Name -> appDatabase.albumDao.getAllPagedByNameAsc()
                                SortType.Generic.NbPlayed -> appDatabase.albumDao.getAllPagedByNbPlayedAsc()
                                SortType.Generic.ModifiedDate -> appDatabase.albumDao.getAllPagedByUserUpdatedAtAsc()
                                SortType.ArtistName -> appDatabase.albumDao.getAllPagedByArtistNameAsc()
                            }
                        }
                        SortDirection.DESC -> {
                            when (sortType) {
                                SortType.Generic.AddedDate -> appDatabase.albumDao.getAllPagedByDateDesc()
                                SortType.Generic.Name -> appDatabase.albumDao.getAllPagedByNameDesc()
                                SortType.Generic.NbPlayed -> appDatabase.albumDao.getAllPagedByNbPlayedDesc()
                                SortType.Generic.ModifiedDate -> appDatabase.albumDao.getAllPagedByUserUpdatedAtDesc()
                                SortType.ArtistName -> appDatabase.albumDao.getAllPagedByArtistNameDesc()
                            }
                        }
                    }
                }
            ).flow.map { pagingData ->
                pagingData.map { it.toAlbumPreview() }
            }
        }

    override suspend fun getAll(page: Int, pageSize: Int): List<AlbumPreview> {
        val sortSettings = settingsRepository.getSettings().albumSortSetup
        val direction = sortSettings.direction
        val type = sortSettings.type

        val limit = pageSize.takeIf { it > 0 } ?: DEFAULT_ANDROID_AUTO_PAGE_SIZE
        val offset = page.coerceAtLeast(0) * limit

        return with(appDatabase.albumDao) {
            when (direction) {
                SortDirection.ASC -> {
                    when (type) {
                        SortType.Generic.AddedDate -> getAllByDateAsc(limit = limit, offset = offset)
                        SortType.Generic.Name -> getAllByNameAsc(limit = limit, offset = offset)
                        SortType.Generic.NbPlayed -> getAllByNbPlayedAsc(limit = limit, offset = offset)
                        SortType.Generic.ModifiedDate -> getAllByUserUpdatedAtAsc(limit = limit, offset = offset)
                        SortType.ArtistName -> getAllByArtistNameAsc(limit = limit, offset = offset)
                    }
                }

                SortDirection.DESC -> {
                    when (type) {
                        SortType.Generic.AddedDate -> getAllByDateDesc(limit = limit, offset = offset)
                        SortType.Generic.Name -> getAllByNameDesc(limit = limit, offset = offset)
                        SortType.Generic.NbPlayed -> getAllByNbPlayedDesc(limit = limit, offset = offset)
                        SortType.Generic.ModifiedDate -> getAllByUserUpdatedAtDesc(limit = limit, offset = offset)
                        SortType.ArtistName -> getAllByArtistNameDesc(limit = limit, offset = offset)
                    }
                }
            }
        }.map { it.toAlbumPreview() }
    }

    override fun getAllFromQuickAccess(): Flow<List<AlbumPreview>> =
        appDatabase.albumDao.getAllFromQuickAccess().map { list ->
            list.map { it.toAlbumPreview() }
        }

    override suspend fun cleanAllCovers() {
        appDatabase.albumDao.cleanAllCovers()
    }

    override suspend fun getDuplicatedAlbum(
        albumId: Uuid,
        albumName: String,
        artistId: Uuid
    ): Album? =
        appDatabase.albumDao.getDuplicatedAlbum(
            albumId = albumId,
            albumName = albumName,
            artistId = artistId,
        )?.toAlbum()

    override suspend fun getFromInformation(
        albumName: String,
        artistName: String
    ): Album? =
        appDatabase.albumDao.getFromInformation(
            albumName = albumName,
            artistName = artistName,
        )?.toAlbum()

    override suspend fun getFromArtistId(
        albumName: String,
        artistId: Uuid
    ): Album? =
        appDatabase.albumDao.getFromArtistId(
            albumName = albumName,
            artistId = artistId,
        )?.toAlbum()

    override fun getAlbumPreview(albumId: Uuid): Flow<AlbumPreview?> =
        appDatabase.albumDao.getAlbumPreview(albumId).map { it?.toAlbumPreview() }

    override fun searchAll(search: String): Flow<List<AlbumPreview>> =
        appDatabase.albumDao.searchAll(search).map { list ->
            list.map { it.toAlbumPreview() }
        }

    override suspend fun getAlbumsOfArtistName(artistName: String): List<AlbumWithMusics> =
        appDatabase.albumDao.getAlbumsOfArtistName(artistName).map { it.toAlbumWithMusics() }

    override suspend fun getAllRemoteToLocalIds(): Map<Uuid, Uuid> =
        appDatabase.albumDao.getAllRemoteToLocalIds().associate { Pair(it.remoteId, it.localId) }

    override fun getTotal(): Flow<Int> =
        appDatabase.albumDao.getTotal()

    override suspend fun incrementNbPlayed(albumId: Uuid) {
        appDatabase.albumDao.incrementNbPlayed(
            albumId = albumId,
            lastUpdatedMillis = DateUtils.now(),
        )
    }
}

private const val DEFAULT_ANDROID_AUTO_PAGE_SIZE: Int = 50
