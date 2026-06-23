package com.roko.auth.presentation.register_success

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ciao.feature.auth.presentation.generated.resources.Res
import ciao.feature.auth.presentation.generated.resources.account_successfully_created
import ciao.feature.auth.presentation.generated.resources.login
import ciao.feature.auth.presentation.generated.resources.resend_verification_email
import ciao.feature.auth.presentation.generated.resources.verification_email_sent_to_x
import ciao.feature.auth.presentation.generated.resources.welcome_to_ciao
import com.roko.designsystem.components.brand.CiaoBrandLogo
import com.roko.designsystem.components.brand.CiaoSuccessImage
import com.roko.designsystem.components.buttons.CiaoButton
import com.roko.designsystem.components.buttons.CiaoButtonStyle
import com.roko.designsystem.components.layouts.CiaoAdaptiveResultLayout
import com.roko.designsystem.components.layouts.CiaoSimpleSuccessLayout
import com.roko.designsystem.theme.CiaoTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun RegisterSuccessRoot(
    viewModel: RegisterSuccessViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    RegisterSuccessScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
fun RegisterSuccessScreen(
    state: RegisterSuccessState,
    onAction: (RegisterSuccessAction) -> Unit,
) {
    CiaoAdaptiveResultLayout {
        CiaoSimpleSuccessLayout(
            title = stringResource(Res.string.account_successfully_created),
            description = stringResource(Res.string.verification_email_sent_to_x, state.registeredEmail),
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
            }
        )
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
            onAction = {}
        )
    }
}