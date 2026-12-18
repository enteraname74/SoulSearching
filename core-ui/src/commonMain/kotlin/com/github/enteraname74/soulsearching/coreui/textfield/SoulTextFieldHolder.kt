package com.github.enteraname74.soulsearching.coreui.textfield

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import com.github.enteraname74.soulsearching.coreui.strings.SoulTextSpec

abstract class SoulTextFieldHolder(
    val id: String,
    initialValue: String = "",
    private val getLabel: @Composable () -> SoulTextSpec?,
    private val getError: @Composable () -> SoulTextSpec?,
    private val getColors: @Composable () -> SoulTextFieldColors,
    private val onChange: (newValue: String) -> Unit,
    private val isValid: (value: String) -> Boolean = { true },
) {
    /**
     * Holds the text (and selection) of the field.
     */
    val textFieldState: TextFieldState = TextFieldState(initialText = initialValue)

    /**
     * Current text of the field. Backed by [textFieldState], so reading it is observable.
     */
    val value: String
        get() = textFieldState.text.toString()

    /**
     * Last value that was either notified through [onValueChanged] or set with [updateValue].
     * Used to only notify user changes.
     */
    private var lastKnownValue: String = initialValue

    val label: SoulTextSpec?
        @Composable
        get() = getLabel()

    val error: SoulTextSpec?
        @Composable
        get() = getError()

    val isInError: Boolean by derivedStateOf { !isValid(value) }

    val colors: SoulTextFieldColors
        @Composable
        get() = getColors()

    fun isValid(): Boolean = isValid(value)

    /**
     * Set the value programmatically. Does not trigger [onValueChanged].
     */
    fun updateValue(newValue: String) {
        lastKnownValue = newValue
        textFieldState.setTextAndPlaceCursorAtEnd(newValue)
    }

    /**
     * Called when the user changes the value of the field.
     */
    open fun onValueChanged(newValue: String) {
        onChange(newValue)
    }

    /**
     * Calls [onValueChanged] when the text of [textFieldState] is changed by the user.
     * Must be called by the [TextField] implementations.
     */
    @Composable
    protected fun ObserveUserChanges() {
        LaunchedEffect(textFieldState) {
            snapshotFlow { textFieldState.text.toString() }
                .collect { newValue ->
                    if (newValue != lastKnownValue) {
                        lastKnownValue = newValue
                        onValueChanged(newValue)
                    }
                }
        }
    }

    @Composable
    abstract fun TextField(
        modifier: Modifier,
        focusManager: FocusManager,
    )
}
