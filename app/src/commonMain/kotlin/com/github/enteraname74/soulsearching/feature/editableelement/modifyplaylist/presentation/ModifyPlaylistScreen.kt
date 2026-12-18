package com.github.enteraname74.soulsearching.feature.editableelement.modifyplaylist.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.bottomsheet.SoulBottomSheet
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.playlist_cover
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.playlist_creation_date
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.playlist_information
import com.github.enteraname74.soulsearching.coreui.screen.SoulLoadingScreen
import com.github.enteraname74.soulsearching.coreui.strings.SoulText
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.coreui.theme.color.SoulSearchingColorTheme
import com.github.enteraname74.soulsearching.domain.utils.DateUiUtils
import com.github.enteraname74.soulsearching.feature.editableelement.composable.EditableElementView
import com.github.enteraname74.soulsearching.feature.editableelement.domain.CoverEditMode
import com.github.enteraname74.soulsearching.feature.editableelement.modifyplaylist.domain.ModifyPlaylistViewModel
import com.github.enteraname74.soulsearching.feature.editableelement.modifyplaylist.domain.state.ModifyPlaylistFormState
import com.github.enteraname74.soulsearching.feature.editableelement.modifyplaylist.domain.state.ModifyPlaylistNavigationState
import com.github.enteraname74.soulsearching.feature.editableelement.modifyplaylist.domain.state.ModifyPlaylistState

@Composable
fun ModifyPlaylistRoute(
    viewModel: ModifyPlaylistViewModel,
    onNavigationState: (ModifyPlaylistNavigationState) -> Unit,
) {
    val state: ModifyPlaylistState by viewModel.state.collectAsState()
    val formState: ModifyPlaylistFormState by viewModel.formState.collectAsState()
    val navigationState: ModifyPlaylistNavigationState by viewModel.navigationState.collectAsState()

    val bottomSheetState: SoulBottomSheet? by viewModel.bottomSheetState.collectAsState()
    bottomSheetState?.BottomSheet()

    LaunchedEffect(navigationState) {
        onNavigationState(navigationState)
        viewModel.consumeNavigation()
    }

    ModifyPlaylistScreenView(
        state = state,
        formState = formState,
        navigateBack = viewModel::navigateBack,
        onSelectCover = viewModel::showCoversBottomSheet,
        onValidateModification = viewModel::updatePlaylist,
        onSwitchModeType = viewModel::switchCoverEditModeType,
    )
}

@Composable
private fun ModifyPlaylistScreenView(
    state: ModifyPlaylistState,
    formState: ModifyPlaylistFormState,
    navigateBack: () -> Unit,
    onSelectCover: (pos: Int) -> Unit,
    onValidateModification: () -> Unit,
    onSwitchModeType: (new: CoverEditMode.Type) -> Unit,
) {
    when {
        state is ModifyPlaylistState.Data && formState is ModifyPlaylistFormState.Data -> {
            EditableElementView(
                title = CoreRes.string.playlist_information.toTextSpec(),
                coverSectionTitle = CoreRes.string.playlist_cover.toTextSpec(),
                coverEditMode = state.coverEditMode,
                navigateBack = navigateBack,
                onSelectCover = onSelectCover,
                onValidateModification = onValidateModification,
                isValid = {
                    formState.isFormValid() && state.coverEditMode.isValid()
                },
                textFields = formState.textFields,
                onSwitchModeType = onSwitchModeType,
                extraFormTopContent = {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                bottom = UiConstants.Spacing.medium,
                            ),
                        verticalArrangement = Arrangement.spacedBy(UiConstants.Spacing.small)
                    ) {
                        SoulText(
                            text = CoreRes.string.playlist_creation_date.toTextSpec(
                                DateUiUtils.formatToReadableDate(
                                    state.initialPlaylist.playlist.addedDate
                                        .toEpochMilliseconds()
                                )
                            ),
                            style = UiConstants.Typography.bodyVerySmall,
                            color = SoulSearchingColorTheme.colorScheme.textSecondary,
                        )
                    }
                }
            )
        }

        state is ModifyPlaylistState.Loading -> SoulLoadingScreen(
            navigateBack = navigateBack,
        )
    }
}
