package com.github.enteraname74.soulsearching.composables.bottomsheets.collection.add

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.enteraname74.soulsearching.composables.bottomsheets.AlreadyAddedPill
import com.github.enteraname74.soulsearching.composables.image.SoulImage
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.button.SoulCheckBox
import com.github.enteraname74.soulsearching.coreui.composable.SoulPlayerSpacer
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.add_to_collection
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.create_collection_dialog_title
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.element_already_in_collection
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_add
import com.github.enteraname74.soulsearching.coreui.ext.clickableWithHandCursor
import com.github.enteraname74.soulsearching.coreui.image.SoulIcon
import com.github.enteraname74.soulsearching.coreui.list.LazyColumnCompat
import com.github.enteraname74.soulsearching.coreui.strings.SoulText
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.coreui.theme.color.SoulSearchingColorTheme
import com.github.enteraname74.soulsearching.coreui.topbar.SoulAdaptiveTopBar
import com.github.enteraname74.soulsearching.coreui.topbar.SoulTopBarAction
import com.github.enteraname74.soulsearching.coreui.topbar.SoulTopBarDefaults
import com.github.enteraname74.soulsearching.coreui.utils.WindowSize
import com.github.enteraname74.soulsearching.domain.model.CollectionPreview

@Composable
fun AddToCollectionBottomSheetScreen(viewModel: AddToCollectionBottomSheetViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    state.dialogState?.Dialog()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoulSearchingColorTheme.colorScheme.surface)
            .padding(UiConstants.Spacing.medium),
    ) {
        SoulAdaptiveTopBar(
            withStatusBarPadding = false,
            title = CoreRes.string.add_to_collection.toTextSpec(),
            leftAction = SoulTopBarAction.navigation(onClick = viewModel::navigateBack),
            rightAction = SoulTopBarAction.validate(onClick = viewModel::confirm),
            colors = SoulTopBarDefaults.primary(
                containerColor = Color.Transparent,
                contentColor = SoulSearchingColorTheme.colorScheme.text,
            ),
            bigOnWindowSize = WindowSize.Large,
            bigTopBarPadding = PaddingValues.Zero,
        )
        LazyColumnCompat(modifier = Modifier.fillMaxWidth()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickableWithHandCursor(onClick = viewModel::showCreateCollectionDialog)
                        .padding(vertical = UiConstants.Spacing.medium),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    SoulIcon(
                        icon = CoreRes.drawable.ic_add,
                        color = SoulSearchingColorTheme.colorScheme.text,
                        size = UiConstants.ImageSize.medium,
                    )
                    SoulText(
                        text = CoreRes.string.create_collection_dialog_title.toTextSpec(),
                        color = SoulSearchingColorTheme.colorScheme.text,
                        style = UiConstants.Typography.bodyTitle,
                    )
                }
            }
            items(state.collectionsHolder, key = { it.collection.id }) { holder ->
                CollectionSelectable(
                    modifier = Modifier.animateItem(),
                    collection = holder.collection,
                    isSelected = holder.collection.id in state.selectedCollectionIds,
                    elementAlreadyAdded = holder.elementAlreadyAdded,
                    onClick = { viewModel.toggleSelection(holder.collection.id) },
                )
            }
            item { SoulPlayerSpacer() }
        }
    }
}

@Composable
private fun CollectionSelectable(
    collection: CollectionPreview,
    isSelected: Boolean,
    elementAlreadyAdded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = SoulSearchingColorTheme.colorScheme.text
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickableWithHandCursor(onClick = onClick)
            .padding(UiConstants.Spacing.medium),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiConstants.Spacing.medium),
        ) {
            SoulImage(cover = collection.cover, size = UiConstants.CoverSize.small, tint = color)
            SoulText(
                text = collection.name.toTextSpec(),
                color = color,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (elementAlreadyAdded) {
            AlreadyAddedPill(text = CoreRes.string.element_already_in_collection.toTextSpec())
        }
        SoulCheckBox(checked = isSelected, onCheckedChange = { onClick() }, color = color)
    }
}
