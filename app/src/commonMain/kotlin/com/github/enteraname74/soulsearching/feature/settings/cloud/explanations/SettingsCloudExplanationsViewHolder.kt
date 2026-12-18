package com.github.enteraname74.soulsearching.feature.settings.cloud.explanations

import androidx.compose.runtime.Composable
import com.github.enteraname74.soulsearching.viewholder.SoulViewModelHolder

class SettingsCloudExplanationsViewHolder : SoulViewModelHolder<
    SettingsCloudExplanationsNavScope,
    SettingsCloudExplanationsState>() {
    override fun getInitialState(): SettingsCloudExplanationsState = SettingsCloudExplanationsState

    @Composable
    override fun Content(
        state: SettingsCloudExplanationsState
    ) {
        SettingsCloudExplanationsScreen()
    }

}
