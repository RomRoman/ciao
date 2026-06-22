package com.roko.designsystem.components.textfields

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ciao.core.designsystem.generated.resources.Res
import ciao.core.designsystem.generated.resources.hide_password
import ciao.core.designsystem.generated.resources.icon_eye_closed
import ciao.core.designsystem.generated.resources.icon_eye_open
import ciao.core.designsystem.generated.resources.show_password
import com.roko.designsystem.theme.CiaoTheme
import com.roko.designsystem.theme.extended
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun CiaoPasswordTextField(
    state: TextFieldState,
    isPasswordVisible: Boolean,
    onToggleVisibilityClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    title: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    onFocusChanged: (Boolean) -> Unit = {},
) {
    val eyeIcon = if (isPasswordVisible) {
        vectorResource(Res.drawable.icon_eye_closed)
    } else {
        vectorResource(Res.drawable.icon_eye_open)
    }
    val description = if (isPasswordVisible) {
        stringResource(Res.string.hide_password)
    } else {
        stringResource(Res.string.show_password)
    }

    CiaoTextFieldLayout(
        title = title,
        supportingText = supportingText,
        enabled = enabled,
        isError = isError,
        onFocusChanged = onFocusChanged,
        modifier = modifier
    ) { styleModifier, interactionSource ->
        BasicSecureTextField(
            state = state,
            modifier = styleModifier,
            enabled = enabled,
            interactionSource = interactionSource,
            textObfuscationMode = if (isPasswordVisible) {
                TextObfuscationMode.Visible
            } else TextObfuscationMode.RevealLastTyped,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.extended.textPlaceholder
                }
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
            decorator = TextFieldDecorator { innerBox ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (state.text.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                color = MaterialTheme.colorScheme.extended.textPlaceholder,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        innerBox()
                    }

                    Icon(
                        imageVector = eyeIcon,
                        contentDescription = description,
                        tint = MaterialTheme.colorScheme.extended.textDisabled,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(
                                    bounded = false,
                                    radius = 24.dp
                                ),
                                onClick = onToggleVisibilityClick
                            )
                    )
                }
            }
        )
    }
}

@Composable
@Preview(
    showBackground = true
)
fun CiaoPasswordTextFieldEmptyPreview() {
    CiaoTheme {
        CiaoPasswordTextField(
            state = rememberTextFieldState(),
            isPasswordVisible = true,
            onToggleVisibilityClick = {},
            modifier = Modifier
                .width(300.dp),
            placeholder = "Enter password",
            title = "Password",
            supportingText = "Please enter strong password"
        )
    }
}

@Composable
@Preview(
    showBackground = true
)
fun CiaoPasswordTextFieldFilledPreview() {
    CiaoTheme {
        CiaoPasswordTextField(
            state = rememberTextFieldState("myUniquePassword"),
            isPasswordVisible = true,
            onToggleVisibilityClick = {},
            modifier = Modifier
                .width(300.dp),
            placeholder = "Enter password",
            title = "Password",
            supportingText = "Please enter strong password"
        )
    }
}
@Composable
@Preview(
    showBackground = true
)
fun CiaoPasswordTextFieldFilledInvisiblePreview() {
    CiaoTheme {
        CiaoPasswordTextField(
            state = rememberTextFieldState("myUniquePassword"),
            isPasswordVisible = false,
            onToggleVisibilityClick = {},
            modifier = Modifier
                .width(300.dp),
            placeholder = "Enter password",
            title = "Password",
            supportingText = "Please enter strong password"
        )
    }
}

@Composable
@Preview(
    showBackground = true
)
fun CiaoPasswordTextFieldErrorPreview() {
    CiaoTheme {
        CiaoPasswordTextField(
            state = rememberTextFieldState("myUniquePassword"),
            isPasswordVisible = true,
            isError = true,
            onToggleVisibilityClick = {},
            modifier = Modifier
                .width(300.dp),
            placeholder = "Enter password",
            title = "Password",
            supportingText = "Doesn't match strong password requirements"
        )
    }
}