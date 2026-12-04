package com.github.enteraname74.soulsearching.repository.repositoryimpl

import androidx.paging.PagingData
import com.github.enteraname74.soulsearching.domain.model.Artist
import com.github.enteraname74.soulsearching.domain.model.ArtistPreview
import com.github.enteraname74.soulsearching.domain.model.ArtistWithMusics
import com.github.enteraname74.soulsearching.domain.repository.ArtistRepository
import com.github.enteraname74.soulsearching.repository.datasource.ArtistDataSource
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

/**
 * Repository of an Artist.
 */
class ArtistRepositoryImpl(
    private val artistDataSource: ArtistDataSource,
) : ArtistRepository {

    /**
     * Inserts or updates an artist.
     */
    override suspend fun upsert(artist: Artist) {
        artistDataSource.upsert(
            artist = artist
        )
    }

    override suspend fun upsertAll(artists: List<Artist>) {
        artistDataSource.upsertAll(artists)
    }

    /**
     * Deletes an Artist.
     */
    override suspend fun delete(artist: Artist) {
        artistDataSource.delete(
            artist = artist
        )
    }

    override suspend fun deleteAll(artistsIds: List<Uuid>) {
        artistDataSource.deleteAll(artistsIds)
    }

    override suspend fun deleteAllEmpty() {
        artistDataSource.deleteAllEmpty()
    }

    override suspend fun getArtistNamesContainingSearch(search: String): List<String> =
        artistDataSource.getArtistNamesContainingSearch(search)

    /**
     * Retrieves an Artist from its id.
     */
    override fun getFromId(artistId: Uuid): Flow<Artist?> = artistDataSource.getFromId(
        artistId = artistId
    )

    override suspend fun getFromRemoteId(remoteId: Uuid): Artist? =
        artistDataSource.getFromRemoteId(remoteId)

    override fun getFromIds(artistIds: List<Uuid>): Flow<List<ArtistWithMusics>> =
        artistDataSource.getFromIds(artistIds)

    override suspend fun getFromName(artistName: String): Artist? =
        artistDataSource.getFromName(artistName = artistName)

    override suspend fun getAllFromName(artistsNames: List<String>): List<Artist> =
        artistDataSource.getAllFromName(artistsNames)

    override suspend fun toggleCoverFolderMode(isActivated: Boolean) {
        artistDataSource.toggleCoverFolderMode(isActivated)
    }

    override fun getAllPaged(): Flow<PagingData<ArtistPreview>> =
        artistDataSource.getAllPaged()

    override suspend fun getAll(page: Int, pageSize: Int): List<ArtistPreview> =
        artistDataSource.getAll(page = page, pageSize = pageSize)

    /**
     * Retrieves a flow of an ArtistWithMusics.
     */
    override fun getArtistWithMusics(artistId: Uuid): Flow<ArtistWithMusics?> =
        artistDataSource.getArtistWithMusics(
            artistId = artistId
        )

    override fun getArtistsOfMusic(musicId: Uuid): Flow<List<Artist>> =
        artistDataSource.getArtistsOfMusic(musicId = musicId)

    override fun getAllFromQuickAccess(): Flow<List<ArtistPreview>> =
        artistDataSource.getAllFromQuickAccess()

    override suspend fun getDuplicatedArtist(
        artistId: Uuid,
        artistName: String
    ): ArtistWithMusics? =
        artistDataSource.getDuplicatedArtist(
            artistId = artistId,
            artistName = artistName,
        )

    override suspend fun cleanAllCovers() {
        artistDataSource.cleanAllCovers()
    }

    override fun getArtistPreview(artistId: Uuid): Flow<ArtistPreview?> =
        artistDataSource.getArtistPreview(artistId)

    override fun searchAll(search: String): Flow<List<ArtistPreview>> =
        artistDataSource.searchAll(search)

    override suspend fun getPotentialMultipleArtists(): List<Artist> =
        artistDataSource.getPotentialMultipleArtists()

    override fun getTotal(): Flow<Int> =
        artistDataSource.getTotal()

    override suspend fun incrementNbPlayed(artistId: Uuid) {
        artistDataSource.incrementNbPlayed(artistId)
    }
}
