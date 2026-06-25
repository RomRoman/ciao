package com.roko.auth.presentation.login

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ciao.feature.auth.presentation.generated.resources.Res
import ciao.feature.auth.presentation.generated.resources.create_account
import ciao.feature.auth.presentation.generated.resources.email
import ciao.feature.auth.presentation.generated.resources.email_placeholder
import ciao.feature.auth.presentation.generated.resources.forgot_password
import ciao.feature.auth.presentation.generated.resources.login
import ciao.feature.auth.presentation.generated.resources.password
import ciao.feature.auth.presentation.generated.resources.welcome_to_back
import com.roko.core.presentation.util.ObserveAsEvents
import com.roko.designsystem.components.brand.CiaoBrandLogo
import com.roko.designsystem.components.buttons.CiaoButton
import com.roko.designsystem.components.buttons.CiaoButtonStyle
import com.roko.designsystem.components.layouts.CiaoAdaptiveFormLayout
import com.roko.designsystem.components.layouts.CiaoScaffold
import com.roko.designsystem.components.textfields.CiaoPasswordTextField
import com.roko.designsystem.components.textfields.CiaoTextField
import com.roko.designsystem.theme.CiaoTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LoginRoot(
    viewModel: LoginViewModel = koinViewModel(),
    onLoginSuccess: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onCreateAccountClick: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when(event) {
            LoginEvent.Success -> onLoginSuccess()
        }
    }

    LoginScreen(
        emailTextFieldState = viewModel.emailTextFieldState,
        passwordTextFieldState = viewModel.passwordTextFieldState,
        state = state,
        onAction = { action ->
            when(action) {
                LoginAction.OnForgotPasswordClick -> onForgotPasswordClick()
                LoginAction.OnSignUpClick -> onCreateAccountClick()
                else -> Unit
            }
            viewModel.onAction(action)
        }
    )
}

@Composable
fun LoginScreen(
    emailTextFieldState: TextFieldState,
    passwordTextFieldState: TextFieldState,
    state: LoginState,
    onAction: (LoginAction) -> Unit,
) {
    CiaoScaffold(
        snackbarHostState = remember { SnackbarHostState() }
    ) {
        CiaoAdaptiveFormLayout(
            headerText = stringResource(Res.string.welcome_to_back),
            errorText = state.error?.asString(),
            logo = {
                CiaoBrandLogo()
            },
        modifier = Modifier.fillMaxSize()
        ) {
            CiaoTextField(
                state = emailTextFieldState,
                title = stringResource(Res.string.email),
                placeholder = stringResource(Res.string.email_placeholder),
                keyboardType = KeyboardType.Email,
                modifier = Modifier
                    .fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            CiaoPasswordTextField(
                state = passwordTextFieldState,
                title = stringResource(Res.string.password),
                isPasswordVisible = state.isPasswordVisible,
                onToggleVisibilityClick = {
                    onAction(LoginAction.OnTogglePasswordVisibility)
                },
                modifier = Modifier
                    .fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(Res.string.forgot_password),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable {
                        onAction(LoginAction.OnForgotPasswordClick)
                    }
            )

            Spacer(modifier = Modifier.height(32.dp))

            CiaoButton(
                text = stringResource(Res.string.login),
                onClick = { onAction(LoginAction.OnLoginClick) },
                enabled = state.canLogin,
                isLoading = state.isLoggingIn,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            CiaoButton(
                text = stringResource(Res.string.create_account),
                onClick = { onAction(LoginAction.OnSignUpClick) },
                style = CiaoButtonStyle.SECONDARY,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

}

@Preview
@Composable
private fun LoginLightPreview() {
    CiaoTheme {
        LoginScreen(
            emailTextFieldState = remember { TextFieldState() },
            passwordTextFieldState = remember { TextFieldState() },
            state = LoginState(),
            onAction = {}
        )
    }
}

@Preview
@Composable
private fun LoginDarkPreview() {
    CiaoTheme(
        darkTheme = true
    ) {
        LoginScreen(
            emailTextFieldState = remember { TextFieldState() },
            passwordTextFieldState = remember { TextFieldState() },
            state = LoginState(),
            onAction = {}
        )
    }
}