package com.github.enteraname74.soulsearching.feature.mainpage.presentation.tab

import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.*
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.paging.compose.collectAsLazyPagingItems
import com.github.enteraname74.soulsearching.domain.model.SortDirection
import com.github.enteraname74.soulsearching.composables.BigPreviewComposable
import com.github.enteraname74.soulsearching.domain.model.SortType
import com.github.enteraname74.soulsearching.feature.multiselection.state.MultiSelectionState
import com.github.enteraname74.soulsearching.feature.multiselection.SelectionMode
import com.github.enteraname74.soulsearching.feature.mainpage.domain.model.ElementEnum
import com.github.enteraname74.soulsearching.feature.mainpage.domain.model.PagerScreen
import com.github.enteraname74.soulsearching.feature.mainpage.domain.state.AllAlbumsState
import com.github.enteraname74.soulsearching.feature.mainpage.domain.viewmodel.MainPageViewModel
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.composable.MainPageListPaged
import kotlin.uuid.Uuid

fun allAlbumsTab(
    mainPageViewModel: MainPageViewModel,
    navigateToAlbum: (albumId: Uuid) -> Unit,
): PagerScreen = PagerScreen(
    type = ElementEnum.ALBUMS,
    screen = {

        val albumState: AllAlbumsState by mainPageViewModel.allAlbumsState.collectAsState()
        val multiSelectionState: MultiSelectionState by mainPageViewModel.multiSelectionState.collectAsState()

        val albums = albumState.albums.collectAsLazyPagingItems()

        MainPageListPaged(
            list = albums,
            title = CoreRes.string.albums.toTextSpec(),
            setSortType = mainPageViewModel::setAlbumSortType,
            toggleSortDirection = {
                val newDirection =
                    if (albumState.sortDirection == SortDirection.ASC) {
                        SortDirection.DESC
                    } else {
                        SortDirection.ASC
                    }
                mainPageViewModel.setAlbumSortDirection(newDirection)
            },
            sortType = albumState.sortType,
            sortDirection = albumState.sortDirection,
            key = { it?.id },
            contentType = ALL_ALBUMS_CONTENT_TYPE,
            emptyTitle = CoreRes.string.empty_albums.toTextSpec(),
            emptyDescription = CoreRes.string.empty_albums_explanations.toTextSpec(),
            // TODO SORT V2: Use specific sort list
            sortOptions = SortType.Generic.ALL,
        ) { element ->
            BigPreviewComposable(
                modifier = Modifier
                    .animateItem(),
                cover = element.cover,
                title = element.name.toTextSpec(),
                text = element.artist.toTextSpec(),
                onClick = {
                    navigateToAlbum(element.id)
                },
                imageSize = null,
                onLongClick = {
                    mainPageViewModel.toggleElementInSelection(
                        id = element.id.toString(),
                        mode = SelectionMode.Album,
                    )
                },
                isSelected = multiSelectionState.selectedIds.contains(element.id.toString()),
                isSelectionModeOn = multiSelectionState.totalSelected > 0,
            )
        }
    }
)

private const val ALL_ALBUMS_CONTENT_TYPE: String = "ALL_ALBUMS_CONTENT_TYPE"
