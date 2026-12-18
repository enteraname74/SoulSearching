package com.github.enteraname74.soulsearching.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.rememberLifecycleOwner
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.OverlayScene
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope

/**
 * An [OverlayScene] that renders its [entry] as is, above the previous entries.
 * The entry draws its own container (dialog, swipeable view…); the scene only keeps
 * what's behind it on screen.
 */
internal class OverlaySceneImpl<T : Any>(
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>,
    override val overlaidEntries: List<NavEntry<T>>,
    private val entry: NavEntry<T>,
    private val hostLifecycleOwner: LifecycleOwner,
) : OverlayScene<T> {
    override val entries: List<NavEntry<T>> = listOf(entry)

    override val content: @Composable (() -> Unit) = {
        /*
         * When coming back to an overlay from a regular scene (overlay -> detail page -> back),
         * NavDisplay ends up rendering the overlay under a scene lifecycle owner whose parent is
         * already destroyed: it stays INITIALIZED forever, so every collectAsStateWithLifecycle
         * of the entry stops collecting (frozen UI, navigation events never consumed).
         * We anchor the overlay lifecycle on the NavDisplay host instead.
         */
        val lifecycleOwner = rememberLifecycleOwner(parent = hostLifecycleOwner)
        CompositionLocalProvider(LocalLifecycleOwner provides lifecycleOwner) {
            entry.Content()
        }
    }

    override fun equals(other: Any?): Boolean =
        other is OverlaySceneImpl<*> && key == other.key

    override fun hashCode(): Int = key.hashCode()
}

/**
 * @param hostLifecycleOwner the lifecycle owner of the composable hosting the NavDisplay.
 * Overlay entries derive their lifecycle from it (see [OverlaySceneImpl.content]).
 */
class OverlaySceneStrategy<T : Any>(
    private val hostLifecycleOwner: LifecycleOwner,
) : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val lastEntry = entries.lastOrNull()
        if (lastEntry?.metadata?.get(OVERLAY_KEY) != true) return null
        return OverlaySceneImpl(
            key = lastEntry.contentKey,
            previousEntries = entries.dropLast(1),
            overlaidEntries = entries.dropLast(1),
            entry = lastEntry,
            hostLifecycleOwner = hostLifecycleOwner,
        )
    }

    companion object {
        fun overlay(): Map<String, Any> = mapOf(OVERLAY_KEY to true)

        private const val OVERLAY_KEY = "OVERLAY_KEY"
    }
}