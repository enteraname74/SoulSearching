package com.github.enteraname74.soulsearching.coreui.bottomsheet

import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.github.enteraname74.soulsearching.coreui.theme.color.SoulSearchingColorTheme
import com.github.enteraname74.soulsearching.coreui.utils.WindowSize
import com.github.enteraname74.soulsearching.coreui.utils.rememberWindowSize
import kotlinx.coroutines.launch

@Composable
fun SoulBottomSheetHandler(
    onClose: () -> Unit,
    colors: SoulBottomSheetColors = SoulBottomSheetDefaults.colors(),
    onRemoveRequest: (suspend () -> Unit) -> Unit = {},
    content: @Composable (closeWithAnim: (callback: () -> Unit) -> Unit) -> Unit,
) {
    val windowSize = rememberWindowSize()

    when (windowSize) {
        WindowSize.Large -> {
            SoulDrawer(
                onClose = onClose,
                colors = colors,
                onRemoveRequest = onRemoveRequest,
                content = content,
            )
        }
        else -> {
            BottomSheet(
                onClose = onClose,
                colors = colors,
                onRemoveRequest = onRemoveRequest,
                content = content,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomSheet(
    onClose: () -> Unit,
    colors: SoulBottomSheetColors = SoulBottomSheetDefaults.colors(),
    onRemoveRequest: (suspend () -> Unit) -> Unit = {},
    content: @Composable (closeWithAnim: (callback: () -> Unit) -> Unit) -> Unit,
) {
    val bottomSheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(bottomSheetState) {
        onRemoveRequest {
            bottomSheetState.hide()
        }
    }

    val closeWithAnim: (callback: () -> Unit) -> Unit = { callback ->
        coroutineScope.launch {
            bottomSheetState.hide()
        }.invokeOnCompletion {
            onClose()
            callback()
        }
    }

    ModalBottomSheet(
        modifier = Modifier
            .statusBarsPadding(),
        onDismissRequest = onClose,
        sheetState = bottomSheetState,
        shape = BOTTOM_SHEET_SHAPE,
        containerColor = colors.containerColor,
        contentColor = colors.contentColor,
        dragHandle = null,
    ) {
        content(closeWithAnim)
    }
}

object SoulBottomSheetDefaults {
    @Composable
    fun colors(): SoulBottomSheetColors = SoulBottomSheetColors(
        containerColor = SoulSearchingColorTheme.colorScheme.surface,
        contentColor = SoulSearchingColorTheme.colorScheme.text,
    )
}

data class SoulBottomSheetColors(
    val containerColor: Color,
    val contentColor: Color,
)

private val BOTTOM_SHEET_SHAPE: Shape = RoundedCornerShape(
    topStart = 14.0.dp,
    topEnd = 14.0.dp,
    bottomEnd = 0.0.dp,
    bottomStart = 0.0.dp
)
