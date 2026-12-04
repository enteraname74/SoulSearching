package com.github.enteraname74.soulsearching.feature.mainpage.presentation.tab

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.github.enteraname74.soulsearching.composables.BigPreviewComposable
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.empty_quick_access
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.empty_quick_access_explanations
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.quick_access
import com.github.enteraname74.soulsearching.coreui.strings.SoulTexts
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.di.injectElement
import com.github.enteraname74.soulsearching.domain.model.AlbumPreview
import com.github.enteraname74.soulsearching.domain.model.ArtistPreview
import com.github.enteraname74.soulsearching.domain.model.CollectionPreview
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.domain.model.PlaylistPreview
import com.github.enteraname74.soulsearching.domain.model.QuickAccessible
import com.github.enteraname74.soulsearching.domain.model.SortType
import com.github.enteraname74.soulsearching.feature.mainpage.domain.model.ElementEnum
import com.github.enteraname74.soulsearching.feature.mainpage.domain.model.PagerScreen
import com.github.enteraname74.soulsearching.feature.mainpage.domain.state.AllQuickAccessState
import com.github.enteraname74.soulsearching.feature.mainpage.domain.viewmodel.MainPageViewModel
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.composable.MainPageList
import com.github.enteraname74.soulsearching.feature.player.domain.model.PlayerViewManager
import com.github.enteraname74.soulsearching.features.playback.manager.PlaybackManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
fun allQuickAccessTab(
    mainPageViewModel: MainPageViewModel,
    onClick: (quickAccessible: QuickAccessible) -> Unit,
    showQuickAccessBottomSheet: (quickAccessible: QuickAccessible) -> Unit,
): PagerScreen = PagerScreen(
    type = ElementEnum.QUICK_ACCESS,
    screen = {
        val quickAccessState: AllQuickAccessState by mainPageViewModel.allQuickAccessState.collectAsState()

        MainPageList(
            list = quickAccessState.allQuickAccess,
            title = CoreRes.string.quick_access.toTextSpec(),
            isUsingSort = false,
            key = null,
            contentType = { ALL_QUICK_ACCESS_CONTENT_TYPE },
            emptyTitle = CoreRes.string.empty_quick_access.toTextSpec(),
            emptyDescription = CoreRes.string.empty_quick_access_explanations.toTextSpec(),
            sortOptions = SortType.Generic.ALL,
            sortType = SortType.DEFAULT,
        ) { element ->
            element.ToPreview(
                modifier = Modifier
                    .animateItem(),
                onClick = onClick,
                onLongClick = showQuickAccessBottomSheet,
            )
        }
    }
)

@Composable
private fun QuickAccessible.ToPreview(
    modifier: Modifier,
    onClick: (quickAccessible: QuickAccessible) -> Unit,
    onLongClick: (quickAccessible: QuickAccessible) -> Unit,
    playerViewManager: PlayerViewManager = injectElement(),
    playbackManager: PlaybackManager = injectElement(),
) {

    val coroutineScope = rememberCoroutineScope()

    when (this) {
        is AlbumPreview -> {
            BigPreviewComposable(
                modifier = modifier,
                cover = this.cover,
                title = this.name.toTextSpec(),
                text = this.artist.toTextSpec(),
                imageSize = null,
                onClick = { onClick(this) },
                onLongClick = { onLongClick(this) }
            )
        }

        is ArtistPreview -> {
            BigPreviewComposable(
                modifier = modifier,
                cover = this.cover,
                title = this.name.toTextSpec(),
                text = SoulTexts.musics(total = this.totalMusics),
                imageSize = null,
                onClick = { onClick(this) },
                onLongClick = { onLongClick(this) }
            )
        }

        is CollectionPreview -> {
            BigPreviewComposable(
                modifier = modifier,
                cover = cover,
                title = name.toTextSpec(),
                text = SoulTexts.musics(total = totalMusics),
                imageSize = null,
                onClick = { onClick(this) },
                onLongClick = { onLongClick(this) },
            )
        }

        is Music -> {
            BigPreviewComposable(
                modifier = modifier,
                cover = cover,
                title = name.toTextSpec(),
                text = album.albumName.toTextSpec(),
                imageSize = null,
                onClick = {
                    val musicListSingleton = arrayListOf(this@ToPreview)
                    coroutineScope.launch {
                        playbackManager.setCurrentPlaylistAndMusic(
                            music = this@ToPreview,
                            musicList = musicListSingleton,
                            isMainPlaylist = false,
                            playlistId = null,
                            isForcingNewPlaylist = true
                        )
                        playerViewManager.animateToInitialPosition()
                    }
                },
                onLongClick = { onLongClick(this) }
            )
        }

        is PlaylistPreview -> {
            BigPreviewComposable(
                modifier = modifier,
                cover = this.cover,
                title = this.name.toTextSpec(),
                text = SoulTexts.musics(total = this.totalMusics),
                imageSize = null,
                onClick = { onClick(this) },
                onLongClick = { onLongClick(this) }
            )
        }
    }
}

private const val ALL_QUICK_ACCESS_CONTENT_TYPE = "ALL_QUICK_ACCESS_CONTENT_TYPE"
