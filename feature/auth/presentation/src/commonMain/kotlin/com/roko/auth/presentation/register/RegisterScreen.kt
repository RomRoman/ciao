package com.roko.auth.presentation.register

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ciao.feature.auth.presentation.generated.resources.Res
import ciao.feature.auth.presentation.generated.resources.email
import ciao.feature.auth.presentation.generated.resources.email_placeholder
import ciao.feature.auth.presentation.generated.resources.login
import ciao.feature.auth.presentation.generated.resources.password
import ciao.feature.auth.presentation.generated.resources.password_hint
import ciao.feature.auth.presentation.generated.resources.register
import ciao.feature.auth.presentation.generated.resources.username
import ciao.feature.auth.presentation.generated.resources.username_hint
import ciao.feature.auth.presentation.generated.resources.username_placeholder
import ciao.feature.auth.presentation.generated.resources.welcome_to_ciao
import com.roko.core.presentation.util.ObserveAsEvents
import com.roko.designsystem.components.brand.CiaoBrandLogo
import com.roko.designsystem.components.buttons.CiaoButton
import com.roko.designsystem.components.buttons.CiaoButtonStyle
import com.roko.designsystem.components.layouts.CiaoAdaptiveFormLayout
import com.roko.designsystem.components.layouts.CiaoSnackbarScaffold
import com.roko.designsystem.components.textfields.CiaoPasswordTextField
import com.roko.designsystem.components.textfields.CiaoTextField
import com.roko.designsystem.theme.CiaoTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RegisterRoot(
    viewModel: RegisterViewModel = koinViewModel(),
    onRegisterSuccess: (String) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    ObserveAsEvents(viewModel.events) { event ->
        when(event) {
            is RegisterEvent.Success -> {
                onRegisterSuccess(event.email)
            }
        }
    }

    RegisterScreen(
        usernameFieldState = viewModel.usernameFieldState,
        emailFieldState = viewModel.emailFieldState,
        passwordFieldState = viewModel.passwordFieldState,
        state = state,
        onAction = viewModel::onAction,
        snackbarHostState = snackbarHostState
    )
}

@Composable
fun RegisterScreen(
    usernameFieldState: TextFieldState,
    emailFieldState: TextFieldState,
    passwordFieldState: TextFieldState,
    state: RegisterState,
    onAction: (RegisterAction) -> Unit,
    snackbarHostState: SnackbarHostState
) {
    CiaoSnackbarScaffold(
        snackbarHostState = snackbarHostState
    ) {
        CiaoAdaptiveFormLayout(
            headerText = stringResource(Res.string.welcome_to_ciao),
            errorText = state.registrationError?.asString(),
            logo = { CiaoBrandLogo() },
        ) {
            CiaoTextField(
                state = usernameFieldState,
                title = stringResource(Res.string.username),
                placeholder = stringResource(Res.string.username_placeholder),
                supportingText = state.usernameError?.asString()
                    ?: stringResource(Res.string.username_hint),
                isError = state.usernameError != null,
                onFocusChanged = { isFocused ->
                    onAction(RegisterAction.OnInputTextFocusChanged(FormField.USERNAME, isFocused))
                }
            )
            Spacer(Modifier.height(16.dp))
            CiaoTextField(
                state = emailFieldState,
                title = stringResource(Res.string.email),
                placeholder = stringResource(Res.string.email_placeholder),
                supportingText = state.emailError?.asString(),
                isError = state.emailError != null,
                onFocusChanged = { isFocused ->
                    onAction(RegisterAction.OnInputTextFocusChanged(FormField.EMAIL, isFocused))
                }
            )
            Spacer(Modifier.height(16.dp))
            CiaoPasswordTextField(
                state = passwordFieldState,
                title = stringResource(Res.string.password),
                supportingText = state.passwordError?.asString()
                    ?: stringResource(Res.string.password_hint),
                isPasswordVisible = state.isPasswordVisible,
                isError = state.passwordError != null,
                onFocusChanged = { isFocused ->
                    onAction(RegisterAction.OnInputTextFocusChanged(FormField.PASSWORD, isFocused))
                },
                onToggleVisibilityClick = {
                    onAction(RegisterAction.OnTogglePasswordVisibilityClick)
                },
            )
            Spacer(Modifier.height(16.dp))
            CiaoButton(
                text = stringResource(Res.string.register),
                onClick = {
                    onAction(RegisterAction.OnRegisterClick)
                },
                enabled = state.canRegister,
                isLoading = state.isRegistering,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            CiaoButton(
                text = stringResource(Res.string.login),
                onClick = {
                    onAction(RegisterAction.OnLoginClick)
                },
                style = CiaoButtonStyle.SECONDARY,
                modifier = Modifier.fillMaxWidth(),
            )


        }
    }
}

@Preview
@Composable
private fun Preview() {
    CiaoTheme {
        RegisterScreen(
            usernameFieldState = TextFieldState(),
            emailFieldState = TextFieldState(),
            passwordFieldState = TextFieldState(),
            state = RegisterState(),
            onAction = {},
            snackbarHostState = remember { SnackbarHostState() }
        )
    }
}