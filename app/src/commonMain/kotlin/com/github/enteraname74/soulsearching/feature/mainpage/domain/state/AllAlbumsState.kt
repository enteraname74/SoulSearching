package com.github.enteraname74.soulsearching.feature.mainpage.domain.state

import androidx.paging.PagingData
import com.github.enteraname74.soulsearching.domain.model.AlbumPreview
import com.github.enteraname74.soulsearching.domain.model.SortDirection
import com.github.enteraname74.soulsearching.domain.model.SortType
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.composable.SortUiSpec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Manage elements related to albums.
 */
data class AllAlbumsState(
    val albums: Flow<PagingData<AlbumPreview>> = flowOf(),
    val sortUiSpec: SortUiSpec<SortType.Album> = SortUiSpec(
        options = SortType.Album.ALL,
        setSortType = { },
        toggleSortDirection = { },
        sortType = SortType.DEFAULT,
        sortDirection = SortDirection.DEFAULT,
    ),
)
