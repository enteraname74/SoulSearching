package com.github.enteraname74.soulsearching.feature.settings.statistics.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.paging.compose.collectAsLazyPagingItems
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.button.SoulButtonDefaults
import com.github.enteraname74.soulsearching.coreui.button.SoulIconButton
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.cancel
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_keyboard_arrow_down
import com.github.enteraname74.soulsearching.coreui.navigation.SoulBackHandler
import com.github.enteraname74.soulsearching.coreui.strings.SoulText
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.coreui.theme.color.SoulSearchingColorTheme
import com.github.enteraname74.soulsearching.domain.model.SoulPlatform
import com.github.enteraname74.soulsearching.domain.util.SoulPlatformUtils
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.composable.NoElementView
import com.github.enteraname74.soulsearching.feature.search.composable.LinearPreviewComposable
import com.github.enteraname74.soulsearching.feature.settings.statistics.model.ListStatistics
import com.github.enteraname74.soulsearching.navigation.overlay.OverlayAdaptiveMode
import kotlin.uuid.Uuid

@Composable
internal fun ListStatisticsOverlay(
    listStatistics: ListStatistics,
    close: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val list = listStatistics.list.collectAsLazyPagingItems()

    SoulBackHandler { close() }

    val overlayMode = OverlayAdaptiveMode.current()
    val isOnAndroidAndSwipeable = overlayMode == OverlayAdaptiveMode.Swipeable && SoulPlatformUtils.platform == SoulPlatform.Android

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .padding(
                    if (isOnAndroidAndSwipeable) {
                        PaddingValues(
                            horizontal = UiConstants.Spacing.medium,
                        )
                    } else if (overlayMode == OverlayAdaptiveMode.Swipeable) {
                        PaddingValues(
                            top = UiConstants.Spacing.medium,
                            start = UiConstants.Spacing.medium,
                            end = UiConstants.Spacing.medium,
                        )
                    } else {
                        PaddingValues(
                            top = UiConstants.Spacing.large,
                            start = UiConstants.Spacing.large,
                            end = UiConstants.Spacing.large,
                        )
                    },
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiConstants.Spacing.medium)
        ) {
            if (OverlayAdaptiveMode.current() == OverlayAdaptiveMode.Swipeable) {
                SoulIconButton(
                    icon = CoreRes.drawable.ic_keyboard_arrow_down,
                    contentDescription = CoreRes.string.cancel.toTextSpec().string,
                    onClick = close,
                    colors = SoulButtonDefaults.colors(
                        contentColor = SoulSearchingColorTheme.colorScheme.text,
                        containerColor = Color.Transparent
                    )
                )
            }
            SoulText(
                modifier = Modifier
                    .weight(1f),
                text = listStatistics.type.sectionTitle,
                color = SoulSearchingColorTheme.colorScheme.text,
                style = UiConstants.Typography.bodyTitle,
            )
        }
        LazyColumn {
            if (list.itemCount == 0) {
                item { NoElementView() }
            } else {
                items(
                    count = list.itemCount,
                    key = { list.peek(it)?.id ?: Uuid.random() },
                ) { index ->
                    list.peek(index)?.let {
                        LinearPreviewComposable(
                            title = it.title,
                            text = it.text,
                            cover = it.cover,
                            onClick = it.onClick,
                            onLongClick = null,
                            padding = PaddingValues(
                                vertical = UiConstants.Spacing.medium,
                                horizontal = UiConstants.Spacing.large,
                            )
                        )
                    }
                }
            }
        }
    }
}