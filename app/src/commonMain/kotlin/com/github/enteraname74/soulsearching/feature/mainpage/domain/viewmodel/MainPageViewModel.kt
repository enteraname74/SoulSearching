package com.github.enteraname74.soulsearching.feature.mainpage.domain.viewmodel

//noinspection UsingMaterialAndMaterial3Libraries
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.github.enteraname74.soulsearching.composables.dialog.CreateCollectionDialog
import com.github.enteraname74.soulsearching.composables.dialog.CreatePlaylistDialog
import com.github.enteraname74.soulsearching.coreui.bottomsheet.SoulBottomSheet
import com.github.enteraname74.soulsearching.coreui.dialog.SoulDialog
import com.github.enteraname74.soulsearching.coreui.feedbackmanager.FeedbackPopUpManager
import com.github.enteraname74.soulsearching.coreui.strings.SoulTexts
import com.github.enteraname74.soulsearching.domain.model.AlbumPreview
import com.github.enteraname74.soulsearching.domain.model.ArtistPreview
import com.github.enteraname74.soulsearching.domain.model.CollectionPreview
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.domain.model.MusicListDetailId
import com.github.enteraname74.soulsearching.domain.model.Playlist
import com.github.enteraname74.soulsearching.domain.model.PlaylistPreview
import com.github.enteraname74.soulsearching.domain.model.QuickAccessible
import com.github.enteraname74.soulsearching.domain.model.SortType
import com.github.enteraname74.soulsearching.domain.model.SoulPlatform
import com.github.enteraname74.soulsearching.domain.model.SoulResult
import com.github.enteraname74.soulsearching.domain.repository.CloudCompatibilityRepository
import com.github.enteraname74.soulsearching.domain.repository.SettingsRepository
import com.github.enteraname74.soulsearching.domain.usecase.ShouldInformOfNewReleaseUseCase
import com.github.enteraname74.soulsearching.domain.usecase.album.CommonAlbumUseCase
import com.github.enteraname74.soulsearching.domain.usecase.artist.CommonArtistUseCase
import com.github.enteraname74.soulsearching.domain.usecase.cloud.CloudBackgroundSyncJob
import com.github.enteraname74.soulsearching.domain.usecase.cloud.HasValidCloudInformationUseCase
import com.github.enteraname74.soulsearching.domain.usecase.collection.CommonCollectionUseCase
import com.github.enteraname74.soulsearching.domain.usecase.cover.CommonCoverUseCase
import com.github.enteraname74.soulsearching.domain.usecase.folder.CommonFolderUseCase
import com.github.enteraname74.soulsearching.domain.usecase.music.CommonMusicUseCase
import com.github.enteraname74.soulsearching.domain.usecase.music.ObserveDataChangedForCloudSync
import com.github.enteraname74.soulsearching.domain.usecase.music.RemoveLocallyOrDeleteMusicUseCase
import com.github.enteraname74.soulsearching.domain.usecase.playlist.CommonPlaylistUseCase
import com.github.enteraname74.soulsearching.domain.usecase.quickaccess.GetAllQuickAccessElementsUseCase
import com.github.enteraname74.soulsearching.domain.usecase.release.CommonReleaseUseCase
import com.github.enteraname74.soulsearching.domain.usecase.user.CommonUserUseCase
import com.github.enteraname74.soulsearching.domain.util.DateUtils
import com.github.enteraname74.soulsearching.domain.util.SoulPlatformUtils
import com.github.enteraname74.soulsearching.domain.util.WorkDispatcher
import com.github.enteraname74.soulsearching.feature.mainpage.domain.model.ElementEnum
import com.github.enteraname74.soulsearching.feature.mainpage.domain.model.PagerScreen
import com.github.enteraname74.soulsearching.feature.mainpage.domain.state.AllAlbumsState
import com.github.enteraname74.soulsearching.feature.mainpage.domain.state.AllArtistsState
import com.github.enteraname74.soulsearching.feature.mainpage.domain.state.AllCollectionsState
import com.github.enteraname74.soulsearching.feature.mainpage.domain.state.AllMusicFoldersState
import com.github.enteraname74.soulsearching.feature.mainpage.domain.state.AllMusicsState
import com.github.enteraname74.soulsearching.feature.mainpage.domain.state.AllPlaylistsState
import com.github.enteraname74.soulsearching.feature.mainpage.domain.state.AllQuickAccessState
import com.github.enteraname74.soulsearching.feature.mainpage.domain.state.MainPageNavigationState
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.composable.GitHubReleaseBottomSheet
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.composable.SortUiSpec
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.composable.SoulMixDialog
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.tab.allAlbumsTab
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.tab.allArtistsTab
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.tab.allCollectionsTab
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.tab.allMusicFoldersTab
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.tab.allMusicsTab
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.tab.allPlaylistsTab
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.tab.allQuickAccessTab
import com.github.enteraname74.soulsearching.feature.multiselection.MultiSelectionManager
import com.github.enteraname74.soulsearching.feature.multiselection.SelectionMode
import com.github.enteraname74.soulsearching.feature.multiselection.state.MultiSelectionState
import com.github.enteraname74.soulsearching.feature.player.domain.model.PlayerViewManager
import com.github.enteraname74.soulsearching.feature.settings.advanced.SettingsAdvancedScreenFocusedElement
import com.github.enteraname74.soulsearching.feature.tabmanager.TabManager
import com.github.enteraname74.soulsearching.features.playback.manager.PlaybackManager
import com.github.enteraname74.soulsearching.util.pathExists
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.uuid.Uuid

@Suppress("Deprecation")
class MainPageViewModel(
    getAllQuickAccessElementsUseCase: GetAllQuickAccessElementsUseCase,
    private val playbackManager: PlaybackManager,
    private val playerViewManager: PlayerViewManager,
    private val sortingInformationDelegateImpl: SortingInformationDelegateImpl,
    private val multiSelectionManager: MultiSelectionManager,
    private val tabManager: TabManager,
    private val commonUserUseCase: CommonUserUseCase,
    private val hasValidCloudInformationUseCase: HasValidCloudInformationUseCase,
    private val cloudCompatibilityRepository: CloudCompatibilityRepository,
    private val cloudBackgroundSyncJob: CloudBackgroundSyncJob,
    private val observeDataChangedForCloudSync: ObserveDataChangedForCloudSync,
    workDispatcher: WorkDispatcher,
) : ViewModel(), KoinComponent,
    SortingInformationDelegate by sortingInformationDelegateImpl {

    private val settingsRepository: SettingsRepository by inject()
    private val removeLocallyOrDeleteMusicUseCase: RemoveLocallyOrDeleteMusicUseCase by inject()
    private val feedbackPopUpManager: FeedbackPopUpManager by inject()

    private val commonMusicUseCase: CommonMusicUseCase by inject()
    private val commonAlbumUseCase: CommonAlbumUseCase by inject()
    private val commonArtistUseCase: CommonArtistUseCase by inject()
    private val commonCoverUseCase: CommonCoverUseCase by inject()
    private val commonPlaylistUseCase: CommonPlaylistUseCase by inject()
    private val commonCollectionUseCase: CommonCollectionUseCase by inject()
    private val commonFolderUseCase: CommonFolderUseCase by inject()
    private val commonReleaseUseCase: CommonReleaseUseCase by inject()
    private val shouldInformOfNewReleaseUseCase: ShouldInformOfNewReleaseUseCase by inject()

    private val coroutineScope = CoroutineScope(workDispatcher.dispatcher)

    val shouldShowNewVersionPin: StateFlow<Boolean> = shouldInformOfNewReleaseUseCase()
        .stateIn(
            scope = viewModelScope.plus(workDispatcher.dispatcher),
            started = SharingStarted.Lazily,
            initialValue = false
        )

    val multiSelectionState: StateFlow<MultiSelectionState> = multiSelectionManager.state
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = MultiSelectionState(emptyList())
        )

    val currentPage: StateFlow<ElementEnum?> = tabManager.currentPage
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null,
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val tabs: StateFlow<List<PagerScreen>> = tabManager.tabs.mapLatest {
        buildTabs(elements = it)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = emptyList()
    )
    val isUsingVerticalAccessBar: StateFlow<Boolean> = settingsRepository.observeMainPage()
        .map { it.isUsingVerticalAccessBar }
        .stateIn(
            scope = viewModelScope.plus(workDispatcher.dispatcher),
            started = SharingStarted.Lazily,
            initialValue = true,
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _musics: Flow<PagingData<Music>> = commonMusicUseCase
        .getAllPaged()
        .cachedIn(viewModelScope)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _artists = commonArtistUseCase
        .getAllPaged()
        .cachedIn(viewModelScope)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _albums = commonAlbumUseCase
        .getAllPaged()
        .cachedIn(viewModelScope)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _playlists = commonPlaylistUseCase
        .getAllPaged()
        .cachedIn(viewModelScope)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _collections = commonCollectionUseCase
        .getAllPaged()
        .cachedIn(viewModelScope)

    private val _search: MutableStateFlow<String> = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    val allQuickAccessState: StateFlow<AllQuickAccessState> =
        getAllQuickAccessElementsUseCase().mapLatest { elements ->
            AllQuickAccessState(
                allQuickAccess = elements,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            AllQuickAccessState()
        )

    val allMusicsState: StateFlow<AllMusicsState> = combine(
        musicSortingInformation,
        commonMusicUseCase.getAllMonthMusics(),
    ) { sortingInformation, allMonthMusics ->
        AllMusicsState(
            musics = _musics,
            sortUiSpec = SortUiSpec(
                options = SortType.Music.ALL,
                setSortType = ::setMusicSortType,
                toggleSortDirection = {
                    setMusicSortDirection(sortingInformation.direction.toggle())
                },
                sortType = sortingInformation.type,
                sortDirection = sortingInformation.direction
            ),
            monthMusicPreviews = allMonthMusics,
        )
    }.stateIn(
        scope = viewModelScope.plus(workDispatcher.dispatcher),
        started = SharingStarted.Lazily,
        initialValue = AllMusicsState(),
    )

    val allMusicFoldersState: StateFlow<AllMusicFoldersState> =
        commonMusicUseCase.getAllMusicFolders().map { allMusicFolders ->
            AllMusicFoldersState(
                allMusicFolders = allMusicFolders,
            )
        }.stateIn(
            scope = viewModelScope.plus(workDispatcher.dispatcher),
            started = SharingStarted.Lazily,
            initialValue = AllMusicFoldersState()
        )

    val allArtistsState: StateFlow<AllArtistsState> =
        artistSortingInformation.map { sortingInformation ->
            AllArtistsState(
                artists = _artists,
                sortUiSpec = SortUiSpec(
                    options = SortType.Artist.ALL,
                    setSortType = ::setArtistSortType,
                    toggleSortDirection = { setArtistSortDirection(sortingInformation.direction.toggle()) },
                    sortType = sortingInformation.type,
                    sortDirection = sortingInformation.direction
                )
            )
        }.stateIn(
            scope = viewModelScope.plus(workDispatcher.dispatcher),
            started = SharingStarted.Lazily,
            initialValue = AllArtistsState()
        )

    val allAlbumsState: StateFlow<AllAlbumsState> =
        albumSortingInformation.map { sortingInformation ->
            AllAlbumsState(
                albums = _albums,
                sortUiSpec = SortUiSpec(
                    options = SortType.Album.ALL,
                    setSortType = ::setAlbumSortType,
                    toggleSortDirection = { setAlbumSortDirection(sortingInformation.direction.toggle()) },
                    sortType = sortingInformation.type,
                    sortDirection = sortingInformation.direction
                )
            )
        }.stateIn(
            scope = viewModelScope.plus(workDispatcher.dispatcher),
            started = SharingStarted.Lazily,
            initialValue = AllAlbumsState()
        )

    val allPlaylistsState: StateFlow<AllPlaylistsState> =
        playlistSortingInformation.map { sortingInformation ->
            AllPlaylistsState(
                playlists = _playlists,
                sortUiSpec = SortUiSpec(
                    options = SortType.Playlist.ALL,
                    setSortType = ::setPlaylistSortType,
                    toggleSortDirection = { setPlaylistSortDirection(sortingInformation.direction.toggle()) },
                    sortType = sortingInformation.type,
                    sortDirection = sortingInformation.direction
                )
            )
        }.stateIn(
            scope = viewModelScope.plus(workDispatcher.dispatcher),
            started = SharingStarted.Lazily,
            initialValue = AllPlaylistsState(),
        )

    val allCollectionsState: StateFlow<AllCollectionsState> =
        collectionSortingInformation.map { sortingInformation ->
            AllCollectionsState(
                collections = _collections,
                sortUiSpec = SortUiSpec(
                    options = SortType.Collection.ALL,
                    setSortType = ::setCollectionSortType,
                    toggleSortDirection = { setCollectionSortDirection(sortingInformation.direction.toggle()) },
                    sortType = sortingInformation.type,
                    sortDirection = sortingInformation.direction
                )
            )
        }.stateIn(
            scope = viewModelScope.plus(workDispatcher.dispatcher),
            started = SharingStarted.Lazily,
            initialValue = AllCollectionsState(),
        )

    private val _bottomSheetState: MutableStateFlow<SoulBottomSheet?> = MutableStateFlow(null)
    val bottomSheetState: StateFlow<SoulBottomSheet?> = _bottomSheetState.asStateFlow()

    private val _dialogState: MutableStateFlow<SoulDialog?> = MutableStateFlow(null)
    val dialogState: StateFlow<SoulDialog?> = _dialogState.asStateFlow()

    private val _navigationState: MutableStateFlow<MainPageNavigationState> = MutableStateFlow(
        MainPageNavigationState.Idle
    )
    val navigationState: StateFlow<MainPageNavigationState> = _navigationState.asStateFlow()

    fun consumeNavigation() {
        _navigationState.value = MainPageNavigationState.Idle
    }

    private var cleanMusicsLaunched: Boolean = false

    init {
        cleanAppFlow()
        cloudRelatedElementFlow()
        releaseFlow()
        releaseBottomSheetFlow()
    }

    private fun cloudRelatedElementFlow() {
        coroutineScope.launch {
            cloudBackgroundSyncJob.launchIfPossible(syncStats = true)
            hasValidCloudInformationUseCase().distinctUntilChanged().collectLatest { hasInfo ->
                if (hasInfo) {
                    observeDataChangedForCloudSync()
                } else {
                    observeDataChangedForCloudSync.cancel()
                }
            }
        }

        coroutineScope.launch {
            val canAccessCloud = hasValidCloudInformationUseCase().firstOrNull() == true
            if (!canAccessCloud) return@launch

            val compatibilityResult = cloudCompatibilityRepository.safeCheck()
            when (compatibilityResult) {
                is SoulResult.Error -> {
                    feedbackPopUpManager.showErrorIfAny(compatibilityResult)
                }
                is SoulResult.Success -> {
                    val compatibilityError = SoulTexts.cloudCompatibilityError(compatibilityResult.data)
                    if (compatibilityError == null) {
                        commonUserUseCase.fetchAll()
                    } else {
                        feedbackPopUpManager.showFeedback(compatibilityError)
                    }
                }
            }
        }
    }

    private fun cleanAppFlow() {
        // Music checks
        if (!cleanMusicsLaunched) {
            coroutineScope.launch {
                cleanMusicsLaunched = true
                checkAndDeleteMusicIfNotExist()
            }
        }

        // Covers check
        coroutineScope.launch {
            commonCoverUseCase.deleteUnusedFileCovers()
        }

        // Folders checks
        coroutineScope.launch {
            val allFolders = commonFolderUseCase.getAll().first()
            val foldersToDelete = allFolders.filter { !pathExists(it.folderPath) }
            commonFolderUseCase.deleteAll(foldersToDelete)
        }
    }

    private fun releaseFlow() {
        coroutineScope.launch {
            settingsRepository.observeRelease().collectLatest { settings ->
                if (settings.isFetchReleaseFromGithubEnabled) {
                    commonReleaseUseCase.fetchLatest()
                }
            }
        }
    }

    private fun releaseBottomSheetFlow() {
        viewModelScope.launch {
            settingsRepository.observeRelease().map { it.shouldShowReleaseBottomEnableHint }
                .collectLatest { shouldShow ->
                    if (shouldShow && SoulPlatformUtils.platform != SoulPlatform.Web) {
                        _bottomSheetState.value = GitHubReleaseBottomSheet(
                            onClose = {
                                _bottomSheetState.value = null
                                viewModelScope.launch { settingsRepository.setShowReleaseBottomEnableHint(false) }
                            },
                            onNavigateToGithubReleasePermission = {
                                navigateAndClearSelection(
                                    MainPageNavigationState.ToAdvancedSettings(
                                        focusedElement = SettingsAdvancedScreenFocusedElement
                                            .ReleasePermission,
                                    )
                                )
                            }
                        )
                    }
                }
        }
    }

    fun setCurrentPage(page: ElementEnum) {
        tabManager.setCurrentPage(page)
    }

    /**
     * Check all musics and delete the one that does not exist (if the path of the music is not valid).
     */
    fun checkAndDeleteMusicIfNotExist() {
        coroutineScope.launch {
            var deleteCount = 0
            // TODO OPTIMIZATION: Improve check?
            val all = commonMusicUseCase.getAllLocalMusic()
            for (music in all) {
                music.localPath?.let {
                    if (!pathExists(it)) {
                        playbackManager.removeSongsFromPlayedList(
                            musicIds = listOf(music.musicId)
                        )
                        val hasBeenDeleted = removeLocallyOrDeleteMusicUseCase(music = music)
                        if (hasBeenDeleted) {
                            deleteCount += 1
                        }
                    }
                }
            }

            if (deleteCount > 0) {
                feedbackPopUpManager.showFeedback(
                    feedback = SoulTexts.deletedMusicsAutomatically(total = deleteCount)
                )
            }
        }
    }

    /**
     * Show or hide the create playlist dialog.
     */
    fun showCreatePlaylistDialog() {
        _dialogState.value = CreatePlaylistDialog(
            onDismiss = { _dialogState.value = null },
            onConfirm = { playlistName ->
                if (playlistName.isNotBlank()) {
                    viewModelScope.launch {
                        val addedDate = DateUtils.nowInstant()
                        commonPlaylistUseCase.upsert(
                            playlist = Playlist(
                                name = playlistName.trim(),
                                addedDate = addedDate,
                                userUpdatedAt = addedDate,
                            )
                        )
                    }
                }
                _dialogState.value = null
            }
        )
    }

    fun showCreateCollectionDialog() {
        _dialogState.value = CreateCollectionDialog(
            onDismiss = { _dialogState.value = null },
            onConfirm = { collectionName ->
                if (collectionName.isNotBlank()) {
                    viewModelScope.launch {
                        commonCollectionUseCase.create(collectionName)
                    }
                }
                _dialogState.value = null
            },
        )
    }

    private fun showSoulMixDialog() {
        _dialogState.value = SoulMixDialog(
            onDismiss = { _dialogState.value = null },
        )
    }

    private fun navigateToQuickAccessible(quickAccessible: QuickAccessible) {
        navigateAndClearSelection(
            when (quickAccessible) {
                is AlbumPreview -> MainPageNavigationState.ToMusicListDetail(
                    MusicListDetailId.Album(quickAccessible.id),
                )

                is ArtistPreview -> MainPageNavigationState.ToMusicListDetail(
                    MusicListDetailId.Artist(quickAccessible.id),
                )

                is CollectionPreview -> MainPageNavigationState.ToMusicListDetail(
                    MusicListDetailId.Collection(quickAccessible.id),
                )

                is Music -> MainPageNavigationState.Idle
                is PlaylistPreview -> MainPageNavigationState.ToMusicListDetail(
                    MusicListDetailId.Playlist(quickAccessible.id),
                )
            }
        )
    }

    private fun showQuickAccessBottomSheet(quickAccessible: QuickAccessible) {
        coroutineScope.launch {
            when (quickAccessible) {
                is AlbumPreview -> showAlbumBottomSheet(
                    albumIds = listOf(quickAccessible.id),
                )

                is ArtistPreview -> showArtistBottomSheet(
                    artistIds = listOf(quickAccessible.id),
                )

                is CollectionPreview -> showCollectionBottomSheet(
                    collectionIds = listOf(quickAccessible.id),
                )

                is Music -> showMusicBottomSheet(
                    musicIds = listOf(quickAccessible.musicId),
                )

                is PlaylistPreview -> showPlaylistBottomSheet(
                    playlistIds = listOf(quickAccessible.id),
                )
            }
        }
    }

    private fun buildTabs(elements: List<ElementEnum>): List<PagerScreen> = buildList {
        elements.forEach { element ->
            when (element) {
                ElementEnum.QUICK_ACCESS -> add(
                    allQuickAccessTab(
                        mainPageViewModel = this@MainPageViewModel,
                        onClick = ::navigateToQuickAccessible,
                        showQuickAccessBottomSheet = ::showQuickAccessBottomSheet,
                    )
                )

                ElementEnum.PLAYLISTS -> add(
                    allPlaylistsTab(
                        mainPageViewModel = this@MainPageViewModel,
                        navigateToPlaylist = { id ->
                            navigateAndClearSelection(
                                MainPageNavigationState.ToMusicListDetail(
                                    MusicListDetailId.Playlist(id),
                                )
                            )
                        }
                    )
                )

                ElementEnum.COLLECTIONS -> add(
                    allCollectionsTab(
                        mainPageViewModel = this@MainPageViewModel,
                        navigateToCollection = { id ->
                            navigateAndClearSelection(
                                MainPageNavigationState.ToMusicListDetail(
                                    MusicListDetailId.Collection(id),
                                )
                            )
                        },
                    )
                )

                ElementEnum.ALBUMS -> add(
                    allAlbumsTab(
                        mainPageViewModel = this@MainPageViewModel,
                        navigateToAlbum = { id ->
                            navigateAndClearSelection(
                                MainPageNavigationState.ToMusicListDetail(
                                    MusicListDetailId.Album(id),
                                )
                            )
                        }
                    )
                )

                ElementEnum.ARTISTS -> add(
                    allArtistsTab(
                        mainPageViewModel = this@MainPageViewModel,
                        navigateToArtist = { id ->
                            navigateAndClearSelection(
                                MainPageNavigationState.ToMusicListDetail(
                                    MusicListDetailId.Artist(id),
                                )
                            )
                        }
                    )
                )

                ElementEnum.MUSICS -> add(
                    allMusicsTab(
                        mainPageViewModel = this@MainPageViewModel,
                        navigateToMonth = { month ->
                            navigateAndClearSelection(
                                MainPageNavigationState.ToMusicListDetail(
                                    MusicListDetailId.Month(month),
                                )
                            )
                        },
                    )
                )

                ElementEnum.FOLDERS -> add(
                    allMusicFoldersTab(
                        state = allMusicFoldersState,
                        multiSelectionState = multiSelectionState,
                        navigateToFolder = { folderPath ->
                            navigateAndClearSelection(
                                MainPageNavigationState.ToMusicListDetail(
                                    MusicListDetailId.Folder(folderPath)
                                )
                            )
                        },
                        toggleFolderSelection = ::toggleElementInSelection,
                        showSoulMixDialog = ::showSoulMixDialog,
                        onSoulMixClicked = ::onSoulMixClicked
                    )
                )
            }
        }
    }

    private fun navigateAndClearSelection(state: MainPageNavigationState) {
        _navigationState.value = state
        multiSelectionManager.clearMultiSelection()
    }

    fun toSettings() {
        navigateAndClearSelection(
            MainPageNavigationState.ToSettings
        )
    }

    fun openSearch() {
        navigateAndClearSelection(
            MainPageNavigationState.ToSearch
        )
    }

    fun onMusicClicked(music: Music) {
        coroutineScope.launch {
            // TODO OPTIMIZATION: find a way to not directly fetch all songs
            playbackManager.setCurrentPlaylistAndMusic(
                music = music,
                musicList = commonMusicUseCase.getAllSorted(),
                isMainPlaylist = true,
                playlistId = null,
            )
            playerViewManager.animateToInitialPosition()
        }
    }

    fun onPlayAll() {
        coroutineScope.launch {
            // TODO OPTIMIZATION: find a way to not directly fetch all songs
            val hasBeenSetup = playbackManager.playShuffle(
                musicList = commonMusicUseCase.getAllSorted(),
                playlistId = null,
                isMain = true,
            ).getOrNull()
            if (hasBeenSetup == true) {
                playerViewManager.animateToInitialPosition()
            }
        }
    }

    fun onSoulMixClicked() {
        viewModelScope.launch {
            val hasBeenSetup = playbackManager.playSoulMix().getOrNull()
            if (hasBeenSetup == true) {
                playerViewManager.animateToInitialPosition()
            }
        }
    }

    fun onSearch(search: String) {
        _search.value = search
    }

    fun showMusicBottomSheet(musicIds: List<Uuid>) {
        _navigationState.value = MainPageNavigationState.ToMusicBottomSheet(musicIds = musicIds)
    }

    fun showPlaylistBottomSheet(playlistIds: List<Uuid>) {
        _navigationState.value = MainPageNavigationState.ToPlaylistBottomSheet(
            playlistIds = playlistIds,
        )
    }

    fun showCollectionBottomSheet(collectionIds: List<Uuid>) {
        _navigationState.value = MainPageNavigationState.ToCollectionBottomSheet(
            collectionIds = collectionIds,
        )
    }

    fun showArtistBottomSheet(artistIds: List<Uuid>) {
        _navigationState.value = MainPageNavigationState.ToArtistBottomSheet(
            artistIds = artistIds,
        )
    }

    fun showAlbumBottomSheet(albumIds: List<Uuid>) {
        _navigationState.value = MainPageNavigationState.ToAlbumBottomSheet(
            albumIds = albumIds,
        )
    }

    fun clearMultiSelection() {
        multiSelectionManager.clearMultiSelection()
    }

    fun toggleElementInSelection(
        id: String,
        mode: SelectionMode,
    ) {
        multiSelectionManager.toggleElementInSelection(
            id = id,
            mode = mode,
        )
    }
}
