package com.github.enteraname74.soulsearching.domain.repository

import androidx.paging.PagingData
import com.github.enteraname74.soulsearching.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid
import kotlin.time.Duration


// TODO PERFORMANCE: Search function should return a PagingSource
interface MusicRepository {

    /**
     * Upsert a music.
     */
    suspend fun upsert(music: Music)

    suspend fun upsertAll(musics: List<Music>)

    /**
     * Delete a music.
     */
    suspend fun delete(music: Music)

    suspend fun deleteAll(ids: List<Uuid>)

    suspend fun deleteAllFromUnselectedFolders()

    suspend fun getRemoteIdsFromIds(ids: List<Uuid>): List<String>

    suspend fun getIdsFromRemoteIds(remoteIds: List<String>): List<Uuid>

    suspend fun deleteRemotely(remoteIds: List<String>): SoulResult<Unit>

    /**
     * Retrieve a music from its id.
     */
    fun getFromId(musicId: Uuid): Flow<Music?>

    suspend fun getFromRemoteId(remoteId: String): Music?

    fun getFromIds(ids: List<Uuid>): Flow<List<Music>>

    suspend fun getAllIdsFromUnselectedFolders(): List<Uuid>

    /**
     * Retrieves a flow of all Music.
     */
    @Deprecated("Avoid fetching all music from DB because of performance issue")
    fun getAll(): Flow<List<Music>>

    suspend fun getAllLocalMusic(): List<Music>

    /** Retrieves cloud-only songs whose names match one of the supplied names. */
    suspend fun getCloudOnlyMusicMatchingNames(musicNames: List<String>): List<Music>

    suspend fun getAllSorted(): List<Music>

    suspend fun getAllSorted(page: Int, pageSize: Int): List<Music>

    fun getAllFromQuickAccess(): Flow<List<Music>>

    fun getAllPaged(): Flow<PagingData<Music>>

    fun getAllPagedOfAlbum(albumId: Uuid): Flow<PagingData<Music>>

    fun getAllPagedByNameAscOfFolder(folder: String): Flow<PagingData<Music>>

    fun getAllPagedByNameAscOfMonth(month: String): Flow<PagingData<Music>>

    fun getAllPagedByNameAscOfPlaylist(playlistId: Uuid): Flow<PagingData<Music>>

    fun getAllPagedByNameAscOfArtist(artistId: Uuid): Flow<PagingData<Music>>

    fun getAllPagedOfCollection(collectionId: Uuid): Flow<PagingData<Music>>

    /**
     * Retrieves all musics of an Album.
     */
    suspend fun getAllMusicFromAlbum(albumId: Uuid): List<Music>

    suspend fun getAllMusicFromAlbum(albumId: Uuid, page: Int, pageSize: Int): List<Music>

    fun searchFromAlbum(
        albumId: Uuid,
        search: String,
    ): Flow<List<Music>>

    fun searchFromPlaylist(
        playlistId: Uuid,
        search: String,
    ): Flow<List<Music>>

    fun searchFromCollection(
        collectionId: Uuid,
        search: String,
    ): Flow<List<Music>>

    fun searchFromArtist(
        artistId: Uuid,
        search: String,
    ): Flow<List<Music>>

    fun searchFromFolder(
        folder: String,
        search: String,
    ): Flow<List<Music>>

    fun searchFromMonth(
        month: String,
        search: String,
    ): Flow<List<Music>>

    fun searchAll(
        search: String,
    ): Flow<List<Music>>

    fun availableSongsForPlaylist(
        playlistId: Uuid,
        search: String,
    ): Flow<PagingData<Music>>

    suspend fun getAllMusicFromArtist(artistId: Uuid): List<Music>

    suspend fun getAllMusicFromArtist(artistId: Uuid, page: Int, pageSize: Int): List<Music>

    suspend fun getAllMusicFromPlaylist(playlistId: Uuid): List<Music>

    suspend fun getAllMusicsFromCollection(collectionId: Uuid): List<Music>

    suspend fun getAllMusicsFromCollection(collectionId: Uuid, page: Int, pageSize: Int): List<Music>

    suspend fun getAllMusicFromPlaylist(playlistId: Uuid, page: Int, pageSize: Int): List<Music>

    suspend fun getAllMusicFromMonth(month: String): List<Music>

    suspend fun getAllMusicFromFolder(folder: String): List<Music>

    suspend fun getAllMusicFromFolder(folder: String, page: Int, pageSize: Int): List<Music>

    fun getAlbumDuration(albumId: Uuid): Flow<Duration>
    fun getArtistDuration(artistId: Uuid): Flow<Duration>
    fun getPlaylistDuration(playlistId: Uuid): Flow<Duration>
    fun getCollectionDuration(collectionId: Uuid): Flow<Duration>
    fun getMonthMusicsDuration(month: String): Flow<Duration>
    fun getFolderMusicsDuration(folder: String): Flow<Duration>

    suspend fun updateMusicsAlbum(newAlbumId: Uuid, legacyAlbumId: Uuid)

    suspend fun cleanAllMusicCovers()

    suspend fun getAllMusicLocalPath(): List<String>

    fun getAllMonthMusics(): Flow<List<MonthMusicsPreview>>

    fun getMonthMusicPreview(month: String): Flow<MonthMusicsPreview?>

    fun getAllMusicFolders(): Flow<List<MusicFolderPreview>>

    suspend fun getAllMusicFolders(page: Int, pageSize: Int): List<MusicFolderPreview>

    fun getMusicFolderPreview(folder: String): Flow<MusicFolderPreview?>

    suspend fun getSoulMixMusics(totalPerFolder: Int): List<Music>

    suspend fun getDeletedRemoteMusicIds(): List<String>

    /**
     * Will delete all remote fields of all selected musics like:
     * - remote id
     * - cover url
     */
    suspend fun deleteAllRemoteFieldsOfIds(remoteIds: List<String>)

    /**
     * Will delete all remote fields of all musics like:
     * - remote id
     * - cover url
     */
    suspend fun deleteAllRemoteFields()
    suspend fun deleteNotExisting()
    suspend fun getAllToSendToCloud(): List<Music>
    suspend fun updateMusicToCloud(music: Music): CloudMusic?
    suspend fun uploadMusicToCloud(music: Music): CloudMusic?

    suspend fun fetchUpdatedSongsFromCloud(
        lastSyncMillis: Long?,
    ): List<CloudMusic>

    suspend fun getFromInformation(
        musicName: String,
        albumId: Uuid,
    ): Music?

    suspend fun deleteSharedPlayedListMusics()

    suspend fun getFromPath(path: String): Music?

    /**
     * Observe data changes in tables that will need a backend sync
     */
    fun observeDataChanged(): Flow<Unit>

    /**
     * Retrieves a flow of the total of songs shown in the library (hidden songs excluded).
     */
    fun getTotal(): Flow<Int>

    /**
     * Retrieves a flow of the total of music folders shown in the library.
     */
    fun getTotalMusicFolders(): Flow<Int>

    /**
     * Increments the all time play counter in a single query, without saving the whole element.
     */
    suspend fun incrementNbPlayed(musicId: Uuid)
}
