package com.github.enteraname74.soulsearching.feature.mainpage.presentation.composable

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.button.SoulButtonColors
import com.github.enteraname74.soulsearching.coreui.button.SoulButtonDefaults
import com.github.enteraname74.soulsearching.coreui.button.SoulSegmentedButton
import com.github.enteraname74.soulsearching.coreui.button.SoulSegmentedIconButton
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_album_filled
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_edit_filled
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_music_note_filled
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_north
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_person_filled
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_pin_filled
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_schedule
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_sort_by_alpha
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_south
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.sort_by_added_date
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.sort_by_album
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.sort_by_artist
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.sort_by_modified_date
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.sort_by_most_listened
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.sort_by_name
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.sort_by_total_of_musics
import com.github.enteraname74.soulsearching.coreui.image.SoulIcon
import com.github.enteraname74.soulsearching.coreui.strings.SoulText
import com.github.enteraname74.soulsearching.coreui.strings.SoulTextSpec
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.domain.model.SortDirection
import com.github.enteraname74.soulsearching.domain.model.SortType
import org.jetbrains.compose.resources.DrawableResource

data class SortUiSpec<T : SortType>(
    val options: List<T>,
    val setSortType: (T) -> Unit,
    val toggleSortDirection: () -> Unit,
    val sortType: T,
    val sortDirection: SortDirection,
)

@Composable
fun <T : SortType> SortOptionsComposable(
    sortUiSpec: SortUiSpec<T>,
    colors: SoulButtonColors = SoulButtonDefaults.secondaryColors()
) {
    var isExpanded by rememberSaveable {
        mutableStateOf(false)
    }
    Box {
        SoulSegmentedButton(
            colors = colors,
            buttons = listOf(
                SoulSegmentedIconButton(
                    data = sortUiSpec.sortType.icon(),
                    contentPadding = SoulButtonDefaults.contentPadding(
                        horizontal = 0.dp,
                    ),
                    onClick = { isExpanded = !isExpanded },
                ),
                SoulSegmentedIconButton(
                    data = sortUiSpec.sortDirection.icon(),
                    contentPadding = SoulButtonDefaults.contentPadding(
                        horizontal = 0.dp,
                    ),
                    onClick = sortUiSpec.toggleSortDirection,
                )
            )
        )
        DropdownMenu(
            expanded = isExpanded,
            containerColor = colors.containerColor,
            onDismissRequest = { isExpanded = false },
        ) {
            sortUiSpec.options.forEach { type ->
                SortTypeItem(
                    sortType = type,
                    contentColor = colors.contentColor,
                    onClick = {
                        sortUiSpec.setSortType(type)
                        isExpanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun SortTypeItem(
    sortType: SortType,
    onClick: () -> Unit,
    contentColor: Color,
) {
    DropdownMenuItem(
        modifier = Modifier
            .pointerHoverIcon(PointerIcon.Hand),
        text = {
            SoulText(
                text = sortType.title(),
                color = contentColor,
                style = UiConstants.Typography.body,
            )
        },
        leadingIcon = {
            SoulIcon(
                icon = sortType.icon(),
                color = contentColor,
            )
        },
        onClick = onClick,
    )
}

private fun SortType.icon(): DrawableResource =
    when (this) {
        SortType.Generic.AddedDate -> CoreRes.drawable.ic_schedule
        SortType.Generic.Name -> CoreRes.drawable.ic_sort_by_alpha
        SortType.Generic.NbPlayed -> CoreRes.drawable.ic_pin_filled
        SortType.Generic.ModifiedDate -> CoreRes.drawable.ic_edit_filled
        SortType.ArtistName -> CoreRes.drawable.ic_person_filled
        SortType.TotalMusic -> CoreRes.drawable.ic_music_note_filled
        SortType.AlbumName -> CoreRes.drawable.ic_album_filled
    }

@Composable
private fun SortType.title(): SoulTextSpec =
    when (this) {
        SortType.Generic.AddedDate -> CoreRes.string.sort_by_added_date
        SortType.Generic.Name -> CoreRes.string.sort_by_name
        SortType.Generic.NbPlayed -> CoreRes.string.sort_by_most_listened
        SortType.Generic.ModifiedDate -> CoreRes.string.sort_by_modified_date
        SortType.ArtistName -> CoreRes.string.sort_by_artist
        SortType.TotalMusic -> CoreRes.string.sort_by_total_of_musics
        SortType.AlbumName -> CoreRes.string.sort_by_album
    }.toTextSpec()

private fun SortDirection.icon(): DrawableResource =
    when (this) {
        SortDirection.ASC -> CoreRes.drawable.ic_north
        SortDirection.DESC -> CoreRes.drawable.ic_south
    }
