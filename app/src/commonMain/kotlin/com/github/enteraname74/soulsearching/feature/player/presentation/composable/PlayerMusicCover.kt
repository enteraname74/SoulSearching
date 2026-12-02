package com.github.enteraname74.soulsearching.feature.player.presentation.composable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.enteraname74.soulsearching.domain.model.Cover
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.domain.util.WorkDispatcher
import com.github.enteraname74.soulsearching.composables.image.SoulImage
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.ext.chainIf
import com.github.enteraname74.soulsearching.coreui.ext.combinedClickableWithRightClick
import com.github.enteraname74.soulsearching.di.injectElement
import com.github.enteraname74.soulsearching.domain.model.types.BottomSheetStates
import com.github.enteraname74.soulsearching.feature.player.domain.CoverUiInformation
import com.github.enteraname74.soulsearching.feature.player.domain.model.PlayerViewManager
import com.github.enteraname74.soulsearching.features.playback.manager.PlaybackManager
import com.github.enteraname74.soulsearching.util.CoverUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun PlayerMusicCover(
    coverUiInformation: CoverUiInformation,
    onLongClick: (() -> Unit)?,
    canSwipeCover: Boolean,
    aroundSongs: List<Music>,
    currentMusic: Music,
    modifier: Modifier = Modifier,
    playbackManager: PlaybackManager = injectElement(),
    playerViewManager: PlayerViewManager = injectElement(),
    workDispatcher: WorkDispatcher = injectElement(),
) {
    val imageModifier = if (playerViewManager.currentValue == BottomSheetStates.EXPANDED && onLongClick != null) {
        Modifier.combinedClickableWithRightClick(
            onLongClick = onLongClick,
            onClick = { }
        )
    } else {
        Modifier
    }

    val currentMusicPos = remember(aroundSongs) {
        aroundSongs.indexOf(currentMusic)
    }
    val canUsePager = aroundSongs.size > 2 && canSwipeCover && currentMusicPos != -1

    Box(
        modifier = modifier
            .padding(vertical = UiConstants.Spacing.small)
    ) {
        Box(
            modifier = Modifier
                .padding(top = coverUiInformation.topPadding)
                .chainIf(!canUsePager) {
                    Modifier.padding(
                        horizontal = coverUiInformation.horizontalPadding,
                    )
                }
        ) {
            if (canUsePager) {
                val pagerState = remember(aroundSongs) {
                    object : PagerState(currentPage = currentMusicPos) {
                        override val pageCount: Int = aroundSongs.size
                    }
                }

                LaunchedEffect(pagerState.settledPage, pagerState.isScrollInProgress) {
                    if (pagerState.settledPage == currentMusicPos || pagerState.isScrollInProgress) return@LaunchedEffect
                    CoroutineScope(workDispatcher.dispatcher).launch {
                        when (pagerState.settledPage) {
                            0 -> playbackManager.previous(skipRewind = true)
                            2 -> playbackManager.next()
                        }
                    }
                }

                HorizontalPager(
                    modifier = Modifier
                        .fillMaxWidth(),
                    state = pagerState,
                    pageSpacing = coverUiInformation.horizontalPadding + 64.dp,
                    contentPadding = PaddingValues(
                        horizontal = coverUiInformation.horizontalPadding,
                    ),
                    userScrollEnabled = playerViewManager.currentValue == BottomSheetStates.EXPANDED,
                ) { currentSongPos ->

                    val song: Music? = aroundSongs.getOrNull(currentSongPos)

                    MusicCover(
                        modifier = imageModifier,
                        cover = song?.cover,
                        size = coverUiInformation.size,
                        offset = playerViewManager.offset,
                    )
                }
            } else {
                MusicCover(
                    cover = currentMusic.cover,
                    size = coverUiInformation.size,
                    offset = playerViewManager.offset,
                    modifier = imageModifier,
                )
            }
        }
    }
}

@Composable
private fun MusicCover(
    cover: Cover?,
    size: Dp,
    modifier: Modifier = Modifier,
    offset: Float,
) {
    SoulImage(
        modifier = modifier,
        cover = cover,
        size = size,
        shape = RoundedCornerShape(
            percent = (offset / 100).roundToInt()
                .coerceIn(3, 10)
        ),
        builderOptions = {
            this.size(CoverUtils.IMAGE_SIZE)
        }
    )
}
