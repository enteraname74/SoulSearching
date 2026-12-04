package com.github.enteraname74.localdb.datasourceimpl

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import androidx.room3.withWriteTransaction
import com.github.enteraname74.localdb.AppDatabase
import com.github.enteraname74.localdb.model.toArtist
import com.github.enteraname74.localdb.model.toArtistWithMusics
import com.github.enteraname74.localdb.model.toRoomArtist
import com.github.enteraname74.localdb.utils.PagingUtils
import com.github.enteraname74.soulsearching.domain.model.Artist
import com.github.enteraname74.soulsearching.domain.model.ArtistPreview
import com.github.enteraname74.soulsearching.domain.model.ArtistWithMusics
import com.github.enteraname74.soulsearching.domain.model.SortDirection
import com.github.enteraname74.soulsearching.domain.model.SortType
import com.github.enteraname74.soulsearching.domain.repository.SettingsRepository
import com.github.enteraname74.soulsearching.domain.util.DateUtils
import com.github.enteraname74.soulsearching.repository.datasource.ArtistDataSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlin.math.max
import kotlin.uuid.Uuid

/**
 * Implementation of the ArtistDataSource with Room's DAO.
 */
internal class RoomArtistDataSourceImpl(
    private val appDatabase: AppDatabase,
    private val settingsRepository: SettingsRepository,
) : ArtistDataSource {
    override suspend fun upsert(artist: Artist) {
        appDatabase.withWriteTransaction {
            val lastUpdatedAt = max(artist.lastUpdatedMillis ?: 0L, DateUtils.now())

            appDatabase.artistDao.upsert(
                roomArtist = artist.copy(
                    lastUpdatedMillis = lastUpdatedAt
                ).toRoomArtist()
            )
            appDatabase.musicDao.updateLastUpdatedAtField(
                musicIds = appDatabase.musicDao.getMusicIdsOfArtists(artistIds = listOf(artist.artistId)),
                updatedAt = lastUpdatedAt,
            )
        }
    }

    override suspend fun upsertAll(artists: List<Artist>) {
        appDatabase.withWriteTransaction {
            val lastUpdatedAt = max(artists.maxBy { it.lastUpdatedMillis ?: 0L }.lastUpdatedMillis ?: 0L, DateUtils.now())
            appDatabase.artistDao.upsertAll(
                artists.map { it.copy(lastUpdatedMillis = lastUpdatedAt).toRoomArtist() }
            )
            appDatabase.musicDao.updateLastUpdatedAtField(
                musicIds = appDatabase.musicDao.getMusicIdsOfArtists(artistIds = artists.map { it.artistId }),
                updatedAt = lastUpdatedAt,
            )
        }
    }

    override suspend fun delete(artist: Artist) {
        appDatabase.artistDao.delete(
            roomArtist = artist.toRoomArtist()
        )
    }

    override suspend fun deleteAll(artistsIds: List<Uuid>) {
        appDatabase.artistDao.deleteAll(
            ids = artistsIds,
        )
    }

    override suspend fun deleteAllEmpty() {
        appDatabase.artistDao.deleteAllEmpty()
    }

    override suspend fun getArtistNamesContainingSearch(search: String): List<String> =
        appDatabase.artistDao.getArtistNamesContainingSearch(search)

    override suspend fun toggleCoverFolderMode(isActivated: Boolean) {
        if (isActivated) {
            appDatabase.artistDao.activateCoverFolderMode(
                key = ARTIST_COVER_FOLDER_RETRIEVER_KEY
            )
        } else {
            appDatabase.artistDao.deactivateCoverFolderMode()
        }
    }

    override fun getFromId(artistId: Uuid): Flow<Artist?> {
        return appDatabase.artistDao.getFromId(
            artistId = artistId
        ).map { it?.toArtist() }
    }

    override suspend fun getFromRemoteId(remoteId: Uuid): Artist? =
        appDatabase.artistDao.getFromRemoteId(
            remoteId = remoteId
        )?.toArtist()

    override fun getFromIds(artistIds: List<Uuid>): Flow<List<ArtistWithMusics>> =
        appDatabase.artistDao.getFromIds(artistIds).map { list ->
            list
                .sortedBy { artistIds.indexOf(it.roomArtist.artistId) }
                .map { it.toArtistWithMusics() }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getAllPaged(): Flow<PagingData<ArtistPreview>> =
        settingsRepository.observeSettings().flatMapLatest { settings ->
            val sortDirection = settings.artistSortSetup.direction
            val sortType = settings.artistSortSetup.type

            Pager(
                config = PagingConfig(
                    pageSize = PagingUtils.PAGE_SIZE,
                    enablePlaceholders = false,
                ),
                pagingSourceFactory = {
                    when (sortDirection) {
                        SortDirection.ASC -> {
                            when (sortType) {
                                SortType.Generic.AddedDate -> appDatabase.artistDao.getAllPagedByDateAsc()
                                SortType.Generic.Name -> appDatabase.artistDao.getAllPagedByNameAsc()
                                SortType.Generic.NbPlayed -> appDatabase.artistDao.getAllPagedByNbPlayedAsc()
                                SortType.Generic.ModifiedDate -> appDatabase.artistDao.getAllPagedByUserUpdatedAtAsc()
                                SortType.TotalMusic -> appDatabase.artistDao.getAllPagedByTotalMusicAsc()
                            }
                        }
                        SortDirection.DESC -> {
                            when (sortType) {
                                SortType.Generic.AddedDate -> appDatabase.artistDao.getAllPagedByDateDesc()
                                SortType.Generic.Name -> appDatabase.artistDao.getAllPagedByNameDesc()
                                SortType.Generic.NbPlayed -> appDatabase.artistDao.getAllPagedByNbPlayedDesc()
                                SortType.Generic.ModifiedDate -> appDatabase.artistDao.getAllPagedByUserUpdatedAtDesc()
                                SortType.TotalMusic -> appDatabase.artistDao.getAllPagedByTotalMusicDesc()
                            }
                        }
                    }
                }
            ).flow.map { pagingData ->
                pagingData.map { it.toArtistPreview() }
            }
        }

    override suspend fun getAll(page: Int, pageSize: Int): List<ArtistPreview> {
        val sortSettings = settingsRepository.getSettings().artistSortSetup
        val direction = sortSettings.direction
        val type = sortSettings.type

        val limit = pageSize.takeIf { it > 0 } ?: DEFAULT_ANDROID_AUTO_PAGE_SIZE
        val offset = page.coerceAtLeast(0) * limit

        return with(appDatabase.artistDao) {
            when (direction) {
                SortDirection.ASC -> {
                    when (type) {
                        SortType.Generic.AddedDate -> getAllByDateAsc(limit = limit, offset = offset)
                        SortType.Generic.Name -> getAllByNameAsc(limit = limit, offset = offset)
                        SortType.Generic.NbPlayed -> getAllByNbPlayedAsc(limit = limit, offset = offset)
                        SortType.Generic.ModifiedDate -> getAllByUserUpdatedAtAsc(limit = limit, offset = offset)
                        SortType.TotalMusic -> getAllByTotalMusicAsc(limit = limit, offset = offset)
                    }
                }

                SortDirection.DESC -> {
                    when (type) {
                        SortType.Generic.AddedDate -> getAllByDateDesc(limit = limit, offset = offset)
                        SortType.Generic.Name -> getAllByNameDesc(limit = limit, offset = offset)
                        SortType.Generic.NbPlayed -> getAllByNbPlayedDesc(limit = limit, offset = offset)
                        SortType.Generic.ModifiedDate -> getAllByUserUpdatedAtDesc(limit = limit, offset = offset)
                        SortType.TotalMusic -> getAllByTotalMusicDesc(limit = limit, offset = offset)
                    }
                }
            }
        }.map { it.toArtistPreview() }
    }

    override suspend fun getFromName(artistName: String): Artist? {
        return appDatabase.artistDao.getFromName(
            artistName = artistName
        )?.toArtist()
    }

    override suspend fun getAllFromName(artistsNames: List<String>): List<Artist> =
        appDatabase.artistDao.getAllFromName(
            artistsNames
        ).map { it.toArtist() }

    override fun getArtistWithMusics(artistId: Uuid): Flow<ArtistWithMusics?> {
        return appDatabase.artistDao.getArtistWithMusics(
            artistId = artistId
        ).map { it?.toArtistWithMusics() }
    }

    override fun getArtistsOfMusic(musicId: Uuid): Flow<List<Artist>> =
        appDatabase.artistDao.getArtistsOfMusic(musicId = musicId).map { list ->
            list.map { it.toArtist() }
        }

    override fun getAllFromQuickAccess(): Flow<List<ArtistPreview>> =
        appDatabase.artistDao.getAllFromQuickAccess().map { list ->
            list.map { it.toArtistPreview() }
        }

    override suspend fun getDuplicatedArtist(
        artistId: Uuid,
        artistName: String
    ): ArtistWithMusics? =
        appDatabase.artistDao.getDuplicatedArtist(
            artistId = artistId,
            artistName = artistName,
        )?.toArtistWithMusics()

    override suspend fun cleanAllCovers() {
        appDatabase.artistDao.cleanAllCovers()
    }

    override fun getArtistPreview(artistId: Uuid): Flow<ArtistPreview?> =
        appDatabase.artistDao.getArtistPreview(artistId).map { it?.toArtistPreview() }

    override fun searchAll(search: String): Flow<List<ArtistPreview>> =
        appDatabase.artistDao.searchAll(search).map { list ->
            list.map { it.toArtistPreview() }
        }

    override suspend fun getPotentialMultipleArtists(): List<Artist> =
        appDatabase.artistDao.getPotentialMultipleArtists().map { it.toArtist() }

    override suspend fun getAllRemoteToLocalIds(): Map<Uuid, Uuid> =
        appDatabase.artistDao.getAllRemoteToLocalIds().associate { Pair(it.remoteId, it.localId) }

    override fun getTotal(): Flow<Int> =
        appDatabase.artistDao.getTotal()

    override suspend fun incrementNbPlayed(artistId: Uuid) {
        appDatabase.artistDao.incrementNbPlayed(
            artistId = artistId,
            lastUpdatedMillis = DateUtils.now(),
        )
    }
}

private const val ARTIST_COVER_FOLDER_RETRIEVER_KEY = "ARTIST_COVER_FOLDER_RETRIEVER"

private const val DEFAULT_ANDROID_AUTO_PAGE_SIZE: Int = 50
