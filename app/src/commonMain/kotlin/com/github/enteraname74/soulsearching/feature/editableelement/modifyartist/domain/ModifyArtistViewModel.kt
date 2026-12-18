package com.github.enteraname74.soulsearching.feature.editableelement.modifyartist.domain

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.enteraname74.soulsearching.coreui.bottomsheet.SoulBottomSheet
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.covers_of_the_artist
import com.github.enteraname74.soulsearching.coreui.loading.LoadingManager
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.domain.model.ArtistWithMusics
import com.github.enteraname74.soulsearching.domain.usecase.artist.CommonArtistUseCase
import com.github.enteraname74.soulsearching.domain.usecase.cover.CommonCoverUseCase
import com.github.enteraname74.soulsearching.domain.util.DateUtils
import com.github.enteraname74.soulsearching.domain.util.WorkDispatcher
import com.github.enteraname74.soulsearching.feature.editableelement.composable.EditableElementCoversBottomSheet
import com.github.enteraname74.soulsearching.feature.editableelement.domain.CoverEditManager
import com.github.enteraname74.soulsearching.feature.editableelement.domain.CoverEditMode
import com.github.enteraname74.soulsearching.feature.editableelement.domain.CoverListState
import com.github.enteraname74.soulsearching.feature.editableelement.modifyartist.domain.state.ModifyArtistFormState
import com.github.enteraname74.soulsearching.feature.editableelement.modifyartist.domain.state.ModifyArtistNavigationState
import com.github.enteraname74.soulsearching.feature.editableelement.modifyartist.domain.state.ModifyArtistState
import com.github.enteraname74.soulsearching.feature.editableelement.modifyartist.presentation.ModifyArtistDestination
import com.github.enteraname74.soulsearching.features.filemanager.usecase.UpdateArtistUseCase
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
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlin.uuid.Uuid

class ModifyArtistViewModel(
    private val commonArtistUseCase: CommonArtistUseCase,
    private val commonCoverUseCase: CommonCoverUseCase,
    private val updateArtistUseCase: UpdateArtistUseCase,
    private val loadingManager: LoadingManager,
    private val workDispatcher: WorkDispatcher,
    private val coverEditManager: CoverEditManager,
    destination: ModifyArtistDestination,
) : ViewModel() {
    private val artistId: Uuid = destination.selectedArtistId
    private val newCover: MutableStateFlow<ByteArray?> = MutableStateFlow(null)
    private val _navigationState: MutableStateFlow<ModifyArtistNavigationState> = MutableStateFlow(
        ModifyArtistNavigationState.Idle,
    )
    val navigationState: StateFlow<ModifyArtistNavigationState> = _navigationState.asStateFlow()

    private val _bottomSheetState: MutableStateFlow<SoulBottomSheet?> = MutableStateFlow(null)
    val bottomSheetState: StateFlow<SoulBottomSheet?> = _bottomSheetState.asStateFlow()

    private val initialArtist: Flow<ArtistWithMusics?> = commonArtistUseCase
        .getArtistWithMusic(artistId = artistId)

    val state: StateFlow<ModifyArtistState> = combine(
        initialArtist,
        newCover
    ) { initialArtist, newCover ->
        when {
            initialArtist == null -> ModifyArtistState.Loading
            else -> ModifyArtistState.Data(
                initialArtist = initialArtist,
                coverEditMode = CoverEditMode(
                    simple = CoverEditMode.Simple(
                        initialCover = initialArtist.cover,
                        newCover = newCover
                    ),
                    grid = null,
                    selectedType = CoverEditMode.Type.Simple,
                ),
            )
        }
    }.stateIn(
        scope = viewModelScope.plus(workDispatcher.dispatcher),
        started = SharingStarted.Eagerly,
        initialValue = ModifyArtistState.Loading,
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val formState: StateFlow<ModifyArtistFormState> = initialArtist.mapLatest { artistWithMusics ->
        if (artistWithMusics == null) {
            ModifyArtistFormState.NoData
        } else {
            ModifyArtistFormState.Data(
                initialArtist = artistWithMusics.artist,
                updateFoundArtists = { commonArtistUseCase.getArtistsNameFromSearch(it) },
                workDispatcher = workDispatcher,
            )
        }
    }.stateIn(
        scope = viewModelScope.plus(workDispatcher.dispatcher),
        started = SharingStarted.Eagerly,
        initialValue = ModifyArtistFormState.NoData,
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    private val artistAllMusicCovers: StateFlow<CoverListState> = state.mapLatest { state ->
        when (state) {
            is ModifyArtistState.Data -> CoverListState.Data(
                covers = commonCoverUseCase.getAllUniqueCover(
                    covers = state.initialArtist.musics.map { it.cover }
                )
            )

            ModifyArtistState.Loading -> CoverListState.Loading
        }
    }.stateIn(
        scope = viewModelScope.plus(workDispatcher.dispatcher),
        started = SharingStarted.Eagerly,
        initialValue = CoverListState.Loading,
    )

    fun consumeNavigation() {
        _navigationState.value = ModifyArtistNavigationState.Idle
    }

    private fun setNewCover(imageFile: PlatformFile) {
        viewModelScope.launch {
            newCover.value = imageFile.readBytes()
        }
    }

    fun showCoversBottomSheet() {
        _bottomSheetState.value = EditableElementCoversBottomSheet(
            title = CoreRes.string.covers_of_the_artist.toTextSpec(),
            coverStateFlow = artistAllMusicCovers,
            onCoverSelected = { cover ->
                newCover.value = cover
            },
            onCoverFromStorageSelected = { imageFile ->
                setNewCover(imageFile = imageFile)
            },
            onClose = {
                _bottomSheetState.value = null
            }
        )
    }

    /**
     * Update the artist information.
     */
    fun updateArtist() {
        CoroutineScope(workDispatcher.dispatcher).launch {

            val state = (state.value as? ModifyArtistState.Data)?.takeIf { it.coverEditMode.isValid() } ?: return@launch
            val form = (formState.value as? ModifyArtistFormState.Data)?.takeIf { it.isFormValid() } ?: return@launch

            loadingManager.withLoading {
                val newCover = coverEditManager.getSimpleCover(state.coverEditMode.simple)

                // The edit state starts from the displayed cover (ArtistWithMusics.cover), which can be
                // derived from the songs, so the comparison must be made against it, not the stored one.
                val isCoverUnchanged = newCover == state.initialArtist.cover
                val isNameUnchanged = form.getArtistName() == state.initialArtist.artist.artistName
                if (isCoverUnchanged && isNameUnchanged) return@withLoading

                val newArtistInformation = state.initialArtist.copy(
                    artist = state.initialArtist.artist.copy(
                        cover = if (isCoverUnchanged) state.initialArtist.artist.cover else newCover,
                        artistName = form.getArtistName(),
                        userUpdatedAt = DateUtils.nowInstant(),
                    )
                )

                /*
                If the name changed, we need to do a whole update (album, songs,...).
                Else, a simple update of the cover should do the job.
                 */
                if (form.getArtistName() != state.initialArtist.artist.artistName) {
                    updateArtistUseCase(newArtistWithMusicsInformation = newArtistInformation)
                } else {
                    updateArtistUseCase.simpleUpsert(newArtistInformation.artist)
                }
            }

            _navigationState.value = ModifyArtistNavigationState.Back
        }
    }

    fun navigateBack() {
        _navigationState.value = ModifyArtistNavigationState.Back
    }
}
