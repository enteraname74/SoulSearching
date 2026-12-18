package com.github.enteraname74.soulsearching.navigation.overlay

import androidx.compose.runtime.Composable

interface OverlayAdaptiveState {
    val content: @Composable () -> Unit
}