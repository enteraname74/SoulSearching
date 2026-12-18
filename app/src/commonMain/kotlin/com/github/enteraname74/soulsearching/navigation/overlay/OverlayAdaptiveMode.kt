package com.github.enteraname74.soulsearching.navigation.overlay

import androidx.compose.runtime.Composable
import com.github.enteraname74.soulsearching.coreui.utils.WindowSize
import com.github.enteraname74.soulsearching.coreui.utils.isSmallHeight
import com.github.enteraname74.soulsearching.coreui.utils.rememberWindowSize

enum class OverlayAdaptiveMode {
    Dialog,
    Swipeable;

    companion object {
        @Composable
        fun current(): OverlayAdaptiveMode =
            if (rememberWindowSize() == WindowSize.Large && !isSmallHeight()) {
                Dialog
            } else {
                Swipeable
            }
    }
}