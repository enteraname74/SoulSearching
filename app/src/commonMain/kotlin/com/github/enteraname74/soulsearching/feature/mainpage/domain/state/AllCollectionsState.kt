package com.github.enteraname74.soulsearching.feature.mainpage.domain.state

import androidx.paging.PagingData
import com.github.enteraname74.soulsearching.domain.model.CollectionPreview
import com.github.enteraname74.soulsearching.domain.model.SortDirection
import com.github.enteraname74.soulsearching.domain.model.SortType
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.composable.SortUiSpec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

data class AllCollectionsState(
    val collections: Flow<PagingData<CollectionPreview>> = flowOf(),
    val sortUiSpec: SortUiSpec<SortType.Collection> = SortUiSpec(
        options = SortType.Collection.ALL,
        setSortType = { },
        toggleSortDirection = { },
        sortType = SortType.DEFAULT,
        sortDirection = SortDirection.DEFAULT,
    ),
)
