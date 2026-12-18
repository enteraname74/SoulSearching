package com.github.enteraname74.soulsearching.feature.mainpage.presentation.composable

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.compose.collectAsLazyPagingItems
import com.github.enteraname74.soulsearching.composables.MusicItemComposable
import com.github.enteraname74.soulsearching.composables.navigation.NavigationPanelUiUtils
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.button.SoulIconButton
import com.github.enteraname74.soulsearching.coreui.composable.SoulPlayerSpacer
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.empty_musics
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.empty_musics_explanations
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_shuffle
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.musics
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.shuffle_button
import com.github.enteraname74.soulsearching.coreui.list.LazyColumnCompat
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.coreui.utils.isLargeWindow
import com.github.enteraname74.soulsearching.di.injectElement
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.domain.model.ViewSettingsManager
import com.github.enteraname74.soulsearching.feature.mainpage.domain.state.AllMusicsState
import com.github.enteraname74.soulsearching.feature.multiselection.state.MultiSelectionState
import com.github.enteraname74.soulsearching.feature.musiclistdetail.composable.PlaylistContinueCard
import com.github.enteraname74.soulsearching.features.playback.manager.PlaybackManager
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AllMusicsComposable(
    musicState: AllMusicsState,
    multiSelectionState: MultiSelectionState,
    navigateToMonth: (month: String) -> Unit,
    toggleMonthSelection: (month: String) -> Unit,
    onClick: (Music) -> Unit,
    onPlayAll: () -> Unit,
    onLongClick: (Music) -> Unit,
    onMoreClick: (Music) -> Unit,
    playbackManager: PlaybackManager = injectElement(),
    viewSettingsManager: ViewSettingsManager = injectElement(),
) {
    val coroutineScope = rememberCoroutineScope()
    val currentPlayedSong: Music? by playbackManager.currentSong.collectAsState()

    val musics = musicState.musics.collectAsLazyPagingItems()

    LazyColumnCompat(
        modifier = Modifier
            .fillMaxSize(),
    ) {
        if (viewSettingsManager.areMusicsByMonthsShown) {
            item(
                key = ALL_MUSICS_MONTH_KEY,
                contentType = ALL_MUSICS_MONTH_STICKY_HEADER,
            ) {
                MusicMonthsHorizontalList(
                    months = musicState.monthMusicPreviews,
                    selectedMonths = multiSelectionState.selectedIds,
                    isSelectionModeOn = multiSelectionState.totalSelected > 0,
                    onMonthClicked = navigateToMonth,
                    onMonthLongClicked = toggleMonthSelection,
                )
            }
        }
        stickyHeader(
            key = ALL_MUSICS_STICKY_HEADER_KEY,
            contentType = ALL_MUSICS_STICKY_CONTENT_TYPE,
        ) {
            SubMenuComposable(
                title = CoreRes.string.musics.toTextSpec(),
                sortUiSpec = musicState.sortUiSpec,
                rightComposable = {
                    SoulIconButton(
                        icon = CoreRes.drawable.ic_shuffle,
                        contentDescription = CoreRes.string.shuffle_button.toTextSpec().string,
                        enabled = musics.itemCount != 0,
                        onClick = {
                            if (musics.itemCount != 0) {
                                onPlayAll()
                            }
                        }
                    )
                }
            )
        }
        musicState.cachedPlayedListUiSpec?.let {
            item(
                key = ALL_MUSICS_CONTINUE_PLAYED_LIST_CARD_KEY,
                contentType = ALL_MUSICS_CONTINUE_PLAYED_LIST_CARD_CONTENT_TYPE,
            ) {
                val sizeModifier = if (isLargeWindow()) {
                    Modifier.width(500.dp)
                } else {
                    Modifier
                }

                PlaylistContinueCard(
                    modifier = sizeModifier
                        .padding(
                            if (NavigationPanelUiUtils.canShowPanel()) {
                                PaddingValues(
                                    horizontal = UiConstants.Spacing.huge,
                                    vertical = UiConstants.Spacing.medium,
                                )
                            } else {
                                PaddingValues(
                                    start = UiConstants.Spacing.medium,
                                    end = UiConstants.Spacing.medium,
                                    bottom = UiConstants.Spacing.medium,
                                )
                            },
                        ),
                    spec = it,
                )
            }
        }
        if (musics.itemCount > 0) {
            items(
                key = { musics[it]?.musicId ?: Uuid.random() },
                contentType = { ALL_MUSICS_CONTENT_TYPE },
                count = musics.itemCount,
            ) { index ->
                musics[index]?.let { elt ->
                    MusicItemComposable(
                        modifier = Modifier
                            .animateItem(),
                        music = elt,
                        onClick = { onClick(elt) },
                        onMoreClicked = {
                            coroutineScope.launch {
                                onMoreClick(elt)
                            }
                        },
                        padding = if (NavigationPanelUiUtils.canShowPanel()) {
                            PaddingValues(
                                horizontal = UiConstants.Spacing.huge,
                                vertical = UiConstants.Spacing.medium,
                            )
                        } else {
                            PaddingValues(
                                all = UiConstants.Spacing.medium,
                            )
                        },
                        onLongClick = { onLongClick(elt) },
                        isPlayedMusic = currentPlayedSong?.musicId == elt.musicId,
                        isSelected = multiSelectionState.selectedIds.contains(elt.musicId.toString()),
                        isSelectionModeOn = multiSelectionState.totalSelected > 0,
                    )
                }
            }
            item(
                key = ALL_MUSICS_SPACER_KEY,
                contentType = ALL_MUSICS_SPACER_CONTENT_TYPE,
            ) {
                SoulPlayerSpacer()
            }
        } else {
            item(
                key = ALL_MUSICS_NO_ELEMENT_KEY,
                contentType = ALL_MUSICS_NO_ELEMENT_CONTENT_TYPE,
            ) {
                EmptyCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = UiConstants.Spacing.medium,
                        ),
                    title = CoreRes.string.empty_musics.toTextSpec(),
                    description = CoreRes.string.empty_musics_explanations.toTextSpec(),
                )
            }
        }
    }
}

private const val ALL_MUSICS_MONTH_KEY: String = "ALL_MUSICS_MONTH_KEY"
private const val ALL_MUSICS_MONTH_STICKY_HEADER: String = "ALL_MUSICS_MONTH_STICKY_HEADER"
private const val ALL_MUSICS_STICKY_HEADER_KEY: String = "ALL_MUSICS_STICKY_HEADER_KEY"
private const val ALL_MUSICS_STICKY_CONTENT_TYPE: String = "ALL_MUSICS_STICKY_CONTENT_TYPE"
private const val ALL_MUSICS_CONTINUE_PLAYED_LIST_CARD_CONTENT_TYPE: String = "ALL_MUSICS_CONTINUE_PLAYED_LIST_CARD_CONTENT_TYPE"
private const val ALL_MUSICS_CONTENT_TYPE: String = "ALL_MUSICS_CONTENT_TYPE"
private const val ALL_MUSICS_SPACER_KEY: String = "ALL_MUSICS_SPACER_KEY"
private const val ALL_MUSICS_SPACER_CONTENT_TYPE: String = "ALL_MUSICS_SPACER_CONTENT_TYPE"

private const val ALL_MUSICS_CONTINUE_PLAYED_LIST_CARD_KEY: String = "ALL_MUSICS_CONTINUE_PLAYED_LIST_CARD_KEY"
private const val ALL_MUSICS_NO_ELEMENT_KEY: String = "ALL_MUSICS_NO_ELEMENT_KEY"
private const val ALL_MUSICS_NO_ELEMENT_CONTENT_TYPE: String = "ALL_MUSICS_NO_ELEMENT_CONTENT_TYPE"
