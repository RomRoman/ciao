package com.roko.auth.presentation.email_verification

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ciao.feature.auth.presentation.generated.resources.Res
import ciao.feature.auth.presentation.generated.resources.close
import ciao.feature.auth.presentation.generated.resources.email_verification_fail
import ciao.feature.auth.presentation.generated.resources.email_verified_failed_description
import ciao.feature.auth.presentation.generated.resources.email_verified_successfully
import ciao.feature.auth.presentation.generated.resources.email_verified_successfully_description
import ciao.feature.auth.presentation.generated.resources.login
import ciao.feature.auth.presentation.generated.resources.verifying_account
import com.roko.designsystem.components.brand.CiaoFailureImage
import com.roko.designsystem.components.brand.CiaoSuccessImage
import com.roko.designsystem.components.buttons.CiaoButton
import com.roko.designsystem.components.buttons.CiaoButtonStyle
import com.roko.designsystem.components.layouts.CiaoAdaptiveResultLayout
import com.roko.designsystem.components.layouts.CiaoSimpleResultLayout
import com.roko.designsystem.theme.CiaoTheme
import com.roko.designsystem.theme.extended
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun EmailVerificationRoot(
    viewModel: EmailVerificationViewModel = koinViewModel(),
    onLoginClick: () -> Unit,
    onCloseClick: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    EmailVerificationScreen(
        state = state,
        onAction = { action ->
            when(action) {
                EmailVerificationAction.OnCloseClick -> onCloseClick()
                EmailVerificationAction.OnLoginClick -> onLoginClick()
            }
            viewModel.onAction(action)
        }
    )
}

@Composable
fun EmailVerificationScreen(
    state: EmailVerificationState,
    onAction: (EmailVerificationAction) -> Unit,
) {
    CiaoAdaptiveResultLayout {
        when {
            state.isVerifying -> {
                VerifyingContent(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally))
            }
            state.isVerified -> {
                CiaoSimpleResultLayout(
                    title = stringResource(Res.string.email_verified_successfully),
                    description = stringResource(Res.string.email_verified_successfully_description),
                    icon = { CiaoSuccessImage() },
                    primaryButton = {
                        CiaoButton(
                            text = stringResource(Res.string.login),
                            onClick = {
                                onAction(EmailVerificationAction.OnLoginClick)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                )
            }
            else -> {
                CiaoSimpleResultLayout(
                    title = stringResource(Res.string.email_verification_fail),
                    description = stringResource(Res.string.email_verified_failed_description),
                    icon = {
                        Spacer(modifier = Modifier.height(32.dp))
                        CiaoFailureImage(
                            modifier = Modifier
                                .size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                   },
                    primaryButton = {
                        CiaoButton(
                            text = stringResource(Res.string.close),
                            onClick = {
                                onAction(EmailVerificationAction.OnCloseClick)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            style = CiaoButtonStyle.SECONDARY
                        )
                    }
                )
            }

        }
    }
}

@Composable
private fun VerifyingContent(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .heightIn(min = 200.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(
            16.dp,
            Alignment.CenterVertically
        ),
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        CircularProgressIndicator(
            modifier = Modifier
                .size(64.dp),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stringResource(Res.string.verifying_account),
            color = MaterialTheme.colorScheme.extended.textSecondary,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Preview
@Composable
private fun EmailVerifyingPreview() {
    CiaoTheme {
        EmailVerificationScreen(
            state = EmailVerificationState(),
            onAction = {}
        )
    }
}

@Preview
@Composable
private fun EmailVerifiedPreview() {
    CiaoTheme {
        EmailVerificationScreen(
            state = EmailVerificationState(
                isVerifying = false,
                isVerified = true
            ),
            onAction = {}
        )
    }
}

@Preview
@Composable
private fun EmailFailedVerificationPreview() {
    CiaoTheme {
        EmailVerificationScreen(
            state = EmailVerificationState(
                isVerifying = false,
                isVerified = false
            ),
            onAction = {}
        )
    }
}