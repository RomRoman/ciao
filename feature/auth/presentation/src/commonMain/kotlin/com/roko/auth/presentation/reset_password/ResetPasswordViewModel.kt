package com.roko.auth.presentation.reset_password

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ciao.feature.auth.presentation.generated.resources.Res
import ciao.feature.auth.presentation.generated.resources.error_invalid_password
import ciao.feature.auth.presentation.generated.resources.error_reset_password_token_invalid
import ciao.feature.auth.presentation.generated.resources.error_same_password
import com.roko.core.domain.auth.AuthService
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

class ResetPasswordViewModel(
    private val authService: AuthService,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private var hasLoadedInitialData = false

    private val token = savedStateHandle.get<String>("token")
        ?: throw IllegalStateException("No password reset token")

    val newPasswordTextFieldState = TextFieldState()
    val confirmPasswordTextFieldState = TextFieldState()
    private val _state = MutableStateFlow(ResetPasswordState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                observeValidity()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ResetPasswordState()
        )

    private val newPasswordValidityFlow = snapshotFlow { newPasswordTextFieldState.text.toString() }
        .map(PasswordValidator::validate)
        .map { it.isPasswordValid }
        .distinctUntilChanged()

    private val confirmPasswordValidityFlow = snapshotFlow { confirmPasswordTextFieldState.text.toString() }
        .map { it.isNotBlank() && it == newPasswordTextFieldState.text.toString() }
        .distinctUntilChanged()

    private fun observeValidity() {
        combine(
            newPasswordValidityFlow,
            confirmPasswordValidityFlow
        ) { isNewPasswordValid, isConfirmedPasswordValid ->
            _state.update { it.copy(
                isNewPasswordValid = isNewPasswordValid,
                canSubmit = isNewPasswordValid && isConfirmedPasswordValid
            ) }
        }
            .launchIn(viewModelScope)
    }

    fun onAction(action: ResetPasswordAction) {
        when (action) {
            is ResetPasswordAction.OnNewPasswordFieldFocusChange -> {
                val errorText = if (action.isFocused) {
                    null
                } else getPasswordErrorText()

                _state.update { it.copy(
                    newPasswordError = errorText
                ) }
            }
            ResetPasswordAction.OnSubmitClick -> resetPassword()
        }
    }

    private fun resetPassword() {
        if (state.value.isLoading || !state.value.canSubmit) {
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(
                isLoading = true,
                errorText = null
            ) }

            authService
                .resetPassword(
                    newPassword = newPasswordTextFieldState.text.toString(),
                    token = token
                )
                .onSuccess {
                    _state.update { it.copy(
                        isResetSuccessful = true,
                        isLoading = false,
                    ) }
                }
                .onFailure { error ->
                    val errorText = when(error) {
                        DataError.Remote.UNAUTHORIZED -> UiText.Resource(Res.string.error_reset_password_token_invalid)
                        DataError.Remote.CONFLICT -> UiText.Resource(Res.string.error_same_password)
                        else -> error.toUiText()
                    }
                    _state.update { it.copy(
                        errorText = errorText,
                        isLoading = false
                    ) }

                }
        }
    }

    private fun getPasswordErrorText(): UiText? {
        val fieldIsBlank = newPasswordTextFieldState.text.isBlank()
        val isNewPasswordValid = state.value.isNewPasswordValid
        return if(fieldIsBlank || isNewPasswordValid) {
            null
        } else {
            UiText.Resource(Res.string.error_invalid_password)
        }
    }

}