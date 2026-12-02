package com.github.enteraname74.soulsearching.feature.settings.personalisation.player.domain

import com.github.enteraname74.soulsearching.domain.model.settings.PlayerViewLaunchInitialPosition

data class SettingsPlayerPersonalisationState(
    val isPlayerSwipeEnabled: Boolean,
    val isRewindEnabled: Boolean,
    val isMinimisedSongProgressionShown: Boolean,
    val playerVolume: Float,
    val launchInitialPosition: PlayerViewLaunchInitialPosition,
    val greyOutPastSongs: Boolean,
)
