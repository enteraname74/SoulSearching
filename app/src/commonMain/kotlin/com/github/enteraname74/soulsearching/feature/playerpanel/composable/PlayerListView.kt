package com.github.enteraname74.soulsearching.feature.playerpanel.composable

//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FixedThreshold
import androidx.compose.material.SwipeableState
import androidx.compose.material.rememberSwipeableState
import androidx.compose.material.swipeable
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.enteraname74.soulsearching.composables.MusicItemComposable
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.button.SoulButton
import com.github.enteraname74.soulsearching.coreui.button.SoulButtonColors
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.current_song
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_delete_filled
import com.github.enteraname74.soulsearching.coreui.ext.blend
import com.github.enteraname74.soulsearching.coreui.ext.toDp
import com.github.enteraname74.soulsearching.coreui.image.SoulIcon
import com.github.enteraname74.soulsearching.coreui.list.LazyColumnCompat
import com.github.enteraname74.soulsearching.coreui.strings.SoulText
import com.github.enteraname74.soulsearching.coreui.strings.SoulTextSpec
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.coreui.theme.color.SoulSearchingColorTheme
import com.github.enteraname74.soulsearching.coreui.utils.getNavigationBarPadding
import com.github.enteraname74.soulsearching.di.injectElement
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.domain.model.Scope
import com.github.enteraname74.soulsearching.domain.model.player.PlayedListScope
import com.github.enteraname74.soulsearching.domain.util.WorkDispatcher
import com.github.enteraname74.soulsearching.feature.multiselection.composable.SoulSelectedIconColors
import com.github.enteraname74.soulsearching.feature.multiselection.state.MultiSelectionState
import com.github.enteraname74.soulsearching.feature.player.domain.state.UserTag
import com.github.enteraname74.soulsearching.features.playback.manager.PlaybackManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.uuid.Uuid

@Composable
fun PlayerListView(
    playbackManager: PlaybackManager = injectElement(),
    currentMusicIndex: Int,
    playedList: List<Music>,
    onLongSelectOnMusic: (Music) -> Unit,
    onMoreClickedOnMusic: (musicId: Uuid) -> Unit,
    onClickOnMusic: ((Music) -> Unit)?,
    onSwiped: ((Music) -> Unit)?,
    containerColor: Color,
    contentColor: Color,
    buttonColors: SoulButtonColors,
    multiSelectionState: MultiSelectionState,
    selectedIconColors: SoulSelectedIconColors,
    greyOutPastSongs: Boolean,
    playedListScope: PlayedListScope,
    getUserTag: (musicId: Uuid) -> UserTag?,
    workDispatcher: WorkDispatcher = injectElement(),
) {

    val coroutineScope = rememberCoroutineScope()
    val playerListState = rememberLazyListState()

    val currentFocusedMusicIndex = remember {
        playerListState.firstVisibleItemIndex
    }

    var currentSavedSongIndex: Int? by rememberSaveable {
        mutableStateOf(null)
    }

    /*
    Checks if we can scroll to the next song in the list when it changes.
    The conditions are:
    - current visually focused song is the previously played song
    - current played song is the song just after the current visually focused song
     */
    LaunchedEffect(currentMusicIndex) {
        currentSavedSongIndex?.let { savedIndex ->
            if (savedIndex == currentFocusedMusicIndex && isNextInQueue(
                    currentIndex = currentMusicIndex,
                    previousIndex = savedIndex,
                    queueSize = playedList.size,
                )
            ) {
                playerListState.animateScrollToItem(currentMusicIndex)
            }
        }

        currentSavedSongIndex = currentMusicIndex
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(UiConstants.Spacing.small),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiConstants.Spacing.small),
        ) {
            SoulText(
                text = SoulTextSpec.Raw("${currentMusicIndex + 1}/${playedList.size}"),
                color = contentColor,
                style = UiConstants.Typography.body,
            )
            Box(
                modifier = Modifier
                    .weight(1f)
            ) {
                SoulButton(
                    colors = buttonColors,
                    onClick = {
                        coroutineScope.launch {
                            if (currentMusicIndex != -1) {
                                playerListState.animateScrollToItem(
                                    currentMusicIndex
                                )
                            }
                        }
                    }
                ) {
                    SoulText(
                        text = CoreRes.string.current_song.toTextSpec(),
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        color = buttonColors.contentColor,
                        fontSize = 12.sp
                    )
                }
            }
        }

        val currentPlayedSong: Music? by playbackManager.currentSong.collectAsState()

        var fromMusicId: String? by rememberSaveable {
            mutableStateOf(null)
        }
        var afterMusicId: String? by rememberSaveable {
            mutableStateOf(null)
        }

        var uiList by remember {
            mutableStateOf(playedList)
        }

        val reorderableLazyListState = rememberReorderableLazyListState(playerListState) { from, to ->

            fromMusicId = from.key.toString()
            afterMusicId = to.key.toString()

            uiList = uiList.toMutableList().apply {
                add(to.index, removeAt(from.index))
            }
        }

        LaunchedEffect(playedList) {
            // If the played list was updated, but we were in a dragged state, we don't update the ui list.
            if (!reorderableLazyListState.isAnyItemDragging) {
                uiList = playedList
            }
        }

        LazyColumnCompat(
            state = playerListState,
            contentPadding = PaddingValues(
                bottom = getNavigationBarPadding().toDp()
            )
        ) {
            items(
                count = uiList.size,
                key = { uiList[it].musicId },
                contentType = { PLAYER_LIST_CONTENT_TYPE }
            ) { index ->
                val elt = uiList[index]
                val isBelowPlayedSong = index < currentMusicIndex

                ReorderableItem(
                    state = reorderableLazyListState,
                    key = elt.musicId
                ) { isDragging ->
                    val elevation by animateDpAsState(if (isDragging) 4.dp else 0.dp)

                    Surface(shadowElevation = elevation) {
                        Swipeable(
                            modifier = Modifier
                                .animateItem(),
                            contentColor = contentColor,
                            containerColor = containerColor,
                            onSwiped = onSwiped?.let { { it(elt) } },
                        ) {
                            MusicItemComposable(
                                modifier = Modifier
                                    .background(containerColor),
                                music = elt,
                                reorderableModifier = Modifier
                                    .draggableHandle(
                                        onDragStopped = {
                                            CoroutineScope(workDispatcher.dispatcher).launch {
                                                val fromMusicIdValue = fromMusicId ?: return@launch
                                                val afterMusicIdValue = afterMusicId ?: return@launch

                                                playbackManager.moveMusic(
                                                    fromMusicId = Uuid.parse(fromMusicIdValue),
                                                    afterMusicId = Uuid.parse(afterMusicIdValue),
                                                )
                                            }
                                        }
                                    ).takeIf { !playedListScope.isRemote },
                                onClick = onClickOnMusic,
                                onMoreClicked = onMoreClickedOnMusic.takeIf {
                                    elt.scope != Scope.SharedPlayedList || playedListScope == PlayedListScope.SharedHost
                                }?.let {
                                    { it(elt.musicId) }
                                },
                                onLongClick = { onLongSelectOnMusic(elt) },
                                textColor = contentColor,
                                isPlayedMusic = currentPlayedSong?.musicId == elt.musicId,
                                isSelected = multiSelectionState.selectedIds.contains(elt.musicId.toString()),
                                isSelectionModeOn = multiSelectionState.totalSelected > 0,
                                selectedIconColors = selectedIconColors,
                                userTag = getUserTag(elt.musicId),
                                disabledLook = isBelowPlayedSong && greyOutPastSongs,
                            )
                        }
                    }

                }
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
@Suppress("Deprecation")
private fun Swipeable(
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onSwiped: (() -> Unit)?,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(
        modifier = modifier,
    ) {
        val swipeableState: SwipeableState<MusicItemSwipeableState> = rememberSwipeableState(
            initialValue = MusicItemSwipeableState.NORMAL
        )

        LaunchedEffect(swipeableState.currentValue) {
            if (swipeableState.currentValue == MusicItemSwipeableState.SWIPED) {
                onSwiped?.invoke()
            }
        }

        val width = this.constraints.maxWidth.toFloat()
        val floatThreshold = (width * DELETION_OFFSET_RATIO)
        val threshold = floatThreshold.toDp()

        var globalHeight: Int by rememberSaveable {
            mutableStateOf(0)
        }

        val adaptedHeight = globalHeight.toDp()
        val deletionWidth = swipeableState.offset.value.roundToInt().toDp()
        val isInDeletionZone = swipeableState.offset.value >= floatThreshold

        val alpha: Float = min(swipeableState.offset.value, floatThreshold) / floatThreshold

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = max(swipeableState.offset.value.roundToInt(), 0),
                        y = 0,
                    )
                }.swipeable(
                    state = swipeableState,
                    enabled = onSwiped != null,
                    orientation = Orientation.Horizontal,
                    anchors = mapOf(
                        0f to MusicItemSwipeableState.NORMAL,
                        width to MusicItemSwipeableState.SWIPED
                    ),
                    thresholds = { _, _ ->
                        FixedThreshold(threshold)
                    }
                ).onGloballyPositioned { layoutCoordinates ->
                    globalHeight = layoutCoordinates.size.height
                }
        ) {
            content()
        }


        DeletionIndicator(
            modifier = Modifier
                .height(adaptedHeight)
                .width(deletionWidth)
                .alpha(alpha),
            contentColor = contentColor,
            containerColor = containerColor,
            isInDeletionZone = isInDeletionZone,
        )
    }
}

@Composable
private fun DeletionIndicator(
    isInDeletionZone: Boolean,
    contentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    val actualContainerColor: Color by animateColorAsState(
        targetValue = if (isInDeletionZone) {
            containerColor.blend(
                other = SoulSearchingColorTheme.colorScheme.danger,
                ratio = DELETION_ZONE_CONTENT_COLOR_RATIO,
            )
        } else {
            containerColor
        },
        animationSpec = tween(UiConstants.AnimationDuration.normal)
    )

    Box(
        modifier = Modifier
            .background(actualContainerColor)
            .then(modifier),
        contentAlignment = Alignment.Center,
    ) {
        SoulIcon(
            icon = CoreRes.drawable.ic_delete_filled,
            color = contentColor,
        )
    }
}

/**
 * Checks if the current song is right a previous index in the queue.
 * We also check for loop in the queue.
 */
private fun isNextInQueue(currentIndex: Int, previousIndex: Int, queueSize: Int): Boolean =
    if (currentIndex == 0) {
        queueSize - 1 == previousIndex
    } else {
        currentIndex - 1 == previousIndex
    }

private enum class MusicItemSwipeableState {
    NORMAL,
    SWIPED
}

private const val PLAYER_LIST_CONTENT_TYPE: String = "PLAYER_LIST_CONTENT_TYPE"
private const val DELETION_OFFSET_RATIO: Float = 0.3f
private const val DELETION_ZONE_CONTENT_COLOR_RATIO: Float = 0.6f
