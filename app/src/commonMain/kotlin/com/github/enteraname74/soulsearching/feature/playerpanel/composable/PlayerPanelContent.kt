package com.github.enteraname74.soulsearching.feature.playerpanel.composable

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.button.SoulButtonColors
import com.github.enteraname74.soulsearching.coreui.ext.toDp
import com.github.enteraname74.soulsearching.coreui.utils.getNavigationBarPadding
import com.github.enteraname74.soulsearching.di.injectElement
import com.github.enteraname74.soulsearching.domain.model.TabData
import com.github.enteraname74.soulsearching.domain.model.types.BottomSheetStates
import com.github.enteraname74.soulsearching.feature.multiselection.composable.SoulSelectedIconColors
import com.github.enteraname74.soulsearching.feature.multiselection.composable.SoulSelectedIconDefaults
import com.github.enteraname74.soulsearching.feature.multiselection.state.MultiSelectionState
import com.github.enteraname74.soulsearching.domain.model.lyrics.LyricsFetchState
import com.github.enteraname74.soulsearching.feature.player.domain.model.PlayerMusicListViewManager
import com.github.enteraname74.soulsearching.feature.player.domain.state.PlayerViewState
import com.github.enteraname74.soulsearching.features.playback.manager.PlaybackManager
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.lyrics
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.played_list
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.shared_list_title

@Composable
fun PlayerPanelContent(
    playerState: PlayerViewState.Data,
    lyricsState: LyricsFetchState,
    onMoreClickedOnMusic: (musicId: Uuid) -> Unit,
    onLongSelectOnMusic: (Music) -> Unit,
    onActivateRemoteLyrics: () -> Unit,
    onSwiped: ((Music) -> Unit)?,
    onClickOnMusic: ((Music) -> Unit)?,
    multiSelectionState: MultiSelectionState,
    contentColor: Color,
    subTextColor: Color,
    containerColor: Color,
    isExpanded: Boolean,
    buttonColors: SoulButtonColors,
    modifier: Modifier = Modifier,
    playbackManager: PlaybackManager = injectElement(),
    playerMusicListViewManager: PlayerMusicListViewManager = injectElement(),
    selectedIconColors: SoulSelectedIconColors = SoulSelectedIconDefaults.secondary(),
) {
    val coroutineScope = rememberCoroutineScope()

    val pages = listOfNotNull(
        TabData(
            title = CoreRes.string.played_list.toTextSpec(),
            screen = {
                PlayerListView(
                    playbackManager = playbackManager,
                    playedList = playerState.playedList,
                    onMoreClickedOnMusic = onMoreClickedOnMusic,
                    contentColor = contentColor,
                    containerColor = containerColor,
                    buttonColors = buttonColors,
                    currentMusicIndex = playerState.currentMusicIndex,
                    onLongSelectOnMusic = onLongSelectOnMusic,
                    multiSelectionState = multiSelectionState,
                    selectedIconColors = selectedIconColors,
                    playedListScope = playerState.playedListScope,
                    onSwiped = onSwiped,
                    onClickOnMusic = onClickOnMusic,
                    getUserTag = playerState::getUserTag,
                    greyOutPastSongs = playerState.greyOutPastSongs,
                )
            }
        ),
        TabData(
            title = CoreRes.string.lyrics.toTextSpec(),
            screen = {
                MusicLyricsView(
                    contentColor = contentColor,
                    containerColor = containerColor,
                    noLyricsColor = subTextColor,
                    lyricsState = lyricsState,
                    buttonColor = buttonColors,
                    onActivateRemoteLyrics = onActivateRemoteLyrics,
                )
            }
        ),
        playerState.sharedListState?.let {
            TabData(
                title = CoreRes.string.shared_list_title.toTextSpec(),
                screen = {
                    SharedPlayedListView(
                        state = it,
                        contentColor = contentColor,
                        containerColor = containerColor,
                        secondaryContainerColor = buttonColors.containerColor,
                        secondaryContentColor = buttonColors.contentColor,
                    )
                }
            )
        }
    )

    val pagerState = rememberPagerState(
        pageCount = { pages.size }
    )

    Column(
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    bottom = UiConstants.Spacing.small +
                        getNavigationBarPadding().toDp()
                ),
        ) {
            pages.forEachIndexed { index, page ->
                val isSelected = pagerState.currentPage == index

                PlayerPanelTab(
                    modifier = Modifier
                        .height(50.dp)
                        .fillMaxWidth()
                        .weight(1f),
                    title = page.title,
                    contentColor = if (isSelected && isExpanded) contentColor else subTextColor,
                    isSelected = isExpanded && isSelected,
                    onSelected = {
                        coroutineScope.launch {
                            val currentFocusedTab = pagerState.currentPage
                            val isSameTab = index == currentFocusedTab
                            if (isSameTab && isExpanded) {
                                playerMusicListViewManager.animateTo(BottomSheetStates.COLLAPSED)
                            } else {
                                if (!isExpanded) {
                                    playerMusicListViewManager.animateTo(BottomSheetStates.EXPANDED)
                                }
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(
                                        page = index
                                    )
                                }
                            }
                        }
                    }
                )
            }
        }
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = false,
            verticalAlignment = Alignment.Top,
        ) { pagePosition ->
            pages[pagePosition].screen()
        }
    }
}
