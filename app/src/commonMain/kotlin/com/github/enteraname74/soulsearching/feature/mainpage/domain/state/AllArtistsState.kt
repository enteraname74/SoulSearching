package com.github.enteraname74.soulsearching.feature.mainpage.domain.state

import androidx.paging.PagingData
import com.github.enteraname74.soulsearching.domain.model.ArtistPreview
import com.github.enteraname74.soulsearching.domain.model.SortDirection
import com.github.enteraname74.soulsearching.domain.model.SortType
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.composable.SortUiSpec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Manage elements related to artists.
 */
data class AllArtistsState(
    val artists: Flow<PagingData<ArtistPreview>> = flowOf(),
    val sortUiSpec: SortUiSpec<SortType.Artist> = SortUiSpec(
        options = SortType.Artist.ALL,
        setSortType = { },
        toggleSortDirection = { },
        sortType = SortType.DEFAULT,
        sortDirection = SortDirection.DEFAULT,
    ),
)
