package com.roko.auth.presentation.register_success

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ciao.feature.auth.presentation.generated.resources.Res
import ciao.feature.auth.presentation.generated.resources.account_successfully_created
import ciao.feature.auth.presentation.generated.resources.login
import ciao.feature.auth.presentation.generated.resources.resend_verification_email
import ciao.feature.auth.presentation.generated.resources.resent_verification_email
import ciao.feature.auth.presentation.generated.resources.verification_email_sent_to_x
import com.roko.core.presentation.util.ObserveAsEvents
import com.roko.designsystem.components.brand.CiaoSuccessImage
import com.roko.designsystem.components.buttons.CiaoButton
import com.roko.designsystem.components.buttons.CiaoButtonStyle
import com.roko.designsystem.components.layouts.CiaoAdaptiveResultLayout
import com.roko.designsystem.components.layouts.CiaoSimpleResultLayout
import com.roko.designsystem.components.layouts.CiaoScaffold
import com.roko.designsystem.theme.CiaoTheme
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RegisterSuccessRoot(
    viewModel: RegisterSuccessViewModel = koinViewModel(),
    onLoginClick: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    ObserveAsEvents(viewModel.events) { event ->
        when(event) {
            RegisterSuccessEvent.ResendVerificationEmailSuccess -> {
                snackbarHostState.showSnackbar(
                    message = getString(Res.string.account_successfully_created),

                )
            }
        }
    }

    RegisterSuccessScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onAction = { action ->
            when(action) {
                RegisterSuccessAction.OnLoginClick -> onLoginClick()
                else -> Unit
            }
            viewModel.onAction(action)
        }
    )
}

@Composable
fun RegisterSuccessScreen(
    state: RegisterSuccessState,
    snackbarHostState: SnackbarHostState,
    onAction: (RegisterSuccessAction) -> Unit,
) {
    CiaoScaffold(
        snackbarHostState = snackbarHostState
    ) {
        CiaoAdaptiveResultLayout {
            CiaoSimpleResultLayout(
                title = stringResource(Res.string.resent_verification_email),
                description = stringResource(
                    Res.string.verification_email_sent_to_x,
                    state.registeredEmail
                ),
                icon = { CiaoSuccessImage() },
                primaryButton = {
                    CiaoButton(
                        text = stringResource(Res.string.login),
                        onClick = { onAction(RegisterSuccessAction.OnLoginClick) },
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                secondaryButton = {
                    CiaoButton(
                        text = stringResource(Res.string.resend_verification_email),
                        onClick = { onAction(RegisterSuccessAction.OnResendVerificationEmailClick) },
                        style = CiaoButtonStyle.SECONDARY,
                        isLoading = state.isResendingVerificationEmail,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                secondaryError = state.resendVerificationError?.asString()
            )
        }
    }

}

@Preview
@Composable
private fun Preview() {
    CiaoTheme {
        RegisterSuccessScreen(
            state = RegisterSuccessState(
                registeredEmail = "test@mail.com"
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {}
        )
    }
}