package com.github.enteraname74.soulsearching.composables.bottomsheets.collection.add

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.enteraname74.soulsearching.composables.dialog.CreateCollectionDialog
import com.github.enteraname74.soulsearching.coreui.dialog.SoulDialog
import com.github.enteraname74.soulsearching.coreui.loading.LoadingManager
import com.github.enteraname74.soulsearching.domain.usecase.collection.CommonCollectionUseCase
import com.github.enteraname74.soulsearching.feature.multiselection.MultiSelectionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

class AddToCollectionBottomSheetViewModel(
    private val commonCollectionUseCase: CommonCollectionUseCase,
    private val loadingManager: LoadingManager,
    private val params: AddToCollectionBottomSheetDestination,
    private val navScope: AddToCollectionBottomSheetNavScope,
    private val multiSelectionManager: MultiSelectionManager,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val dialogState = MutableStateFlow<SoulDialog?>(null)
    private val selectedCollectionIds = MutableStateFlow<Set<Uuid>>(emptySet())

    /**
     * The single artist being edited, if the bottom sheet was opened for exactly one artist.
     */
    private val singleArtistId: Uuid? = params.artistIds.singleOrNull()?.takeIf { params.albumIds.isEmpty() }

    /**
     * The single album being edited, if the bottom sheet was opened for exactly one album.
     */
    private val singleAlbumId: Uuid? = params.albumIds.singleOrNull()?.takeIf { params.artistIds.isEmpty() }

    /*
    If we have only one element, we show an indication on the collections that already have it,
    and the user can remove it from them.
    With multiple elements, we can only add them.
     */
    private val alreadyContainingCollectionIds: Flow<List<Uuid>> = when {
        singleArtistId != null -> commonCollectionUseCase.getCollectionIdsContainingArtist(singleArtistId)
        singleAlbumId != null -> commonCollectionUseCase.getCollectionIdsContainingAlbum(singleAlbumId)
        else -> flowOf(emptyList())
    }

    private val collectionsHolder: Flow<List<AddToCollectionBottomSheetState.CollectionHolder>> = combine(
        commonCollectionUseCase.getAll(),
        alreadyContainingCollectionIds,
    ) { collections, containingIds ->
        val containingIdsSet = containingIds.toSet()
        collections.map { collection ->
            AddToCollectionBottomSheetState.CollectionHolder(
                collection = collection,
                elementAlreadyAdded = collection.id in containingIdsSet,
            )
        }
    }

    val state: StateFlow<AddToCollectionBottomSheetState> = combine(
        dialogState,
        selectedCollectionIds,
        collectionsHolder,
    ) { dialog, selectedIds, collectionsHolder ->
        AddToCollectionBottomSheetState(
            dialogState = dialog,
            selectedCollectionIds = selectedIds,
            collectionsHolder = collectionsHolder,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AddToCollectionBottomSheetState(),
    )

    init {
        val hasLoadedInitialState: Boolean = savedStateHandle.get<Boolean>(InitSelectedCollectionKey) == true
        if (!hasLoadedInitialState) {
            viewModelScope.launch {
                selectedCollectionIds.value = alreadyContainingCollectionIds.first().toSet()
                savedStateHandle[InitSelectedCollectionKey] = true
            }
        }
    }

    fun showCreateCollectionDialog() {
        dialogState.value = CreateCollectionDialog(
            onDismiss = { dialogState.value = null },
            onConfirm = { name ->
                viewModelScope.launch {
                    loadingManager.withLoading {
                        val collection = commonCollectionUseCase.create(name)
                        addToCollections(listOf(collection.collectionId))
                    }
                    finish()
                }
            },
        )
    }

    fun toggleSelection(collectionId: Uuid) {
        selectedCollectionIds.value = if (collectionId in selectedCollectionIds.value) {
            selectedCollectionIds.value - collectionId
        } else {
            selectedCollectionIds.value + collectionId
        }
    }

    fun confirm() {
        viewModelScope.launch {
            loadingManager.withLoading {
                val collectionIds = selectedCollectionIds.value.toList()
                when {
                    singleArtistId != null -> commonCollectionUseCase.setArtistCollections(
                        artistId = singleArtistId,
                        collectionIds = collectionIds,
                    )
                    singleAlbumId != null -> commonCollectionUseCase.setAlbumCollections(
                        albumId = singleAlbumId,
                        collectionIds = collectionIds,
                    )
                    else -> addToCollections(collectionIds)
                }
            }
            finish()
        }
    }

    private suspend fun addToCollections(collectionIds: List<Uuid>) {
        commonCollectionUseCase.addArtists(collectionIds, params.artistIds)
        commonCollectionUseCase.addAlbums(collectionIds, params.albumIds)
    }

    private fun finish() {
        dialogState.value = null
        multiSelectionManager.clearMultiSelection()
        navScope.onSave()
    }

    fun navigateBack() = navScope.navigateBack()

    private companion object {
        const val InitSelectedCollectionKey: String = "InitSelectedCollectionKey"
    }
}
