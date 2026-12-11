package com.github.enteraname74.localdb.dao

import androidx.paging.PagingSource
import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.github.enteraname74.localdb.model.RoomAlbum
import com.github.enteraname74.localdb.model.RoomCompleteAlbum
import com.github.enteraname74.localdb.model.RoomCompleteAlbumWithMusics
import com.github.enteraname74.localdb.model.mapping.GenericLocalIdToRemoteId
import com.github.enteraname74.localdb.view.RoomAlbumPreview
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

/**
 * DAO of an Album.
 */
@Dao
interface AlbumDao {

    @Upsert
    suspend fun upsert(roomAlbum: RoomAlbum)

    @Upsert
    suspend fun upsertAll(roomAlbums: List<RoomAlbum>)

    @Delete
    suspend fun delete(roomAlbum: RoomAlbum)

    @Query("DELETE FROM RoomAlbum WHERE albumId = :id")
    suspend fun delete(id: Uuid)

    @Query("DELETE FROM RoomAlbum WHERE albumId IN (:ids)")
    suspend fun deleteAll(ids: List<Uuid>)

    @Query(
        """
            DELETE FROM RoomAlbum
            WHERE (SELECT COUNT(*) FROM RoomMusic WHERE RoomMusic.albumId = RoomAlbum.albumId) = 0
        """
    )
    suspend fun deleteAllEmpty()

    @Query("SELECT albumName FROM RoomAlbum WHERE LOWER(albumName) LIKE LOWER('%' || :search || '%') AND scope != 'SharedPlayedList'")
    suspend fun getAlbumNamesContainingSearch(search: String): List<String>

    @Transaction
    @Query("SELECT * FROM RoomAlbum WHERE artistId = :artistId AND scope != 'SharedPlayedList'")
    fun getAllAlbumsFromArtist(artistId: Uuid): Flow<List<RoomCompleteAlbum>>

    @Transaction
    @Query("SELECT * FROM RoomAlbum WHERE artistId = :artistId AND scope != 'SharedPlayedList'")
    fun getAllAlbumsWithMusicsFromArtist(artistId: Uuid): Flow<List<RoomCompleteAlbumWithMusics>>

    @Query(
        """
            SELECT preview.*
            FROM RoomAlbumPreview AS preview
            INNER JOIN RoomAlbum AS album ON album.albumId = preview.id
            WHERE album.artistId = :artistId
              AND album.scope != 'SharedPlayedList'
            ORDER BY preview.name COLLATE NOCASE ASC, preview.id ASC
        """
    )
    fun getAlbumPreviewsFromArtist(artistId: Uuid): Flow<List<RoomAlbumPreview>>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            ORDER BY name COLLATE NOCASE ASC
        """
    )
    fun getAllPagedByNameAsc(): PagingSource<Int, RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            ORDER BY name COLLATE NOCASE ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByNameAsc(limit: Int, offset: Int): List<RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            ORDER BY name COLLATE NOCASE DESC
        """
    )
    fun getAllPagedByNameDesc(): PagingSource<Int, RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            ORDER BY name COLLATE NOCASE DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByNameDesc(limit: Int, offset: Int): List<RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            ORDER BY addedDate ASC
        """
    )
    fun getAllPagedByDateAsc(): PagingSource<Int, RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            ORDER BY userUpdatedAt ASC, id ASC
        """
    )
    fun getAllPagedByUserUpdatedAtAsc(): PagingSource<Int, RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            ORDER BY addedDate ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByDateAsc(limit: Int, offset: Int): List<RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            ORDER BY userUpdatedAt ASC, id ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByUserUpdatedAtAsc(limit: Int, offset: Int): List<RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            ORDER BY addedDate DESC
        """
    )
    fun getAllPagedByDateDesc(): PagingSource<Int, RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            ORDER BY userUpdatedAt DESC, id DESC
        """
    )
    fun getAllPagedByUserUpdatedAtDesc(): PagingSource<Int, RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            ORDER BY addedDate DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByDateDesc(limit: Int, offset: Int): List<RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            ORDER BY userUpdatedAt DESC, id DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByUserUpdatedAtDesc(limit: Int, offset: Int): List<RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            ORDER BY nbPlayed ASC
        """
    )
    fun getAllPagedByNbPlayedAsc(): PagingSource<Int, RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            ORDER BY nbPlayed ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByNbPlayedAsc(limit: Int, offset: Int): List<RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            ORDER BY nbPlayed DESC
        """
    )
    fun getAllPagedByNbPlayedDesc(): PagingSource<Int, RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            ORDER BY nbPlayed DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByNbPlayedDesc(limit: Int, offset: Int): List<RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview
            ORDER BY artist COLLATE NOCASE ASC, name COLLATE NOCASE ASC, id ASC
        """
    )
    fun getAllPagedByArtistNameAsc(): PagingSource<Int, RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview
            ORDER BY artist COLLATE NOCASE ASC, name COLLATE NOCASE ASC, id ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByArtistNameAsc(limit: Int, offset: Int): List<RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview
            ORDER BY artist COLLATE NOCASE DESC, name COLLATE NOCASE DESC, id DESC
        """
    )
    fun getAllPagedByArtistNameDesc(): PagingSource<Int, RoomAlbumPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview
            ORDER BY artist COLLATE NOCASE DESC, name COLLATE NOCASE DESC, id DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByArtistNameDesc(limit: Int, offset: Int): List<RoomAlbumPreview>

    @Transaction
    @Query("SELECT * FROM RoomAlbum WHERE albumId = :albumId LIMIT 1")
    fun getFromId(albumId: Uuid): Flow<RoomCompleteAlbum?>

    @Transaction
    @Query("SELECT * FROM RoomAlbum WHERE remoteId = :remoteId")
    suspend fun getFromRemoteId(remoteId: Uuid): RoomCompleteAlbum?

    @Transaction
    @Query("SELECT * FROM RoomAlbum WHERE albumId in (:albumIds)")
    fun getFromIds(albumIds: List<Uuid>): Flow<List<RoomCompleteAlbumWithMusics>>

    @Transaction
    @Query("SELECT * FROM RoomAlbum WHERE albumId = :albumId")
    fun getAlbumWithMusics(albumId: Uuid): Flow<RoomCompleteAlbumWithMusics?>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            WHERE isInQuickAccess = 1
        """
    )
    fun getAllFromQuickAccess(): Flow<List<RoomAlbumPreview>>

    @Query("UPDATE RoomAlbum SET cover_fileCoverId = NULL")
    suspend fun cleanAllCovers()

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbum 
            WHERE albumName = :albumName 
            AND artistId = :artistId 
            AND albumId != :albumId 
            LIMIT 1
        """
    )
    suspend fun getDuplicatedAlbum(
        albumId: Uuid,
        albumName: String,
        artistId: Uuid
    ): RoomCompleteAlbum?

    @Transaction
    @Query(
        """
            SELECT album.* FROM RoomAlbum AS album
            WHERE album.albumName = :albumName 
            AND (SELECT artistName FROM RoomArtist WHERE artistId = album.artistId) = :artistName 
            AND scope != 'SharedPlayedList'
            LIMIT 1
        """
    )
    suspend fun getFromInformation(
        albumName: String,
        artistName: String,
    ): RoomCompleteAlbum?

    @Transaction
    @Query(
        """
            SELECT * FROM RoomAlbum 
            WHERE albumName = :albumName 
            AND artistId = :artistId
            LIMIT 1
        """
    )
    suspend fun getFromArtistId(
        albumName: String,
        artistId: Uuid,
    ): RoomCompleteAlbum?

    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            WHERE nbPlayed >= 1
            ORDER BY nbPlayed DESC 
        """
    )
    fun getMostListened(): PagingSource<Int, RoomAlbumPreview>

    @Query(
        """
            SELECT * FROM RoomAlbumPreview 
            WHERE id = :albumId
            LIMIT 1
        """
    )
    fun getAlbumPreview(albumId: Uuid): Flow<RoomAlbumPreview?>

    // TODO: Normalise with accents.
    @Query(
        """
            SELECT * FROM RoomAlbumPreview AS preview
            WHERE (
                preview.name LIKE '%' || :search || '%'
                COLLATE NOCASE
                OR EXISTS(
                    SELECT 1 FROM RoomArtist AS artist
                    WHERE artist.artistId = preview.artistId 
                    AND artist.artistName LIKE '%' || :search || '%' 
                    COLLATE NOCASE
                )
            ) 
            ORDER BY preview.name COLLATE NOCASE ASC
        """
    )
    fun searchAll(search: String): Flow<List<RoomAlbumPreview>>

    @Transaction
    @Query(
        """
            SELECT album.* FROM RoomAlbum AS album 
            INNER JOIN RoomArtist AS artist 
            ON album.artistId = artist.artistId 
            AND artist.artistName = :artistName 
            AND album.scope != 'SharedPlayedList'
        """
    )
    suspend fun getAlbumsOfArtistName(artistName: String): List<RoomCompleteAlbumWithMusics>

    @Query("SELECT albumId AS localId, remoteId FROM RoomAlbum WHERE remoteId IS NOT NULL")
    suspend fun getAllRemoteToLocalIds(): List<GenericLocalIdToRemoteId>

    @Query("SELECT COUNT(*) FROM RoomAlbumPreview")
    fun getTotal(): Flow<Int>

    @Query(
        """
        UPDATE RoomAlbum
        SET nbPlayed = nbPlayed + 1,
            lastUpdatedMillis = :lastUpdatedMillis
        WHERE albumId = :albumId
        """
    )
    suspend fun incrementNbPlayed(albumId: Uuid, lastUpdatedMillis: Long)
}
