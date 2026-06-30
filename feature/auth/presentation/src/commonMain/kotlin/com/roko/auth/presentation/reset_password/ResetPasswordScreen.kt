package com.roko.auth.presentation.reset_password

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ciao.feature.auth.presentation.generated.resources.Res
import ciao.feature.auth.presentation.generated.resources.confirm_password
import ciao.feature.auth.presentation.generated.resources.forgot_password_email_sent_successfully
import ciao.feature.auth.presentation.generated.resources.new_password
import ciao.feature.auth.presentation.generated.resources.password
import ciao.feature.auth.presentation.generated.resources.password_hint
import ciao.feature.auth.presentation.generated.resources.submit
import com.roko.designsystem.components.brand.CiaoBrandLogo
import com.roko.designsystem.components.buttons.CiaoButton
import com.roko.designsystem.components.layouts.CiaoAdaptiveFormLayout
import com.roko.designsystem.components.layouts.CiaoScaffold
import com.roko.designsystem.components.textfields.CiaoPasswordTextField
import com.roko.designsystem.theme.CiaoTheme
import com.roko.designsystem.theme.extended
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ResetPasswordRoot(
    viewModel: ResetPasswordViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ResetPasswordScreen(
        newPasswordTextField = viewModel.newPasswordTextFieldState,
        confirmPasswordTextField = viewModel.confirmPasswordTextFieldState,
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
fun ResetPasswordScreen(
    newPasswordTextField: TextFieldState,
    confirmPasswordTextField: TextFieldState,
    state: ResetPasswordState,
    onAction: (ResetPasswordAction) -> Unit,
) {

    var newPasswordVisibility by remember { mutableStateOf(false ) }
    var confirmedPasswordVisibility by remember { mutableStateOf(false ) }

    CiaoScaffold {
        CiaoAdaptiveFormLayout(
            headerText = stringResource(Res.string.new_password),
            logo = { CiaoBrandLogo() },
            errorText = state.errorText?.asString(),
            modifier = Modifier.fillMaxSize()
        ) {
            CiaoPasswordTextField(
                state = newPasswordTextField,
                title = stringResource(Res.string.password),
                supportingText = state.newPasswordError?.asString()
                    ?: stringResource(Res.string.password_hint),
                isPasswordVisible = newPasswordVisibility,
                isError = state.newPasswordError != null,
                onFocusChanged = { isFocused ->
                    onAction(ResetPasswordAction.OnNewPasswordFieldFocusChange(isFocused))
                },
                onToggleVisibilityClick = {
                    newPasswordVisibility = !newPasswordVisibility
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            CiaoPasswordTextField(
                state = confirmPasswordTextField,
                title = stringResource(Res.string.confirm_password),
                isPasswordVisible = confirmedPasswordVisibility,
                onToggleVisibilityClick = {
                    confirmedPasswordVisibility = !confirmedPasswordVisibility
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(32.dp))
            CiaoButton(
                text = stringResource(Res.string.submit),
                onClick = {
                    onAction(ResetPasswordAction.OnSubmitClick)
                },
                enabled = state.canSubmit,
                isLoading = state.isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            if(state.isResetSuccessful) {
                Text(
                    text = stringResource(Res.string.forgot_password_email_sent_successfully),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.extended.success,
                    modifier = Modifier
                        .fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
        
    }

}

@Composable
@Preview(showBackground = true)
fun ResetPasswordScreenPreview() {
    CiaoTheme {
        ResetPasswordScreen(
            newPasswordTextField = rememberTextFieldState(),
            confirmPasswordTextField = rememberTextFieldState(),
            state = ResetPasswordState(),
            onAction = {},
        )
    }
}