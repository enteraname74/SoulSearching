package com.github.enteraname74.soulsearching.composables.bottomsheets.music.addtoplaylist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.enteraname74.soulsearching.composables.dialog.CreatePlaylistDialog
import com.github.enteraname74.soulsearching.coreui.dialog.SoulDialog
import com.github.enteraname74.soulsearching.coreui.loading.LoadingManager
import com.github.enteraname74.soulsearching.domain.model.MusicPlaylist
import com.github.enteraname74.soulsearching.domain.model.Playlist
import com.github.enteraname74.soulsearching.domain.usecase.musicplaylist.CommonMusicPlaylistUseCase
import com.github.enteraname74.soulsearching.domain.usecase.playlist.CommonPlaylistUseCase
import com.github.enteraname74.soulsearching.domain.util.DateUtils
import com.github.enteraname74.soulsearching.feature.multiselection.MultiSelectionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

class AddToPlaylistBottomSheetViewModel(
    private val commonPlaylistUseCase: CommonPlaylistUseCase,
    private val commonMusicPlaylistUseCase: CommonMusicPlaylistUseCase,
    private val loadingManager: LoadingManager,
    private val params: AddToPlaylistBottomSheetDestination,
    private val navScope: AddToPlaylistBottomSheetNavScope,
    private val multiSelectionManager: MultiSelectionManager,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _dialogState: MutableStateFlow<SoulDialog?> = MutableStateFlow(null)
    val dialogState: StateFlow<SoulDialog?> = _dialogState.asStateFlow()

    private val selectedPlaylistIds: MutableStateFlow<Set<Uuid>> = MutableStateFlow(emptySet())

    private val playlistsHolder: Flow<List<AddToPlaylistBottomSheetState.PlaylistHolder>> =
        commonPlaylistUseCase.getAllWithMusics().map { playlist ->
            if (params.selectedMusicIds.size == 1) {
                playlist.map {
                    AddToPlaylistBottomSheetState.PlaylistHolder(
                        playlistWithMusics = it,
                        /*
                        If we have only one music,
                        we will show an indication if a playlist already has the song.
                         */
                        musicAlreadyAdded = it.musics.any { music -> music.musicId == params.selectedMusicIds.first() },
                    )
                }
            } else {
                playlist.map {
                    AddToPlaylistBottomSheetState.PlaylistHolder(
                        playlistWithMusics = it,
                        // Visually false when we selected multiple songs
                        musicAlreadyAdded = false,
                    )
                }
            }
        }

    val state: StateFlow<AddToPlaylistBottomSheetState> = combine(
        _dialogState,
        selectedPlaylistIds,
        playlistsHolder,
    ) { dialogState, selectedPlaylistIds, playlistsHolder ->
        AddToPlaylistBottomSheetState(
            dialogState = dialogState,
            selectedPlaylistIds = selectedPlaylistIds,
            playlistsHolder = playlistsHolder,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AddToPlaylistBottomSheetState()
    )

    init {
        val hasLoadedInitialState: Boolean = savedStateHandle.get<Boolean>(InitSelectedPlaylistKey) == true
        if (!hasLoadedInitialState) {
            viewModelScope.launch {
                val initialState = playlistsHolder.first()
                selectedPlaylistIds.value = initialState
                    .filter { it.musicAlreadyAdded }
                    .map { it.playlistWithMusics.playlist.playlistId }
                    .toSet()
                savedStateHandle[InitSelectedPlaylistKey] = true
            }
        }
    }

    fun showCreatePlaylistDialog() {
        _dialogState.value = CreatePlaylistDialog(
            onDismiss = { _dialogState.value = null },
            onConfirm = { playlistName ->
                viewModelScope.launch {
                    loadingManager.withLoading {
                        if (playlistName.isNotBlank()) {
                            val addedDate = DateUtils.nowInstant()
                            val newPlaylist = Playlist(
                                name = playlistName.trim(),
                                addedDate = addedDate,
                                userUpdatedAt = addedDate,
                            )
                            commonPlaylistUseCase.upsert(playlist = newPlaylist)
                            addMusicsToPlaylist(
                                playlistIds = listOf(newPlaylist.playlistId),
                            )
                        }
                    }
                    _dialogState.value = null
                    multiSelectionManager.clearMultiSelection()
                    navScope.onSave()
                }
            }
        )
    }

    private suspend fun addMusicsToPlaylist(
        playlistIds: List<Uuid>
    ) {
        params.selectedMusicIds.forEach { musicId ->
            commonMusicPlaylistUseCase.upsertAll(
                musicPlaylists = playlistIds.map {
                    MusicPlaylist(
                        musicId = musicId,
                        playlistId = it,
                    )
                }
            )
        }
    }

    private suspend fun setMusicPlaylists() {
        commonMusicPlaylistUseCase.setAll(
            musicId = params.selectedMusicIds.first(),
            musicPlaylists = selectedPlaylistIds.value.toList().map {
                MusicPlaylist(
                    musicId = params.selectedMusicIds.first(),
                    playlistId = it,
                )
            }
        )
    }

    fun toggleSelection(playlistId: Uuid) {
        selectedPlaylistIds.value = if (selectedPlaylistIds.value.contains(playlistId)) {
            selectedPlaylistIds.value - playlistId
        } else {
            selectedPlaylistIds.value + playlistId
        }
    }

    fun confirm() {
        viewModelScope.launch {
            loadingManager.withLoading {
                if (params.selectedMusicIds.size == 1) {
                    setMusicPlaylists()
                } else {
                    addMusicsToPlaylist(selectedPlaylistIds.value.toList())
                }
            }
            multiSelectionManager.clearMultiSelection()
            navScope.onSave()
        }
    }

    fun navigateBack() {
        navScope.navigateBack()
    }

    private companion object {
        const val InitSelectedPlaylistKey: String = "InitSelectedPlaylistKey"
    }
}
