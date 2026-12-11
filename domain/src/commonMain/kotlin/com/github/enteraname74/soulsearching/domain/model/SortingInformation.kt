package com.github.enteraname74.soulsearching.domain.model

data class SortingInformation<T : SortType>(
    val type: T,
    val direction: SortDirection,
)
