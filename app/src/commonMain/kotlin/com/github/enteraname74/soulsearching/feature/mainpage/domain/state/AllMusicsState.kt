package com.github.enteraname74.soulsearching.feature.mainpage.domain.state

import androidx.paging.PagingData
import com.github.enteraname74.soulsearching.domain.model.CachedPlayedListUiSpec
import com.github.enteraname74.soulsearching.domain.model.MonthMusicsPreview
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.domain.model.SortDirection
import com.github.enteraname74.soulsearching.domain.model.SortType
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.composable.SortUiSpec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * UI State of the all musics tab on the main page.
 */
data class AllMusicsState(
    val musics: Flow<PagingData<Music>> = flowOf(),
    var monthMusicPreviews: List<MonthMusicsPreview> = listOf(),
    val cachedPlayedListUiSpec: CachedPlayedListUiSpec? = null,
    val sortUiSpec: SortUiSpec<SortType.Music> = SortUiSpec(
        options = SortType.Music.ALL,
        setSortType = { },
        toggleSortDirection = { },
        sortType = SortType.DEFAULT,
        sortDirection = SortDirection.DEFAULT,
    ),
)
