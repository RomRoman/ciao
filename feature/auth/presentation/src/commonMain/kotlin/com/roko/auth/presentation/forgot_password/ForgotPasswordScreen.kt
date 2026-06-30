package com.roko.auth.presentation.forgot_password

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ciao.feature.auth.presentation.generated.resources.Res
import ciao.feature.auth.presentation.generated.resources.email
import ciao.feature.auth.presentation.generated.resources.email_placeholder
import ciao.feature.auth.presentation.generated.resources.forgot_password
import ciao.feature.auth.presentation.generated.resources.forgot_password_email_sent_successfully
import ciao.feature.auth.presentation.generated.resources.submit
import com.roko.designsystem.components.brand.CiaoBrandLogo
import com.roko.designsystem.components.buttons.CiaoButton
import com.roko.designsystem.components.layouts.CiaoAdaptiveFormLayout
import com.roko.designsystem.components.layouts.CiaoScaffold
import com.roko.designsystem.components.textfields.CiaoTextField
import com.roko.designsystem.theme.CiaoTheme
import com.roko.designsystem.theme.extended
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ForgotPasswordRoot(
    viewModel: ForgotPasswordViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ForgotPasswordScreen(
        emailFieldState = viewModel.emailTextFieldState,
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
fun ForgotPasswordScreen(
    emailFieldState: TextFieldState,
    state: ForgotPasswordState,
    onAction: (ForgotPasswordAction) -> Unit,
) {
    CiaoScaffold {
        CiaoAdaptiveFormLayout(
            headerText = stringResource(Res.string.forgot_password),
            logo = { CiaoBrandLogo() },
            errorText = state.errorText?.asString()
        ) {
            CiaoTextField(
                state = emailFieldState,
                title = stringResource(Res.string.email),
                placeholder = stringResource(Res.string.email_placeholder),
                supportingText = state.emailErrorText?.asString(),
                isError = state.emailErrorText != null,
                keyboardType = KeyboardType.Email,
            )
            Spacer(Modifier.height(16.dp))
            CiaoButton(
                text = stringResource(Res.string.submit),
                onClick = {
                    onAction(ForgotPasswordAction.SubmitClicked)
                },
                enabled = state.canSubmit,
                isLoading = state.isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            if(state.isEmailSentSuccessfully) {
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

@Preview
@Composable
private fun Preview() {
    CiaoTheme {
        ForgotPasswordScreen(
            emailFieldState = remember { TextFieldState() },
            state = ForgotPasswordState(
                isEmailSentSuccessfully = true
            ),
            onAction = {},
        )
    }
}