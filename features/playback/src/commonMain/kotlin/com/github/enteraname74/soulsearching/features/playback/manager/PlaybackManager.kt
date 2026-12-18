package com.github.enteraname74.soulsearching.features.playback.manager

import androidx.compose.ui.graphics.ImageBitmap
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.domain.model.Scope
import com.github.enteraname74.soulsearching.domain.model.SoulResult
import com.github.enteraname74.soulsearching.domain.model.player.AddMusicMode
import com.github.enteraname74.soulsearching.domain.model.player.FullPlayerMusicUser
import com.github.enteraname74.soulsearching.domain.model.player.PlayedListScope
import com.github.enteraname74.soulsearching.domain.model.player.PlayedListSetup
import com.github.enteraname74.soulsearching.domain.model.player.PlayedListState
import com.github.enteraname74.soulsearching.domain.model.player.PlayedListToContinue
import com.github.enteraname74.soulsearching.domain.model.player.PlayedListType
import com.github.enteraname74.soulsearching.domain.model.player.PlayerMode
import com.github.enteraname74.soulsearching.domain.model.player.PlayerMusic
import com.github.enteraname74.soulsearching.domain.model.player.PlayerPlayedList
import com.github.enteraname74.soulsearching.domain.model.player.SharedPlayedListUser
import com.github.enteraname74.soulsearching.domain.repository.PlayerRepository
import com.github.enteraname74.soulsearching.domain.repository.SettingsRepository
import com.github.enteraname74.soulsearching.domain.usecase.cover.CommonCoverUseCase
import com.github.enteraname74.soulsearching.domain.usecase.listeningstatistics.IncrementMusicListeningTimeUseCase
import com.github.enteraname74.soulsearching.domain.usecase.listeningstatistics.IncrementMusicNbPlayedUseCase
import com.github.enteraname74.soulsearching.domain.usecase.music.CommonMusicUseCase
import com.github.enteraname74.soulsearching.domain.usecase.music.DeleteMusicUseCase
import com.github.enteraname74.soulsearching.domain.usecase.music.IsMusicInFavoritePlaylistUseCase
import com.github.enteraname74.soulsearching.domain.usecase.music.ToggleMusicFavoriteStatusUseCase
import com.github.enteraname74.soulsearching.domain.usecase.player.AddMusicsToSharedPlayedListUseCase
import com.github.enteraname74.soulsearching.domain.usecase.player.CreateSharedPlayedListUseCase
import com.github.enteraname74.soulsearching.domain.usecase.player.RegisterSharedPlayedListEventsListenerUseCase
import com.github.enteraname74.soulsearching.domain.usecase.player.RemoveMusicsFromSharedPlayedListUseCase
import com.github.enteraname74.soulsearching.domain.usecase.player.SyncPlayedListInformationUseCase
import com.github.enteraname74.soulsearching.domain.usecase.player.SyncPlayedListMusicsUseCase
import com.github.enteraname74.soulsearching.domain.util.WorkDispatcher
import com.github.enteraname74.soulsearching.features.playback.environment.SoulSearchingPlaybackEnvironment
import com.github.enteraname74.soulsearching.features.playback.model.UpdateData
import com.github.enteraname74.soulsearching.features.playback.notification.SoulSearchingNotification
import com.github.enteraname74.soulsearching.features.playback.player.SoulSearchingPlayer
import com.github.enteraname74.soulsearching.features.playback.progressJob.PlaybackProgressJob
import com.github.enteraname74.soulsearching.features.playback.progressJob.PlaybackProgressJobCallbacks
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.math.max
import kotlin.math.min
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

// TODO SHARED PLAYED LIST: How to properly indicate the current music progression if we are a guest?
@OptIn(ExperimentalUuidApi::class)
class PlaybackManager(
    private val playerRepository: PlayerRepository,
    private val settingsRepository: SettingsRepository,
    private val commonMusicUseCase: CommonMusicUseCase,
    private val deleteMusicUseCase: DeleteMusicUseCase,
    private val isMusicInFavoritePlaylistUseCase: IsMusicInFavoritePlaylistUseCase,
    private val commonCoverUseCase: CommonCoverUseCase,
    private val createSharedPlayedListUseCase: CreateSharedPlayedListUseCase,
    private val addMusicsToSharedPlayedListUseCase: AddMusicsToSharedPlayedListUseCase,
    private val removeMusicsFromSharedPlayedListUseCase: RemoveMusicsFromSharedPlayedListUseCase,
    private val registerSharedPlayedListEventsListenerUseCase: RegisterSharedPlayedListEventsListenerUseCase,
    private val syncPlayedListInformationUseCase: SyncPlayedListInformationUseCase,
    private val syncPlayedListMusicsUseCase: SyncPlayedListMusicsUseCase,
    private val playbackEnvironment: SoulSearchingPlaybackEnvironment,
    private val toggleMusicFavoriteStatusUseCase: ToggleMusicFavoriteStatusUseCase,
    private val incrementMusicNbPlayedUseCase: IncrementMusicNbPlayedUseCase,
    private val incrementMusicListeningTimeUseCase: IncrementMusicListeningTimeUseCase,
    workDispatcher: WorkDispatcher,
) : KoinComponent, SoulSearchingPlayer.Listener {
    private val notification: SoulSearchingNotification by inject()
    private val player: SoulSearchingPlayer by inject()

    private val workScope = CoroutineScope(workDispatcher.dispatcher)
    private var updateMusicNbPlayedJob: Job? = null

    private val playerRequestFlow: MutableStateFlow<PlayerRequest> = MutableStateFlow(PlayerRequest.Idle)
    private val playbackProgressJob: PlaybackProgressJob = PlaybackProgressJob(
        playerRepository = playerRepository,
        workDispatcher = workDispatcher,
        callback = object : PlaybackProgressJobCallbacks {
            override suspend fun isPlaying(): Boolean =
                player.isPlaying() == true

            override suspend fun getPlayerProgress(): Duration =
                this@PlaybackManager.getPlayerProgress()
        },
    )

    private val _playbackError: MutableStateFlow<PlaybackError?> = MutableStateFlow(null)
    val playbackError: StateFlow<PlaybackError?> = _playbackError.asStateFlow()

    private val isPlayerBuffering: MutableStateFlow<Boolean> = MutableStateFlow(false)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val currentMusicFavoriteStatusState: Flow<Boolean> =
        playerRepository.getCurrentMusic().flatMapLatest { current ->
            current?.music?.musicId?.let {
                isMusicInFavoritePlaylistUseCase(musicId = it)
            } ?: flowOf(false)
        }

    val currentSong: StateFlow<Music?> =
        playerRepository.getCurrentMusic().map {
            it?.music
        }.stateIn(
            scope = workScope,
            started = SharingStarted.Eagerly,
            initialValue = null,
        )

    val currentScope: Flow<PlayedListScope?> = playerRepository
        .getCurrentScope()

    val currentSongProgressionState: Flow<Duration> = playbackProgressJob.state

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentCover: StateFlow<ImageBitmap?> =
        playerRepository
            .getCurrentMusic()
            .map { currentMusic -> currentMusic?.music?.cover }
            .distinctUntilChanged()
            .mapLatest { cover ->
                cover?.let {
                    commonCoverUseCase.getCoverImageBitmap(it)
                }
            }
            .catch {
                emit(null)
            }
            .stateIn(
                scope = workScope,
                started = SharingStarted.Eagerly,
                initialValue = null,
            )

    // TODO PLAYER: Find a way to make drag and drop and paging list work together
    val playedList: Flow<List<Music>> = playerRepository.getAll()

    @Suppress("UNCHECKED_CAST")
    val state: Flow<PlaybackManagerState> =
        combine(
            playerRepository.getCurrentMusic(),
            playerRepository.getCurrentPlayedList(),
            playerRepository.getSize(),
            playerRepository.getCurrentPosition(),
            currentMusicFavoriteStatusState,
            playerRepository.getNextMusic(),
            playerRepository.getPreviousMusic(),
            playerRepository.observeCurrentSharedUsers(),
            playerRepository.observeFullPlayerMusicUsers(),
            isPlayerBuffering,
        ) { array ->
            val currentMusic: Music? = (array[0] as PlayerMusic?)?.music
            val next: Music? = (array[5] as PlayerMusic?)?.music
            val previous: Music? = (array[6] as PlayerMusic?)?.music
            val currentPlayedList: PlayerPlayedList? = array[1] as PlayerPlayedList?

            if (currentMusic == null || currentPlayedList == null || currentPlayedList.state == PlayedListState.Cached) {
                PlaybackManagerState.Stopped
            } else {
                PlaybackManagerState.Data(
                    currentMusic = currentMusic,
                    next = next,
                    previous = previous,
                    isCurrentMusicInFavorite = array[4] as Boolean,
                    currentMusicIndex = ((array[3] as Int?) ?: 0) - 1,
                    listSize = array[2] as Int,
                    playerMode = currentPlayedList.mode,
                    isPlaying = currentPlayedList.state == PlayedListState.Playing,
                    isBuffering = array[9] as Boolean &&
                        currentMusic.isRemoteOnly &&
                        currentPlayedList.state == PlayedListState.Playing,
                    currentState = currentPlayedList.state,
                    currentScope = currentPlayedList.scope,
                    currentType = currentPlayedList.type,
                    users = array[7] as List<SharedPlayedListUser>,
                    playerMusicUsers = array[8] as List<FullPlayerMusicUser>
                )
            }
        }.distinctUntilChanged()

    private val notificationDataFlow: Flow<UpdateData?> =
        combine(
            playerRepository.getCurrentMusic(),
            playerRepository.getCurrentPlayedList(),
            currentCover,
            playerRepository.getSize(),
            playerRepository.getCurrentPosition(),
            currentMusicFavoriteStatusState,
            playerRepository.getCurrentScope(),
        ) { array ->
            val currentMusic: Music? = (array[0] as PlayerMusic?)?.music
            val currentPlayedList: PlayerPlayedList? = array[1] as PlayerPlayedList?
            val playedListScope: PlayedListScope? = array[6] as PlayedListScope?

            if (currentMusic == null || currentPlayedList == null || playedListScope == null) {
                null
            } else {
                UpdateData(
                    music = currentMusic,
                    isPlaying = currentPlayedList.state == PlayedListState.Playing,
                    cover = array[2] as ImageBitmap?,
                    isInFavorite = array[5] as Boolean,
                    playedListSize = (array[3] as Int).toLong(),
                    position = (array[4] as Int?)?.toLong() ?: 1L,
                    playedListScope = playedListScope,
                )
            }
        }

    private var isInit: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private var startSeek: Int? = null

    init {
        player.registerListener(this@PlaybackManager)

        init()

        listenPlayerVolume()
        listenToMusicCount()
        listenToState()
        playerListener()
        listenToPlayerRequest()
        notificationListener()
        sharedListCurrentMusicUpdateListener()
        noSharedPlayedListListener()
        musicListeningTimeJob()
    }

    private fun init() {
        workScope.launch {
            // TODO PLAYER: Maybe not needed anymore with new draggable view management.
            /*
            At launch, we will set the current played list (if any) state to be Loading,
            as we want to only load the played list, and not launch it immediately
             */
            playerRepository.setPlayedListState(PlayedListState.Loading)
            startSeek = playerRepository.getCurrentProgress().firstOrNull()

            val remoteList = playerRepository.getCurrentPlayedList().firstOrNull()
                ?.takeIf { it.type is PlayedListType.Shared }

            /*
            If we are in a remote played list, we MUST wait for the remote list to be synced,
            before letting the user do anything on the remote list if he is the admin,
            like setting the current played song.
             */
            if (remoteList != null) {
                registerSharedPlayedListEventsListenerUseCase(
                    listId = remoteList.id,
                    onConnected = {
                        // Fetch the latest data to be sure that on, app launch, we are up-to-date with the backend.
                        syncPlayedListInformationUseCase()
                        syncPlayedListMusicsUseCase()
                        isInit.value = true
                    }
                )
            } else {
                isInit.value = true
            }
        }
    }

    private fun listenPlayerVolume() {
        workScope.launch {
            settingsRepository.observePlayer()
                .collectLatest { settings ->
                    player.setPlayerVolume(settings.playerVolume)
                }
        }
    }

    private fun listenToMusicCount() {
        launchWithInit {
            currentSong
                .map { it?.musicId }
                .distinctUntilChanged()
                /*
                We drop the first value of the flow to avoid incrementing the music total playing number
                when we relaunch the app.
                There could be a case where we quit the app before the increment was done.
                Thus, relaunching the app would never increment the current music.
                But this will do for now.
                 */
                .drop(1)
                .collectLatest { currentMusicId ->
                    if (currentMusicId != null) {
                        launchMusicCount(currentMusicId)
                    } else {
                        updateMusicNbPlayedJob?.cancel()
                    }
                }
        }
    }

    private fun musicListeningTimeJob() {
        launchWithInit {
            state.collectLatest { state ->
                (state as? PlaybackManagerState.Data)?.let { dataState ->
                    while (dataState.isPlaying) {
                        delay(1.seconds)
                        incrementMusicListeningTimeUseCase(
                            musicId = dataState.currentMusic.musicId,
                            addedListenedTime = 1.seconds,
                        )
                    }
                }
            }
        }
    }

    private fun launchWithInit(
        block: suspend () -> Unit,
    ) {
        workScope.launch {
            isInit.collectLatest { isInit ->
                if (isInit) {
                    block()
                }
            }
        }
    }

    /**
     * Listen to current music, scope changes and reload signal.
     * When the current music changes, we need to inform the player.
     * When the scope changes, we need to load or pause the player.
     * When a reload signal was emitted, we need to recheck the status of the player.
     */
    private fun playerListener() {
        launchWithInit {
            combine(
                playerRepository.getCurrentMusic().map { it?.music?.path }.distinctUntilChanged(),
                playerRepository.getCurrentScope().distinctUntilChanged(),
            ) { musicPath, playerScope ->
                Pair(musicPath, playerScope)
            }.collect { data ->
                val currentMusicPath = data.first
                val playerScope = data.second

                val currentMusic: Music? =
                    playerRepository.getCurrentMusic().firstOrNull()?.music
                if (currentMusicPath == null || currentMusic == null) {
                    player.dismiss()
                } else {
                    val currentState: PlayedListState? =
                        playerRepository.getCurrentState().firstOrNull()

                    when (currentState) {
                        PlayedListState.Playing if playerScope?.isAdmin == true -> {
                            requestMusicToLoadIfPossible(
                                music = currentMusic,
                            )
                        }

                        // We lost the admin status, and we were playing a song, we must stop the playback
                        PlayedListState.Playing if playerScope?.isAdmin == false -> {
                            player.pause()
                        }

                        PlayedListState.Paused, PlayedListState.Loading -> {
                            if (playerScope?.isAdmin == true) {
                                requestMusicToLoadIfPossible(
                                    music = currentMusic,
                                    initialPosMillis = startSeek,
                                )
                                startSeek = 0
                            }
                        }

                        PlayedListState.Cached -> {
                            player.dismiss()
                        }

                        else -> {
                            // no-op
                        }
                    }
                }
            }
        }
    }

    private fun notificationListener() {
        launchWithInit {
            notificationDataFlow.collectLatest { data ->
                if (data == null) {
                    // For media3, notification dismiss should be handled automatically
                    notification.dismiss(forceStop = false)
                } else {
                    notification.update(updateData = data)
                }
            }
        }
    }

    private fun noSharedPlayedListListener() {
        launchWithInit {
            playerRepository
                .getCurrentPlayedList()
                .map { it?.type is PlayedListType.Shared }
                .distinctUntilChanged()
                .collect { isShared ->
                    if (!isShared) {
                        playerRepository.removeSharedPlayedListEventsListener()
                        deleteMusicUseCase.deleteSharedMusics()
                    }
                }
        }
    }

    private fun sharedListCurrentMusicUpdateListener() {
        launchWithInit {
            playerRepository
                .getCurrentPlayedList()
                .map { it?.scope == PlayedListScope.SharedHost }
                .distinctUntilChanged()
                .collectLatest { isOwner ->
                    if (isOwner) {
                        playerRepository
                            .getCurrentMusic()
                            .mapNotNull { it?.music?.remoteId }
                            .distinctUntilChanged()
                            .collectLatest { currentMusicRemoteId ->
                                runCatching {
                                    playerRepository.updateCurrentRemoteMusic(currentMusicRemoteId)
                                }
                            }
                    }
                }
        }
    }

    private fun updateNotification() {
        workScope.launch {
            val data: UpdateData = notificationDataFlow.firstOrNull() ?: return@launch
            notification.update(data)
        }
    }

    /**
     * Link between the player and the repository to sync play/pause and reload signals.
     */
    private fun listenToState() {
        launchWithInit {
            combine(
                playerRepository.getCurrentState().distinctUntilChanged(),
                playerRepository.getCurrentScope().distinctUntilChanged()
            ) { state, scope ->
                Pair(state, scope)
            }.collect { data ->
                val state = data.first
                val scope = data.second

                when (state) {
                    PlayedListState.Playing if scope?.isAdmin == true -> {
                        ensureReadyForPlayback()
                        when (player.getState()) {
                            SoulSearchingPlayer.State.Playing, SoulSearchingPlayer.State.Preparing -> {
                                // no-op
                            }
                            SoulSearchingPlayer.State.Paused -> player.play()
                            SoulSearchingPlayer.State.Idle -> {
                                val currentMusic = playerRepository.getCurrentMusic().firstOrNull()?.music
                                currentMusic?.let {
                                    requestMusicToLoadIfPossible(
                                        music = currentMusic,
                                        initialPosMillis = playerRepository.getCurrentProgress().firstOrNull(),
                                    )
                                }
                            }
                        }
                        playbackProgressJob.launchDurationJobIfNecessary()
                    }

                    PlayedListState.Paused if scope?.isAdmin == true -> {
                        if (player.isPlaying() == true) {
                            player.pause()
                        }
                    }

                    PlayedListState.Cached, null -> {
                        player.dismiss()
                    }

                    else -> {
                        // no-op
                    }
                }
            }
        }
    }

    private fun listenToPlayerRequest() {
        launchWithInit {
            playerRequestFlow.collect { request ->
                when (request) {
                    PlayerRequest.Idle -> {
                        /*no-op*/
                    }
                    is PlayerRequest.SetMusic -> {
                        player.setMusic(request.music).onSuccess {
                            request.initialPosMillis?.let {
                                player.seekToPosition(it)
                            }
                            val isLatestRequest =
                                playerRequestFlow.value == request

                            val state = playerRepository.getCurrentState().firstOrNull()
                            val shouldPlay = state == PlayedListState.Playing
                            if (isLatestRequest) {
                                if (shouldPlay) {
                                    player.play()
                                }
                                playbackProgressJob.launchDurationJobIfNecessary()
                            }
                        }
                        playerRequestFlow.compareAndSet(
                            expect = request,
                            update = PlayerRequest.Idle,
                        )
                    }
                }
            }
        }
    }

    private fun requestMusicToLoadIfPossible(
        music: Music,
        initialPosMillis: Int? = null,
    ) {
        val newRequest = PlayerRequest.SetMusic(
            music = music,
            initialPosMillis = initialPosMillis,
        )

        playerRequestFlow.update { current ->
            when {
                current !is PlayerRequest.SetMusic ->
                    newRequest

                current.music.path != music.path ->
                    newRequest

                current.initialPosMillis == null &&
                    (initialPosMillis != null && initialPosMillis > 0) ->
                    newRequest

                else ->
                    current
            }
        }
    }

    fun getCachedPlaylist(playlistId: String): Flow<PlayedListToContinue?> =
        playerRepository.getCachedPlayedList(playlistId)

    fun getCachedMainPlayedList(): Flow<PlayedListToContinue?> =
        playerRepository.getCachedMainPlayedList()

    suspend fun continuePlayedList(playedListId: Uuid): SoulResult<Unit> = SoulResult.runCatching {
        playerRepository.continuePlayedList(playedListId)
    }

    suspend fun deletePlayedList(playedListId: Uuid) {
        playerRepository.deletePlayedList(playedListId)
    }

    /**
     * Retrieves the current progress of the current played song.
     */
    private suspend fun getPlayerProgress(): Duration =
        player.getProgress()

    /**
     * Stop the playback.
     * It will stop the service, dismiss the player and reset the player view model data.
     */
    suspend fun stopPlayback(resetPlayedList: Boolean = true) {
        playbackProgressJob.releaseDurationJob()
        if (resetPlayedList) {
            playerRepository.deleteCurrentPlayedList()
        } else {
            playerRepository.setPlayedListState(PlayedListState.Paused)
        }

        player.dismiss()
        notification.dismiss(forceStop = true)
        playbackEnvironment.release()
    }

    private suspend fun ensureReadyForPlayback() {
        playbackEnvironment.ensureReadyForPlayback()
    }

    /**
     * Play or pause the player, depending on its current state.
     */
    suspend fun togglePlayPause() {
        withAdminRight {
            ensureReadyForPlayback()
            playerRepository.togglePlayPause()
        }
    }

    fun play() {
        workScope.launch {
            withAdminRight {
                if (playerRepository.getCurrentState().firstOrNull() == PlayedListState.Playing) return@withAdminRight
                ensureReadyForPlayback()
                playerRepository.setPlayedListState(PlayedListState.Playing)
            }
        }
    }

    fun pause() {
        workScope.launch {
            withAdminRight {
                if (playerRepository.getCurrentState().firstOrNull() == PlayedListState.Paused) return@withAdminRight
                playerRepository.setPlayedListState(PlayedListState.Paused)
            }
        }
    }

    /**
     * Seek to a given position in the current played music.
     */
    suspend fun seekTo(millis: Int) {
        withAdminRight {
            player.seekToPosition(millis)
            updateNotification()
            playbackProgressJob.launchDurationJobIfNecessary()
        }
    }

    /**
     * Seek forward in the current song.
     * If the seek will go out of the bound of the current song, skip to the next one.
     */
    suspend fun seekForward() {
        withAdminRight {
            val currentPosMillis = player.getProgress()
            val currentMusicDuration = player.getMusicDuration().takeIf { it > Duration.ZERO } ?: return@withAdminRight
            val newPos = currentPosMillis + INNER_SEEK_MILLIS

            if (newPos >= currentMusicDuration) {
                next()
            } else {
                player.seekToPosition(newPos.toInt(DurationUnit.MILLISECONDS))
            }
        }
    }

    /**
     * Seek backward in the current song.
     * If the seek will go out of the bound of the song, play the previous one.
     */
    suspend fun seekBackward() {
        withAdminRight {
            val currentPosMillis = player.getProgress()
            val newPos = currentPosMillis - INNER_SEEK_MILLIS

            if (newPos < Duration.ZERO) {
                previous()
            } else {
                player.seekToPosition(newPos.toInt(DurationUnit.MILLISECONDS))
            }
        }
    }

    /**
     * Up the volume by a step (0.1) if possible
     */
    fun volumeUp() {
        workScope.launch {
            val currentVolume = settingsRepository.getSettings().playerSettings.playerVolume
            settingsRepository.setPlayerVolume(min(currentVolume + 0.1f, 1f))
        }
    }

    /**
     * Lower the volume by a step (0.1) if possible
     */
    fun volumeDown() {
        workScope.launch {
            val currentVolume = settingsRepository.getSettings().playerSettings.playerVolume
            settingsRepository.setPlayerVolume(max(currentVolume - 0.1f, 0f))
        }
    }

    suspend fun toggleFavorite() {
        val currentMusic: Music = currentSong.value?.takeIf { it.scope != Scope.SharedPlayedList } ?: return
        toggleMusicFavoriteStatusUseCase(musicId = currentMusic.musicId)
    }

    fun handleKeyboardAction(action: KeyboardAction) {
        workScope.launch {
            // Block if no played list is available
            playerRepository
                .getCurrentState()
                .firstOrNull()
                ?.takeIf { it != PlayedListState.Cached } ?: return@launch

            // Block if we cannot control the played list
            playerRepository
                .getCurrentScope()
                .firstOrNull()
                ?.takeIf { it.isAdmin } ?: return@launch

            when (action) {
                KeyboardAction.TogglePlayPause -> togglePlayPause()
                KeyboardAction.Previous -> previous()
                KeyboardAction.Next -> next()
                KeyboardAction.SeekForward -> seekForward()
                KeyboardAction.SeekBackward -> seekBackward()
                KeyboardAction.VolumeUp -> volumeUp()
                KeyboardAction.VolumeDown -> volumeDown()
                KeyboardAction.ToggleFavorite -> toggleFavorite()
            }
        }
    }

    /**
     * Play the next song in queue.
     */
    suspend fun next() {
        withAdminRight {
            val playerMode: PlayerMode = playerRepository.getCurrentMode().firstOrNull() ?: return@withAdminRight
            val size: Int = playerRepository.getSize().firstOrNull() ?: return@withAdminRight

            if (playerMode == PlayerMode.Loop || size == 1) {
                val currentMusic: Music =
                    playerRepository.getCurrentMusic().firstOrNull()?.music ?: return@withAdminRight

                ensureReadyForPlayback()
                player.seekToPosition(0)
                player.play()
                playerRepository.setPlayedListState(PlayedListState.Playing)
                launchMusicCount(currentMusic.musicId)
            } else {
                playerRepository.playNext()
            }
        }
    }

    /**
     * Play the previous song in queue.
     */
    suspend fun previous(skipRewind: Boolean = false) {
        withAdminRight {
            val playerMode: PlayerMode = playerRepository.getCurrentMode().firstOrNull() ?: return@withAdminRight
            val size: Int = playerRepository.getSize().firstOrNull() ?: return@withAdminRight
            val shouldRewind =
                settingsRepository.getSettings().playerSettings.isRewindEnabled && getPlayerProgress() > REWIND_THRESHOLD && !skipRewind

            if (shouldRewind || playerMode == PlayerMode.Loop || size == 1) {
                val currentMusicId: Uuid =
                    playerRepository.getCurrentMusic().firstOrNull()?.music?.musicId ?: return@withAdminRight

                ensureReadyForPlayback()
                player.seekToPosition(0)
                player.play()
                updateNotification()
                playerRepository.setPlayedListState(PlayedListState.Playing)
                launchMusicCount(currentMusicId)
            } else {
                playerRepository.playPrevious()
            }
        }
    }

    /**
     * When we cannot play the current music,
     * we will manage the error differently depending on the music source.
     *
     * If the music is local, we will skip the music and play the next one.
     * If the music is remote, we will pause the music.
     */
    private suspend fun onCurrentMusicError() {
        val currentMusic: Music = playerRepository.getCurrentMusic().firstOrNull()?.music ?: return
        if (currentMusic.isRemoteOnly) {
            playerRepository.setPlayedListState(PlayedListState.Paused)
        } else {
            playerRepository.removeCurrentAndPlayNext()
        }
        _playbackError.value = PlaybackError.PlayerError
    }

    fun consumeError() {
        _playbackError.value = null
    }

    suspend fun setAndPlayMusicFromCurrentPlayedList(music: Music) {
        ensureReadyForPlayback()

        /*
        We should do nothing if we click on the same music.
        We also don't need to check for playlist equality as it is always the played list in this case.
         */
        if (playerRepository.getCurrentMusic().firstOrNull()?.music?.musicId == music.musicId) return

        playbackProgressJob.releaseDurationJob()
        playerRepository.setCurrent(music.musicId)
        playerRepository.setProgress(Duration.ZERO)
        playerRepository.setPlayedListState(PlayedListState.Playing)
    }

    private fun launchMusicCount(musicId: Uuid) {
        updateMusicNbPlayedJob?.cancel()
        updateMusicNbPlayedJob = workScope.launch {
            delay(WAIT_TIME_BEFORE_UPDATE_NB_PLAYED)
            incrementMusicNbPlayedUseCase(musicId)
        }
    }

    suspend fun switchPlayerMode() {
        playerRepository.switchPlayerMode()
    }

    suspend fun removeSongsFromPlayedList(musicIds: List<Uuid>): SoulResult<Unit> {
        val scope =
            playerRepository.getCurrentScope().firstOrNull()

        return if (scope?.isRemote == true) {
            removeMusicsFromSharedPlayedListUseCase(musicIds)
        } else {
            playerRepository.deleteAll(musicIds)
            SoulResult.ofSuccess()
        }
    }

    /**
     * Updates the played list after a reorder in it.
     */
    suspend fun moveMusic(
        fromMusicId: Uuid,
        afterMusicId: Uuid
    ) {
        playerRepository.moveMusic(
            fromMusicId = fromMusicId,
            afterMusicId = afterMusicId,
        )
    }

    suspend fun addMultipleMusicsToPlayNext(musics: List<Music>): SoulResult<Unit> {
        val scope =
            playerRepository.getCurrentScope().firstOrNull()
        return if (scope?.isRemote == true) {
            addMusicsToSharedPlayedListUseCase.local(musicIds = musics.map { it.musicId })
        } else {
            playerRepository.addAll(
                musics = musics,
                mode = AddMusicMode.Next,
            )
            SoulResult.ofSuccess()
        }
    }

    suspend fun addMultipleMusicsToQueue(musics: List<Music>): SoulResult<Unit> {
        val scope =
            playerRepository.getCurrentScope().firstOrNull()
        return if (scope?.isRemote == true) {
            addMusicsToSharedPlayedListUseCase.local(musicIds = musics.map { it.musicId })
        } else {
            playerRepository.addAll(
                musics = musics,
                mode = AddMusicMode.Queue,
            )
            SoulResult.ofSuccess()
        }
    }

    suspend fun playShuffle(
        musicList: List<Music>,
        playlistId: String?,
        isMain: Boolean,
    ): SoulResult<Boolean> = SoulResult.runCatching {
        setupAndPlay(
            playedListSetup = PlayedListSetup.fromSelection(
                musics = musicList.shuffled(),
                state = PlayedListState.Playing,
                playlistId = playlistId,
                isMain = isMain,
                type = PlayedListType.Local,
                scope = PlayedListScope.LocalUser,
            ),
        )
    }

    suspend fun playSoulMix(): SoulResult<Boolean> = SoulResult.runCatching {
        val totalByFolder = settingsRepository.getSettings().playerSettings.soulMixTotalByList

        val musicList: List<Music> = commonMusicUseCase.getSoulMixMusics(totalByFolder)

        setupAndPlay(
            playedListSetup = PlayedListSetup.fromSelection(
                musics = musicList,
                state = PlayedListState.Playing,
                isMain = false,
                playlistId = null,
                type = PlayedListType.Local,
                scope = PlayedListScope.LocalUser,
            ),
        )
    }

    suspend fun setCurrentPlaylistAndMusic(
        music: Music,
        musicList: List<Music>,
        playlistId: String?,
        isMainPlaylist: Boolean = false,
        isForcingNewPlaylist: Boolean = false
    ): SoulResult<Boolean> = SoulResult.runCatching {
        setupAndPlay(
            playedListSetup = PlayedListSetup(
                musics = musicList,
                selectedMusic = music,
                listId = playlistId,
                isMain = isMainPlaylist,
                state = PlayedListState.Playing,
                type = PlayedListType.Local,
                forceOverride = isForcingNewPlaylist,
                scope = PlayedListScope.LocalUser,
            )
        )
    }

    suspend fun startSharedList(
        musicIds: List<Uuid>
    ): SoulResult<Unit> {
        ensureReadyForPlayback()
        return createSharedPlayedListUseCase(
            musicIds = musicIds,
        )
    }

    private suspend fun setupAndPlay(
        playedListSetup: PlayedListSetup,
    ): Boolean {
        ensureReadyForPlayback()
        return playerRepository.setup(playedListSetup = playedListSetup)
    }

    suspend fun removeUserFromSharedList(
        userId: Uuid,
        deviceId: String
    ): SoulResult<Unit> = SoulResult.runCatching {
        playerRepository.removeUser(
            userId = userId,
            deviceId = deviceId,
        )
    }

    suspend fun getDeviceId(): String =
        playerRepository.getDeviceId()

    private suspend fun withAdminRight(
        block: suspend () -> Unit
    ) {
        if (playerRepository.isAdminOfPlayedList()) {
            block()
        }
    }

    /**************** PLAYER LISTENER ******************/

    override suspend fun onCompletion() {
        next()
    }

    override suspend fun onError() {
        onCurrentMusicError()
    }

    override suspend fun onBufferingChanged(isBuffering: Boolean) {
        isPlayerBuffering.value = isBuffering
    }

    override suspend fun onPause() {
        pause()
    }

    override suspend fun onPlay() {
        play()
    }

    companion object {
        private val REWIND_THRESHOLD: Duration = 5.seconds
        private val WAIT_TIME_BEFORE_UPDATE_NB_PLAYED: Duration = 3.seconds

        private val INNER_SEEK_MILLIS: Duration = 5.seconds
    }

    enum class KeyboardAction {
        TogglePlayPause,
        Previous,
        Next,
        SeekBackward,
        SeekForward,
        VolumeUp,
        VolumeDown,
        ToggleFavorite,
    }
}

sealed interface PlaybackError {
    data object PlayerError : PlaybackError
}

private sealed interface PlayerRequest {
    data object Idle : PlayerRequest

    /**
     * Player should set the music at a given pos.
     */
    data class SetMusic(
        val music: Music,
        val initialPosMillis: Int?,
    ) : PlayerRequest
}
