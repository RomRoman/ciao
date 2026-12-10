package com.roko.chat.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ciao.feature.chat.presentation.generated.resources.Res
import ciao.feature.chat.presentation.generated.resources.cancel
import ciao.feature.chat.presentation.generated.resources.contact_ciao_support_change_email
import ciao.feature.chat.presentation.generated.resources.current_password
import ciao.feature.chat.presentation.generated.resources.delete
import ciao.feature.chat.presentation.generated.resources.delete_profile_picture
import ciao.feature.chat.presentation.generated.resources.delete_profile_picture_desc
import ciao.feature.chat.presentation.generated.resources.email
import ciao.feature.chat.presentation.generated.resources.email_or_username
import ciao.feature.chat.presentation.generated.resources.icon_reload
import ciao.feature.chat.presentation.generated.resources.icon_upload
import ciao.feature.chat.presentation.generated.resources.new_password
import ciao.feature.chat.presentation.generated.resources.password
import ciao.feature.chat.presentation.generated.resources.password_change_successful
import ciao.feature.chat.presentation.generated.resources.password_hint
import ciao.feature.chat.presentation.generated.resources.profile_image
import ciao.feature.chat.presentation.generated.resources.save
import ciao.feature.chat.presentation.generated.resources.upload_image
import com.roko.chat.presentation.profile.components.ProfileHeaderSection
import com.roko.chat.presentation.profile.components.ProfileSectionLayout
import com.roko.chat.presentation.profile.mediapicker.rememberImagePickerLauncher
import com.roko.core.presentation.util.DeviceConfiguration
import com.roko.core.presentation.util.clearFocusOnTap
import com.roko.core.presentation.util.currentDeviceConfiguration
import com.roko.designsystem.components.avatar.AvatarSize
import com.roko.designsystem.components.avatar.CiaoAvatarPhoto
import com.roko.designsystem.components.brand.CiaoHorizontalDivider
import com.roko.designsystem.components.buttons.CiaoButton
import com.roko.designsystem.components.buttons.CiaoButtonStyle
import com.roko.designsystem.components.dialogs.CiaoAdaptiveDialogSheetLayout
import com.roko.designsystem.components.dialogs.DestructiveConfirmationDialog
import com.roko.designsystem.components.layouts.CiaoAdaptiveFormLayout
import com.roko.designsystem.components.textfields.CiaoPasswordTextField
import com.roko.designsystem.components.textfields.CiaoTextField
import com.roko.designsystem.theme.CiaoTheme
import com.roko.designsystem.theme.extended
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProfileRoot(
    onDismiss: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val launcher = rememberImagePickerLauncher { pickedImageData ->
        viewModel.onAction(ProfileAction.OnPictureSelected(
            bytes = pickedImageData.bytes,
            mimeType = pickedImageData.mimeType
        ))
    }

    CiaoAdaptiveDialogSheetLayout(
        onDismiss = onDismiss
    ) {
        ProfileScreen(
            state = state,
            emailTextFieldState = viewModel.emailTextFieldState,
            currentPasswordTextFieldState = viewModel.currentPasswordTextFieldState,
            newPasswordTextFieldState = viewModel.newPasswordTextFieldState,
            onAction = { action ->
                when(action) {
                    is ProfileAction.OnDismiss -> onDismiss()
                    is ProfileAction.OnUploadPictureClick -> {
                        launcher.launch()
                    }
                    else -> Unit
                }
                viewModel.onAction(action)
            }
        )
    }
}

@Composable
fun ProfileScreen(
    state: ProfileState,
    emailTextFieldState: TextFieldState,
    currentPasswordTextFieldState: TextFieldState,
    newPasswordTextFieldState: TextFieldState,
    onAction: (ProfileAction) -> Unit,
) {
    Column(
        modifier = Modifier
            .clearFocusOnTap()
            .fillMaxSize()
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp)
            )
            .verticalScroll(rememberScrollState())
    ) {
        ProfileHeaderSection(
            username = state.username,
            onCloseClick = {
                onAction(ProfileAction.OnDismiss)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 16.dp,
                    horizontal = 20.dp
                )
        )
        CiaoHorizontalDivider()
        ProfileSectionLayout(
            headerText = stringResource(Res.string.profile_image),
        ) {
            Row {
                CiaoAvatarPhoto(
                    displayText = state.userInitials,
                    size = AvatarSize.LARGE,
                    imageUrl = state.profilePictureUrl,
                    onClick = {
                        onAction(ProfileAction.OnUploadPictureClick)
                    }
                )
                Spacer(modifier = Modifier.width(20.dp))
                FlowRow(
                    modifier = Modifier
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CiaoButton(
                        text = stringResource(Res.string.upload_image),
                        onClick = {
                            onAction(ProfileAction.OnUploadPictureClick)
                        },
                        style = CiaoButtonStyle.SECONDARY,
                        enabled = !state.isUploadingImage && !state.isDeletingImage,
                        isLoading = state.isUploadingImage,
                        leadingIcon = {
                            Icon(
                                imageVector = vectorResource(Res.drawable.icon_upload),
                                contentDescription = stringResource(Res.string.upload_image)
                            )
                        }
                    )

                    CiaoButton(
                        text = stringResource(Res.string.delete),
                        onClick = {
                            onAction(ProfileAction.OnDeletePictureClick)
                        },
                        style = CiaoButtonStyle.DESTRUCTIVE_SECONDARY,
                        enabled = !state.isUploadingImage
                                && !state.isDeletingImage
                                && state.profilePictureUrl != null,
                        isLoading = state.isDeletingImage,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(Res.string.delete)
                            )
                        }
                    )
                }
            }

            if (state.imageError != null) {
                Text(
                    text = state.imageError.asString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        CiaoHorizontalDivider()
        ProfileSectionLayout(
            headerText = stringResource(Res.string.email),
        ) {
            CiaoTextField(
                state = emailTextFieldState,
                enabled = false,
                supportingText = stringResource(Res.string.contact_ciao_support_change_email)
            )
        }

        CiaoHorizontalDivider()
        ProfileSectionLayout(
            headerText = stringResource(Res.string.password),
        ) {
            var isCurrentPasswordVisible by remember { mutableStateOf(false) }
            var isNewPasswordVisible by remember { mutableStateOf(false) }

            CiaoPasswordTextField(
                state = currentPasswordTextFieldState,
                isPasswordVisible = isCurrentPasswordVisible,
                onToggleVisibilityClick = {
                    isCurrentPasswordVisible = !isCurrentPasswordVisible
                },
                placeholder = stringResource(Res.string.current_password),
                supportingText = state.currentPasswordError?.asString(),
                isError = state.currentPasswordError != null
            )

            CiaoPasswordTextField(
                state = newPasswordTextFieldState,
                isPasswordVisible = isNewPasswordVisible,
                onToggleVisibilityClick = {
                    isNewPasswordVisible = !isNewPasswordVisible
                },
                placeholder = stringResource(Res.string.new_password),
                isError = state.newPasswordError != null,
                supportingText = state.newPasswordError?.asString()
                    ?: stringResource(Res.string.password_hint)
            )
            if (state.isPasswordChangeSuccessful) {
                Text(
                    text = stringResource(Res.string.password_change_successful),
                    color = MaterialTheme.colorScheme.extended.success,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 12.dp, bottom = 12.dp)
            ) {
                CiaoButton(
                    text = stringResource(Res.string.cancel),
                    style = CiaoButtonStyle.SECONDARY,
                    onClick = {
                        onAction(ProfileAction.OnDismiss)
                    },
                )

                CiaoButton(
                    text = stringResource(Res.string.save),
                    style = CiaoButtonStyle.PRIMARY,
                    enabled = state.canChangePassword,
                    isLoading = state.isChangingPassword,
                    onClick = {
                        onAction(ProfileAction.OnChangePasswordClick)
                    },
                )
            }
            val deviceConfig = currentDeviceConfiguration()
            if(deviceConfig in listOf(
                    DeviceConfiguration.MOBILE_PORTRAIT,
                    DeviceConfiguration.MOBILE_LANDSCAPE
                )) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }

    }

    if (state.showDeleteConfirmationDialog) {
        DestructiveConfirmationDialog(
            title = stringResource(Res.string.delete_profile_picture),
            description = stringResource(Res.string.delete_profile_picture_desc),
            confirmationButtonText = stringResource(Res.string.delete),
            cancelButtonText = stringResource(Res.string.cancel),
            onConfirmClick = {
                onAction(ProfileAction.OnConfirmDeleteClick)
            },
            onCancelClick = {
                onAction(ProfileAction.OnDismissDeleteConfirmationDialogClick)
            },
            onDismiss = {
                onAction(ProfileAction.OnDismissDeleteConfirmationDialogClick)
            }
        )
    }


}

@Preview
@Composable
private fun Preview() {
    CiaoTheme {
        ProfileScreen(
            state = ProfileState(
                username = "Roman Romanenko",
                userInitials = "RR",
                profilePictureUrl = "null"
            ),
            emailTextFieldState = rememberTextFieldState(),
            currentPasswordTextFieldState = rememberTextFieldState(),
            newPasswordTextFieldState = rememberTextFieldState(),
            onAction = {},
        )
    }
}