package com.github.enteraname74.soulsearching.feature.settings.cloud.sharedlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.button.SoulButtonColors
import com.github.enteraname74.soulsearching.coreui.button.SoulChoiceButtonData
import com.github.enteraname74.soulsearching.coreui.button.SoulChoiceIconButton
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.cloud_shared_list_join_title
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.cloud_shared_list_title
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.cloud_sharedlist_join_text
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.delete
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_groups_filled
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.join_shared_list_button
import com.github.enteraname74.soulsearching.coreui.list.ShapeListStyle
import com.github.enteraname74.soulsearching.coreui.menu.SoulMenuElement
import com.github.enteraname74.soulsearching.coreui.strings.SoulText
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.coreui.theme.color.SoulSearchingColorTheme
import com.github.enteraname74.soulsearching.feature.settings.presentation.composable.SettingPage

@Composable
fun SettingsCloudSharedListScreen(
    state: SettingsCloudSharedListState,
) {
    state.dialog?.Dialog()

    SettingPage(
        title = CoreRes.string.cloud_shared_list_title.toTextSpec(),
        navigateBack = state.navigateBack,
        verticalPadding = UiConstants.Spacing.small,
    ) {
        item {
            SoulMenuElement(
                title = CoreRes.string.cloud_shared_list_join_title.toTextSpec(),
                subTitle = CoreRes.string.cloud_sharedlist_join_text.toTextSpec(),
                onClick = state.toJoin,
                leadIcon = CoreRes.drawable.ic_groups_filled,
            )
        }
        items(
            count = state.previews.size,
            key = { state.previews[it].id }
        ) { index ->
            val preview = state.previews[index]
            PreviewCard(
                preview = preview,
                style = ShapeListStyle.fromList(
                    listSize = state.previews.size,
                    index = index,
                )
            )
        }
    }
}

@Composable
private fun PreviewCard(
    preview: UiListPreview,
    style: ShapeListStyle,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = UiConstants.Spacing.large)
            .clip(style.shape())
            .background(SoulSearchingColorTheme.colorScheme.surface)
            .padding(all = UiConstants.Spacing.large),
        horizontalArrangement = Arrangement.spacedBy(UiConstants.Spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CardContent(
            modifier = Modifier
                .weight(1f),
            preview = preview,
        )
        SoulChoiceIconButton(
            buttonColors = SoulButtonColors(
                contentColor = SoulSearchingColorTheme.colorScheme.text,
                containerColor = Color.Transparent,
            ),
            onClick = { it.invoke() },
            choices = buildList {
                add(
                    SoulChoiceButtonData(
                        icon = null,
                        data = preview.onJoin,
                        title = CoreRes.string.join_shared_list_button.toTextSpec(),
                    )
                )
                preview.onDelete?.let {
                    add(
                        SoulChoiceButtonData(
                            icon = null,
                            data = it,
                            title = CoreRes.string.delete.toTextSpec(),
                        )
                    )
                }
            }
        )
    }
}

@Composable
private fun CardContent(
    preview: UiListPreview,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(UiConstants.Spacing.small)
    ) {
        SoulText(
            text = preview.date,
            color = SoulSearchingColorTheme.colorScheme.text,
            style = UiConstants.Typography.titleSmall,
        )
        SoulText(
            text = preview.allUsers,
            color = SoulSearchingColorTheme.colorScheme.text,
            style = UiConstants.Typography.body,
        )
        SoulText(
            text = preview.connectedUsers,
            color = SoulSearchingColorTheme.colorScheme.text,
            style = UiConstants.Typography.body.copy(fontWeight = FontWeight.Bold),
        )
    }
}
