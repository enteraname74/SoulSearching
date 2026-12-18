package com.github.enteraname74.soulsearching.coreui.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal actual val MediumThreshold: Dp = 900.dp

@Composable
actual fun rememberWindowSize(): WindowSize {
    val density = LocalDensity.current
    val windowWidth: Dp = with(density) {
        LocalWindowInfo.current.containerSize.width.toDp()
    }

    return WindowSize.getCorrespondingWindowSize(windowWidth)
}

@Composable
actual fun rememberWindowHeight(): Float = LocalWindowInfo.current.containerSize.height.toFloat()

@Composable
actual fun rememberWindowWidth(): Float = LocalWindowInfo.current.containerSize.width.toFloat()

@Composable
actual fun rememberWindowWidthDp(): Dp = with(LocalDensity.current) {
    LocalWindowInfo.current.containerSize.width.toDp()
}

@Composable
actual fun rememberWindowHeightDp(): Dp = with(LocalDensity.current) {
    LocalWindowInfo.current.containerSize.height.toDp()
}
