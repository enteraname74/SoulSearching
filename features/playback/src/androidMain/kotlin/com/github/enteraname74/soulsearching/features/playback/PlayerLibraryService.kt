package com.github.enteraname74.soulsearching.features.playback

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionError
import androidx.media3.session.SessionResult
import com.github.enteraname74.soulsearching.domain.model.AlbumPreview
import com.github.enteraname74.soulsearching.domain.model.ArtistPreview
import com.github.enteraname74.soulsearching.domain.model.CollectionPreview
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.domain.model.MusicFolderPreview
import com.github.enteraname74.soulsearching.domain.model.PlaylistPreview
import com.github.enteraname74.soulsearching.domain.usecase.album.CommonAlbumUseCase
import com.github.enteraname74.soulsearching.domain.usecase.artist.CommonArtistUseCase
import com.github.enteraname74.soulsearching.domain.usecase.collection.CommonCollectionUseCase
import com.github.enteraname74.soulsearching.domain.usecase.music.CommonMusicUseCase
import com.github.enteraname74.soulsearching.domain.usecase.playlist.CommonPlaylistUseCase
import com.github.enteraname74.soulsearching.domain.util.WorkDispatcher
import com.github.enteraname74.soulsearching.features.filemanager.cover.CoverFileManager
import com.github.enteraname74.soulsearching.features.playback.manager.PlaybackManager
import com.github.enteraname74.soulsearching.features.playback.mediasession.AndroidAutoMediaIds
import com.github.enteraname74.soulsearching.features.playback.mediasession.AndroidAutoMediaIdsUtils
import com.github.enteraname74.soulsearching.features.playback.mediasession.AndroidAutoPlaybackContext
import com.github.enteraname74.soulsearching.features.playback.mediasession.MediaMetadataUtils
import com.github.enteraname74.soulsearching.features.playback.mediasession.MediaSessionManager
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.guava.future
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.component.inject
import java.io.File
import java.lang.ref.WeakReference
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.musics
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.albums
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.artists
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.playlists
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.folders
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.collections
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

@OptIn(UnstableApi::class)
class PlayerLibraryService : MediaLibraryService(), KoinComponent {
    private val commonAlbumUseCase: CommonAlbumUseCase by inject()
    private val commonArtistUseCase: CommonArtistUseCase by inject()
    private val commonCollectionUseCase: CommonCollectionUseCase by inject()
    private val commonMusicUseCase: CommonMusicUseCase by inject()
    private val commonPlaylistUseCase: CommonPlaylistUseCase by inject()
    private val mediaSessionManager: MediaSessionManager by inject()
    private val playbackManager: PlaybackManager = get()
    private val workDispatcher: WorkDispatcher by inject()
    private val mediaMetadataUtils: MediaMetadataUtils by inject()
    private val coverFileManager: CoverFileManager by inject()

    private val allSongsItem: MediaItem by lazy {
        AndroidAutoMediaIds.AllSongs.browsableItem(
            title = resourceString(CoreRes.string.musics),
            mediaType = MediaMetadata.MEDIA_TYPE_FOLDER_MIXED,
            iconResId = R.drawable.ic_music_note_filled,
        )
    }
    private val allAlbumsItem: MediaItem by lazy {
        AndroidAutoMediaIds.AllAlbums.browsableItem(
            title = resourceString(CoreRes.string.albums),
            mediaType = MediaMetadata.MEDIA_TYPE_FOLDER_ALBUMS,
            iconResId = R.drawable.ic_album_filled,
        )
    }
    private val allArtistsItem: MediaItem by lazy {
        AndroidAutoMediaIds.AllArtists.browsableItem(
            title = resourceString(CoreRes.string.artists),
            mediaType = MediaMetadata.MEDIA_TYPE_FOLDER_ARTISTS,
            iconResId = R.drawable.ic_person_filled,
        )
    }
    private val allPlaylistsItem: MediaItem by lazy {
        AndroidAutoMediaIds.AllPlaylists.browsableItem(
            title = resourceString(CoreRes.string.playlists),
            mediaType = MediaMetadata.MEDIA_TYPE_FOLDER_PLAYLISTS,
            iconResId = R.drawable.ic_queue_music,
        )
    }
    private val allCollectionsItem: MediaItem by lazy {
        AndroidAutoMediaIds.AllCollections.browsableItem(
            title = resourceString(CoreRes.string.collections),
            mediaType = MediaMetadata.MEDIA_TYPE_FOLDER_MIXED,
            iconResId = R.drawable.ic_library_music,
        )
    }
    private val allFoldersItem: MediaItem by lazy {
        AndroidAutoMediaIds.AllFolders.browsableItem(
            title = resourceString(CoreRes.string.folders),
            mediaType = MediaMetadata.MEDIA_TYPE_FOLDER_MIXED,
            iconResId = R.drawable.ic_folder_filled,
        )
    }
    private val rootItem: MediaItem by lazy {
        AndroidAutoMediaIds.Root.browsableItem(
            title = "Soul Searching",
            mediaType = MediaMetadata.MEDIA_TYPE_FOLDER_MIXED,
        )
    }
    private val rootChildren: List<MediaItem>
        get() = listOf(
            allSongsItem,
            allPlaylistsItem,
            allCollectionsItem,
            allAlbumsItem,
            allArtistsItem,
            allFoldersItem,
        )

    private fun resourceString(resource: StringResource): String =
        runBlocking { getString(resource) }

    private val serviceScope: CoroutineScope by lazy {
        CoroutineScope(SupervisorJob() + workDispatcher.dispatcher)
    }

    private var mediaLibrarySession: MediaLibrarySession? = null
    private val callback: MediaLibrarySession.Callback =
        object : MediaLibrarySession.Callback {
            override fun onConnect(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
            ): MediaSession.ConnectionResult =
                mediaSessionManager.onConnect(session)

            override fun onCustomCommand(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
                customCommand: SessionCommand,
                args: Bundle,
            ): ListenableFuture<SessionResult> =
                mediaSessionManager.onCustomCommand(customCommand)

            override fun onGetLibraryRoot(
                session: MediaLibrarySession,
                browser: MediaSession.ControllerInfo,
                params: LibraryParams?,
            ): ListenableFuture<LibraryResult<MediaItem>> {
                prepareSavedPlayedListTimeline()

                return Futures.immediateFuture(
                    LibraryResult.ofItem(
                        AndroidAutoMediaIds.Root.browsableItem(
                            title = "Soul Searching",
                            mediaType = MediaMetadata.MEDIA_TYPE_FOLDER_MIXED,
                            iconResId = R.drawable.app_logo_uni_xml,
                        ), params
                    )
                )
            }

            override fun onGetItem(
                session: MediaLibrarySession,
                browser: MediaSession.ControllerInfo,
                mediaId: String,
            ): ListenableFuture<LibraryResult<MediaItem>> =
                serviceScope.future {
                    when (AndroidAutoMediaIds.fromString(mediaId)) {
                        AndroidAutoMediaIds.Root -> LibraryResult.ofItem(rootItem, null)
                        AndroidAutoMediaIds.AllSongs -> LibraryResult.ofItem(allSongsItem, null)
                        AndroidAutoMediaIds.AllAlbums -> LibraryResult.ofItem(allAlbumsItem, null)
                        AndroidAutoMediaIds.AllArtists -> LibraryResult.ofItem(allArtistsItem, null)
                        AndroidAutoMediaIds.AllPlaylists -> LibraryResult.ofItem(allPlaylistsItem, null)
                        AndroidAutoMediaIds.AllFolders -> LibraryResult.ofItem(allFoldersItem, null)
                        AndroidAutoMediaIds.AllCollections -> LibraryResult.ofItem(allCollectionsItem, null)
                        else -> getMediaItemFromMediaId(mediaId)
                            ?.let { LibraryResult.ofItem(it, null) }
                            ?: LibraryResult.ofError<MediaItem>(
                                SessionError.ERROR_BAD_VALUE
                            )
                    }
                }

            override fun onGetChildren(
                session: MediaLibrarySession,
                browser: MediaSession.ControllerInfo,
                parentId: String,
                page: Int,
                pageSize: Int,
                params: LibraryParams?,
            ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> =
                serviceScope.future {
                    val children = when (AndroidAutoMediaIds.fromString(parentId)) {
                        AndroidAutoMediaIds.Root -> {
                            prepareSavedPlayedListTimeline()
                            rootChildren.page(page, pageSize)
                        }
                        AndroidAutoMediaIds.AllSongs -> commonMusicUseCase
                            .getAllSorted(
                                page = page,
                                pageSize = pageSize,
                            )
                            .map { it.toMediaItem() }
                        AndroidAutoMediaIds.AllAlbums -> commonAlbumUseCase
                            .getAll(
                                page = page,
                                pageSize = pageSize,
                            )
                            .map { it.toMediaItem() }
                        AndroidAutoMediaIds.AllArtists -> commonArtistUseCase
                            .getAll(
                                page = page,
                                pageSize = pageSize,
                            )
                            .map { it.toMediaItem() }
                        AndroidAutoMediaIds.AllPlaylists -> commonPlaylistUseCase
                            .getAll(
                                page = page,
                                pageSize = pageSize,
                            )
                            .map { it.toMediaItem() }
                        AndroidAutoMediaIds.AllCollections -> commonCollectionUseCase
                            .getAll(
                                page = page,
                                pageSize = pageSize,
                            )
                            .map { it.toMediaItem() }
                        AndroidAutoMediaIds.AllFolders -> commonMusicUseCase
                            .getAllMusicFolders(
                                page = page,
                                pageSize = pageSize,
                            )
                            .map { it.toMediaItem() }
                        null -> getChildrenFromMediaId(
                            mediaId = parentId,
                            page = page,
                            pageSize = pageSize,
                        )
                    }

                    LibraryResult.ofItemList(children, params)
                }

            override fun onSearch(
                session: MediaLibrarySession,
                browser: MediaSession.ControllerInfo,
                query: String,
                params: LibraryParams?,
            ): ListenableFuture<LibraryResult<Void>> =
                serviceScope.future {
                    val resultCount = searchMediaItems(query).size
                    session.notifySearchResultChanged(
                        browser,
                        query,
                        resultCount,
                        params,
                    )
                    LibraryResult.ofVoid(params)
                }

            override fun onGetSearchResult(
                session: MediaLibrarySession,
                browser: MediaSession.ControllerInfo,
                query: String,
                page: Int,
                pageSize: Int,
                params: LibraryParams?,
            ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> =
                serviceScope.future {
                    LibraryResult.ofItemList(
                        searchMediaItems(query).page(page, pageSize),
                        params,
                    )
                }

            override fun onSetMediaItems(
                mediaSession: MediaSession,
                controller: MediaSession.ControllerInfo,
                mediaItems: List<MediaItem>,
                startIndex: Int,
                startPositionMs: Long,
            ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> {
                val selectedMediaItem = mediaItems.getOrNull(
                    startIndex.takeIf { it != C.INDEX_UNSET } ?: 0
                )
                val musicRequest = selectedMediaItem
                    ?.mediaId
                    ?.let(AndroidAutoMediaIdsUtils::musicRequestFrom)
                    ?: return super.onSetMediaItems(
                        mediaSession,
                        controller,
                        mediaItems,
                        startIndex,
                        startPositionMs,
                    )

                return serviceScope.future {
                    val musicList = getAllMusicsFromPlaybackContext(musicRequest.context)
                    val selectedIndex = musicList.indexOfFirst { it.musicId == musicRequest.musicId }
                        .takeIf { it >= 0 }
                        ?: throw IllegalArgumentException("Unknown music id: ${musicRequest.musicId}")
                    val selectedMusic = musicList[selectedIndex]

                    playbackManager.setCurrentPlaylistAndMusic(
                        music = selectedMusic,
                        musicList = musicList,
                        playlistId = musicRequest.context.playedListId,
                        isMainPlaylist = musicRequest.context is AndroidAutoPlaybackContext.AllSongs,
                        isForcingNewPlaylist = true,
                    )
                    mediaSessionManager.enablePlayedListTimelineSync()

                    MediaSession.MediaItemsWithStartPosition(
                        musicList.mapIndexed { index, music ->
                            music.toPlayableMediaItem(
                                trackNumber = index + 1,
                                totalTrackCount = musicList.size,
                            )
                        },
                        selectedIndex,
                        startPositionMs,
                    )
                }
            }
        }

    private fun prepareSavedPlayedListTimeline() {
        mediaSessionManager.enablePlayedListTimelineSync()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? =
        mediaLibrarySession

    override fun onCreate() {
        super.onCreate()
        activeService = WeakReference(this)
        setMediaNotificationProvider(createNotificationProvider())
        mediaLibrarySession = mediaSessionManager.getOrCreateMediaLibrarySession(callback)
    }

    override fun onDestroy() {
        if (activeService?.get() === this) {
            activeService = null
        }
        mediaSessionManager.release()
        mediaLibrarySession = null
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        serviceScope.launch {
            playbackManager.stopPlayback(resetPlayedList = false)
            withContext(Dispatchers.Main) {
                removeForegroundNotification()
                stopSelf()
            }
        }
    }

    private fun removeForegroundNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
    }

    private fun createNotificationProvider(): DefaultMediaNotificationProvider =
        DefaultMediaNotificationProvider.Builder(this)
            .setNotificationId(MEDIA_NOTIFICATION_ID)
            .setChannelId(MUSIC_NOTIFICATION_CHANNEL_ID)
            .build()
            .also { provider ->
                provider.setSmallIcon(R.drawable.app_logo_uni_xml)
            }

    private suspend fun getAllMusicsFromPlaybackContext(
        context: AndroidAutoPlaybackContext,
    ): List<Music> =
        when (context) {
            AndroidAutoPlaybackContext.AllSongs -> commonMusicUseCase.getAllSorted()
            is AndroidAutoPlaybackContext.Album -> commonMusicUseCase.getAllMusicFromAlbum(context.albumId)
            is AndroidAutoPlaybackContext.Artist -> commonMusicUseCase.getAllMusicFromArtist(context.artistId)
            is AndroidAutoPlaybackContext.Playlist -> commonMusicUseCase.getAllMusicFromPlaylist(context.playlistId)
            is AndroidAutoPlaybackContext.Folder -> commonMusicUseCase.getAllMusicFromFolder(context.folder)
            is AndroidAutoPlaybackContext.Collection -> commonMusicUseCase.getAllMusicsFromCollection(context.collectionId)
        }

    private suspend fun searchMediaItems(query: String): List<MediaItem> =
        combine(
            commonMusicUseCase.searchAll(query),
            commonAlbumUseCase.searchAll(query),
            commonArtistUseCase.searchAll(query),
            commonPlaylistUseCase.searchAll(query),
            commonCollectionUseCase.searchAll(query),
        ) { musics, albums, artists, playlists, collections ->
            buildList {
                addAll(musics.map { it.toMediaItem() })
                addAll(albums.map { it.toMediaItem() })
                addAll(artists.map { it.toMediaItem() })
                addAll(playlists.map { it.toMediaItem() })
                addAll(collections.map { it.toMediaItem() })
            }
        }.first()

    private suspend fun getMediaItemFromMediaId(mediaId: String): MediaItem? =
        getMusicItemFromMediaId(mediaId)
            ?: getAlbumFromMediaId(mediaId)?.toMediaItem()
            ?: getArtistFromMediaId(mediaId)?.toMediaItem()
            ?: getPlaylistFromMediaId(mediaId)?.toMediaItem()
            ?: getFolderFromMediaId(mediaId)?.toMediaItem()
            ?: getCollectionFromMediaId(mediaId)?.toMediaItem()

    private suspend fun getMusicItemFromMediaId(mediaId: String): MediaItem? {
        val musicRequest = AndroidAutoMediaIdsUtils.musicRequestFrom(mediaId) ?: return null
        return commonMusicUseCase
            .getFromId(musicRequest.musicId)
            .firstOrNull()
            ?.toMediaItem(musicRequest.context)
    }

    private suspend fun getAlbumFromMediaId(mediaId: String): AlbumPreview? {
        val albumId = AndroidAutoMediaIdsUtils.albumIdFrom(mediaId) ?: return null
        return commonAlbumUseCase.getAlbumPreview(albumId).firstOrNull()
    }

    private suspend fun getArtistFromMediaId(mediaId: String): ArtistPreview? {
        val artistId = AndroidAutoMediaIdsUtils.artistIdFrom(mediaId) ?: return null
        return commonArtistUseCase.getArtistPreview(artistId).firstOrNull()
    }

    private suspend fun getPlaylistFromMediaId(mediaId: String): PlaylistPreview? {
        val playlistId = AndroidAutoMediaIdsUtils.playlistIdFrom(mediaId) ?: return null
        return commonPlaylistUseCase.getPlaylistPreview(playlistId).firstOrNull()
    }

    private suspend fun getFolderFromMediaId(mediaId: String): MusicFolderPreview? {
        val folder = AndroidAutoMediaIdsUtils.folderFrom(mediaId) ?: return null
        return commonMusicUseCase.getMusicFolderPreview(folder).firstOrNull()
    }

    private suspend fun getCollectionFromMediaId(mediaId: String): CollectionPreview? {
        val collectionId = AndroidAutoMediaIdsUtils.collectionIdFrom(mediaId) ?: return null
        return commonCollectionUseCase.getCollectionPreview(collectionId).firstOrNull()
    }

    private suspend fun getChildrenFromMediaId(
        mediaId: String,
        page: Int,
        pageSize: Int,
    ): List<MediaItem> {
        return AndroidAutoMediaIdsUtils.albumIdFrom(mediaId)
            ?.let { albumId ->
                commonMusicUseCase.getAllMusicFromAlbum(
                    albumId = albumId,
                    page = page,
                    pageSize = pageSize,
                ).map { music ->
                    music.toMediaItem(AndroidAutoPlaybackContext.Album(albumId))
                }
            }
            ?: AndroidAutoMediaIdsUtils.artistIdFrom(mediaId)
                ?.let { artistId ->
                    commonMusicUseCase.getAllMusicFromArtist(
                        artistId = artistId,
                        page = page,
                        pageSize = pageSize,
                    ).map { music ->
                        music.toMediaItem(AndroidAutoPlaybackContext.Artist(artistId))
                    }
                }
            ?: AndroidAutoMediaIdsUtils.playlistIdFrom(mediaId)
                ?.let { playlistId ->
                    commonMusicUseCase.getAllMusicFromPlaylist(
                        playlistId = playlistId,
                        page = page,
                        pageSize = pageSize,
                    ).map { music ->
                        music.toMediaItem(AndroidAutoPlaybackContext.Playlist(playlistId))
                    }
                }
            ?: AndroidAutoMediaIdsUtils.folderFrom(mediaId)
                ?.let { folder ->
                    commonMusicUseCase.getAllMusicFromFolder(
                        folder = folder,
                        page = page,
                        pageSize = pageSize,
                    ).map { music ->
                        music.toMediaItem(AndroidAutoPlaybackContext.Folder(folder))
                    }
                }
            ?: AndroidAutoMediaIdsUtils.collectionIdFrom(mediaId)
                ?.let { collectionId ->
                    commonMusicUseCase.getAllMusicsFromCollection(
                        collectionId = collectionId,
                        page = page,
                        pageSize = pageSize,
                    ).map { music ->
                        music.toMediaItem(AndroidAutoPlaybackContext.Collection(collectionId))
                    }
                }
            ?: emptyList()
    }

    private fun AndroidAutoMediaIds.browsableItem(
        title: String,
        mediaType: Int,
        iconResId: Int? = null,
    ): MediaItem =
        MediaItem.Builder()
            .setMediaId(value)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setIsBrowsable(true)
                    .setIsPlayable(false)
                    .setMediaType(mediaType)
                    .apply {
                        iconResId?.let { setArtworkUri(it.asAndroidResourceUri()) }
                    }
                    .build()
            )
            .build()

    private fun Int.asAndroidResourceUri(): Uri =
        Uri.Builder()
            .scheme("android.resource")
            .authority(packageName)
            .appendPath(toString())
            .build()

    private fun Music.toMediaItem(
        context: AndroidAutoPlaybackContext = AndroidAutoPlaybackContext.AllSongs,
    ): MediaItem =
        MediaItem.Builder()
            .setMediaId(context.mediaIdFor(this))
            .setMediaMetadata(
                mediaMetadataUtils
                    .fromMusic(
                        music = this,
                        // Should be set from PlaybackManager, but maybe not in the case of Android Auto?
                        cover = null,
                    ).build()
            )
            .build()

    private fun Music.toPlayableMediaItem(
        trackNumber: Int? = null,
        totalTrackCount: Int? = null,
    ): MediaItem =
        MediaItem.Builder()
            .setMediaId(musicId.toString())
            .setUriFromMusic(this)
            .setMediaMetadata(
                mediaMetadataUtils
                    .fromMusic(
                        music = this,
                        cover = null,
                    )
                    .apply {
                        trackNumber?.let(::setTrackNumber)
                        totalTrackCount?.let(::setTotalTrackCount)
                    }
                    .build()
            )
            .build()

    private fun MediaItem.Builder.setUriFromMusic(
        music: Music,
    ): MediaItem.Builder =
        when {
            music.localPath != null && File(music.localPath.orEmpty()).exists() -> {
                setUri(Uri.fromFile(File(music.localPath.orEmpty())))
            }
            music.remotePath != null -> setUri(music.remotePath.orEmpty())
            else -> this
        }

    private val AndroidAutoPlaybackContext.playedListId: String?
        get() =
            when (this) {
                AndroidAutoPlaybackContext.AllSongs -> null
                is AndroidAutoPlaybackContext.Album -> albumId.toString()
                is AndroidAutoPlaybackContext.Artist -> artistId.toString()
                is AndroidAutoPlaybackContext.Playlist -> playlistId.toString()
                is AndroidAutoPlaybackContext.Folder -> folder
                is AndroidAutoPlaybackContext.Collection -> collectionId.toString()
            }

    private fun AndroidAutoPlaybackContext.mediaIdFor(music: Music): String =
        when (this) {
            AndroidAutoPlaybackContext.AllSongs -> AndroidAutoMediaIdsUtils.forMusic(music.musicId)
            is AndroidAutoPlaybackContext.Album -> AndroidAutoMediaIdsUtils.forMusicFromAlbum(
                musicId = music.musicId,
                albumId = albumId,
            )
            is AndroidAutoPlaybackContext.Artist -> AndroidAutoMediaIdsUtils.forMusicFromArtist(
                musicId = music.musicId,
                artistId = artistId,
            )
            is AndroidAutoPlaybackContext.Playlist -> AndroidAutoMediaIdsUtils.forMusicFromPlaylist(
                musicId = music.musicId,
                playlistId = playlistId,
            )
            is AndroidAutoPlaybackContext.Folder -> AndroidAutoMediaIdsUtils.forMusicFromFolder(
                musicId = music.musicId,
                folder = folder,
            )
            is AndroidAutoPlaybackContext.Collection -> AndroidAutoMediaIdsUtils.forMusicFromCollection(
                musicId = music.musicId,
                collectionId = collectionId,
            )
        }

    private fun AlbumPreview.toMediaItem(): MediaItem =
        MediaItem.Builder()
            .setMediaId(AndroidAutoMediaIdsUtils.forAlbum(id))
            .setMediaMetadata(
                mediaMetadataUtils
                    .fromAlbum(
                        album = this,
                        cover = null,
                    ).build()
            )
            .build()

    private fun ArtistPreview.toMediaItem(): MediaItem =
        MediaItem.Builder()
            .setMediaId(AndroidAutoMediaIdsUtils.forArtist(id))
            .setMediaMetadata(
                mediaMetadataUtils
                    .fromArtist(
                        artist = this,
                        cover = null,
                    ).build()
            )
            .build()

    private fun PlaylistPreview.toMediaItem(): MediaItem =
        MediaItem.Builder()
            .setMediaId(AndroidAutoMediaIdsUtils.forPlaylist(id))
            .setMediaMetadata(
                mediaMetadataUtils
                    .fromPlaylist(
                        playlist = this,
                        cover = null,
                    ).build()
            )
            .build()

    private fun CollectionPreview.toMediaItem(): MediaItem =
        MediaItem.Builder()
            .setMediaId(AndroidAutoMediaIdsUtils.forCollection(id))
            .setMediaMetadata(
                mediaMetadataUtils
                    .fromCollection(
                        collection = this,
                        cover = null,
                    ).build()
            )
            .build()

    private fun MusicFolderPreview.toMediaItem(): MediaItem =
        MediaItem.Builder()
            .setMediaId(AndroidAutoMediaIdsUtils.forFolder(folder))
            .setMediaMetadata(
                mediaMetadataUtils
                    .fromFolder(
                        folder = this,
                        cover = null,
                    ).build()
            )
            .build()

    private fun List<MediaItem>.page(page: Int, pageSize: Int): List<MediaItem> {
        if (pageSize <= 0) return this

        val fromIndex = page * pageSize
        if (fromIndex >= size) return emptyList()

        val toIndex = minOf(fromIndex + pageSize, size)
        return subList(fromIndex, toIndex)
    }

    companion object {
        private const val MEDIA_NOTIFICATION_ID = 69
        private const val MUSIC_NOTIFICATION_CHANNEL_ID = "SoulSearchingMusicNotificationChannel"

        private var activeService: WeakReference<PlayerLibraryService>? = null

        fun triggerActiveNotificationUpdate() {
            activeService?.get()?.triggerNotificationUpdate()
        }
    }
}
