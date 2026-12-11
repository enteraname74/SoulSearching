package com.github.enteraname74.localdb.dao

import androidx.paging.PagingSource
import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.github.enteraname74.localdb.model.RoomCompleteMusic
import com.github.enteraname74.localdb.model.RoomMusic
import com.github.enteraname74.localdb.model.mapping.MusicIdToRemoteId
import com.github.enteraname74.localdb.view.RoomMonthMusicPreview
import com.github.enteraname74.localdb.view.RoomMusicFolderPreview
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

/**
 * DAO of a Music.
 */
@Dao
interface MusicDao {

    @Upsert
    suspend fun upsert(roomMusic: RoomMusic)

    @Upsert
    suspend fun upsertAll(roomMusics: List<RoomMusic>)

    @Transaction
    @Query(
        """
            SELECT * FROM RoomMusic
            WHERE localPath IS NULL
              AND remoteId IS NOT NULL
              AND scope != 'SharedPlayedList'
              AND TRIM(name) COLLATE NOCASE IN (:musicNames)
        """
    )
    suspend fun getCloudOnlyMusicMatchingNames(musicNames: List<String>): List<RoomCompleteMusic>

    @Delete
    suspend fun delete(roomMusic: RoomMusic)

    @Query(
        """
        DELETE FROM RoomMusic WHERE 
        folder IN (SELECT RoomFolder.folderPath FROM RoomFolder WHERE RoomFolder.isSelected = 0)
    """
    )
    suspend fun deleteFromUnselectedFolders()

    @Query("DELETE FROM RoomMusic WHERE musicId IN (:ids)")
    suspend fun deleteAll(ids: List<Uuid>)

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE musicId = :musicId LIMIT 1")
    fun getFromId(musicId: Uuid): Flow<RoomCompleteMusic?>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE remoteId = :remoteId LIMIT 1")
    suspend fun getFromRemoteId(remoteId: String): RoomCompleteMusic?

    @Query("SELECT musicId FROM RoomMusic WHERE remoteId IN (:remoteIds)")
    suspend fun getIdsFromRemoteIds(remoteIds: List<String>): List<Uuid>

    @Query("SELECT remoteId FROM RoomMusic WHERE musicId IN (:ids) AND remoteId IS NOT NULL")
    suspend fun getRemoteIdsFromIds(ids: List<Uuid>): List<String>

    @Transaction
    @Query("SELECT DISTINCT * FROM RoomMusic WHERE musicId IN (:ids)")
    fun getFromIds(ids: List<Uuid>): Flow<List<RoomCompleteMusic>>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY name COLLATE NOCASE ASC")
    fun getAll(): Flow<List<RoomCompleteMusic>>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE localPath IS NOT NULL AND isHidden = 0 AND scope != 'SharedPlayedList'")
    suspend fun getAllLocalMusic(): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND isInQuickAccess = 1 AND scope != 'SharedPlayedList' ORDER BY name COLLATE NOCASE ASC")
    fun getAllFromQuickAccess(): Flow<List<RoomCompleteMusic>>

    @Query(
        """
            SELECT musicId FROM RoomMusic WHERE 
            folder IN (SELECT RoomFolder.folderPath FROM RoomFolder WHERE RoomFolder.isSelected = 0)
        """
    )
    suspend fun getAllIdsFromUnselectedFolders(): List<Uuid>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY name COLLATE NOCASE ASC")
    fun getAllPagedByNameAsc(): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAllByNameAsc(): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY name COLLATE NOCASE ASC LIMIT :limit OFFSET :offset")
    suspend fun getAllByNameAsc(limit: Int, offset: Int): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY name COLLATE NOCASE DESC")
    fun getAllPagedByNameDesc(): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY name COLLATE NOCASE DESC")
    suspend fun getAllByNameDesc(): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY name COLLATE NOCASE DESC LIMIT :limit OFFSET :offset")
    suspend fun getAllByNameDesc(limit: Int, offset: Int): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY addedDate ASC")
    fun getAllPagedByDateAsc(): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY userUpdatedAt ASC")
    fun getAllPagedByUserUpdatedAtAsc(): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY addedDate ASC")
    suspend fun getAllByDateAsc(): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY userUpdatedAt ASC")
    suspend fun getAllByUserUpdatedAtAsc(): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY addedDate ASC LIMIT :limit OFFSET :offset")
    suspend fun getAllByDateAsc(limit: Int, offset: Int): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY userUpdatedAt ASC LIMIT :limit OFFSET :offset")
    suspend fun getAllByUserUpdatedAtAsc(limit: Int, offset: Int): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY addedDate DESC")
    fun getAllPagedByDateDesc(): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY userUpdatedAt DESC")
    fun getAllPagedByUserUpdatedAtDesc(): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY addedDate DESC")
    suspend fun getAllByDateDesc(): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY userUpdatedAt DESC")
    suspend fun getAllByUserUpdatedAtDesc(): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY addedDate DESC LIMIT :limit OFFSET :offset")
    suspend fun getAllByDateDesc(limit: Int, offset: Int): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY userUpdatedAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getAllByUserUpdatedAtDesc(limit: Int, offset: Int): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY nbPlayed ASC")
    fun getAllPagedByNbPlayedAsc(): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY nbPlayed ASC")
    suspend fun getAllByNbPlayedAsc(): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY nbPlayed ASC LIMIT :limit OFFSET :offset")
    suspend fun getAllByNbPlayedAsc(limit: Int, offset: Int): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY nbPlayed DESC")
    fun getAllPagedByNbPlayedDesc(): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY nbPlayed DESC")
    suspend fun getAllByNbPlayedDesc(): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY nbPlayed DESC LIMIT :limit OFFSET :offset")
    suspend fun getAllByNbPlayedDesc(limit: Int, offset: Int): List<RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT RoomMusic.* FROM RoomMusic
            INNER JOIN RoomAlbum ON RoomAlbum.albumId = RoomMusic.albumId
            WHERE RoomMusic.isHidden = 0 AND RoomMusic.scope != 'SharedPlayedList'
            ORDER BY RoomAlbum.albumName COLLATE NOCASE ASC, RoomAlbum.albumId ASC, RoomMusic.albumPosition ASC, RoomMusic.name COLLATE NOCASE ASC
        """
    )
    fun getAllPagedByAlbumNameAsc(): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT RoomMusic.* FROM RoomMusic
            INNER JOIN RoomAlbum ON RoomAlbum.albumId = RoomMusic.albumId
            WHERE RoomMusic.isHidden = 0 AND RoomMusic.scope != 'SharedPlayedList'
            ORDER BY RoomAlbum.albumName COLLATE NOCASE ASC, RoomAlbum.albumId ASC, RoomMusic.albumPosition ASC, RoomMusic.name COLLATE NOCASE ASC
        """
    )
    suspend fun getAllByAlbumNameAsc(): List<RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT RoomMusic.* FROM RoomMusic
            INNER JOIN RoomAlbum ON RoomAlbum.albumId = RoomMusic.albumId
            WHERE RoomMusic.isHidden = 0 AND RoomMusic.scope != 'SharedPlayedList'
            ORDER BY RoomAlbum.albumName COLLATE NOCASE ASC, RoomAlbum.albumId ASC, RoomMusic.albumPosition ASC, RoomMusic.name COLLATE NOCASE ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByAlbumNameAsc(limit: Int, offset: Int): List<RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT RoomMusic.* FROM RoomMusic
            INNER JOIN RoomAlbum ON RoomAlbum.albumId = RoomMusic.albumId
            INNER JOIN RoomArtist ON RoomArtist.artistId = RoomAlbum.artistId
            WHERE RoomMusic.isHidden = 0 AND RoomMusic.scope != 'SharedPlayedList'
            ORDER BY RoomArtist.artistName COLLATE NOCASE ASC, RoomMusic.name COLLATE NOCASE ASC
        """
    )
    fun getAllPagedByArtistNameAsc(): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT RoomMusic.* FROM RoomMusic
            INNER JOIN RoomAlbum ON RoomAlbum.albumId = RoomMusic.albumId
            INNER JOIN RoomArtist ON RoomArtist.artistId = RoomAlbum.artistId
            WHERE RoomMusic.isHidden = 0 AND RoomMusic.scope != 'SharedPlayedList'
            ORDER BY RoomArtist.artistName COLLATE NOCASE ASC, RoomMusic.name COLLATE NOCASE ASC
        """
    )
    suspend fun getAllByArtistNameAsc(): List<RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT RoomMusic.* FROM RoomMusic
            INNER JOIN RoomAlbum ON RoomAlbum.albumId = RoomMusic.albumId
            INNER JOIN RoomArtist ON RoomArtist.artistId = RoomAlbum.artistId
            WHERE RoomMusic.isHidden = 0 AND RoomMusic.scope != 'SharedPlayedList'
            ORDER BY RoomArtist.artistName COLLATE NOCASE ASC, RoomMusic.name COLLATE NOCASE ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByArtistNameAsc(limit: Int, offset: Int): List<RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT RoomMusic.* FROM RoomMusic
            INNER JOIN RoomAlbum ON RoomAlbum.albumId = RoomMusic.albumId
            WHERE RoomMusic.isHidden = 0 AND RoomMusic.scope != 'SharedPlayedList'
            ORDER BY RoomAlbum.albumName COLLATE NOCASE DESC, RoomAlbum.albumId DESC, RoomMusic.albumPosition ASC, RoomMusic.name COLLATE NOCASE ASC
        """
    )
    fun getAllPagedByAlbumNameDesc(): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT RoomMusic.* FROM RoomMusic
            INNER JOIN RoomAlbum ON RoomAlbum.albumId = RoomMusic.albumId
            WHERE RoomMusic.isHidden = 0 AND RoomMusic.scope != 'SharedPlayedList'
            ORDER BY RoomAlbum.albumName COLLATE NOCASE DESC, RoomAlbum.albumId DESC, RoomMusic.albumPosition ASC, RoomMusic.name COLLATE NOCASE ASC
        """
    )
    suspend fun getAllByAlbumNameDesc(): List<RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT RoomMusic.* FROM RoomMusic
            INNER JOIN RoomAlbum ON RoomAlbum.albumId = RoomMusic.albumId
            WHERE RoomMusic.isHidden = 0 AND RoomMusic.scope != 'SharedPlayedList'
            ORDER BY RoomAlbum.albumName COLLATE NOCASE DESC, RoomAlbum.albumId DESC, RoomMusic.albumPosition ASC, RoomMusic.name COLLATE NOCASE ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByAlbumNameDesc(limit: Int, offset: Int): List<RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT RoomMusic.* FROM RoomMusic
            INNER JOIN RoomAlbum ON RoomAlbum.albumId = RoomMusic.albumId
            INNER JOIN RoomArtist ON RoomArtist.artistId = RoomAlbum.artistId
            WHERE RoomMusic.isHidden = 0 AND RoomMusic.scope != 'SharedPlayedList'
            ORDER BY RoomArtist.artistName COLLATE NOCASE DESC, RoomMusic.name COLLATE NOCASE DESC
        """
    )
    fun getAllPagedByArtistNameDesc(): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT RoomMusic.* FROM RoomMusic
            INNER JOIN RoomAlbum ON RoomAlbum.albumId = RoomMusic.albumId
            INNER JOIN RoomArtist ON RoomArtist.artistId = RoomAlbum.artistId
            WHERE RoomMusic.isHidden = 0 AND RoomMusic.scope != 'SharedPlayedList'
            ORDER BY RoomArtist.artistName COLLATE NOCASE DESC, RoomMusic.name COLLATE NOCASE DESC
        """
    )
    suspend fun getAllByArtistNameDesc(): List<RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT RoomMusic.* FROM RoomMusic
            INNER JOIN RoomAlbum ON RoomAlbum.albumId = RoomMusic.albumId
            INNER JOIN RoomArtist ON RoomArtist.artistId = RoomAlbum.artistId
            WHERE RoomMusic.isHidden = 0 AND RoomMusic.scope != 'SharedPlayedList'
            ORDER BY RoomArtist.artistName COLLATE NOCASE DESC, RoomMusic.name COLLATE NOCASE DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllByArtistNameDesc(limit: Int, offset: Int): List<RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomMusic 
            WHERE isHidden = 0 
            AND albumId = :albumId
            AND scope != 'SharedPlayedList'
            ORDER BY 
            CASE WHEN albumPosition IS NULL THEN 1 ELSE 0 END, 
            albumPosition,
            name COLLATE NOCASE
        """
    )
    fun getAllPagedOfAlbum(albumId: Uuid): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomMusic 
            WHERE isHidden = 0 
            AND folder = :folder
            AND scope != 'SharedPlayedList'
            ORDER BY name COLLATE NOCASE ASC
        """
    )
    fun getAllPagedByNameAscOfFolder(folder: String): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomMusic 
            WHERE isHidden = 0 
            AND scope != 'SharedPlayedList'
            AND strftime('%m/%Y', addedDate / 1000, 'unixepoch') = :month
            ORDER BY name COLLATE NOCASE ASC
        """
    )
    fun getAllPagedByNameAscOfMonth(month: String): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT music.* FROM RoomMusic AS music
            INNER JOIN RoomMusicPlaylist as musicPlaylist
            ON music.musicId = musicPlaylist.musicId 
            AND musicPlaylist.playlistId = :playlistId 
            AND music.isHidden = 0 
            AND scope != 'SharedPlayedList'
            ORDER BY name COLLATE NOCASE ASC
        """
    )
    fun getAllPagedByNameAscOfPlaylist(playlistId: Uuid): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT music.* FROM RoomMusic AS music
            INNER JOIN RoomMusicArtist as musicArtist
            ON music.musicId = musicArtist.musicId 
            AND musicArtist.artistId = :artistId
            AND music.isHidden = 0 
            AND scope != 'SharedPlayedList'
            ORDER BY name COLLATE NOCASE ASC
        """
    )
    fun getAllPagedByNameAscOfArtist(artistId: Uuid): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query(
        """
        SELECT music.*
        FROM RoomMusic AS music
        WHERE music.isHidden = 0
          AND music.scope != 'SharedPlayedList'
          AND (
              EXISTS (
                  SELECT 1
                  FROM RoomCollectionAlbum AS collectionAlbum
                  WHERE collectionAlbum.collectionId = :collectionId
                    AND collectionAlbum.albumId = music.albumId
              )
              OR EXISTS (
                  SELECT 1
                  FROM RoomCollectionArtist AS collectionArtist
                  INNER JOIN RoomMusicArtist AS musicArtist
                      ON musicArtist.artistId = collectionArtist.artistId
                  WHERE collectionArtist.collectionId = :collectionId
                    AND musicArtist.musicId = music.musicId
              )
          )
        ORDER BY music.name COLLATE NOCASE ASC
    """
    )
    fun getAllPagedOfCollection(
        collectionId: Uuid,
    ): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query(
        """
        SELECT music.*
        FROM RoomMusic AS music
        WHERE music.isHidden = 0
          AND music.scope != 'SharedPlayedList'
          AND (
              EXISTS (
                  SELECT 1
                  FROM RoomCollectionAlbum AS collectionAlbum
                  WHERE collectionAlbum.collectionId = :collectionId
                    AND collectionAlbum.albumId = music.albumId
              )
              OR EXISTS (
                  SELECT 1
                  FROM RoomCollectionArtist AS collectionArtist
                  INNER JOIN RoomMusicArtist AS musicArtist
                      ON musicArtist.artistId = collectionArtist.artistId
                  WHERE collectionArtist.collectionId = :collectionId
                    AND musicArtist.musicId = music.musicId
              )
          )
        ORDER BY music.name COLLATE NOCASE ASC
    """
    )
    suspend fun getAllFromCollection(
        collectionId: Uuid,
    ): List<RoomCompleteMusic>

    @Transaction
    @Query(
        """
        SELECT music.*
        FROM RoomMusic AS music
        WHERE music.isHidden = 0
          AND music.scope != 'SharedPlayedList'
          AND (
              EXISTS (
                  SELECT 1
                  FROM RoomCollectionAlbum AS collectionAlbum
                  WHERE collectionAlbum.collectionId = :collectionId
                    AND collectionAlbum.albumId = music.albumId
              )
              OR EXISTS (
                  SELECT 1
                  FROM RoomCollectionArtist AS collectionArtist
                  INNER JOIN RoomMusicArtist AS musicArtist
                      ON musicArtist.artistId = collectionArtist.artistId
                  WHERE collectionArtist.collectionId = :collectionId
                    AND musicArtist.musicId = music.musicId
              )
          )
        ORDER BY music.name COLLATE NOCASE ASC
        LIMIT :limit OFFSET :offset
    """
    )
    suspend fun getAllFromCollection(
        collectionId: Uuid,
        limit: Int,
        offset: Int,
    ): List<RoomCompleteMusic>

    @Transaction
    @Query(
        """
        SELECT music.*
        FROM RoomMusic AS music
        WHERE music.isHidden = 0
          AND music.scope != 'SharedPlayedList'
          AND (
              EXISTS (
                  SELECT 1
                  FROM RoomCollectionAlbum AS collectionAlbum
                  WHERE collectionAlbum.collectionId = :collectionId
                    AND collectionAlbum.albumId = music.albumId
              )
              OR EXISTS (
                  SELECT 1
                  FROM RoomCollectionArtist AS collectionArtist
                  INNER JOIN RoomMusicArtist AS musicArtist
                      ON musicArtist.artistId = collectionArtist.artistId
                  WHERE collectionArtist.collectionId = :collectionId
                    AND musicArtist.musicId = music.musicId
              )
          )
        ORDER BY music.name COLLATE NOCASE ASC
    """
    )
    fun observeAllFromCollection(
        collectionId: Uuid,
    ): Flow<List<RoomCompleteMusic>>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE musicId IN (:ids)")
    suspend fun getAllFromId(ids: List<Uuid>): List<RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomMusic 
            WHERE isHidden = 0 
            AND albumId = :albumId 
            AND scope != 'SharedPlayedList' 
            ORDER BY 
            CASE WHEN albumPosition IS NULL THEN 1 ELSE 0 END, 
            albumPosition,
            name COLLATE NOCASE
        """
    )
    suspend fun getAllMusicFromAlbum(albumId: Uuid): List<RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomMusic 
            WHERE isHidden = 0 
            AND albumId = :albumId 
            AND scope != 'SharedPlayedList' 
            ORDER BY 
            CASE WHEN albumPosition IS NULL THEN 1 ELSE 0 END, 
            albumPosition,
            name COLLATE NOCASE
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllMusicFromAlbum(
        albumId: Uuid,
        limit: Int,
        offset: Int,
    ): List<RoomCompleteMusic>

    // TODO: Normalise with accents.
    @Transaction
    @Query(
        """
            SELECT music.* FROM RoomMusic AS music
            WHERE music.isHidden = 0 
            AND scope != 'SharedPlayedList' 
            AND (
                music.name LIKE '%' || :search || '%'
                COLLATE NOCASE 
                OR EXISTS(
                    SELECT 1 FROM RoomAlbum AS album 
                    WHERE album.albumId = music.albumId 
                    AND album.albumName LIKE '%' || :search || '%' 
                    COLLATE NOCASE 
                )
                OR EXISTS(
                    SELECT 1 FROM RoomArtist AS artist
                    INNER JOIN RoomMusicArtist AS musicArtist 
                    ON musicArtist.artistId = artist.artistId 
                    AND musicArtist.musicId = music.musicId 
                    AND artist.artistName LIKE '%' || :search || '%' 
                    COLLATE NOCASE
                )
            )
            AND albumId = :albumId
            ORDER BY 
            CASE WHEN albumPosition IS NULL THEN 1 ELSE 0 END, 
            albumPosition,
            name COLLATE NOCASE
        """
    )
    fun searchFromAlbum(
        albumId: Uuid,
        search: String,
    ): Flow<List<RoomCompleteMusic>>

    @Query(
        """
            SELECT COALESCE(SUM(duration), 0) FROM RoomMusic 
            WHERE isHidden = 0 
            AND scope != 'SharedPlayedList' 
            AND albumId = :albumId
        """
    )
    fun getAlbumDuration(albumId: Uuid): Flow<Long>

    @Transaction
    @Query(
        """
            SELECT music.* FROM RoomMusic AS music
            INNER JOIN RoomMusicArtist as musicArtist
            ON music.musicId = musicArtist.musicId 
            AND musicArtist.artistId = :artistId 
            AND music.isHidden = 0 
            AND scope != 'SharedPlayedList' 
            ORDER BY name COLLATE NOCASE ASC
        """
    )
    suspend fun getAllMusicFromArtist(artistId: Uuid): List<RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT music.* FROM RoomMusic AS music
            INNER JOIN RoomMusicArtist as musicArtist
            ON music.musicId = musicArtist.musicId 
            AND musicArtist.artistId = :artistId 
            AND music.isHidden = 0 
            AND scope != 'SharedPlayedList' 
            ORDER BY name COLLATE NOCASE ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllMusicFromArtist(
        artistId: Uuid,
        limit: Int,
        offset: Int,
    ): List<RoomCompleteMusic>

    // TODO: Normalise with accents.
    @Transaction
    @Query(
        """
            SELECT music.* FROM RoomMusic AS music
            INNER JOIN RoomMusicArtist as musicArtist
            ON music.musicId = musicArtist.musicId 
            AND musicArtist.artistId = :artistId 
            AND music.isHidden = 0 
            AND scope != 'SharedPlayedList' 
            AND (
                music.name LIKE '%' || :search || '%'
                COLLATE NOCASE 
                OR EXISTS(
                    SELECT 1 FROM RoomAlbum AS album 
                    WHERE album.albumId = music.albumId 
                    AND album.albumName LIKE '%' || :search || '%' 
                    COLLATE NOCASE 
                )
                OR EXISTS(
                    SELECT 1 FROM RoomArtist AS artist
                    INNER JOIN RoomMusicArtist AS musicArtist 
                    ON musicArtist.artistId = artist.artistId 
                    AND musicArtist.musicId = music.musicId 
                    AND artist.artistName LIKE '%' || :search || '%' 
                    COLLATE NOCASE
                )
            )
            ORDER BY name COLLATE NOCASE ASC
        """
    )
    fun searchFromArtist(
        artistId: Uuid,
        search: String,
    ): Flow<List<RoomCompleteMusic>>

    @Query(
        """
            SELECT COALESCE(SUM(music.duration), 0) FROM RoomMusic AS music
            INNER JOIN RoomMusicArtist as musicArtist
            ON music.musicId = musicArtist.musicId 
            AND musicArtist.artistId = :artistId 
            AND music.isHidden = 0 
            AND scope != 'SharedPlayedList'
        """
    )
    fun getArtistDuration(artistId: Uuid): Flow<Long>

    @Transaction
    @Query(
        """
            SELECT music.* FROM RoomMusic AS music
            INNER JOIN RoomMusicPlaylist as musicPlaylist
            ON music.musicId = musicPlaylist.musicId 
            AND musicPlaylist.playlistId = :playlistId 
            AND music.isHidden = 0 
            AND scope != 'SharedPlayedList'
            ORDER BY name COLLATE NOCASE ASC
        """
    )
    suspend fun getAllMusicFromPlaylist(playlistId: Uuid): List<RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT music.* FROM RoomMusic AS music
            INNER JOIN RoomMusicPlaylist as musicPlaylist
            ON music.musicId = musicPlaylist.musicId 
            AND musicPlaylist.playlistId = :playlistId 
            AND music.isHidden = 0 
            AND scope != 'SharedPlayedList'
            ORDER BY name COLLATE NOCASE ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllMusicFromPlaylist(
        playlistId: Uuid,
        limit: Int,
        offset: Int,
    ): List<RoomCompleteMusic>

    // TODO: Normalise with accents.
    @Transaction
    @Query(
        """
            SELECT music.* FROM RoomMusic AS music
            INNER JOIN RoomMusicPlaylist as musicPlaylist
            ON music.musicId = musicPlaylist.musicId 
            AND musicPlaylist.playlistId = :playlistId 
            AND music.isHidden = 0 
            AND scope != 'SharedPlayedList' 
            AND (
                music.name LIKE '%' || :search || '%'
                COLLATE NOCASE 
                OR EXISTS(
                    SELECT 1 FROM RoomAlbum AS album 
                    WHERE album.albumId = music.albumId 
                    AND album.albumName LIKE '%' || :search || '%' 
                    COLLATE NOCASE 
                )
                OR EXISTS(
                    SELECT 1 FROM RoomArtist AS artist
                    INNER JOIN RoomMusicArtist AS musicArtist 
                    ON musicArtist.artistId = artist.artistId 
                    AND musicArtist.musicId = music.musicId 
                    AND artist.artistName LIKE '%' || :search || '%' 
                    COLLATE NOCASE
                )
            ) 
            ORDER BY name COLLATE NOCASE ASC
        """
    )
    fun searchFromPlaylist(
        playlistId: Uuid,
        search: String,
    ): Flow<List<RoomCompleteMusic>>

    // TODO: Normalise with accents.
    @Transaction
    @Query(
        """
    SELECT music.*
    FROM RoomMusic AS music
    WHERE music.isHidden = 0
      AND music.scope != 'SharedPlayedList'

      AND (
          EXISTS (
              SELECT 1
              FROM RoomCollectionAlbum AS collectionAlbum
              WHERE collectionAlbum.collectionId = :collectionId
                AND collectionAlbum.albumId = music.albumId
          )
          OR EXISTS (
              SELECT 1
              FROM RoomCollectionArtist AS collectionArtist
              INNER JOIN RoomMusicArtist AS collectionMusicArtist
                  ON collectionMusicArtist.artistId = collectionArtist.artistId
              WHERE collectionArtist.collectionId = :collectionId
                AND collectionMusicArtist.musicId = music.musicId
          )
      )

      AND (
          music.name LIKE '%' || :search || '%' COLLATE NOCASE

          OR EXISTS (
              SELECT 1
              FROM RoomAlbum AS album
              WHERE album.albumId = music.albumId
                AND album.albumName LIKE '%' || :search || '%'
                    COLLATE NOCASE
          )

          OR EXISTS (
              SELECT 1
              FROM RoomArtist AS artist
              INNER JOIN RoomMusicArtist AS searchedMusicArtist
                  ON searchedMusicArtist.artistId = artist.artistId
              WHERE searchedMusicArtist.musicId = music.musicId
                AND artist.artistName LIKE '%' || :search || '%'
                    COLLATE NOCASE
          )
      )

    ORDER BY music.name COLLATE NOCASE ASC, music.musicId ASC
    """
    )
    fun searchFromCollection(
        collectionId: Uuid,
        search: String,
    ): Flow<List<RoomCompleteMusic>>

    @Transaction
    @Query(
        """
        SELECT music.*
        FROM RoomMusic AS music
        WHERE music.isHidden = 0
          AND music.scope != 'SharedPlayedList'
          AND NOT EXISTS (
              SELECT 1
              FROM RoomMusicPlaylist AS musicPlaylist
              WHERE musicPlaylist.musicId = music.musicId
                AND musicPlaylist.playlistId = :playlistId
          )
          AND (
              :search = ''
              OR music.name LIKE '%' || :search || '%' COLLATE NOCASE
              OR EXISTS (
                  SELECT 1
                  FROM RoomAlbum AS album
                  WHERE album.albumId = music.albumId
                    AND album.albumName LIKE '%' || :search || '%' COLLATE NOCASE
              )
              OR EXISTS (
                  SELECT 1
                  FROM RoomArtist AS artist
                  INNER JOIN RoomMusicArtist AS musicArtist
                      ON musicArtist.artistId = artist.artistId
                  WHERE musicArtist.musicId = music.musicId
                    AND artist.artistName LIKE '%' || :search || '%' COLLATE NOCASE
              )
          )
        ORDER BY music.name COLLATE NOCASE ASC
    """
    )
    fun availableSongsForPlaylist(
        playlistId: Uuid,
        search: String,
    ): PagingSource<Int, RoomCompleteMusic>

    @Query(
        """
            SELECT COALESCE(SUM(music.duration), 0) FROM RoomMusic AS music
            INNER JOIN RoomMusicPlaylist as musicPlaylist
            ON music.musicId = musicPlaylist.musicId 
            AND musicPlaylist.playlistId = :playlistId 
            AND music.isHidden = 0 
            AND scope != 'SharedPlayedList' 
        """
    )
    fun getPlaylistDuration(playlistId: Uuid): Flow<Long>

    @Query(
        """
        SELECT COALESCE(SUM(music.duration), 0)
        FROM RoomMusic AS music
        WHERE music.isHidden = 0
          AND music.scope != 'SharedPlayedList'
          AND (
              EXISTS (
                  SELECT 1
                  FROM RoomCollectionAlbum AS collectionAlbum
                  WHERE collectionAlbum.collectionId = :collectionId
                    AND collectionAlbum.albumId = music.albumId
              )
              OR EXISTS (
                  SELECT 1
                  FROM RoomCollectionArtist AS collectionArtist
                  INNER JOIN RoomMusicArtist AS musicArtist
                      ON musicArtist.artistId = collectionArtist.artistId
                  WHERE collectionArtist.collectionId = :collectionId
                    AND musicArtist.musicId = music.musicId
              )
          )
        """
    )
    fun getCollectionDuration(collectionId: Uuid): Flow<Long>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomMusic 
            WHERE isHidden = 0 
            AND scope != 'SharedPlayedList' 
            AND strftime('%m/%Y', addedDate / 1000, 'unixepoch') = :month
            ORDER BY name COLLATE NOCASE ASC
        """
    )
    suspend fun getAllMusicFromMonth(month: String): List<RoomCompleteMusic>

    // TODO: Normalise with accents.
    @Transaction
    @Query(
        """
            SELECT music.* FROM RoomMusic AS music
            WHERE music.isHidden = 0 
            AND scope != 'SharedPlayedList' 
            AND strftime('%m/%Y', music.addedDate / 1000, 'unixepoch') = :month
            AND (
                music.name LIKE '%' || :search || '%'
                COLLATE NOCASE 
                OR EXISTS(
                    SELECT 1 FROM RoomAlbum AS album 
                    WHERE album.albumId = music.albumId 
                    AND album.albumName LIKE '%' || :search || '%' 
                    COLLATE NOCASE 
                )
                OR EXISTS(
                    SELECT 1 FROM RoomArtist AS artist
                    INNER JOIN RoomMusicArtist AS musicArtist 
                    ON musicArtist.artistId = artist.artistId 
                    AND musicArtist.musicId = music.musicId 
                    AND artist.artistName LIKE '%' || :search || '%' 
                    COLLATE NOCASE
                )
            ) 
            ORDER BY music.name COLLATE NOCASE ASC
        """
    )
    fun searchFromMonth(
        month: String,
        search: String,
    ): Flow<List<RoomCompleteMusic>>

    @Query(
        """
            SELECT COALESCE(SUM(duration), 0) FROM RoomMusic 
            WHERE isHidden = 0 
            AND scope != 'SharedPlayedList' 
            AND strftime('%m/%Y', addedDate / 1000, 'unixepoch') = :month
        """
    )
    fun getMonthMusicsDuration(month: String): Flow<Long>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomMusic 
            WHERE isHidden = 0 
            AND scope != 'SharedPlayedList' 
            AND folder = :folder
            ORDER BY name COLLATE NOCASE ASC
        """
    )
    suspend fun getAllMusicFromFolder(folder: String): List<RoomCompleteMusic>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomMusic 
            WHERE isHidden = 0 
            AND scope != 'SharedPlayedList' 
            AND folder = :folder
            ORDER BY name COLLATE NOCASE ASC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllMusicFromFolder(
        folder: String,
        limit: Int,
        offset: Int,
    ): List<RoomCompleteMusic>

    // TODO: Normalise with accents.
    @Transaction
    @Query(
        """
            SELECT music.* FROM RoomMusic AS music 
            WHERE music.isHidden = 0 
            AND scope != 'SharedPlayedList' 
            AND music.folder = :folder
            AND (
                music.name LIKE '%' || :search || '%'
                COLLATE NOCASE 
                OR EXISTS(
                    SELECT 1 FROM RoomAlbum AS album 
                    WHERE album.albumId = music.albumId 
                    AND album.albumName LIKE '%' || :search || '%' 
                    COLLATE NOCASE 
                )
                OR EXISTS(
                    SELECT 1 FROM RoomArtist AS artist
                    INNER JOIN RoomMusicArtist AS musicArtist 
                    ON musicArtist.artistId = artist.artistId 
                    AND musicArtist.musicId = music.musicId 
                    AND artist.artistName LIKE '%' || :search || '%' 
                    COLLATE NOCASE
                )
            ) 
            ORDER BY music.name COLLATE NOCASE ASC
        """
    )
    fun searchFromFolder(
        folder: String,
        search: String,
    ): Flow<List<RoomCompleteMusic>>

    // TODO: Normalise with accents.
    @Transaction
    @Query(
        """
            SELECT music.* FROM RoomMusic AS music 
            WHERE music.isHidden = 0 
            AND scope != 'SharedPlayedList' 
            AND (
                music.name LIKE '%' || :search || '%'
                COLLATE NOCASE 
                OR EXISTS(
                    SELECT 1 FROM RoomAlbum AS album 
                    WHERE album.albumId = music.albumId 
                    AND album.albumName LIKE '%' || :search || '%' 
                    COLLATE NOCASE 
                )
                OR EXISTS(
                    SELECT 1 FROM RoomArtist AS artist
                    INNER JOIN RoomMusicArtist AS musicArtist 
                    ON musicArtist.artistId = artist.artistId 
                    AND musicArtist.musicId = music.musicId 
                    AND artist.artistName LIKE '%' || :search || '%' 
                    COLLATE NOCASE
                )
            ) 
            ORDER BY music.name COLLATE NOCASE ASC
        """
    )
    fun searchAll(
        search: String,
    ): Flow<List<RoomCompleteMusic>>

    @Query(
        """
            SELECT COALESCE(SUM(duration), 0) FROM RoomMusic 
            WHERE isHidden = 0 
            AND scope != 'SharedPlayedList' 
            AND folder = :folder
        """
    )
    fun getFolderMusicsDuration(folder: String): Flow<Long>

    @Query("UPDATE RoomMusic SET albumId = :newAlbumId WHERE albumId = :legacyAlbumId")
    suspend fun updateMusicsAlbum(newAlbumId: Uuid, legacyAlbumId: Uuid)

    @Query("UPDATE RoomMusic SET cover_fileCoverId = NULL")
    suspend fun cleanAllMusicCovers()

    @Query("SELECT localPath FROM RoomMusic WHERE localPath IS NOT NULL AND isHidden = 0 AND scope != 'SharedPlayedList'")
    suspend fun getAllMusicLocalPath(): List<String>

    @Query("SELECT DISTINCT folder FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList'")
    suspend fun getAllMusicFolders(): List<String>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomMusic 
            WHERE nbPlayed >= 1 AND isHidden = 0 
            AND scope != 'SharedPlayedList' 
            ORDER BY nbPlayed DESC, musicId 
        """
    )
    fun getMostPlayed(): PagingSource<Int, RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMonthMusicPreview")
    fun getAllMonthMusics(): Flow<List<RoomMonthMusicPreview>>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomMonthMusicPreview 
            WHERE month = :month
            LIMIT 1
        """
    )
    fun getMonthMusicPreview(month: String): Flow<RoomMonthMusicPreview?>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomMusicFolderPreview 
            ORDER BY totalMusics DESC
        """
    )
    fun getAllMusicFoldersPreview(): Flow<List<RoomMusicFolderPreview>>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomMusicFolderPreview 
            ORDER BY totalMusics DESC
            LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getAllMusicFoldersPreview(
        limit: Int,
        offset: Int,
    ): List<RoomMusicFolderPreview>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomMusicFolderPreview 
            WHERE folder = :folder
            LIMIT 1
        """
    )
    fun getMusicFolderPreview(folder: String): Flow<RoomMusicFolderPreview?>

    @Transaction
    @Query(
        """
            SELECT * FROM RoomMusic 
            WHERE folder = :folder 
            AND isHidden = 0 
            AND scope != 'SharedPlayedList' 
            LIMIT :totalPerFolder
        """
    )
    suspend fun getSoulMixMusics(
        totalPerFolder: Int,
        folder: String,
    ): List<RoomCompleteMusic>

    @Query(
        """
            SELECT remoteId FROM RoomMusic 
            WHERE remoteId IS NOT NULL AND scope != 'SharedPlayedList'
        """
    )
    suspend fun getAllRemoteIdsPossessedByUser(): List<String>

    @Transaction
    @Query(
        """
            SELECT m.* FROM RoomMusic m 
            CROSS JOIN RoomCloudPreferences cp
            WHERE m.scope != 'SharedPlayedList'
              AND (
                  m.lastUpdateMillis IS NULL
                  OR cp.lastSyncMillis IS NULL
                  OR m.lastUpdateMillis > cp.lastSyncMillis
                  OR m.remoteId IS NULL
              )
        """
    )
    suspend fun getAllToSendToCloud(): List<RoomCompleteMusic>

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE name = :musicName AND albumId = :albumId")
    suspend fun getFromInformation(
        musicName: String,
        albumId: Uuid,
    ): RoomCompleteMusic?

    @Query("UPDATE RoomMusic SET remoteId = NULL, cover_url = NULL WHERE remoteId IN (:remoteIds)")
    suspend fun deleteAllRemoteFieldsOfIds(remoteIds: List<String>)

    @Query("UPDATE RoomMusic SET remoteId = NULL, cover_url = NULL")
    suspend fun deleteAllRemoteFields()

    @Query("DELETE FROM RoomMusic WHERE localPath IS NULL AND remoteId IS NULL")
    suspend fun deleteNotExisting()

    @Query("DELETE FROM RoomMusic WHERE scope = 'SharedPlayedList'")
    suspend fun deleteSharedPlayedListMusics()

    @Transaction
    @Query("SELECT * FROM RoomMusic WHERE path = :path")
    suspend fun getFromPath(path: String): RoomCompleteMusic?

    @Query(
        """
            UPDATE RoomMusic 
            SET lastUpdateMillis = :updatedAt 
            WHERE musicId IN (:musicIds) AND lastUpdateMillis < :updatedAt
        """
    )
    suspend fun updateLastUpdatedAtField(
        musicIds: List<Uuid>,
        updatedAt: Long,
    )

    @Query(
        """
            SELECT DISTINCT music.musicId FROM RoomMusic AS music
            INNER JOIN RoomMusicArtist AS musicArtist 
            ON music.musicId = musicArtist.musicId 
            WHERE musicArtist.artistId IN (:artistIds)
        """
    )
    suspend fun getMusicIdsOfArtists(artistIds: List<Uuid>): List<Uuid>

    @Query(
        """
            SELECT DISTINCT musicId FROM RoomMusic 
            WHERE albumId IN (:albumIds)
        """
    )
    suspend fun getMusicIdsOfAlbum(albumIds: List<Uuid>): List<Uuid>

    @Query("SELECT musicId, remoteId FROM RoomMusic WHERE remoteId IS NOT NULL")
    suspend fun getAllRemoteToLocalIds(): List<MusicIdToRemoteId>

    @Query("SELECT COUNT(*) FROM RoomMusic WHERE isHidden = 0 AND scope != 'SharedPlayedList'")
    fun getTotal(): Flow<Int>

    @Query("SELECT COUNT(*) FROM RoomMusicFolderPreview")
    fun getTotalMusicFolders(): Flow<Int>

    @Query(
        """
        UPDATE RoomMusic
        SET nbPlayed = nbPlayed + 1,
            lastUpdateMillis = :lastUpdatedMillis
        WHERE musicId = :musicId
        """
    )
    suspend fun incrementNbPlayed(musicId: Uuid, lastUpdatedMillis: Long)
}
