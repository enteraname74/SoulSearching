package com.github.enteraname74.soulsearching.coreui.topbar

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.strings.SoulTextSpec
import com.github.enteraname74.soulsearching.coreui.utils.WindowSize
import com.github.enteraname74.soulsearching.coreui.utils.rememberWindowHeightDp
import com.github.enteraname74.soulsearching.coreui.utils.rememberWindowSize

@Composable
fun SoulAdaptiveTopBar(
    title: SoulTextSpec?,
    leftAction: SoulTopBarAction?,
    modifier: Modifier = Modifier,
    showTitle: Boolean = true,
    withStatusBarPadding: Boolean = true,
    rightAction: SoulTopBarAction? = null,
    subTitle: SoulTextSpec? = null,
    description: SoulTextSpec? = null,
    colors: SoulTopBarColors = SoulTopBarDefaults.primary(),
    bigOnWindowSize: WindowSize = WindowSize.Medium,
    bigTopBarPadding: PaddingValues = PaddingValues(
        top = UiConstants.Spacing.medium,
        start = 13.dp,
        end = 13.dp,
    ),
) {
    /**
     * Only show bit top bar when we pass the threshold of window width and a minimum height
     */
    if (rememberWindowSize().maxValue >= bigOnWindowSize.maxValue && rememberWindowHeightDp() >= 500.dp) {
        SoulBigTopBar(
            title = title,
            leftAction = leftAction,
            modifier = modifier,
            withStatusBarPadding = withStatusBarPadding,
            rightAction = rightAction,
            subTitle = subTitle,
            description = description,
            colors = colors,
            paddingValues = bigTopBarPadding,
        )
    } else {
        SoulTopBar(
            modifier = modifier,
            title = title,
            showTitle = showTitle,
            leftAction = leftAction,
            rightAction = rightAction,
            withStatusBarPadding = withStatusBarPadding,
            colors = colors
        )
    }
}