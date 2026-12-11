package com.github.enteraname74.localdb.dao

import androidx.paging.PagingSource
import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.github.enteraname74.localdb.model.RoomPlaylist
import com.github.enteraname74.localdb.model.RoomPlaylistWithMusics
import com.github.enteraname74.localdb.model.mapping.GenericLocalIdToRemoteId
import com.github.enteraname74.localdb.view.RoomPlaylistPreview
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

/**
 * DAO of a Playlist.
 */
@Dao
interface PlaylistDao {

    @Upsert
    suspend fun upsert(roomPlaylist: RoomPlaylist)

    @Upsert
    suspend fun upsertAll(roomPlaylists: List<RoomPlaylist>)

    @Query("DELETE FROM RoomPlaylist WHERE playlistId IN (:ids) AND isFavorite = 0")
    suspend fun deleteAll(ids: List<Uuid>)

    @Query("DELETE FROM RoomPlaylist WHERE remoteId IN (:remoteIds) AND isFavorite = 0")
    suspend fun deleteAllFromRemote(remoteIds: List<Uuid>)

    @Transaction
    @Query("SELECT * FROM RoomPlaylist ORDER BY name COLLATE NOCASE ASC")
    fun getAllPlaylistWithMusics(): Flow<List<RoomPlaylistWithMusics>>

    @Query("SELECT * FROM RoomPlaylist WHERE playlistId = :playlistId LIMIT 1")
    fun getFromId(playlistId: Uuid): Flow<RoomPlaylist?>

    @Query("SELECT * FROM RoomPlaylist WHERE remoteId = :remoteId LIMIT 1")
    suspend fun getFromRemoteId(remoteId: Uuid): RoomPlaylist?

    @Transaction
    @Query("SELECT * FROM RoomPlaylist WHERE playlistId IN (:playlistIds)")
    fun getFromIds(playlistIds: List<Uuid>): Flow<List<RoomPlaylistWithMusics>>

    @Query("SELECT * FROM RoomPlaylist WHERE isFavorite = 1 LIMIT 1")
    suspend fun getFavorite(): RoomPlaylist?

    @Transaction
    @Query("SELECT * FROM RoomPlaylist WHERE isFavorite = 1 LIMIT 1")
    fun observeFavorite(): Flow<RoomPlaylistWithMusics?>

    @Query("SELECT * FROM RoomPlaylist WHERE name = :name LIMIT 1")
    suspend fun getFromName(name: String): RoomPlaylist?

    @Transaction
    @Query("SELECT * FROM RoomPlaylist WHERE playlistId = :playlistId")
    fun getPlaylistWithMusics(playlistId: Uuid): Flow<RoomPlaylistWithMusics?>

    @Query(
        """
        UPDATE RoomPlaylist SET
            cover_simple_fileCoverId = NULL,
            cover_grid_topStart_fileCoverId = NULL,
            cover_grid_topEnd_fileCoverId = NULL,
            cover_grid_bottomStart_fileCoverId = NULL,
            cover_grid_bottomEnd_fileCoverId = NULL
        """
    )
    suspend fun cleanAllCovers()

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            ORDER BY name COLLATE NOCASE ASC
        """
    )
    fun getAllPagedByNameAsc(): PagingSource<Int, RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            ORDER BY name COLLATE NOCASE ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByNameAsc(limit: Int, offset: Int): List<RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            ORDER BY name COLLATE NOCASE DESC
        """
    )
    fun getAllPagedByNameDesc(): PagingSource<Int, RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            ORDER BY name COLLATE NOCASE DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByNameDesc(limit: Int, offset: Int): List<RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            ORDER BY addedDate ASC
        """
    )
    fun getAllPagedByDateAsc(): PagingSource<Int, RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            ORDER BY userUpdatedAt ASC, id ASC
        """
    )
    fun getAllPagedByUserUpdatedAtAsc(): PagingSource<Int, RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            ORDER BY addedDate ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByDateAsc(limit: Int, offset: Int): List<RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            ORDER BY userUpdatedAt ASC, id ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByUserUpdatedAtAsc(limit: Int, offset: Int): List<RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            ORDER BY addedDate DESC
        """
    )
    fun getAllPagedByDateDesc(): PagingSource<Int, RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            ORDER BY userUpdatedAt DESC, id DESC
        """
    )
    fun getAllPagedByUserUpdatedAtDesc(): PagingSource<Int, RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            ORDER BY addedDate DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByDateDesc(limit: Int, offset: Int): List<RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            ORDER BY userUpdatedAt DESC, id DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByUserUpdatedAtDesc(limit: Int, offset: Int): List<RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            ORDER BY nbPlayed ASC
        """
    )
    fun getAllPagedByNbPlayedAsc(): PagingSource<Int, RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            ORDER BY nbPlayed ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByNbPlayedAsc(limit: Int, offset: Int): List<RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            ORDER BY nbPlayed DESC
        """
    )
    fun getAllPagedByNbPlayedDesc(): PagingSource<Int, RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            ORDER BY nbPlayed DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByNbPlayedDesc(limit: Int, offset: Int): List<RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview
            ORDER BY totalMusics ASC, name COLLATE NOCASE ASC, id ASC
        """
    )
    fun getAllPagedByTotalMusicAsc(): PagingSource<Int, RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview
            ORDER BY totalMusics ASC, name COLLATE NOCASE ASC, id ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByTotalMusicAsc(limit: Int, offset: Int): List<RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview
            ORDER BY totalMusics DESC, name COLLATE NOCASE DESC, id DESC
        """
    )
    fun getAllPagedByTotalMusicDesc(): PagingSource<Int, RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview
            ORDER BY totalMusics DESC, name COLLATE NOCASE DESC, id DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByTotalMusicDesc(limit: Int, offset: Int): List<RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            WHERE isInQuickAccess = 1
        """
    )
    fun getAllFromQuickAccess(): Flow<List<RoomPlaylistPreview>>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            WHERE nbPlayed >= 1 
            ORDER BY nbPlayed DESC 
        """
    )
    fun getMostListened(): PagingSource<Int, RoomPlaylistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            WHERE id = :playlistId 
            LIMIT 1
        """
    )
    fun getPlaylistPreview(playlistId: Uuid): Flow<RoomPlaylistPreview?>

    // TODO: Normalise with accents.
    @Transaction
    @Query(
        """
            SELECT * FROM RoomPlaylistPreview 
            WHERE name LIKE '%' || :search || '%' COLLATE NOCASE 
        """
    )
    fun searchAll(search: String): Flow<List<RoomPlaylistPreview>>

    @Query(
        """
            UPDATE RoomPlaylist 
            SET lastUpdatedMillis = :updatedAt 
            WHERE playlistId IN (:playlistIds) AND lastUpdatedMillis < :updatedAt
        """
    )
    suspend fun updateLastUpdatedAtField(
        playlistIds: List<Uuid>,
        updatedAt: Long,
    )

    @Transaction
    @Query(
        """
            SELECT p.* FROM RoomPlaylist p 
            CROSS JOIN RoomCloudPreferences cp 
            WHERE p.lastUpdatedMillis IS NULL 
                OR cp.lastSyncMillis IS NULL
                OR p.lastUpdatedMillis > cp.lastSyncMillis 
                OR p.remoteId IS NULL
        """
    )
    suspend fun getAllToSendToCloud(): List<RoomPlaylistWithMusics>

    @Query("SELECT remoteId FROM RoomPlaylist WHERE playlistId IN (:ids) AND remoteId IS NOT NULL")
    suspend fun getRemoteIdsFromIds(ids: List<Uuid>): List<Uuid>

    @Query(
        """
            SELECT remoteId FROM RoomPlaylist 
            WHERE remoteId IS NOT NULL
        """
    )
    suspend fun getAllRemoteIdsPossessedByUser(): List<Uuid>

    @Query(
        """
            UPDATE RoomPlaylist SET
                remoteId = NULL,
                cover_simple_url = NULL,
                cover_grid_topStart_url = NULL,
                cover_grid_topEnd_url = NULL,
                cover_grid_bottomStart_url = NULL,
                cover_grid_bottomEnd_url = NULL
        """
    )
    suspend fun deleteAllRemoteFields()

    @Query(
        """
            DELETE FROM RoomPlaylist
            WHERE (SELECT COUNT(*) FROM RoomMusicPlaylist WHERE RoomMusicPlaylist.playlistId = RoomPlaylist.playlistId) = 0 
            AND isFavorite = 0
        """
    )
    suspend fun deleteAllEmptyExceptFavorite()

    @Query(
        """
            SELECT lastUpdatedMillis FROM RoomPlaylist 
            WHERE lastUpdatedMillis IS NOT NULL 
            ORDER BY lastUpdatedMillis DESC 
            LIMIT 1
        """
    )
    suspend fun getLatestUpdatedAt(): Long?

    @Query("SELECT playlistId AS localId, remoteId FROM RoomPlaylist WHERE remoteId IS NOT NULL")
    suspend fun getAllRemoteToLocalIds(): List<GenericLocalIdToRemoteId>

    @Query("SELECT COUNT(*) FROM RoomPlaylistPreview")
    fun getTotal(): Flow<Int>

    @Query(
        """
        UPDATE RoomPlaylist
        SET nbPlayed = nbPlayed + 1,
            lastUpdatedMillis = :lastUpdatedMillis
        WHERE playlistId = :playlistId
        """
    )
    suspend fun incrementNbPlayed(playlistId: Uuid, lastUpdatedMillis: Long)
}
