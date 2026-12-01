package com.github.enteraname74.soulsearching.composables.bottomsheets.music.addtoplaylist.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.github.enteraname74.soulsearching.composables.image.SoulImage
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.button.SoulCheckBox
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.music_already_in_playlist
import com.github.enteraname74.soulsearching.coreui.ext.clickableWithHandCursor
import com.github.enteraname74.soulsearching.coreui.strings.SoulText
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.coreui.theme.color.SoulSearchingColorTheme
import com.github.enteraname74.soulsearching.domain.model.PlaylistWithMusics

@Composable
internal fun PlaylistSelectableComposable(
    modifier: Modifier = Modifier,
    playlistWithMusics: PlaylistWithMusics,
    onClick: () -> Unit,
    isSelected: Boolean,
    musicAlreadyIn: Boolean,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickableWithHandCursor {
                onClick()
            }
            .padding(UiConstants.Spacing.medium),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiConstants.Spacing.medium)
        ) {
            SoulImage(
                cover = playlistWithMusics.cover,
                size = UiConstants.CoverSize.small,
                tint = SoulSearchingColorTheme.colorScheme.onSecondary
            )
            SoulText(
                text = playlistWithMusics.playlist.name.toTextSpec(),
                color = SoulSearchingColorTheme.colorScheme.onSecondary,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (musicAlreadyIn) {
            MusicAlreadyInPill()
        }
        SoulCheckBox(
            checked = isSelected,
            onCheckedChange = {
                onClick()
            },
            color = SoulSearchingColorTheme.colorScheme.onSecondary,
        )
    }
}

@Composable
private fun MusicAlreadyInPill() {
    Box(
        modifier = Modifier
            .background(
                color = SoulSearchingColorTheme.colorScheme.primary,
                shape = CircleShape,
            )
            .padding(
                vertical = UiConstants.Spacing.medium,
                horizontal = UiConstants.Spacing.mediumPlus,
            ),
        contentAlignment = Alignment.Center,
    ) {
        SoulText(
            text = CoreRes.string.music_already_in_playlist.toTextSpec(),
            style = UiConstants.Typography.body,
        )
    }
}
