package com.github.enteraname74.soulsearching.feature.settings.cloud.user.code

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewModelScope
import com.github.enteraname74.soulsearching.coreui.feedbackmanager.FeedbackPopUpManager
import com.github.enteraname74.soulsearching.coreui.loading.LoadingManager
import com.github.enteraname74.soulsearching.domain.model.user.UserInscriptionCode
import com.github.enteraname74.soulsearching.domain.repository.UserInscriptionCodeRepository
import com.github.enteraname74.soulsearching.viewholder.SoulViewModelHolder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SettingsCloudCodesViewHolder(
    private val userInscriptionCodeRepository: UserInscriptionCodeRepository,
    private val loadingManager: LoadingManager,
    private val feedbackPopUpManager: FeedbackPopUpManager,
) : SoulViewModelHolder<
    SettingsCloudCodesNavScope,
    SettingsCloudCodeState,
    >() {

    init {
        viewModelScope.launch {
            userInscriptionCodeRepository
                .observeAll()
                .collectLatest { codes ->
                    updateState { copy(codes = codes) }
                }
        }

        viewModelScope.launch {
            feedbackPopUpManager.showErrorIfAny(userInscriptionCodeRepository.fetchAll())
        }
    }

    private fun generateCode() {
        loadingManager.withLoadingOnScope(viewModelScope) {
            feedbackPopUpManager.showErrorIfAny(userInscriptionCodeRepository.generateCode())
        }
    }

    private fun deleteCode(code: UserInscriptionCode) {
        loadingManager.withLoadingOnScope(viewModelScope) {
            feedbackPopUpManager.showErrorIfAny(userInscriptionCodeRepository.deleteCode(code))
        }
    }

    override fun getInitialState(): SettingsCloudCodeState =
        SettingsCloudCodeState(
            codes = emptyList(),
            navigateBack = { navigate { navigateBack() } },
            generateCode = ::generateCode,
            deleteCode = ::deleteCode
        )

    @Composable
    override fun Content(state: SettingsCloudCodeState) {
        SettingsCloudCodesScreen(
            state = state,
        )
    }
}
