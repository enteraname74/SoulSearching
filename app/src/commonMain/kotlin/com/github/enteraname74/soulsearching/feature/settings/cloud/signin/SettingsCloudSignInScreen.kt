package com.github.enteraname74.soulsearching.feature.settings.cloud.signin

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.button.SoulFilledButton
import com.github.enteraname74.soulsearching.coreui.button.SoulTextButton
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.cloud_connection
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.cloud_no_account
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.cloud_sign_in
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.feature.settings.presentation.composable.SettingPage

@Composable
fun SettingsCloudSignInScreen(
    state: SettingsCloudSignInState
) {
    val focusManager = LocalFocusManager.current

    SettingPage(
        modifier = Modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        focusManager.clearFocus()
                    }
                )
            },
        navigateBack = state.navigateBack,
        contentPadding = PaddingValues(all = UiConstants.Spacing.large),
        title = CoreRes.string.cloud_connection.toTextSpec(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            state.nameField.TextField(
                modifier = Modifier
                    .widthIn(max = UiConstants.Size.textFieldMaxWidth)
                    .fillMaxWidth(),
                focusManager = focusManager,
            )
        }
        item {
            state.passwordField.TextField(
                modifier = Modifier
                    .widthIn(max = UiConstants.Size.textFieldMaxWidth)
                    .fillMaxWidth(),
                focusManager = focusManager,
            )
        }
        item {
            SoulFilledButton(
                modifier = Modifier
                    .padding(
                        top = UiConstants.Spacing.mediumPlus,
                    ),
                text = CoreRes.string.cloud_sign_in.toTextSpec(),
                enabled = state.isValid(),
                onClick = {
                    focusManager.clearFocus()
                    state.signIn()
                },
            )
        }
        item {
            SoulTextButton(
                modifier = Modifier
                    .padding(
                        top = UiConstants.Spacing.medium,
                    ),
                text = CoreRes.string.cloud_no_account.toTextSpec(),
                onClick = {
                    focusManager.clearFocus()
                    state.toSignUp()
                },
            )
        }

    }
}
