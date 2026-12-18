package com.github.enteraname74.soulsearching.feature.settings.cloud

import com.github.enteraname74.soulsearching.domain.model.user.User

data class SettingsCloudState(
    val user: User?,
    val hasUrl: Boolean?,
    val onUserClick: () -> Unit,
    val toSettings: () -> Unit,
    val toSync: () -> Unit,
    val toSharedList: () -> Unit,
    val toExplanations: () -> Unit,
    val toUsers: () -> Unit,
    val navigateBack: () -> Unit,
) {
    val connectedFeaturesEnabled: Boolean = user != null
}
