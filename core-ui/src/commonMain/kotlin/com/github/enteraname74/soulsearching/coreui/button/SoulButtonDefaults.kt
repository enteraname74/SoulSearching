package com.github.enteraname74.soulsearching.coreui.button

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.theme.color.SoulSearchingColorTheme

object SoulButtonDefaults {
    val ROUND_SHAPE: Shape = RoundedCornerShape(percent = 50)
    val LIGHT_ROUND_SHAPE: Shape = RoundedCornerShape(percent = 10)

    @Composable
    fun contentPadding(
        vertical: Dp = UiConstants.Spacing.medium,
        horizontal: Dp = UiConstants.Spacing.veryLarge,
    ): PaddingValues = PaddingValues(
        vertical = vertical,
        horizontal = horizontal,
    )

    @Composable
    fun colors(
        contentColor: Color = SoulSearchingColorTheme.colorScheme.text,
        containerColor: Color = SoulSearchingColorTheme.colorScheme.surface,
    ): SoulButtonColors = SoulButtonColors(
        containerColor = containerColor,
        contentColor = contentColor,
    )

    @Composable
    fun primaryColors(
        contentColor: Color = SoulSearchingColorTheme.colorScheme.text,
        containerColor: Color = SoulSearchingColorTheme.colorScheme.background,
    ): SoulButtonColors = SoulButtonColors(
        contentColor = contentColor,
        containerColor = containerColor,
    )

    @Composable
    fun secondaryColors(
        contentColor: Color = SoulSearchingColorTheme.colorScheme.text,
        containerColor: Color = SoulSearchingColorTheme.colorScheme.surface,
    ): SoulButtonColors = SoulButtonColors(
        contentColor = contentColor,
        containerColor = containerColor,
    )

    @Composable
    fun surfaceHigh(): SoulButtonColors = SoulButtonColors(
        contentColor = SoulSearchingColorTheme.colorScheme.text,
        containerColor = SoulSearchingColorTheme.colorScheme.surfaceHigh,
    )

    @Composable
    fun accentColors(): SoulButtonColors = SoulButtonColors(
        contentColor = SoulSearchingColorTheme.colorScheme.onAccent,
        containerColor = SoulSearchingColorTheme.colorScheme.accent,
    )

    @Composable
    fun primaryTint(): SoulButtonColors = SoulButtonColors(
        contentColor = SoulSearchingColorTheme.colorScheme.text,
        containerColor = Color.Transparent,
    )

    @Composable
    fun dangerColors(): SoulButtonColors = SoulButtonColors(
        contentColor = SoulSearchingColorTheme.colorScheme.onDanger,
        containerColor = SoulSearchingColorTheme.colorScheme.danger,
    )
}

data class SoulButtonColors(
    val contentColor: Color,
    val containerColor: Color,
)
