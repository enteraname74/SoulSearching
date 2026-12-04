package com.github.enteraname74.soulsearching.feature.mainpage.presentation.tab

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.paging.compose.collectAsLazyPagingItems
import com.github.enteraname74.soulsearching.composables.BigPreviewComposable
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.artists
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.empty_artists
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.empty_artists_explanations
import com.github.enteraname74.soulsearching.coreui.strings.SoulTexts
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.domain.model.SortDirection
import com.github.enteraname74.soulsearching.domain.model.SortType
import com.github.enteraname74.soulsearching.feature.mainpage.domain.model.ElementEnum
import com.github.enteraname74.soulsearching.feature.mainpage.domain.model.PagerScreen
import com.github.enteraname74.soulsearching.feature.mainpage.domain.state.AllArtistsState
import com.github.enteraname74.soulsearching.feature.mainpage.domain.viewmodel.MainPageViewModel
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.composable.MainPageListPaged
import com.github.enteraname74.soulsearching.feature.multiselection.SelectionMode
import com.github.enteraname74.soulsearching.feature.multiselection.state.MultiSelectionState
import kotlin.uuid.Uuid

fun allArtistsTab(
    mainPageViewModel: MainPageViewModel,
    navigateToArtist: (artistId: Uuid) -> Unit,
): PagerScreen = PagerScreen(
    type = ElementEnum.ARTISTS,
    screen = {

        val artistState: AllArtistsState by mainPageViewModel.allArtistsState.collectAsState()
        val multiSelectionState: MultiSelectionState by mainPageViewModel.multiSelectionState.collectAsState()

        val artists = artistState.artists.collectAsLazyPagingItems()
        MainPageListPaged(
            list = artists,
            title = CoreRes.string.artists.toTextSpec(),
            toggleSortDirection = {
                val newDirection =
                    if (artistState.sortDirection == SortDirection.ASC) {
                        SortDirection.DESC
                    } else {
                        SortDirection.ASC
                    }
                mainPageViewModel.setArtistSortDirection(newDirection)
            },
            setSortType = mainPageViewModel::setArtistSortType,
            sortType = artistState.sortType,
            sortDirection = artistState.sortDirection,
            key = { it?.id },
            contentType = ALL_ARTISTS_CONTENT_TYPE,
            emptyTitle = CoreRes.string.empty_artists.toTextSpec(),
            emptyDescription = CoreRes.string.empty_artists_explanations.toTextSpec(),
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
                    navigateToArtist(element.id)
                },
                onLongClick = {
                    mainPageViewModel.toggleElementInSelection(
                        id = element.id.toString(),
                        mode = SelectionMode.Artist,
                    )
                },
                isSelected = multiSelectionState.selectedIds.contains(element.id.toString()),
                isSelectionModeOn = multiSelectionState.totalSelected > 0,
            )
        }
    }
)

private const val ALL_ARTISTS_CONTENT_TYPE = "ALL_ARTISTS_CONTENT_TYPE"
