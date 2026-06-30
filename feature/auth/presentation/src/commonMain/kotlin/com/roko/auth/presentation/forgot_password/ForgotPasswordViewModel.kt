package com.roko.auth.presentation.forgot_password

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roko.auth.domain.EmailValidator
import com.roko.core.domain.auth.AuthService
import com.roko.core.domain.util.onFailure
import com.roko.core.domain.util.onSuccess
import com.roko.core.presentation.util.toUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ForgotPasswordViewModel(
    private val authService: AuthService
) : ViewModel() {

    private var hasLoadedInitialData = false

    val emailTextFieldState = TextFieldState()
    private val _state = MutableStateFlow(ForgotPasswordState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                observeValidityState()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ForgotPasswordState()
        )

    private val emailValidityFlow = snapshotFlow { emailTextFieldState.text.toString() }
        .map(EmailValidator::validate)
        .distinctUntilChanged()

    fun onAction(action: ForgotPasswordAction) {
        when (action) {
            ForgotPasswordAction.SubmitClicked -> submitForgotPasswordRequest()
        }
    }

    private fun observeValidityState() {
        emailValidityFlow
            .onEach { isEmailValid ->
                _state.update { it.copy(
                    canSubmit = isEmailValid
                ) }
            }
            .launchIn(viewModelScope)
    }

    private fun submitForgotPasswordRequest() {
        if(state.value.isLoading || !state.value.canSubmit) {
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(
                isLoading = true,
                isEmailSentSuccessfully = true,
                errorText = null
            ) }
            authService
                .forgotPassword(
                    email = emailTextFieldState.text.toString()
                )
                .onSuccess {
                    _state.update { it.copy(
                        isLoading = false,
                        isEmailSentSuccessfully = true
                    ) }
                }
                .onFailure { error ->
                    _state.update { it.copy(
                        isLoading = false,
                        errorText = error.toUiText()
                    ) }
                }

        }

    }

}