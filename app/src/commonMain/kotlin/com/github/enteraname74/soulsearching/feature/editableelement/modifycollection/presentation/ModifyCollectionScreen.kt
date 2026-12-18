package com.github.enteraname74.soulsearching.feature.editableelement.modifycollection.presentation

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
import com.github.enteraname74.soulsearching.coreui.screen.SoulLoadingScreen
import com.github.enteraname74.soulsearching.feature.editableelement.composable.EditableElementView
import com.github.enteraname74.soulsearching.feature.editableelement.modifycollection.domain.ModifyCollectionViewModel
import com.github.enteraname74.soulsearching.feature.editableelement.modifycollection.domain.state.ModifyCollectionFormState
import com.github.enteraname74.soulsearching.feature.editableelement.modifycollection.domain.state.ModifyCollectionNavigationState
import com.github.enteraname74.soulsearching.feature.editableelement.modifycollection.domain.state.ModifyCollectionState
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.*
import com.github.enteraname74.soulsearching.coreui.strings.SoulText
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec
import com.github.enteraname74.soulsearching.coreui.theme.color.SoulSearchingColorTheme
import com.github.enteraname74.soulsearching.domain.utils.DateUiUtils

@Composable
fun ModifyCollectionRoute(
    viewModel: ModifyCollectionViewModel,
    onNavigationState: (ModifyCollectionNavigationState) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val formState by viewModel.formState.collectAsState()
    val navigationState by viewModel.navigationState.collectAsState()
    val bottomSheetState: SoulBottomSheet? by viewModel.bottomSheetState.collectAsState()
    bottomSheetState?.BottomSheet()

    LaunchedEffect(navigationState) {
        onNavigationState(navigationState)
        viewModel.consumeNavigation()
    }

    when {
        state is ModifyCollectionState.Data && formState is ModifyCollectionFormState.Data -> {
            EditableElementView(
                title = CoreRes.string.collection_information.toTextSpec(),
                coverSectionTitle = CoreRes.string.collection_cover.toTextSpec(),
                onSwitchModeType = viewModel::switchCoverEditModeType,
                navigateBack = viewModel::navigateBack,
                onSelectCover = viewModel::showCoversBottomSheet,
                onValidateModification = viewModel::updateCollection,
                isValid = {
                    (formState as ModifyCollectionFormState.Data).isFormValid() &&
                        (state as ModifyCollectionState.Data).coverEditMode.isValid()
                },
                textFields = (formState as ModifyCollectionFormState.Data).textFields,
                coverEditMode = (state as ModifyCollectionState.Data).coverEditMode,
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
                            text = CoreRes.string.collection_creation_date.toTextSpec(
                                DateUiUtils.formatToReadableDate(
                                    (state as ModifyCollectionState.Data).initialCollection.collection.addedDate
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
        state is ModifyCollectionState.Loading -> SoulLoadingScreen(navigateBack = viewModel::navigateBack)
    }
}
