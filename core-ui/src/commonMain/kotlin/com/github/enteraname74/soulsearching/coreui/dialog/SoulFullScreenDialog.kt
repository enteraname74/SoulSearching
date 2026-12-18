package com.github.enteraname74.soulsearching.coreui.dialog

import androidx.compose.runtime.Composable

/**
 * A transparent dialog covering the whole window, without any scrim or enter/exit animation.
 *
 * Being a dialog, it is drawn above every element of the main window and above dialogs that were
 * opened before it. The [content] is responsible for drawing its own scrim and animations.
 */
@Composable
expect fun SoulFullScreenDialog(
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit,
)
