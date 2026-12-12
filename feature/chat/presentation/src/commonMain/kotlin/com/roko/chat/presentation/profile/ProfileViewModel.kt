package com.roko.chat.presentation.profile

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ciao.feature.chat.presentation.generated.resources.Res
import ciao.feature.chat.presentation.generated.resources.error_current_password_equal_to_new_one
import ciao.feature.chat.presentation.generated.resources.error_current_password_incorrect
import ciao.feature.chat.presentation.generated.resources.error_image_upload_has_unsupported_type
import com.roko.chat.domain.prticipant.ChatParticipantRepository
import com.roko.core.domain.auth.AuthService
import com.roko.core.domain.auth.SessionStorage
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.onFailure
import com.roko.core.domain.util.onSuccess
import com.roko.core.domain.validation.PasswordValidator
import com.roko.core.presentation.util.UiText
import com.roko.core.presentation.util.toUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val authService: AuthService,
    private val chatParticipantRepository: ChatParticipantRepository,
    private val sessionStorage: SessionStorage
) : ViewModel() {

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(ProfileState())
    val state = combine(
        _state,
        sessionStorage.observeAuthInfo()
    ) { currentState, authInfo ->
        if (authInfo != null) {
            emailTextFieldState = TextFieldState(initialText = authInfo.user.email)
            currentState.copy(
                username = authInfo.user.username,
                profilePictureUrl = authInfo.user.profilePictureUrl
            )
        } else currentState
    }
        .onStart {
            if (!hasLoadedInitialData) {
                observeCanChangePassword()
                fetchLocalParticipantDetails()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ProfileState()
        )

    var emailTextFieldState = TextFieldState()
    val currentPasswordTextFieldState = TextFieldState()
    val newPasswordTextFieldState = TextFieldState()

    fun onAction(action: ProfileAction) {
        when (action) {
            ProfileAction.OnChangePasswordClick -> changePassword()
            ProfileAction.OnDeletePictureClick -> showDeleteConfirmation()
            ProfileAction.OnConfirmDeleteClick -> deleteProfilePicture()
            ProfileAction.OnDismissDeleteConfirmationDialogClick -> dismissDeleteConfirmation()
            is ProfileAction.OnPictureSelected -> uploadProfilePicture(action.bytes, action.mimeType)
            else -> Unit
        }
    }

    private fun dismissDeleteConfirmation() {
        _state.update { it.copy(
            showDeleteConfirmationDialog = false
        ) }
    }

    private fun showDeleteConfirmation() {
        _state.update { it.copy(
            showDeleteConfirmationDialog = true
        ) }
    }

    private fun deleteProfilePicture() {
        if (state.value.isDeletingImage && state.value.profilePictureUrl == null) {
            return
        }

        _state.update { it.copy(
            isDeletingImage = true,
            imageError = null
        ) }

        viewModelScope.launch {
            chatParticipantRepository
                .deleteProfilePicture()
                .onSuccess {
                    _state.update { it.copy(
                        isDeletingImage = false,
                        showDeleteConfirmationDialog = false
                    ) }
                }
                .onFailure { error ->
                    _state.update { it.copy(
                        imageError = error.toUiText(),
                        isDeletingImage = false,
                        showDeleteConfirmationDialog = false
                    ) }
                }
        }


    }

    private fun uploadProfilePicture(imageBytes: ByteArray, mimeType: String?) {
        if (state.value.isUploadingImage) {
            return
        }

        if (mimeType == null) {
            _state.update { it.copy(
                imageError = UiText.Resource(Res.string.error_image_upload_has_unsupported_type)
            ) }
            return
        }

        _state.update { it.copy(
            isUploadingImage = true,
            imageError = null
        ) }

        viewModelScope.launch {
            chatParticipantRepository
                .uploadProfilePicture(
                    imageBytes = imageBytes,
                    mimeType = mimeType
                )
                .onSuccess {
                    _state.update { it.copy(
                        isUploadingImage = false,
                    ) }
                }
                .onFailure { error ->
                    _state.update { it.copy(
                        imageError = error.toUiText(),
                        isUploadingImage = false,
                    ) }
                }
        }
    }

    private fun fetchLocalParticipantDetails() {
        viewModelScope.launch {
            chatParticipantRepository.fetchLocalParticipant()
        }
    }

    private fun observeCanChangePassword() {
        val isCurrentPasswordValidFlow = snapshotFlow {
            currentPasswordTextFieldState.text.toString()
        }.map { it.isNotBlank() }.distinctUntilChanged()
        val isNewPasswordValidFlow = snapshotFlow {
            newPasswordTextFieldState.text.toString()
        }.map {
            PasswordValidator.validate(it).isPasswordValid
        }.distinctUntilChanged()

        combine(
            isNewPasswordValidFlow,
            isCurrentPasswordValidFlow
        ) { isNewPasswordValid, isCurrentPasswordValid ->
            _state.update {
                it.copy(canChangePassword = isNewPasswordValid && isCurrentPasswordValid)
            }
        }.launchIn(viewModelScope)
    }

    private fun changePassword() {
        if (state.value.canChangePassword && !state.value.isChangingPassword) {
            return
        }

        _state.update { it.copy(
            isChangingPassword = true,
            isPasswordChangeSuccessful = false
        ) }
        viewModelScope.launch {
            authService.changePassword(
                currentPassword = currentPasswordTextFieldState.text.toString(),
                newPassword = newPasswordTextFieldState.text.toString()
            )
                .onSuccess {
                    currentPasswordTextFieldState.clearText()
                    newPasswordTextFieldState.clearText()
                    _state.update { it.copy(
                        isChangingPassword = false,
                        currentPasswordError = null,
                        newPasswordError = null,
                        isPasswordChangeSuccessful = true
                    ) }
                }
                .onFailure { error ->
                    val errorText = when(error) {
                        DataError.Remote.UNAUTHORIZED -> {
                            UiText.Resource(Res.string.error_current_password_incorrect)
                        }
                        DataError.Remote.CONFLICT -> {
                            UiText.Resource(Res.string.error_current_password_equal_to_new_one)
                        }
                        else -> error.toUiText()
                    }

                    _state.update { it.copy(
                        isChangingPassword = false,
                        newPasswordError = errorText
                    ) }
                }
        }
    }

}