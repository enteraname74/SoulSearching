package com.github.enteraname74.soulsearching.feature.settings.cloud.sharedlist.join

import com.github.enteraname74.soulsearching.coreui.textfield.SoulTextFieldHolder

data class SettingsCloudSharedListJoinState(
    val codeField: SoulTextFieldHolder,
    val navigateBack: () -> Unit,
    val join: () -> Unit,
)
