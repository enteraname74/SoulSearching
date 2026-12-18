package com.github.enteraname74.soulsearching.feature.player.domain.model

import com.github.enteraname74.soulsearching.domain.model.settings.PlayerViewLaunchInitialPosition
import com.github.enteraname74.soulsearching.domain.model.types.BottomSheetStates
import com.github.enteraname74.soulsearching.domain.repository.SettingsRepository
import com.github.enteraname74.soulsearching.feature.swipeableview.SwipeableViewManager
import kotlinx.coroutines.flow.firstOrNull

/**
 * Manages the view of the player draggable view.
 */
class PlayerViewManager(
    private val settingsRepository: SettingsRepository,
) : SwipeableViewManager() {
    suspend fun animateToInitialPosition(
        onExpanded: (() -> Unit)? = null,
    ) {
        val initialPosition = settingsRepository.observePlayer().firstOrNull()?.launchInitialPosition
        val bottomSheetStates = when (initialPosition) {
            PlayerViewLaunchInitialPosition.Expanded, null -> BottomSheetStates.EXPANDED
            PlayerViewLaunchInitialPosition.Minimised -> BottomSheetStates.MINIMISED
        }
        animateTo(
            newState = bottomSheetStates,
            onExpanded = onExpanded,
        )
    }
}
