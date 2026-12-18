package com.github.enteraname74.soulsearching.coreui.slider

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.theme.color.SoulSearchingColorTheme
import kotlin.math.max

@Composable
fun SoulSlider(
    maxValue: Float,
    value: Float,
    onThumbDragged: (tmpPosition: Float?) -> Unit,
    onValueChanged: (newValue: Float) -> Unit,
    modifier: Modifier = Modifier,
    minValue: Float = 0f,
    steps: Int = 0,
    sliderColors: SliderColors = SliderDefaults.colors(
        thumbColor = SoulSearchingColorTheme.colorScheme.text,
        activeTrackColor = SoulSearchingColorTheme.colorScheme.text,
        inactiveTrackColor = SoulSearchingColorTheme.colorScheme.surface,
        activeTickColor = SoulSearchingColorTheme.colorScheme.text,
        inactiveTickColor = SoulSearchingColorTheme.colorScheme.surface,
    )
) {
    val fixedMin = max(0f, minValue)
    val fixedMax = max(maxValue, 0f)
    val coercedValue = value.coerceIn(fixedMin, fixedMax)

    val interactionSource = remember { MutableInteractionSource() }

    // Recreated when the range or steps change (e.g. a new song with another duration).
    val sliderState = remember(steps, fixedMin, fixedMax) {
        SliderState(
            value = coercedValue,
            steps = steps,
            trackRange = fixedMin..fixedMax,
        )
    }

    // True while the user drags or taps the slider: external updates must not move the thumb.
    var isUserChanging by remember { mutableStateOf(false) }

    // Only follow the external value when it changes. Releasing the thumb must not move it back
    // to the previous value while the new one is not received yet.
    LaunchedEffect(sliderState, coercedValue) {
        if (!isUserChanging) sliderState.value = coercedValue
    }

    Slider(
        state = sliderState,
        modifier = modifier,
        onValueChange = { tmpPosition ->
            isUserChanging = true
            sliderState.value = tmpPosition
            onThumbDragged(tmpPosition)
        },
        onValueChangeFinished = {
            if (isUserChanging) onValueChanged(sliderState.value)
            isUserChanging = false
            onThumbDragged(null)
        },
        colors = sliderColors,
        interactionSource = interactionSource,
        thumb = {
            SliderDefaults.Thumb(
                interactionSource = interactionSource,
                modifier = Modifier
                    .padding(
                        top = 2.dp,
                    ),
                thumbSize = DpSize(
                    width = UiConstants.ImageSize.verySmall,
                    height = UiConstants.ImageSize.verySmall
                ),
                colors = sliderColors
            )
        },
        track = { state ->
            SliderDefaults.Track(
                sliderState = state,
                trackInsideCornerSize = 0.dp,
                drawStopIndicator = null,
                thumbTrackGapSize = 0.dp,
                modifier = Modifier.height(TrackHeight),
                colors = sliderColors,
            )
        }
    )
}

private val TrackHeight = 3.dp
