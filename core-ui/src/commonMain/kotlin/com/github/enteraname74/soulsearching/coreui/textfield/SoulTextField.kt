package com.github.enteraname74.soulsearching.coreui.textfield

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.github.enteraname74.soulsearching.coreui.UiConstants
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.CoreRes
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_visibility
import com.github.enteraname74.soulsearching.coreui.core_ui.generated.resources.ic_visibility_off
import com.github.enteraname74.soulsearching.coreui.ext.clickableWithHandCursor
import com.github.enteraname74.soulsearching.coreui.image.SoulIcon
import com.github.enteraname74.soulsearching.coreui.keyboard.blockGlobalKeyboardShortcutsWhileFocused
import com.github.enteraname74.soulsearching.coreui.strings.SoulText
import com.github.enteraname74.soulsearching.coreui.strings.SoulTextSpec
import com.github.enteraname74.soulsearching.coreui.strings.toTextSpec

@Composable
fun SoulTextField(
    state: TextFieldState,
    error: SoulTextSpec?,
    isInError: Boolean,
    isReadOnly: Boolean,
    labelName: SoulTextSpec?,
    focusManager: FocusManager,
    modifier: Modifier = Modifier,
    colors: SoulTextFieldColors = SoulTextFieldDefaults.secondaryColors(),
    style: SoulTextFieldStyle,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Done,
    ),
    /**
     * Called when the Done action of the keyboard is pressed.
     * Other actions (like Next) keep their default behavior.
     */
    onKeyboardAction: KeyboardActionHandler = KeyboardActionHandler { focusManager.clearFocus() },
    isPassword: Boolean = false,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    inputTransformation: InputTransformation? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val textSelectionColors = TextSelectionColors(
        handleColor = colors.selectionContentColor,
        backgroundColor = colors.selectionContainerColor,
    )

    var isPasswordShown by rememberSaveable {
        mutableStateOf(false)
    }

    val finalTrailingIcon: @Composable (() -> Unit)? = if (isPassword) {
        {
            PasswordTrailingIcon(
                isPasswordShown = isPasswordShown,
                togglePasswordVisibility = {
                    isPasswordShown = !isPasswordShown
                },
                color = colors.contentColor,
            )
        }
    } else {
        trailingIcon
    }

    val materialColors = TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        errorContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        focusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        errorIndicatorColor = Color.Transparent,
        focusedTextColor = colors.contentColor,
        unfocusedTextColor = colors.contentColor,
        selectionColors = textSelectionColors,
    )

    val decorator = TextFieldDecorator { innerTextField ->
        TextFieldDefaults.decorator(
            state = state,
            isError = isInError,
            enabled = !isReadOnly,
            lineLimits = TextFieldLineLimits.SingleLine,
            outputTransformation = null,
            interactionSource = interactionSource,
            contentPadding = PaddingValues(
                vertical = UiConstants.Spacing.mediumPlus,
                horizontal = UiConstants.Spacing.mediumPlus,
            ),
            trailingIcon = finalTrailingIcon,
            leadingIcon = leadingIcon,
            colors = materialColors,
        ).Decoration {
            Column(
                verticalArrangement = Arrangement.spacedBy(UiConstants.Spacing.small)
            ) {
                labelName?.let {
                    SoulText(
                        text = it,
                        color = colors.labelColor,
                        style = UiConstants.Typography.bodyVerySmall,
                    )
                }
                innerTextField()
                AnimatedVisibility(
                    enter = slideInVertically(),
                    exit = slideOutVertically(),
                    visible = isInError,
                ) {
                    SoulText(
                        text = error ?: "".toTextSpec(),
                        color = colors.labelColor,
                        style = UiConstants.Typography.bodyVerySmall,
                    )
                }
            }
        }
    }

    val imeAction = keyboardOptions.imeAction
    val keyboardActionHandler = KeyboardActionHandler { performDefaultAction ->
        if (imeAction == ImeAction.Done || imeAction == ImeAction.Default) {
            onKeyboardAction.onKeyboardAction(performDefaultAction)
        } else {
            // e.g. ImeAction.Next moves the focus to the next field.
            performDefaultAction()
        }
    }

    val textFieldModifier = modifier.blockGlobalKeyboardShortcutsWhileFocused()
    val textStyle = UiConstants.Typography.bodyLarge.copy(color = colors.contentColor)
    val cursorBrush = SolidColor(colors.contentColor)

    CompositionLocalProvider(
        LocalTextSelectionColors provides textSelectionColors
    ) {
        SoulTextFieldViewHolder(
            colors = colors,
            style = style,
            isFocused = isFocused,
        ) {
            if (isPassword) {
                BasicSecureTextField(
                    state = state,
                    modifier = textFieldModifier,
                    enabled = !isReadOnly,
                    textStyle = textStyle,
                    keyboardOptions = keyboardOptions.copy(keyboardType = KeyboardType.Password),
                    inputTransformation = inputTransformation,
                    onKeyboardAction = keyboardActionHandler,
                    interactionSource = interactionSource,
                    cursorBrush = cursorBrush,
                    decorator = decorator,
                    textObfuscationMode = if (isPasswordShown) {
                        TextObfuscationMode.Visible
                    } else {
                        TextObfuscationMode.Hidden
                    },
                )
            } else {
                BasicTextField(
                    state = state,
                    modifier = textFieldModifier,
                    enabled = !isReadOnly,
                    readOnly = isReadOnly,
                    textStyle = textStyle,
                    keyboardOptions = keyboardOptions,
                    inputTransformation = inputTransformation,
                    onKeyboardAction = keyboardActionHandler,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    interactionSource = interactionSource,
                    cursorBrush = cursorBrush,
                    decorator = decorator,
                )
            }
        }
    }
}

@Composable
private fun PasswordTrailingIcon(
    isPasswordShown: Boolean,
    togglePasswordVisibility: () -> Unit,
    color: Color,
) {
    SoulIcon(
        icon = if (isPasswordShown) {
            CoreRes.drawable.ic_visibility_off
        } else {
            CoreRes.drawable.ic_visibility
        },
        color = color,
        contentDescription = null,
        modifier = Modifier.clickableWithHandCursor {
            togglePasswordVisibility()
        }
    )
}

class SoulTextFieldHolderImpl(
    id: String,
    initialValue: String = "",
    isValid: (value: String) -> Boolean = { true },
    getLabel: @Composable () -> SoulTextSpec?,
    getError: @Composable () -> SoulTextSpec?,
    getColors: @Composable () -> SoulTextFieldColors = { SoulTextFieldDefaults.secondaryColors() },
    private val isReadOnly: Boolean = false,
    private val leadingIconSpec: SoulTextFieldLeadingIconSpec? = null,
    private val modifier: Modifier = Modifier,
    private val style: SoulTextFieldStyle = SoulTextFieldStyle.Unique,
    private val isPassword: Boolean = false,
    private val onValueChange: ((String) -> Unit)? = null,
    private val onDone: (() -> Unit)? = null,
    private val keyboardOptions: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Done,
    ),
    onChange: (String) -> Unit = {},
) : SoulTextFieldHolder(
    initialValue = initialValue,
    isValid = isValid,
    id = id,
    getLabel = getLabel,
    getColors = getColors,
    getError = getError,
    onChange = onChange,
) {

    override fun onValueChanged(newValue: String) {
        super.onValueChanged(newValue)
        this.onValueChange?.let { it(newValue) }
    }

    @Composable
    override fun TextField(
        modifier: Modifier,
        focusManager: FocusManager
    ) {
        ObserveUserChanges()
        SoulTextField(
            modifier = this.modifier.then(modifier),
            state = textFieldState,
            labelName = label,
            focusManager = focusManager,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = {
                focusManager.clearFocus()
                onDone?.invoke()
            },
            style = style,
            colors = colors,
            error = error,
            isInError = isInError,
            isReadOnly = isReadOnly,
            isPassword = isPassword,
            leadingIcon = leadingIconSpec?.let {
                {
                    SoulIcon(
                        icon = it.icon,
                        contentDescription = null,
                        color = colors.contentColor,
                        modifier = Modifier.clickableWithHandCursor {
                            it.onClick()
                        }
                    )
                }
            }
        )
    }
}
