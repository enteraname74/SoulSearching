package com.github.enteraname74.soulsearching

import android.annotation.SuppressLint
import android.app.ComponentCaller
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.enteraname74.soulsearching.domain.usecase.CheckAndDeleteMusicsIfNotExistUseCase
import com.github.enteraname74.soulsearching.domain.usecase.cloud.CloudBackgroundSyncJob
import com.github.enteraname74.soulsearching.domain.util.WorkDispatcher
import com.github.enteraname74.soulsearching.features.playback.manager.PlaybackManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jaudiotagger.tag.TagOptionSingleton
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : AppCompatActivity() {
    private val applicationViewModel: ApplicationViewModel by viewModel()
    private val playbackManager: PlaybackManager by inject()
    private val workDispatcher: WorkDispatcher by inject()
    private val checkAndDeleteMusicsIfNotExistUseCase: CheckAndDeleteMusicsIfNotExistUseCase by inject()

    private val workScope = CoroutineScope(workDispatcher.dispatcher)

    private val cloudBackgroundSyncJob: CloudBackgroundSyncJob by inject()

    @SuppressLint("CoroutineCreationDuringComposition", "UnspecifiedRegisterReceiverFlag")
    override
    fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // For JAudiotagger to work on android.
        TagOptionSingleton.getInstance().isAndroid = true

        setContent {
            val state: ApplicationState by applicationViewModel.state.collectAsStateWithLifecycle()

            val readPermissionLauncher = permissionLauncher { isGranted ->
                applicationViewModel.onReadStorageStateChanged(isGranted)
            }

            val postNotificationLauncher = permissionLauncher { isGranted ->
                applicationViewModel.onNotificationStateChanged(isGranted)
            }

            if (!state.hasPermissions) {
                SideEffect {
                    checkAndAskMissingPermissions(
                        isReadPermissionGranted = state.hasReadStoragePermission,
                        isPostNotificationGranted = state.hasNotificationPermissions,
                        readPermissionLauncher = readPermissionLauncher,
                        postNotificationLauncher = postNotificationLauncher,
                    )
                }
            }
            SoulSearchingApplication()
        }

        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }
    }

    /**
     * Build a permission launcher.
     */
    @Composable
    private fun permissionLauncher(
        onResult: (Boolean) -> Unit
    ): ManagedActivityResultLauncher<String, Boolean> {
        return rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            onResult(isGranted)
        }
    }

    /**
     * Check and ask for missing permissions.
     */
    private fun checkAndAskMissingPermissions(
        isReadPermissionGranted: Boolean,
        isPostNotificationGranted: Boolean,
        readPermissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
        postNotificationLauncher: ManagedActivityResultLauncher<String, Boolean>,
    ) {
        if (!isReadPermissionGranted) {
            readPermissionLauncher.launch(
                if (Build.VERSION.SDK_INT >= 33) {
                    android.Manifest.permission.READ_MEDIA_AUDIO
                } else {
                    android.Manifest.permission.READ_EXTERNAL_STORAGE
                }
            )
        }

        if (!isPostNotificationGranted && (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)) {
            postNotificationLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            val checkAndDeleteMusics = checkAndDeleteMusicsIfNotExistUseCase
            workScope.launch {
                checkAndDeleteMusics()
            }
        } catch (_: RuntimeException) {

        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            workScope.launch {
                playbackManager.stopPlayback(resetPlayedList = false)
            }
            workScope.launch {
                cloudBackgroundSyncJob.launchIfPossible(syncStats = true)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onNewIntent(intent: Intent, caller: ComponentCaller) {
        super.onNewIntent(intent, caller)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent) {
        if (intent.action == Intent.ACTION_VIEW) {
            val uri: Uri? = intent.data
            if (uri != null) {
                applicationViewModel.handleMusicLink(uri.toString())
            }
        }

        intent.data = null
    }
}
