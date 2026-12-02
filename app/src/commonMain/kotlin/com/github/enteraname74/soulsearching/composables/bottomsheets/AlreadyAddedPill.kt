package com.github.enteraname74.soulsearching.composables.bottomsheets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.strings.SoulText
import com.github.enteraname74.soulsearching.coreui.strings.SoulTextSpec
import com.github.enteraname74.soulsearching.coreui.theme.color.SoulSearchingColorTheme

/**
 * Pill shown next to an element of a selection list (playlist, collection…)
 * to indicate that what we are adding is already in it.
 */
@Composable
internal fun AlreadyAddedPill(
    text: SoulTextSpec,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(
                color = SoulSearchingColorTheme.colorScheme.accent,
                shape = CircleShape,
            )
            .padding(
                vertical = UiConstants.Spacing.medium,
                horizontal = UiConstants.Spacing.mediumPlus,
            ),
        contentAlignment = Alignment.Center,
    ) {
        SoulText(
            text = text,
            style = UiConstants.Typography.body,
            color = SoulSearchingColorTheme.colorScheme.onAccent,
        )
    }
}
