package com.github.enteraname74.soulsearching.feature.settings.cloud.user.code

import com.github.enteraname74.soulsearching.domain.model.user.UserInscriptionCode

data class SettingsCloudCodeState(
    val codes: List<UserInscriptionCode>,
    val navigateBack: () -> Unit,
    val generateCode: () -> Unit,
    val deleteCode: (UserInscriptionCode) -> Unit,
)
