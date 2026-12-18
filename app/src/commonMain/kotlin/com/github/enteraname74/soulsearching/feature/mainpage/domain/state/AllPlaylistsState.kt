package com.github.enteraname74.soulsearching.feature.mainpage.domain.state

import androidx.paging.PagingData
import com.github.enteraname74.soulsearching.domain.model.PlaylistPreview
import com.github.enteraname74.soulsearching.domain.model.SortDirection
import com.github.enteraname74.soulsearching.domain.model.SortType
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.composable.SortUiSpec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Manage elements related to playlists.
 */
data class AllPlaylistsState(
    val playlists: Flow<PagingData<PlaylistPreview>> = flowOf(),
    val sortUiSpec: SortUiSpec<SortType.Playlist> = SortUiSpec(
        options = SortType.Playlist.ALL,
        setSortType = { },
        toggleSortDirection = { },
        sortType = SortType.DEFAULT,
        sortDirection = SortDirection.DEFAULT,
    ),
)
