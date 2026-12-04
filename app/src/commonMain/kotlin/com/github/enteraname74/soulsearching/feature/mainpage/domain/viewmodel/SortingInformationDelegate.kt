package com.github.enteraname74.soulsearching.feature.mainpage.domain.viewmodel

import com.github.enteraname74.soulsearching.domain.model.SortDirection
import com.github.enteraname74.soulsearching.domain.model.SortType
import com.github.enteraname74.soulsearching.domain.model.SortingInformation
import com.github.enteraname74.soulsearching.domain.model.settings.SoulSearchingSettings
import com.github.enteraname74.soulsearching.domain.repository.SettingsRepository
import com.github.enteraname74.soulsearching.domain.util.WorkDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

interface SortingInformationDelegate {
    val musicSortingInformation: Flow<SortingInformation<SortType.Music>>
    val artistSortingInformation: Flow<SortingInformation<SortType.Generic>>
    val albumSortingInformation: Flow<SortingInformation<SortType.Generic>>
    val playlistSortingInformation: Flow<SortingInformation<SortType.Generic>>
    val collectionSortingInformation: Flow<SortingInformation<SortType.Generic>>

    fun setMusicSortType(type: SortType.Music)
    fun setArtistSortType(type: SortType.Generic)
    fun setAlbumSortType(type: SortType.Generic)
    fun setPlaylistSortType(type: SortType.Generic)
    fun setCollectionSortType(type: SortType.Generic)

    fun setMusicSortDirection(direction: SortDirection)
    fun setArtistSortDirection(direction: SortDirection)
    fun setAlbumSortDirection(direction: SortDirection)
    fun setPlaylistSortDirection(direction: SortDirection)
    fun setCollectionSortDirection(direction: SortDirection)
}

class SortingInformationDelegateImpl(
    private val settingsRepository: SettingsRepository,
    workDispatcher: WorkDispatcher,
) : SortingInformationDelegate {
    private val scope = CoroutineScope(workDispatcher.dispatcher)
    private fun <T : SortType> settingsFlow(selector: (SoulSearchingSettings) -> SoulSearchingSettings.SortSetup<T>) =
        settingsRepository.observeSettings().map { settings -> selector(settings).let { SortingInformation(it.type, it.direction) } }

    override val musicSortingInformation: Flow<SortingInformation<SortType.Music>> = settingsFlow { it.musicSortSetup }
    override val artistSortingInformation: Flow<SortingInformation<SortType.Generic>> = settingsFlow { it.artistSortSetup }
    override val albumSortingInformation: Flow<SortingInformation<SortType.Generic>> = settingsFlow { it.albumSortSetup }
    override val playlistSortingInformation: Flow<SortingInformation<SortType.Generic>> = settingsFlow { it.playlistSortSetup }
    override val collectionSortingInformation: Flow<SortingInformation<SortType.Generic>> = settingsFlow { it.collectionSortSetup }

    override fun setMusicSortType(type: SortType.Music) {
        scope.launch { settingsRepository.setMusicSortType(type) }
    }

    override fun setArtistSortType(type: SortType.Generic) {
        scope.launch { settingsRepository.setArtistSortType(type) }
    }

    override fun setAlbumSortType(type: SortType.Generic) {
        scope.launch { settingsRepository.setAlbumSortType(type) }
    }

    override fun setPlaylistSortType(type: SortType.Generic) {
        scope.launch { settingsRepository.setPlaylistSortType(type) }
    }

    override fun setCollectionSortType(type: SortType.Generic) {
        scope.launch { settingsRepository.setCollectionSortType(type) }
    }

    override fun setMusicSortDirection(direction: SortDirection) {
        scope.launch { settingsRepository.setMusicSortDirection(direction) }
    }

    override fun setArtistSortDirection(direction: SortDirection) {
        scope.launch { settingsRepository.setArtistSortDirection(direction) }
    }

    override fun setAlbumSortDirection(direction: SortDirection) {
        scope.launch { settingsRepository.setAlbumSortDirection(direction) }
    }

    override fun setPlaylistSortDirection(direction: SortDirection) {
        scope.launch { settingsRepository.setPlaylistSortDirection(direction) }
    }

    override fun setCollectionSortDirection(direction: SortDirection) {
        scope.launch { settingsRepository.setCollectionSortDirection(direction) }
    }
}
