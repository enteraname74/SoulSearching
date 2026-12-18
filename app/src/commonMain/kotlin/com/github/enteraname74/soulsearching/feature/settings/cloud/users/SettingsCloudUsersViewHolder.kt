package com.github.enteraname74.soulsearching.feature.settings.cloud.users

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewModelScope
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.cancel
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.cloud_users_delete_dialog_text
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.cloud_users_delete_dialog_title
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.delete
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_delete_filled
import com.github.enteraname74.soulsearching.coreui.dialog.SoulAlertDialog
import com.github.enteraname74.soulsearching.coreui.dialog.SoulDialog
import com.github.enteraname74.soulsearching.coreui.feedbackmanager.FeedbackPopUpManager
import com.github.enteraname74.soulsearching.coreui.image.SoulIcon
import com.github.enteraname74.soulsearching.coreui.loading.LoadingManager
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.domain.usecase.user.CommonUserUseCase
import com.github.enteraname74.soulsearching.viewholder.SoulViewModelHolder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.uuid.Uuid

class SettingsCloudUsersViewHolder(
    private val commonUserUseCase: CommonUserUseCase,
    private val loadingManager: LoadingManager,
    private val feedbackPopUpManager: FeedbackPopUpManager,
) : SoulViewModelHolder<
    SettingsCloudUsersNavScope,
    SettingsCloudUsersState,
    >() {

    init {
        viewModelScope.launch {
            feedbackPopUpManager.showErrorIfAny(commonUserUseCase.fetchAll())
        }

        viewModelScope.launch {
            combine(
                commonUserUseCase.observeUser(),
                commonUserUseCase.observeAll(),
            ) { user, allUsers ->
                allUsers.map { simpleUser ->
                    UiSimpleUser(
                        id = simpleUser.id,
                        name = simpleUser.username,
                        onDelete = { showDeleteDialog(simpleUser.id) }.takeIf {
                            user?.isAdmin == true && user.id != simpleUser.id
                        }
                    )
                }
            }.collectLatest { uiUsers ->
                updateState {
                    copy(
                        users = uiUsers,
                    )
                }
            }
        }
    }

    private fun showDeleteDialog(userId: Uuid) {
        updateState {
            copy(
                dialog = object : SoulDialog {
                    @Composable
                    override fun Dialog() {
                        SoulAlertDialog(
                            confirmAction = { deleteUser(userId) },
                            dismissAction = { updateState { copy(dialog = null) } },
                            confirmText = CoreRes.string.delete.toTextSpec(),
                            dismissText = CoreRes.string.cancel.toTextSpec(),
                            title = CoreRes.string.cloud_users_delete_dialog_title.toTextSpec(),
                            text = CoreRes.string.cloud_users_delete_dialog_text.toTextSpec(),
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

    private fun deleteUser(userId: Uuid) {
        loadingManager.withLoadingOnScope(viewModelScope) {
            feedbackPopUpManager.showErrorIfAny(commonUserUseCase.delete(userId))
            updateState { copy(dialog = null) }
        }
    }

    override fun getInitialState(): SettingsCloudUsersState =
        SettingsCloudUsersState(
            users = emptyList(),
            dialog = null,
            navigateBack = { navigate { navigateBack() } },
        )

    @Composable
    override fun Content(
        state: SettingsCloudUsersState
    ) {
        SettingsCloudUsersScreen(
            state = state,
        )
    }
}
