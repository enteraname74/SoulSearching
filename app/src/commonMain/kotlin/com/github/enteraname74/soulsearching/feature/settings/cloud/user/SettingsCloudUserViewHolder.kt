package com.github.enteraname74.soulsearching.feature.settings.cloud.user

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewModelScope
import com.github.enteraname74.soulsearching.coreui.feedbackmanager.FeedbackPopUpManager
import com.github.enteraname74.soulsearching.coreui.loading.LoadingManager
import com.github.enteraname74.soulsearching.domain.model.SoulResult
import com.github.enteraname74.soulsearching.domain.usecase.user.CommonUserUseCase
import com.github.enteraname74.soulsearching.domain.usecase.user.LogoutFromCloudUseCase
import com.github.enteraname74.soulsearching.viewholder.SoulViewModelHolder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SettingsCloudUserViewHolder(
    private val commonUserUseCase: CommonUserUseCase,
    private val logoutFromCloudUseCase: LogoutFromCloudUseCase,
    private val loadingManager: LoadingManager,
    private val feedbackPopUpManager: FeedbackPopUpManager,
) :
    SoulViewModelHolder<
        SettingsCloudUserNavScope,
        SettingsCloudUserState,
        >() {
    init {
        viewModelScope.launch {
            commonUserUseCase
                .observeUser()
                .collectLatest { user ->
                    updateState { copy(user = user) }
                }
        }
    }

    private fun disconnect() {
        loadingManager.withLoadingOnScope(viewModelScope) {
            when (val result = logoutFromCloudUseCase()) {
                is SoulResult.Error -> feedbackPopUpManager.showErrorIfAny(result)
                is SoulResult.Success -> navigate { navigateBack() }
            }
        }
    }

    override fun getInitialState(): SettingsCloudUserState =
        SettingsCloudUserState(
            user = null,
            navigateBack = { navigate { navigateBack() } },
            disconnect = ::disconnect,
            toCode = { navigate { toCode() } },
            toUserData = { navigate { toUserData() } },
        )

    @Composable
    override fun Content(
        state: SettingsCloudUserState
    ) {
        SettingsCloudUserScreen(
            state = state,
        )
    }
}
