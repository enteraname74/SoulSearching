package com.github.enteraname74.soulsearching.feature.editableelement.modifyalbum.domain

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.enteraname74.soulsearching.coreui.bottomsheet.SoulBottomSheet
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.covers_of_the_album
import com.github.enteraname74.soulsearching.coreui.loading.LoadingManager
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.domain.model.AlbumWithMusics
import com.github.enteraname74.soulsearching.domain.usecase.album.CommonAlbumUseCase
import com.github.enteraname74.soulsearching.domain.usecase.artist.CommonArtistUseCase
import com.github.enteraname74.soulsearching.domain.usecase.cover.CommonCoverUseCase
import com.github.enteraname74.soulsearching.domain.util.WorkDispatcher
import com.github.enteraname74.soulsearching.feature.editableelement.composable.EditableElementCoversBottomSheet
import com.github.enteraname74.soulsearching.feature.editableelement.domain.CoverEditManager
import com.github.enteraname74.soulsearching.feature.editableelement.domain.CoverEditMode
import com.github.enteraname74.soulsearching.feature.editableelement.domain.CoverListState
import com.github.enteraname74.soulsearching.feature.editableelement.modifyalbum.domain.state.ModifyAlbumFormState
import com.github.enteraname74.soulsearching.feature.editableelement.modifyalbum.domain.state.ModifyAlbumNavigationState
import com.github.enteraname74.soulsearching.feature.editableelement.modifyalbum.domain.state.ModifyAlbumState
import com.github.enteraname74.soulsearching.feature.editableelement.modifyalbum.presentation.ModifyAlbumDestination
import com.github.enteraname74.soulsearching.features.filemanager.usecase.UpdateAlbumUseCase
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

class ModifyAlbumViewModel(
    private val commonAlbumUseCase: CommonAlbumUseCase,
    private val commonArtistUseCase: CommonArtistUseCase,
    private val commonCoverUseCase: CommonCoverUseCase,
    private val updateAlbumUseCase: UpdateAlbumUseCase,
    private val loadingManager: LoadingManager,
    private val workDispatcher: WorkDispatcher,
    private val coverEditManager: CoverEditManager,
    destination: ModifyAlbumDestination,
) : ViewModel() {
    private val albumId = destination.selectedAlbumId
    private val newCover: MutableStateFlow<ByteArray?> = MutableStateFlow(null)
    private val _navigationState: MutableStateFlow<ModifyAlbumNavigationState> = MutableStateFlow(
        ModifyAlbumNavigationState.Idle,
    )
    val navigationState: StateFlow<ModifyAlbumNavigationState> = _navigationState.asStateFlow()

    private val _bottomSheetState: MutableStateFlow<SoulBottomSheet?> = MutableStateFlow(null)
    val bottomSheetState: StateFlow<SoulBottomSheet?> = _bottomSheetState.asStateFlow()

    private val initialAlbum: Flow<AlbumWithMusics?> = commonAlbumUseCase.getAlbumWithMusics(albumId = albumId)

    val state: StateFlow<ModifyAlbumState> = combine(
        initialAlbum,
        newCover
    ) { initialAlbum, newCover ->
        when {
            initialAlbum == null -> ModifyAlbumState.Loading
            else -> ModifyAlbumState.Data(
                initialAlbum = initialAlbum,
                coverEditMode = CoverEditMode(
                    simple = CoverEditMode.Simple(
                        initialCover = initialAlbum.cover,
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
        initialValue = ModifyAlbumState.Loading,
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val formState: StateFlow<ModifyAlbumFormState> = initialAlbum.mapLatest { album ->
        if (album == null) {
            ModifyAlbumFormState.NoData
        } else {
            ModifyAlbumFormState.Data(
                initialAlbum = album,
                updateFoundAlbums = { commonAlbumUseCase.getAlbumsNameFromSearch(it) },
                updateFoundArtists = { commonArtistUseCase.getArtistsNameFromSearch(it) },
                workDispatcher = workDispatcher,
            )
        }
    }.stateIn(
        scope = viewModelScope.plus(workDispatcher.dispatcher),
        started = SharingStarted.Eagerly,
        initialValue = ModifyAlbumFormState.NoData,
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    private val albumCovers: StateFlow<CoverListState> = state.mapLatest { state ->
        when (state) {
            is ModifyAlbumState.Data -> CoverListState.Data(
                covers = commonCoverUseCase.getAllUniqueCover(
                    covers = state.initialAlbum.musics.map { it.cover }
                )
            )

            ModifyAlbumState.Loading -> CoverListState.Loading
        }
    }.stateIn(
        scope = viewModelScope.plus(workDispatcher.dispatcher),
        started = SharingStarted.Eagerly,
        initialValue = CoverListState.Loading,
    )

    /**
     * Set the new cover name to show to the user.
     */
    private fun setNewCover(imageFile: PlatformFile) {
        viewModelScope.launch {
            newCover.value = imageFile.readBytes()
        }
    }

    fun consumeNavigation() {
        _navigationState.value = ModifyAlbumNavigationState.Idle
    }

    fun showCoversBottomSheet() {
        _bottomSheetState.value = EditableElementCoversBottomSheet(
            title = CoreRes.string.covers_of_the_album.toTextSpec(),
            coverStateFlow = albumCovers,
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
     * Update the information of the selected album.
     */
    fun updateAlbum() {
        CoroutineScope(workDispatcher.dispatcher).launch {
            val state = (state.value as? ModifyAlbumState.Data)?.takeIf { it.coverEditMode.isValid() } ?: return@launch
            val form = (formState.value as? ModifyAlbumFormState.Data)?.takeIf { it.isFormValid() } ?: return@launch

            loadingManager.withLoading {
                val initialAlbum = state.initialAlbum.album
                val newName = form.getAlbumName()
                val newArtistName = form.getArtistName()
                val newCover = coverEditManager.getSimpleCover(state.coverEditMode.simple)

                // The edit state starts from the displayed cover (AlbumWithMusics.cover), which can be
                // derived from the songs, so the comparison must be made against it, not the stored one.
                val isCoverUnchanged = newCover == state.initialAlbum.cover
                val isAlbumUnchanged = isCoverUnchanged &&
                    newName == initialAlbum.albumName &&
                    newArtistName == initialAlbum.artist.artistName
                if (isAlbumUnchanged) return@withLoading

                // We update the information of the album.
                updateAlbumUseCase(
                    updateInformation = UpdateAlbumUseCase.UpdateInformation(
                        legacyAlbum = initialAlbum,
                        newName = newName,
                        newArtistName = newArtistName,
                        newCover = if (isCoverUnchanged) initialAlbum.cover else newCover,
                    )
                )
            }

            _navigationState.value = ModifyAlbumNavigationState.Back
        }
    }

    fun navigateBack() {
        _navigationState.value = ModifyAlbumNavigationState.Back
    }
}
