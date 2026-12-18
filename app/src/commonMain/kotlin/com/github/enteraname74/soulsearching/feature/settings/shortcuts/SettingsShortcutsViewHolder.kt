package com.github.enteraname74.soulsearching.feature.settings.shortcuts

import androidx.compose.runtime.Composable
import com.github.enteraname74.soulsearching.viewholder.SoulViewModelHolder

class SettingsShortcutsViewHolder : SoulViewModelHolder<
    SettingsShortcutsNavScope,
    SettingsShortcutsState>() {

    override fun getInitialState(): SettingsShortcutsState =
        SettingsShortcutsState(
            navigateBack = { navigate { navigateBack() } },
        )

    @Composable
    override fun Content(
        state: SettingsShortcutsState,
    ) {
        SettingsShortcutsScreen(
            state = state,
        )
    }
}