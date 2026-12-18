package com.github.enteraname74.soulsearching.feature.editableelement.modifymusic.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.bottomsheet.SoulBottomSheet
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.album_cover
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_cloud_alert
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_cloud_done
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_cloud_download
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.music_added_date
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.music_information
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.music_local_only
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.music_path
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.music_remote_only
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.music_synced_on_cloud
import com.github.enteraname74.soulsearching.coreui.image.SoulIcon
import com.github.enteraname74.soulsearching.coreui.screen.SoulLoadingScreen
import com.github.enteraname74.soulsearching.coreui.strings.SoulText
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.coreui.theme.color.SoulSearchingColorTheme
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.domain.utils.DateUiUtils
import com.github.enteraname74.soulsearching.feature.editableelement.WriteFilesCheck
import com.github.enteraname74.soulsearching.feature.editableelement.composable.EditableElementAddArtist
import com.github.enteraname74.soulsearching.feature.editableelement.composable.EditableElementView
import com.github.enteraname74.soulsearching.feature.editableelement.modifymusic.domain.ModifyMusicViewModel
import com.github.enteraname74.soulsearching.feature.editableelement.modifymusic.domain.state.ModifyMusicFormState
import com.github.enteraname74.soulsearching.feature.editableelement.modifymusic.domain.state.ModifyMusicNavigationState
import com.github.enteraname74.soulsearching.feature.editableelement.modifymusic.domain.state.ModifyMusicState

@Composable
fun ModifyMusicRoute(
    viewModel: ModifyMusicViewModel,
    onNavigationState: (ModifyMusicNavigationState) -> Unit,
) {
    val state: ModifyMusicState by viewModel.state.collectAsState()
    val formState: ModifyMusicFormState by viewModel.formState.collectAsState()
    val navigationState: ModifyMusicNavigationState by viewModel.navigationState.collectAsState()
    val bottomSheetState: SoulBottomSheet? by viewModel.bottomSheetState.collectAsState()

    bottomSheetState?.BottomSheet()

    LaunchedEffect(navigationState) {
        onNavigationState(navigationState)
        viewModel.consumeNavigation()
    }

    ModifyMusicScreenView(
        state = state,
        formState = formState,
        navigateBack = viewModel::navigateBack,
        onSelectCover = viewModel::showCoverBottomSheet,
        onValidateModification = viewModel::updateMusic,
        addArtistField = viewModel::addArtistField,
    )
}

@Composable
private fun CloudStatus(music: Music) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(UiConstants.Spacing.medium),
    ) {
        SoulIcon(
            color = SoulSearchingColorTheme.colorScheme.textSecondary,
            icon = when {
                music.isRemoteOnly -> CoreRes.drawable.ic_cloud_download
                music.isLocalOnly -> CoreRes.drawable.ic_cloud_alert
                else -> CoreRes.drawable.ic_cloud_done
            }
        )
        SoulText(
            text = when {
                music.isRemoteOnly -> CoreRes.string.music_remote_only.toTextSpec()
                music.isLocalOnly -> CoreRes.string.music_local_only.toTextSpec()
                else -> CoreRes.string.music_synced_on_cloud.toTextSpec()
            },
            style = UiConstants.Typography.bodyVerySmall,
            color = SoulSearchingColorTheme.colorScheme.textSecondary,
        )
    }
}

@Composable
fun MusicPathFooter(
    musicPath: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(UiConstants.Spacing.verySmall)
    ) {
        SoulText(
            text = CoreRes.string.music_path.toTextSpec(),
            style = UiConstants.Typography.bodyVerySmall,
            color = SoulSearchingColorTheme.colorScheme.textSecondary,
        )
        SoulText(
            text = musicPath.toTextSpec(),
            style = UiConstants.Typography.bodyVerySmall,
            color = SoulSearchingColorTheme.colorScheme.textSecondary,
        )
    }
}

@Composable
private fun ModifyMusicScreenView(
    state: ModifyMusicState,
    formState: ModifyMusicFormState,
    navigateBack: () -> Unit,
    onSelectCover: () -> Unit,
    onValidateModification: () -> Unit,
    addArtistField: () -> Unit,
) {
    when {
        state is ModifyMusicState.Data && formState is ModifyMusicFormState.Data -> {

            WriteFilesCheck(
                musicsToSave = listOf(
                    state.initialMusic
                ),
                onSave = onValidateModification,
            ) { onSave ->
                EditableElementView(
                    title = CoreRes.string.music_information.toTextSpec(),
                    coverSectionTitle = CoreRes.string.album_cover.toTextSpec(),
                    coverEditMode = state.coverEditMode,
                    navigateBack = navigateBack,
                    onSelectCover = { onSelectCover() },
                    onSwitchModeType = { },
                    onValidateModification = onSave,
                    isValid = {
                        formState.isFormValid() && state.coverEditMode.isValid()
                    },
                    textFields = formState.textFields,
                    extraFormBottomContent = {
                        EditableElementAddArtist(
                            onClick = addArtistField,
                        )
                    },
                    extraFormTopContent = {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    bottom = UiConstants.Spacing.medium,
                                ),
                            verticalArrangement = Arrangement.spacedBy(UiConstants.Spacing.small)
                        ) {
                            state.initialMusic.localPath?.let { localPath ->
                                MusicPathFooter(
                                    musicPath = localPath,
                                )
                            }

                            if (state.hasValidCloudInformation) {
                                CloudStatus(
                                    music = state.initialMusic
                                )
                            }

                            SoulText(
                                text = CoreRes.string.music_added_date.toTextSpec(
                                    DateUiUtils.formatToReadableDate(state.initialMusic.addedDate.toEpochMilliseconds())
                                ),
                                style = UiConstants.Typography.bodyVerySmall,
                                color = SoulSearchingColorTheme.colorScheme.textSecondary,
                            )
                        }
                    }
                )
            }
        }

        else -> SoulLoadingScreen(
            navigateBack = navigateBack,
        )
    }
}
