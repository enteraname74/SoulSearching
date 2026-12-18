package com.github.enteraname74.soulsearching.feature.settings.cloud.sharedlist

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewModelScope
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.cancel
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.delete
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_delete_filled
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.shared_list_delete_text
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.shared_list_delete_title
import com.github.enteraname74.soulsearching.coreui.dialog.SoulAlertDialog
import com.github.enteraname74.soulsearching.coreui.dialog.SoulDialog
import com.github.enteraname74.soulsearching.coreui.feedbackmanager.FeedbackPopUpManager
import com.github.enteraname74.soulsearching.coreui.image.SoulIcon
import com.github.enteraname74.soulsearching.coreui.loading.LoadingManager
import com.github.enteraname74.soulsearching.coreui.strings.SoulTexts
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.domain.model.SoulResult
import com.github.enteraname74.soulsearching.domain.repository.PlayerRepository
import com.github.enteraname74.soulsearching.domain.usecase.player.JoinSharedPlayedListUseCase
import com.github.enteraname74.soulsearching.domain.utils.DateUiUtils
import com.github.enteraname74.soulsearching.viewholder.SoulViewModelHolder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.uuid.Uuid

class SettingsCloudSharedListViewHolder(
    private val playerRepository: PlayerRepository,
    private val loadingManager: LoadingManager,
    private val feedbackPopUpManager: FeedbackPopUpManager,
    private val joinSharedPlayedListUseCase: JoinSharedPlayedListUseCase,
) : SoulViewModelHolder<
    SettingsCloudSharedListNavScope,
    SettingsCloudSharedListState,
    >() {

    init {
        fetchData()

        viewModelScope.launch {
            playerRepository
                .observeAllSharedPlayedListPreview()
                .collectLatest { previews ->
                    updateState {
                        copy(
                            previews = previews.map { preview ->
                                UiListPreview(
                                    id = preview.id,
                                    date = DateUiUtils.formatToReadableDateTime(preview.createdAtMillis).toTextSpec(),
                                    allUsers = SoulTexts.sharedListPreviewUsers(preview),
                                    connectedUsers = SoulTexts.sharedListPreviewConnectedUsers(preview),
                                    onDelete = { showDeleteDialog(preview.id) }.takeIf { preview.isOwner },
                                    onJoin = { join(preview.code) }
                                )
                            }
                        )
                    }
                }
        }
    }

    private fun fetchData() {
        viewModelScope.launch {
            feedbackPopUpManager.showErrorIfAny(playerRepository.fetchUserListWhereIsIn())
        }
    }

    private fun join(code: String) {
        loadingManager.withLoadingOnScope(viewModelScope) {
            when (val result = joinSharedPlayedListUseCase(code = code)) {
                is SoulResult.Error -> feedbackPopUpManager.showErrorIfAny(result)
                is SoulResult.Success -> fetchData()
            }
        }
    }

    private fun showDeleteDialog(listId: Uuid) {
        updateState {
            copy(
                dialog = object : SoulDialog {
                    @Composable
                    override fun Dialog() {
                        SoulAlertDialog(
                            confirmAction = { deleteList(listId) },
                            dismissAction = { updateState { copy(dialog = null) } },
                            confirmText = CoreRes.string.delete.toTextSpec(),
                            dismissText = CoreRes.string.cancel.toTextSpec(),
                            title = CoreRes.string.shared_list_delete_title.toTextSpec(),
                            text = CoreRes.string.shared_list_delete_text.toTextSpec(),
                            icon = {
                                SoulIcon(
                                    icon = CoreRes.drawable.ic_delete_filled,
                                    contentDescription = stringResource(CoreRes.string.delete),
                                )
                            }
                        )
                    }
                }
            )
        }
    }

    private fun deleteList(listId: Uuid) {
        loadingManager.withLoadingOnScope(viewModelScope) {
            feedbackPopUpManager.showErrorIfAny(playerRepository.deleteSharedListAndSync(listId = listId))
            updateState { copy(dialog = null) }
        }
    }

    override fun getInitialState(): SettingsCloudSharedListState =
        SettingsCloudSharedListState(
            previews = emptyList(),
            dialog = null,
            navigateBack = { navigate { navigateBack() } },
            toJoin = { navigate { toJoin() } }
        )

    @Composable
    override fun Content(
        state: SettingsCloudSharedListState
    ) {
        SettingsCloudSharedListScreen(
            state = state,
        )
    }
}
