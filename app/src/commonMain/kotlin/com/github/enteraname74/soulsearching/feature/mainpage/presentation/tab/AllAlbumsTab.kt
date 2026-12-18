package com.github.enteraname74.soulsearching.feature.mainpage.presentation.tab

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.paging.compose.collectAsLazyPagingItems
import com.github.enteraname74.soulsearching.composables.BigPreviewComposable
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.albums
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.empty_albums
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.empty_albums_explanations
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.feature.mainpage.domain.model.ElementEnum
import com.github.enteraname74.soulsearching.feature.mainpage.domain.model.PagerScreen
import com.github.enteraname74.soulsearching.feature.mainpage.domain.state.AllAlbumsState
import com.github.enteraname74.soulsearching.feature.mainpage.domain.viewmodel.MainPageViewModel
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.composable.MainPageListPaged
import com.github.enteraname74.soulsearching.feature.multiselection.SelectionMode
import com.github.enteraname74.soulsearching.feature.multiselection.state.MultiSelectionState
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
            sortUiSpec = albumState.sortUiSpec,
            key = { it?.id },
            contentType = ALL_ALBUMS_CONTENT_TYPE,
            emptyTitle = CoreRes.string.empty_albums.toTextSpec(),
            emptyDescription = CoreRes.string.empty_albums_explanations.toTextSpec(),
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
