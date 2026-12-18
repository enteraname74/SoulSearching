package com.github.enteraname74.soulsearching.feature.settings.cloud.user

import com.github.enteraname74.soulsearching.domain.model.user.User

data class SettingsCloudUserState(
    val user: User?,
    val navigateBack: () -> Unit,
    val disconnect: () -> Unit,
    val toCode: () -> Unit,
    val toUserData: () -> Unit,
)
