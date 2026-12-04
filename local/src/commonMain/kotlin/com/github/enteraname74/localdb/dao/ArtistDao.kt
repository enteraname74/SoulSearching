package com.github.enteraname74.localdb.dao

import androidx.paging.PagingSource
import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.github.enteraname74.localdb.model.RoomArtist
import com.github.enteraname74.localdb.view.RoomArtistPreview
import com.github.enteraname74.localdb.model.RoomArtistWithMusics
import com.github.enteraname74.localdb.model.mapping.GenericLocalIdToRemoteId
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

/**
 * DAO of an Artist.
 */
@Dao
interface ArtistDao {

    @Upsert
    suspend fun upsert(roomArtist: RoomArtist)

    @Upsert
    suspend fun upsertAll(roomArtists: List<RoomArtist>)

    @Delete
    suspend fun delete(roomArtist: RoomArtist)

    @Query("DELETE FROM RoomArtist WHERE artistId IN (:ids)")
    suspend fun deleteAll(ids: List<Uuid>)

    @Query(
        """
            DELETE FROM RoomArtist
            WHERE (SELECT COUNT(*) FROM RoomMusicArtist WHERE RoomMusicArtist.artistId = RoomArtist.artistId) = 0
        """
    )
    suspend fun deleteAllEmpty()

    @Query("UPDATE RoomArtist SET cover_devicePathSpecKey = :key")
    suspend fun activateCoverFolderMode(key: String)

    @Query("UPDATE RoomArtist SET cover_devicePathSpecKey = NULL")
    suspend fun deactivateCoverFolderMode()

    @Query("SELECT artistName FROM RoomArtist WHERE LOWER(artistName) LIKE LOWER('%' || :search || '%') AND scope != 'SharedPlayedList'")
    suspend fun getArtistNamesContainingSearch(search: String): List<String>

    @Query("SELECT * FROM RoomArtist WHERE artistId = :artistId LIMIT 1")
    fun getFromId(artistId: Uuid): Flow<RoomArtist?>

    @Query("SELECT * FROM RoomArtist WHERE remoteId = :remoteId LIMIT 1")
    suspend fun getFromRemoteId(remoteId: Uuid): RoomArtist?

    @Transaction
    @Query("SELECT * FROM RoomArtist WHERE artistId IN (:artistIds)")
    fun getFromIds(artistIds: List<Uuid>): Flow<List<RoomArtistWithMusics>>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview
            ORDER BY name COLLATE NOCASE ASC
        """
    )
    fun getAllPagedByNameAsc(): PagingSource<Int, RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview
            ORDER BY name COLLATE NOCASE ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByNameAsc(limit: Int, offset: Int): List<RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            ORDER BY name COLLATE NOCASE DESC
        """
    )
    fun getAllPagedByNameDesc(): PagingSource<Int, RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            ORDER BY name COLLATE NOCASE DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByNameDesc(limit: Int, offset: Int): List<RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            ORDER BY addedDate ASC
        """
    )
    fun getAllPagedByDateAsc(): PagingSource<Int, RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            ORDER BY userUpdatedAt ASC, id ASC
        """
    )
    fun getAllPagedByUserUpdatedAtAsc(): PagingSource<Int, RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            ORDER BY addedDate ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByDateAsc(limit: Int, offset: Int): List<RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            ORDER BY userUpdatedAt ASC, id ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByUserUpdatedAtAsc(limit: Int, offset: Int): List<RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            ORDER BY addedDate DESC
        """
    )
    fun getAllPagedByDateDesc(): PagingSource<Int, RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            ORDER BY userUpdatedAt DESC, id DESC
        """
    )
    fun getAllPagedByUserUpdatedAtDesc(): PagingSource<Int, RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            ORDER BY addedDate DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByDateDesc(limit: Int, offset: Int): List<RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            ORDER BY userUpdatedAt DESC, id DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByUserUpdatedAtDesc(limit: Int, offset: Int): List<RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            ORDER BY nbPlayed ASC
        """
    )
    fun getAllPagedByNbPlayedAsc(): PagingSource<Int, RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            ORDER BY nbPlayed ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByNbPlayedAsc(limit: Int, offset: Int): List<RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            ORDER BY nbPlayed DESC
        """
    )
    fun getAllPagedByNbPlayedDesc(): PagingSource<Int, RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            ORDER BY nbPlayed DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByNbPlayedDesc(limit: Int, offset: Int): List<RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview
            ORDER BY totalMusics ASC, name COLLATE NOCASE ASC, id ASC
        """
    )
    fun getAllPagedByTotalMusicAsc(): PagingSource<Int, RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview
            ORDER BY totalMusics ASC, name COLLATE NOCASE ASC, id ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByTotalMusicAsc(limit: Int, offset: Int): List<RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview
            ORDER BY totalMusics DESC, name COLLATE NOCASE DESC, id DESC
        """
    )
    fun getAllPagedByTotalMusicDesc(): PagingSource<Int, RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview
            ORDER BY totalMusics DESC, name COLLATE NOCASE DESC, id DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByTotalMusicDesc(limit: Int, offset: Int): List<RoomArtistPreview>

    @Query("SELECT * FROM RoomArtist WHERE artistName = :artistName AND scope != 'SharedPlayedList' LIMIT 1")
    suspend fun getFromName(artistName: String): RoomArtist?

    @Query("SELECT * FROM RoomArtist WHERE artistName in (:artistsNames)")
    suspend fun getAllFromName(artistsNames: List<String>): List<RoomArtist>

    @Transaction
    @Query("SELECT * FROM RoomArtist WHERE artistId = :artistId")
    fun getArtistWithMusics(artistId: Uuid): Flow<RoomArtistWithMusics?>

    @Query(
        """
            SELECT artist.* FROM RoomArtist AS artist INNER JOIN RoomMusicArtist 
            WHERE artist.artistId = RoomMusicArtist.artistId 
            AND RoomMusicArtist.musicId = :musicId
        """
    )
    fun getArtistsOfMusic(musicId: Uuid): Flow<List<RoomArtist>>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            WHERE isInQuickAccess = 1
        """
    )
    fun getAllFromQuickAccess(): Flow<List<RoomArtistPreview>>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtist 
            WHERE artistName = :artistName 
            AND artistId != :artistId 
            LIMIT 1
        """
    )
    suspend fun getDuplicatedArtist(
        artistId: Uuid,
        artistName: String
    ): RoomArtistWithMusics?

    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            ORDER BY totalMusics DESC, id DESC
        """
    )
    fun getArtistsWithMostMusics(): PagingSource<Int, RoomArtistPreview>

    @Query("UPDATE RoomArtist SET cover_fileCoverId = NULL")
    suspend fun cleanAllCovers()

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            WHERE nbPlayed >= 1 
            ORDER BY nbPlayed DESC 
        """
    )
    fun getMostListened(): PagingSource<Int, RoomArtistPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            WHERE id = :artistId
            LIMIT 1
        """
    )
    fun getArtistPreview(artistId: Uuid): Flow<RoomArtistPreview?>

    // TODO: Normalise with accents.
    @Transaction
    @Query(
        """
            SELECT * FROM RoomArtistPreview 
            WHERE name LIKE '%' || :search || '%' COLLATE NOCASE 
            ORDER BY name COLLATE NOCASE ASC
        """
    )
    fun searchAll(search: String): Flow<List<RoomArtistPreview>>

    @Query(
        """
            SELECT * FROM RoomArtist 
            WHERE instr(artistName, ',') > 0
            OR instr(artistName, '&') > 0 
            ORDER BY artistName COLLATE NOCASE
        """
    )
    suspend fun getPotentialMultipleArtists(): List<RoomArtist>

    @Query("SELECT artistId AS localId, remoteId FROM RoomArtist WHERE remoteId IS NOT NULL")
    suspend fun getAllRemoteToLocalIds(): List<GenericLocalIdToRemoteId>

    @Query("SELECT COUNT(*) FROM RoomArtistPreview")
    fun getTotal(): Flow<Int>

    @Query(
        """
        UPDATE RoomArtist
        SET nbPlayed = nbPlayed + 1,
            lastUpdatedMillis = :lastUpdatedMillis
        WHERE artistId = :artistId
        """
    )
    suspend fun incrementNbPlayed(artistId: Uuid, lastUpdatedMillis: Long)
}
