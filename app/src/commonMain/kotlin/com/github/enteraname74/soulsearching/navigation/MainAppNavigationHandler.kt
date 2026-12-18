package com.github.enteraname74.soulsearching.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.github.enteraname74.soulsearching.composables.bottomsheets.BottomSheetsNavigationHandler
import com.github.enteraname74.soulsearching.coreui.loading.LoadingManager
import com.github.enteraname74.soulsearching.di.injectElement
import com.github.enteraname74.soulsearching.ext.isPreviousScreenAPlaylistDetails
import com.github.enteraname74.soulsearching.feature.addtoplaylist.AddToPlaylistDestination
import com.github.enteraname74.soulsearching.feature.editableelement.ModifyElementNavigationHandler
import com.github.enteraname74.soulsearching.feature.mainpage.presentation.MainPageDestination
import com.github.enteraname74.soulsearching.feature.multipleartistschoice.MultipleArtistsChoiceDestination
import com.github.enteraname74.soulsearching.feature.multipleartistschoice.MultipleArtistsChoiceNavScope
import com.github.enteraname74.soulsearching.feature.musiclistdetail.MusicListDetailDestination
import com.github.enteraname74.soulsearching.feature.search.all.SearchAllDestination
import com.github.enteraname74.soulsearching.feature.search.musics.SearchMusicsDestination
import com.github.enteraname74.soulsearching.feature.settings.SettingsNavigationHandler
import com.github.enteraname74.soulsearching.theme.ColorThemeManager

@Composable
fun MainAppNavigationHandler(
    backStack: NavBackStack<NavKey>,
    navigator: Navigator,
    loadingManager: LoadingManager = injectElement(),
    colorThemeManager: ColorThemeManager = injectElement(),
) {
    val entryProvider = buildEntryProvider(
        navigator = navigator,
    )
    val isLoading: Boolean by loadingManager.state.collectAsStateWithLifecycle()
    val bottomSheetStrategy = remember { BottomSheetSceneStrategy<NavKey>() }
    val hostLifecycleOwner = LocalLifecycleOwner.current
    val overlaySceneStrategy = remember(hostLifecycleOwner) { OverlaySceneStrategy<NavKey>(hostLifecycleOwner) }

    NavDisplay(
        modifier = Modifier
            .fillMaxSize(),
        backStack = backStack,
        sceneStrategies = listOf(
            bottomSheetStrategy,
            overlaySceneStrategy,
        ),
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        onBack = {
            if (isLoading) return@NavDisplay

            if (!navigator.isPreviousScreenAPlaylistDetails()) {
                colorThemeManager.removePlaylistTheme()
            }
            navigator.pop()

        },
        transitionSpec = {
            NavigationAnimations.default
        },
        popTransitionSpec = {
            NavigationAnimations.default
        },
        entryProvider = entryProvider,
    )
}

private fun buildEntryProvider(
    navigator: Navigator,
): (NavKey) -> NavEntry<NavKey> = entryProvider {
    MainPageDestination.register(
        entryProviderScope = this,
        navigator = navigator,
    )

    MultipleArtistsChoiceDestination.register(
        entryProviderScope = this,
        navScope = object : MultipleArtistsChoiceNavScope {
            override fun toApp() {
                // no-op
            }

            override fun navigateBack() {
                navigator.pop()
            }
        }
    )

    SettingsNavigationHandler.register(
        entryProviderScope = this,
        navigator = navigator,
    )

    ModifyElementNavigationHandler.register(
        entryProviderScope = this,
        navigator = navigator,
    )

    MusicListDetailDestination.register(
        entryProviderScope = this,
        navigator = navigator,
    )

    BottomSheetsNavigationHandler.register(
        entryProviderScope = this,
        navigator = navigator,
    )

    AddToPlaylistDestination.register(
        entryProviderScope = this,
        navigator = navigator,
    )

    SearchAllDestination.register(
        entryProviderScope = this,
        navigator = navigator,
    )

    SearchMusicsDestination.register(
        entryProviderScope = this,
        navigator = navigator,
    )
}
