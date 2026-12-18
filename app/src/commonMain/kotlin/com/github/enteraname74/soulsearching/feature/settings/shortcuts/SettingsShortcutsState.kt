package com.github.enteraname74.soulsearching.feature.settings.shortcuts

import com.github.enteraname74.soulsearching.coreui.strings.SoulTextSpec
import org.jetbrains.compose.resources.StringArrayResource
import com.github.enteraname74.soulsearching.feature.settings.shortcuts.ext.commands
import com.github.enteraname74.soulsearching.feature.settings.shortcuts.ext.description
import com.github.enteraname74.soulsearching.features.playback.manager.PlaybackManager

data class SettingsShortcutsState(
    val shortcuts: List<Shortcut> = buildShortcuts(),
    val navigateBack: () -> Unit,
) {
    data class Shortcut(
        val commands: StringArrayResource,
        val description: SoulTextSpec,
    ) {
        companion object {
            fun fromKeyboardAction(keyboardAction: PlaybackManager.KeyboardAction): Shortcut =
                Shortcut(
                    commands = keyboardAction.commands(),
                    description = keyboardAction.description(),
                )
        }
    }

    companion object {
        fun buildShortcuts(): List<Shortcut> =
            PlaybackManager.KeyboardAction.entries.map {
                Shortcut.fromKeyboardAction(it)
            }
    }
}


