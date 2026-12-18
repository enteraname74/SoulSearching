package com.github.enteraname74.soulsearching.feature.settings.cloud.sharedlist.join

import androidx.compose.runtime.Composable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.shared_list_code_label
import com.github.enteraname74.soulsearching.coreui.feedbackmanager.FeedbackPopUpManager
import com.github.enteraname74.soulsearching.coreui.loading.LoadingManager
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.coreui.textfield.SoulTextFieldHolderImpl
import com.github.enteraname74.soulsearching.domain.model.SoulResult
import com.github.enteraname74.soulsearching.domain.usecase.player.JoinSharedPlayedListUseCase
import com.github.enteraname74.soulsearching.viewholder.SoulViewModelHolder

class SettingsCloudSharedListJoinViewHolder(
    private val savedStateHandle: SavedStateHandle,
    private val joinSharedPlayedListUseCase: JoinSharedPlayedListUseCase,
    private val loadingManager: LoadingManager,
    private val feedbackPopUpManager: FeedbackPopUpManager,
) : SoulViewModelHolder<
    SettingsCloudSharedListJoinNavScope,
    SettingsCloudSharedListJoinState>() {
    private fun join() {
        loadingManager.withLoadingOnScope(viewModelScope) {
            when (val result = joinSharedPlayedListUseCase(code = currentState.codeField.value.trim())) {
                is SoulResult.Error -> feedbackPopUpManager.showErrorIfAny(result)
                is SoulResult.Success -> {
                    savedStateHandle[CODE_FIELD_ID] = ""
                    currentState.codeField.updateValue("")
                }
            }
        }
    }

    override fun getInitialState(): SettingsCloudSharedListJoinState =
        SettingsCloudSharedListJoinState(
            codeField = SoulTextFieldHolderImpl(
                id = CODE_FIELD_ID,
                isValid = { true },
                getLabel = { CoreRes.string.shared_list_code_label.toTextSpec() },
                getError = { null },
                onChange = {
                    savedStateHandle[CODE_FIELD_ID] = it
                },
                initialValue = savedStateHandle.get<String>(CODE_FIELD_ID).orEmpty()
            ),
            navigateBack = { navigate { navigateBack() } },
            join = ::join
        )

    @Composable
    override fun Content(
        state: SettingsCloudSharedListJoinState
    ) {
        SettingsCloudSharedListJoinScreen(
            state = state,
        )
    }

    private companion object {
        const val CODE_FIELD_ID = "CODE_FIELD_ID"
    }
}
