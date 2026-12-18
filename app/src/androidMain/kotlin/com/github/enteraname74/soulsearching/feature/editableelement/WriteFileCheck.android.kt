package com.github.enteraname74.soulsearching.feature.editableelement

import android.content.ContentUris
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.domain.model.settings.SoulSearchingSettings
import com.github.enteraname74.soulsearching.domain.repository.SettingsRepository
import com.github.enteraname74.soulsearching.model.utils.AndroidUtils

@Composable
actual fun WriteFilesCheck(
    onSave: () -> Unit,
    musicsToSave: List<Music>,
    conditionToAskWriteFiles: () -> Boolean,
    settingsRepository: SettingsRepository,
    content: @Composable (onSave: () -> Unit) -> Unit,
) {
    val context = LocalContext.current
    val settingsFlow = remember(settingsRepository) { settingsRepository.observeSettings() }
    val settings by settingsFlow.collectAsState(initial = SoulSearchingSettings())

    /*
    The save callback is handed to child composables that may keep an older instance of it,
    so it must read the latest values when invoked instead of capturing them at composition.
     */
    val currentSettings by rememberUpdatedState(settings)
    val currentOnSave by rememberUpdatedState(onSave)
    val currentMusicsToSave by rememberUpdatedState(musicsToSave)
    val currentConditionToAskWriteFiles by rememberUpdatedState(conditionToAskWriteFiles)

    val resultWriteFileLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { _ ->
            /*
            We accept the finish action even if the user doesn't want to write the file modification on the device (it will
            just not do it then)
            */
            currentOnSave()
        }

    val acceptWriteFile: () -> Unit = remember(context, resultWriteFileLauncher) {
        acceptWriteFile@{
            if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                currentSettings.isMusicFileModificationOn &&
                currentConditionToAskWriteFiles()
            ) {
                val uris: List<Uri> = currentMusicsToSave.mapNotNull { music ->
                    music.localPath?.let { path ->
                        ContentUris.withAppendedId(
                            MediaStore.Audio.Media.getContentUri("external"),
                            AndroidUtils.musicPathToMediaId(context = context, musicPath = path),
                        )
                    }
                }

                if (uris.isEmpty()) {
                    currentOnSave()
                    return@acceptWriteFile
                }

                val intent = MediaStore.createWriteRequest(context.contentResolver, uris)
                val intentSenderRequest = IntentSenderRequest.Builder(intent.intentSender).build()
                resultWriteFileLauncher.launch(intentSenderRequest)
            } else {
                currentOnSave()
            }
        }
    }

    content(acceptWriteFile)
}
