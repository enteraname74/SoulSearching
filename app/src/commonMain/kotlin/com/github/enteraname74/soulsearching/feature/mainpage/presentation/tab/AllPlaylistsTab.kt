package com.github.enteraname74.soulsearching.feature.mainpage.presentation.tab

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.paging.compose.collectAsLazyPagingItems
import com.github.enteraname74.soulsearching.composables.BigPreviewComposable
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.button.SoulIconButton
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.create_playlist_button
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.empty_playlists
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.empty_playlists_explanations
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_add
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.playlists
import com.github.enteraname74.soulsearching.coreui.strings.SoulTexts
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.domain.model.SortDirection
import com.github.enteraname74.soulsearching.domain.model.SortType
import com.github.enteraname74.soulsearching.feature.mainpage.domain.model.ElementEnum
import com.github.enteraname74.soulsearching.feature.mainpage.domain.model.PagerScreen
import com.github.enteraname74.soulsearching.feature.mainpage.domain.state.AllPlaylistsState
import com.github.enteraname74.soulsearching.feature.mainpage.domain.viewmodel.MainPageViewModel
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.composable.MainPageListPaged
import com.github.enteraname74.soulsearching.feature.multiselection.SelectionMode
import com.github.enteraname74.soulsearching.feature.multiselection.state.MultiSelectionState
import kotlin.uuid.Uuid

fun allPlaylistsTab(
    mainPageViewModel: MainPageViewModel,
    navigateToPlaylist: (playlistId: Uuid) -> Unit,
): PagerScreen =
    PagerScreen(
        type = ElementEnum.PLAYLISTS,
        screen = {
            val playlistState: AllPlaylistsState by mainPageViewModel.allPlaylistsState.collectAsState()
            val multiSelectionState: MultiSelectionState by mainPageViewModel.multiSelectionState.collectAsState()

            val playlists = playlistState.playlists.collectAsLazyPagingItems()
            MainPageListPaged(
                list = playlists,
                title = CoreRes.string.playlists.toTextSpec(),
                rightComposable = {
                    SoulIconButton(
                        onClick = mainPageViewModel::showCreatePlaylistDialog,
                        icon = CoreRes.drawable.ic_add,
                        contentDescription = CoreRes.string.create_playlist_button.toTextSpec().string,
                        size = UiConstants.ImageSize.medium,
                    )
                },
                setSortType = mainPageViewModel::setPlaylistSortType,
                toggleSortDirection = {
                    val newDirection = if (playlistState.sortDirection == SortDirection.ASC) {
                        SortDirection.DESC
                    } else {
                        SortDirection.ASC
                    }
                    mainPageViewModel.setPlaylistSortDirection(newDirection)
                },
                sortType = playlistState.sortType,
                sortDirection = playlistState.sortDirection,
                key = { it?.id },
                contentType = ALL_PLAYLISTS_CONTENT_TYPE,
                emptyTitle = CoreRes.string.empty_playlists.toTextSpec(),
                emptyDescription = CoreRes.string.empty_playlists_explanations.toTextSpec(),
                // TODO SORT V2: Use specific sort list
                sortOptions = SortType.Generic.ALL,
            ) { element ->
                BigPreviewComposable(
                    modifier = Modifier
                        .animateItem(),
                    cover = element.cover,
                    title = element.name.toTextSpec(),
                    text = SoulTexts.musics(element.totalMusics),
                    imageSize = null,
                    onClick = {
                        navigateToPlaylist(element.id)
                    },
                    onLongClick = {
                        mainPageViewModel.toggleElementInSelection(
                            id = element.id.toString(),
                            mode = SelectionMode.Playlist,
                        )
                    },
                    isFavoritePlaylist = element.isFavorite,
                    isSelected = multiSelectionState.selectedIds.contains(element.id.toString()),
                    isSelectionModeOn = multiSelectionState.totalSelected > 0,
                )
            }
        }
    )

private const val ALL_PLAYLISTS_CONTENT_TYPE = "ALL_PLAYLISTS_CONTENT_TYPE"
