package com.github.enteraname74.soulsearching.feature.settings.cloud

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewModelScope
import com.github.enteraname74.soulsearching.domain.usecase.cloud.CommonCloudPreferencesUseCase
import com.github.enteraname74.soulsearching.domain.usecase.user.CommonUserUseCase
import com.github.enteraname74.soulsearching.viewholder.SoulViewModelHolder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SettingsCloudViewHolder(
    private val commonCloudPreferencesUseCase: CommonCloudPreferencesUseCase,
    private val commonUserUseCase: CommonUserUseCase,
) :
    SoulViewModelHolder<SettingsCloudNavScope, SettingsCloudState>() {

    init {
        viewModelScope.launch {
            commonCloudPreferencesUseCase
                .observeUrl()
                .collectLatest {
                    updateState { copy(hasUrl = it != null) }
                }
        }

        viewModelScope.launch {
            commonUserUseCase
                .observeUser()
                .collectLatest {
                    updateState { copy(user = it) }
                }
        }
    }

    private fun onUserClick() {
        if (currentState.user == null) {
            navigate { toConnection() }
        } else {
            navigate { toUser() }
        }
    }

    override fun getInitialState(): SettingsCloudState =
        SettingsCloudState(
            user = null,
            hasUrl = null,
            onUserClick = ::onUserClick,
            toSettings = { navigate { toSettings() } },
            toSync = { navigate { toSync() } },
            toSharedList = { navigate { toSharedList() } },
            toExplanations = { navigate { toExplanations() } },
            toUsers = { navigate { toUsers() } },
            navigateBack = { navigate { navigateBack() } },
        )

    @Composable
    override fun Content(
        state: SettingsCloudState
    ) {
        SettingsCloudScreen(
            state = state,
        )
    }
}
