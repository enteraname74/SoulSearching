package com.github.enteraname74.soulsearching.feature.settings.personalisation.player.presentation

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.button.SoulChoiceButtonData
import com.github.enteraname74.soulsearching.coreui.composable.SoulPlayerSpacer
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.manage_player_title
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.player_grey_out_past_songs
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.player_initial_launch_position
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.player_maximised_position
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.player_minimised_position
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.player_minimised_progression_title
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.player_rewind_title
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.player_swipe_title
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.player_volume
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.soul_mix_settings_title
import com.github.enteraname74.soulsearching.coreui.menu.SoulMenuDropdown
import com.github.enteraname74.soulsearching.coreui.menu.SoulMenuSwitch
import com.github.enteraname74.soulsearching.coreui.slider.SoulSlider
import com.github.enteraname74.soulsearching.coreui.strings.SoulText
import com.github.enteraname74.soulsearching.coreui.strings.SoulTextSpec
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.coreui.textfield.SoulTextFieldHolder
import com.github.enteraname74.soulsearching.coreui.theme.color.SoulSearchingColorTheme
import com.github.enteraname74.soulsearching.domain.model.settings.PlayerViewLaunchInitialPosition
import com.github.enteraname74.soulsearching.feature.settings.personalisation.player.domain.SettingsPlayerPersonalisationState
import com.github.enteraname74.soulsearching.feature.settings.personalisation.player.domain.SettingsPlayerPersonalisationViewModel
import com.github.enteraname74.soulsearching.feature.settings.presentation.composable.SettingPage
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsPlayerPersonalisationRoute(
    navigateBack: () -> Unit,
) {
    val viewModel: SettingsPlayerPersonalisationViewModel = koinViewModel()
    val state: SettingsPlayerPersonalisationState by viewModel.state.collectAsState()

    SettingsPlayerPersonalisationScreenView(
        navigateBack = navigateBack,
        state = state,
        togglePlayerSwipe = viewModel::togglePlayerSwipe,
        soulMixTextField = viewModel.soulMixTextField,
        toggleRewind = viewModel::toggleRewind,
        toggleMinimisedProgression = viewModel::toggleMinimisedProgression,
        setVolumePlayer = viewModel::setVolumePlayer,
        toggleGreyOutPastSongs = viewModel::toggleGreyOutPastSongs,
        setLaunchInitialPosition = viewModel::setLaunchInitialPosition,
    )
}

@Composable
private fun SettingsPlayerPersonalisationScreenView(
    navigateBack: () -> Unit,
    state: SettingsPlayerPersonalisationState,
    togglePlayerSwipe: () -> Unit,
    toggleRewind: () -> Unit,
    toggleMinimisedProgression: () -> Unit,
    setVolumePlayer: (Float) -> Unit,
    toggleGreyOutPastSongs: () -> Unit,
    setLaunchInitialPosition: (PlayerViewLaunchInitialPosition) -> Unit,
    soulMixTextField: SoulTextFieldHolder
) {

    val focusManager = LocalFocusManager.current

    SettingPage(
        modifier = Modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        focusManager.clearFocus()
                    }
                )
            },
        navigateBack = navigateBack,
        title = CoreRes.string.manage_player_title.toTextSpec(),
    ) {
        item {
            SoulMenuSwitch(
                title = CoreRes.string.player_swipe_title.toTextSpec(),
                toggleAction = togglePlayerSwipe,
                isChecked = state.isPlayerSwipeEnabled,
                maxLines = 3,
                padding = PaddingValues(
                    horizontal = UiConstants.Spacing.large,
                    vertical = UiConstants.Spacing.large,
                ),
            )
        }
        item {
            SoulMenuSwitch(
                title = CoreRes.string.player_rewind_title.toTextSpec(),
                toggleAction = toggleRewind,
                isChecked = state.isRewindEnabled,
                maxLines = 3,
                padding = PaddingValues(
                    horizontal = UiConstants.Spacing.large,
                    vertical = UiConstants.Spacing.large,
                ),
            )
        }
        item {
            SoulMenuSwitch(
                title = CoreRes.string.player_minimised_progression_title.toTextSpec(),
                toggleAction = toggleMinimisedProgression,
                isChecked = state.isMinimisedSongProgressionShown,
                maxLines = 3,
                padding = PaddingValues(
                    horizontal = UiConstants.Spacing.large,
                    vertical = UiConstants.Spacing.large,
                ),
            )
        }
        item {
            SoulMenuSwitch(
                title = CoreRes.string.player_grey_out_past_songs.toTextSpec(),
                toggleAction = toggleGreyOutPastSongs,
                isChecked = state.greyOutPastSongs,
                maxLines = 3,
                padding = PaddingValues(
                    horizontal = UiConstants.Spacing.large,
                    vertical = UiConstants.Spacing.large,
                ),
            )
        }
        item {
            SoulMenuDropdown(
                title = CoreRes.string.player_initial_launch_position.toTextSpec(),
                subTitle = null,
                padding = PaddingValues(
                    horizontal = UiConstants.Spacing.large,
                    vertical = UiConstants.Spacing.large,
                ),
                choices = PlayerViewLaunchInitialPosition.entries.map {
                    SoulChoiceButtonData(
                        icon = null,
                        data = it,
                        title = it.text(),
                    )
                },
                selectedChoiceName = state.launchInitialPosition.text(),
                onChoice = setLaunchInitialPosition,
            )
        }
        item {
            Column(
                modifier = Modifier
                    .padding(
                        horizontal = UiConstants.Spacing.large,
                        vertical = UiConstants.Spacing.veryLarge,
                    ),
                verticalArrangement = Arrangement.spacedBy(UiConstants.Spacing.small),
            ) {
                SoulText(
                    text = CoreRes.string.soul_mix_settings_title.toTextSpec(),
                    style = UiConstants.Typography.bodyTitle,
                    color = SoulSearchingColorTheme.colorScheme.onPrimary,
                )
                soulMixTextField.TextField(
                    focusManager = focusManager,
                    modifier = Modifier,
                )
            }
        }
        item {
            Column(
                modifier = Modifier
                    .padding(
                        horizontal = UiConstants.Spacing.large,
                        vertical = UiConstants.Spacing.veryLarge,
                    ),
                verticalArrangement = Arrangement.spacedBy(UiConstants.Spacing.small),
            ) {

                val uiVolume = state.playerVolume * 10

                SoulText(
                    text = CoreRes.string.player_volume.toTextSpec(),
                    style = UiConstants.Typography.bodyTitle,
                    color = SoulSearchingColorTheme.colorScheme.onPrimary,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(
                        UiConstants.Spacing.small,
                    )
                ) {
                    SoulText(
                        text = "${uiVolume.toInt()}".toTextSpec(),
                        color = SoulSearchingColorTheme.colorScheme.onPrimary,
                        style = UiConstants.Typography.body,
                    )
                    SoulSlider(
                        modifier = Modifier
                            .fillMaxWidth(),
                        minValue = 0f,
                        maxValue = 10f,
                        value = uiVolume,
                        onThumbDragged = { playerVolume ->
                            playerVolume?.let {
                                val fixedVolume = (it / 10).coerceIn(0f, 1f)
                                setVolumePlayer(fixedVolume)
                            }
                        },
                        onValueChanged = {
                            // update done on drag
                        }
                    )
                }
            }
        }
        item {
            SoulPlayerSpacer()
        }
    }
}

private fun PlayerViewLaunchInitialPosition.text(): SoulTextSpec =
    when (this) {
        PlayerViewLaunchInitialPosition.Expanded -> CoreRes.string.player_maximised_position.toTextSpec()
        PlayerViewLaunchInitialPosition.Minimised -> CoreRes.string.player_minimised_position.toTextSpec()
    }
