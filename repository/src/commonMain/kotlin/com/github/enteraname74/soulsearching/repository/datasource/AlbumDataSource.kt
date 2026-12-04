package com.github.enteraname74.soulsearching.repository.datasource

import androidx.paging.PagingData
import com.github.enteraname74.soulsearching.domain.model.Album
import com.github.enteraname74.soulsearching.domain.model.AlbumPreview
import com.github.enteraname74.soulsearching.domain.model.AlbumWithMusics
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

/**
 * Data source of an Album.
 */
interface AlbumDataSource {

    /**
     * Inserts or updates a new Album.
     */
    suspend fun upsert(album: Album)

    suspend fun upsertAll(albums: List<Album>)

    /**
     * Deletes an Album.
     */
    suspend fun delete(album: Album)

    suspend fun deleteAll(ids: List<Uuid>)

    suspend fun deleteAllEmpty()

    suspend fun getAlbumNamesContainingSearch(search: String): List<String>

    /**
     * Retrieves all Albums from an Artist as a flow.
     */
    fun getAlbumsOfArtist(artistId: Uuid): Flow<List<Album>>

    fun getAlbumsWithMusicsOfArtist(artistId: Uuid): Flow<List<AlbumWithMusics>>

    fun getAlbumPreviewsOfArtist(artistId: Uuid): Flow<List<AlbumPreview>>

    /**
     * Retrieves an Album from its id.
     */
    fun getFromId(albumId: Uuid): Flow<Album?>

    suspend fun getFromRemoteId(remoteId: Uuid): Album?

    fun getFromIds(albumIds: List<Uuid>): Flow<List<AlbumWithMusics>>
    
    /**
     * Retrieves a flow of an AlbumWithMusics from an album's id.
     */
    fun getAlbumWithMusics(albumId: Uuid): Flow<AlbumWithMusics?>

    fun getAllPaged(): Flow<PagingData<AlbumPreview>>

    suspend fun getAll(page: Int, pageSize: Int): List<AlbumPreview>

    fun getAllFromQuickAccess(): Flow<List<AlbumPreview>>

    suspend fun cleanAllCovers()

    suspend fun getDuplicatedAlbum(
        albumId: Uuid,
        albumName: String,
        artistId: Uuid
    ): Album?

    suspend fun getFromInformation(
        albumName: String,
        artistName: String,
    ): Album?

    suspend fun getFromArtistId(
        albumName: String,
        artistId: Uuid,
    ): Album?

    fun getAlbumPreview(albumId: Uuid): Flow<AlbumPreview?>

    fun searchAll(search: String): Flow<List<AlbumPreview>>

    suspend fun getAlbumsOfArtistName(artistName: String): List<AlbumWithMusics>

    suspend fun getAllRemoteToLocalIds(): Map<Uuid, Uuid>

    /**
     * Retrieves a flow of the total of albums shown in the library.
     */
    fun getTotal(): Flow<Int>

    suspend fun incrementNbPlayed(albumId: Uuid)
}
