package com.github.enteraname74.soulsearching.feature.editableelement.modifymusic.domain

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.enteraname74.soulsearching.coreui.bottomsheet.SoulBottomSheet
import com.github.enteraname74.soulsearching.coreui.loading.LoadingManager
import com.github.enteraname74.soulsearching.domain.model.Artist
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.domain.usecase.album.CommonAlbumUseCase
import com.github.enteraname74.soulsearching.domain.usecase.album.GetCorrespondingAlbumUseCase
import com.github.enteraname74.soulsearching.domain.usecase.artist.CommonArtistUseCase
import com.github.enteraname74.soulsearching.domain.usecase.cloud.HasValidCloudInformationUseCase
import com.github.enteraname74.soulsearching.domain.usecase.cover.CommonCoverUseCase
import com.github.enteraname74.soulsearching.domain.usecase.music.CommonMusicUseCase
import com.github.enteraname74.soulsearching.domain.util.DateUtils
import com.github.enteraname74.soulsearching.domain.util.WorkDispatcher
import com.github.enteraname74.soulsearching.ext.toByteArray
import com.github.enteraname74.soulsearching.feature.editableelement.domain.CoverEditManager
import com.github.enteraname74.soulsearching.feature.editableelement.domain.CoverEditMode
import com.github.enteraname74.soulsearching.feature.editableelement.domain.CoverListState
import com.github.enteraname74.soulsearching.feature.editableelement.modifymusic.domain.state.ModifyMusicFormState
import com.github.enteraname74.soulsearching.feature.editableelement.modifymusic.domain.state.ModifyMusicNavigationState
import com.github.enteraname74.soulsearching.feature.editableelement.modifymusic.domain.state.ModifyMusicState
import com.github.enteraname74.soulsearching.feature.editableelement.modifymusic.presentation.ModifyMusicDestination
import com.github.enteraname74.soulsearching.feature.editableelement.modifymusic.presentation.MusicCoversBottomSheet
import com.github.enteraname74.soulsearching.features.filemanager.cover.CachedCoverManager
import com.github.enteraname74.soulsearching.features.filemanager.cover.CoverFileManager
import com.github.enteraname74.soulsearching.features.filemanager.usecase.UpdateMusicUseCase
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import org.jetbrains.compose.resources.ExperimentalResourceApi
import kotlin.uuid.Uuid

class ModifyMusicViewModel(
    commonMusicUseCase: CommonMusicUseCase,
    private val commonAlbumUseCase: CommonAlbumUseCase,
    private val commonArtistUseCase: CommonArtistUseCase,
    getCorrespondingAlbumUseCase: GetCorrespondingAlbumUseCase,
    private val commonCoverUseCase: CommonCoverUseCase,
    private val updateMusicUseCase: UpdateMusicUseCase,
    private val loadingManager: LoadingManager,
    private val cachedCoverManager: CachedCoverManager,
    private val coverFileManager: CoverFileManager,
    private val workDispatcher: WorkDispatcher,
    private val coverEditManager: CoverEditManager,
    hasValidCloudInformationUseCase: HasValidCloudInformationUseCase,
    destination: ModifyMusicDestination,
) : ViewModel() {
    private val musicId: Uuid = destination.selectedMusicId
    private val deletedArtistIds: MutableStateFlow<List<Uuid>> = MutableStateFlow(emptyList())
    private val newCover: MutableStateFlow<ByteArray?> = MutableStateFlow(null)
    private val _navigationState: MutableStateFlow<ModifyMusicNavigationState> = MutableStateFlow(
        ModifyMusicNavigationState.Idle
    )
    val navigationState: StateFlow<ModifyMusicNavigationState> = _navigationState.asStateFlow()

    private val _bottomSheetState: MutableStateFlow<SoulBottomSheet?> = MutableStateFlow(null)
    val bottomSheetState: StateFlow<SoulBottomSheet?> = _bottomSheetState.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val initialMusic: Flow<Music?> = commonMusicUseCase.getFromId(musicId = musicId)

    val state: StateFlow<ModifyMusicState> = combine(
        initialMusic,
        newCover,
        hasValidCloudInformationUseCase(),
    ) { initialMusic, newCover, hasValidCloudInformation ->
        when {
            initialMusic == null -> ModifyMusicState.Loading
            else -> ModifyMusicState.Data(
                initialMusic = initialMusic,
                coverEditMode = CoverEditMode(
                    simple = CoverEditMode.Simple(
                        initialCover = initialMusic.cover,
                        newCover = newCover
                    ),
                    grid = null,
                    selectedType = CoverEditMode.Type.Simple,
                ),
                hasValidCloudInformation = hasValidCloudInformation,
            )
        }
    }.stateIn(
        scope = viewModelScope.plus(workDispatcher.dispatcher),
        started = SharingStarted.Eagerly,
        initialValue = ModifyMusicState.Loading,
    )

    private val savedData: HashMap<String, String> = hashMapOf()
    private var addedArtists: MutableStateFlow<List<Artist>> = MutableStateFlow(emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val formState: StateFlow<ModifyMusicFormState> = initialMusic.flatMapLatest { music ->
        if (music == null) {
            flowOf(ModifyMusicFormState.NoData)
        } else {
            addedArtists.flatMapLatest { addedArtists ->
                deletedArtistIds.mapLatest { ids ->
                    ModifyMusicFormState.Data(
                        initialMusic = music,
                        updateFoundAlbums = { commonAlbumUseCase.getAlbumsNameFromSearch(it) },
                        updateFoundArtists = { commonArtistUseCase.getArtistsNameFromSearch(it) },
                        artistsOfMusic = music.artists
                            .plus(addedArtists)
                            .filter { it.artistId !in ids },
                        onDeleteArtist = { artistId ->
                            deletedArtistIds.value = deletedArtistIds.value.plus(artistId)
                        },
                        savedData = savedData,
                        onFieldChange = { id, value ->
                            savedData[id] = value
                        },
                        workDispatcher = workDispatcher,
                    )
                }
            }
        }
    }.stateIn(
        scope = viewModelScope.plus(workDispatcher.dispatcher),
        started = SharingStarted.Eagerly,
        initialValue = ModifyMusicFormState.NoData,
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    private val coversOfAlbum: StateFlow<CoverListState> =
        getCorrespondingAlbumUseCase.withMusics(musicId = musicId).mapLatest { album ->
            CoverListState.Data(
                covers = album?.let { albumWithMusics ->
                    commonCoverUseCase.getAllUniqueCover(
                        covers = albumWithMusics.musics.map { it.cover }
                    )
                } ?: emptyList()
            )
        }.stateIn(
            scope = viewModelScope.plus(workDispatcher.dispatcher),
            started = SharingStarted.Eagerly,
            initialValue = CoverListState.Loading,
        )

    fun consumeNavigation() {
        _navigationState.value = ModifyMusicNavigationState.Idle
    }

    private fun setNewCoverFromStorage(imageFile: PlatformFile) {
        viewModelScope.launch {
            newCover.value = imageFile.readBytes()
        }
    }

    private fun setNewCoverFromPath(musicPath: String) {
        CoroutineScope(workDispatcher.dispatcher).launch {
            loadingManager.withLoading {
                val coverImage: ImageBitmap? =
                    cachedCoverManager.getCachedImage(musicPath)
                        ?: cachedCoverManager.fetchCoverOfMusicFile(musicPath)
                newCover.value = coverImage?.toByteArray()
            }
        }
    }

    private fun setNewCoverFromCoverId(coverId: Uuid) {
        CoroutineScope(workDispatcher.dispatcher).launch {
            loadingManager.withLoading {
                newCover.value = coverFileManager.getCoverData(coverId)
            }
        }
    }

    fun addArtistField() {
        val addedDate = DateUtils.nowInstant()
        addedArtists.value = addedArtists.value.plus(
            Artist(
                artistName = "",
                addedDate = addedDate,
                userUpdatedAt = addedDate,
            )
        )
    }

    fun showCoverBottomSheet() {
        (state.value as? ModifyMusicState.Data)?.let { dataState ->
            _bottomSheetState.value = MusicCoversBottomSheet(
                musicCover = dataState.initialMusic.cover,
                onMusicFileCoverSelected = ::setNewCoverFromPath,
                onFileCoverSelected = ::setNewCoverFromCoverId,
                onCoverFromStorageSelected = ::setNewCoverFromStorage,
                onClose = {
                    _bottomSheetState.value = null
                },
                albumCoversStateFlow = coversOfAlbum,
                onAlbumCoverSelected = { cover ->
                    newCover.value = cover
                }
            )
        }
    }

    /**
     * Update selected music information.
     */
    @OptIn(ExperimentalResourceApi::class)
    fun updateMusic() {
        CoroutineScope(workDispatcher.dispatcher).launch {

            val state = (state.value as? ModifyMusicState.Data) ?: return@launch
            val form = (formState.value as? ModifyMusicFormState.Data) ?: return@launch

            if (!form.isFormValid() || !state.coverEditMode.isValid()) return@launch

            if (
                isMusicUnchanged(
                    initialMusic = state.initialMusic,
                    dataState = state,
                    formState = form
                )
            ) {
                // Nothing to change, quit the screen
                _navigationState.value = ModifyMusicNavigationState.Back
                return@launch
            }

            loadingManager.startLoading()

            // We remove duplicate and we trim the inputs
            val cleanedNewArtistsName: List<String> = form.getArtistsName()
                .filter { it.isNotEmpty() }
                .distinct()

            updateMusicUseCase(
                updateInformation = UpdateMusicUseCase.UpdateInformation(
                    legacyMusic = state.initialMusic,
                    newName = form.getMusicName(),
                    newAlbumName = form.getAlbumName(),
                    newCover = coverEditManager.getSimpleCover(
                        simpleCoverEditMode = state.coverEditMode.simple,
                    ) ?: state.initialMusic.cover,
                    newAlbumPosition = form.getAlbumPosition(),
                    newAlbumArtistName = form.getAlbumArtist(),
                    newArtistsNames = cleanedNewArtistsName,
                )
            )

            loadingManager.stopLoading()

            _navigationState.value = ModifyMusicNavigationState.Back
        }
    }

    private fun isMusicUnchanged(
        initialMusic: Music,
        dataState: ModifyMusicState.Data,
        formState: ModifyMusicFormState.Data,
    ): Boolean =
        formState.getMusicName() == initialMusic.name &&
            formState.getAlbumName() == initialMusic.album.albumName &&
            formState.getAlbumPosition() == initialMusic.albumPosition &&
            formState.getAlbumArtist() == initialMusic.album.artist.artistName &&
            formState.getArtistsName() == initialMusic.artists.map { it.artistName } &&
            dataState.coverEditMode.simple != initialMusic.cover

    fun navigateBack() {
        _navigationState.value = ModifyMusicNavigationState.Back
    }
}
