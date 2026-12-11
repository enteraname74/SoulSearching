package com.github.enteraname74.soulsearching.domain.repository

import androidx.paging.PagingData
import com.github.enteraname74.soulsearching.domain.model.Artist
import com.github.enteraname74.soulsearching.domain.model.ArtistPreview
import com.github.enteraname74.soulsearching.domain.model.ArtistWithMusics
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

interface ArtistRepository {

    /**
     * Inserts or updates an artist.
     */
    suspend fun upsert(artist: Artist)

    suspend fun upsertAll(artists: List<Artist>)

    suspend fun delete(artist: Artist)

    suspend fun deleteAll(artistsIds: List<Uuid>)

    suspend fun deleteAllEmpty()

    suspend fun getArtistNamesContainingSearch(search: String): List<String>

    /**
     * Retrieves an Artist from its id.
     */
    fun getFromId(artistId: Uuid): Flow<Artist?>

    suspend fun getFromRemoteId(remoteId: Uuid): Artist?

    fun getFromIds(artistIds: List<Uuid>): Flow<List<ArtistWithMusics>>

    /**
     * Retrieves an Artist from its name.
     */
    suspend fun getFromName(artistName: String): Artist?

    suspend fun getAllFromName(artistsNames: List<String>): List<Artist>

    suspend fun toggleCoverFolderMode(isActivated: Boolean)

    fun getAllPaged(): Flow<PagingData<ArtistPreview>>

    suspend fun getAll(page: Int, pageSize: Int): List<ArtistPreview>

    /**
     * Retrieves a flow of an ArtistWithMusics.
     */
    fun getArtistWithMusics(artistId: Uuid): Flow<ArtistWithMusics?>

    /**
     * Retrieves all artists linked to a music.
     */
    fun getArtistsOfMusic(musicId: Uuid): Flow<List<Artist>>

    fun getAllFromQuickAccess(): Flow<List<ArtistPreview>>

    suspend fun getDuplicatedArtist(
        artistId: Uuid,
        artistName: String
    ): ArtistWithMusics?

    suspend fun cleanAllCovers()

    fun getArtistPreview(artistId: Uuid): Flow<ArtistPreview?>

    fun searchAll(search: String): Flow<List<ArtistPreview>>

    suspend fun getPotentialMultipleArtists(): List<Artist>

    /**
     * Retrieves a flow of the total of artists shown in the library.
     */
    fun getTotal(): Flow<Int>

    /**
     * Increments the all time play counter in a single query, without saving the whole element.
     */
    suspend fun incrementNbPlayed(artistId: Uuid)
}
