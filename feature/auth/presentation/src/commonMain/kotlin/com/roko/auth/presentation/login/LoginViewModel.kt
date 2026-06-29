package com.roko.auth.presentation.login

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ciao.feature.auth.presentation.generated.resources.Res
import ciao.feature.auth.presentation.generated.resources.error_email_not_verified
import ciao.feature.auth.presentation.generated.resources.error_invalid_credentials
import com.roko.auth.domain.EmailValidator
import com.roko.core.domain.auth.AuthService
import com.roko.core.domain.auth.SessionStorage
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.onFailure
import com.roko.core.domain.util.onSuccess
import com.roko.core.presentation.util.UiText
import com.roko.core.presentation.util.toUiText
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authService: AuthService,
    private val sessionStorage: SessionStorage
) : ViewModel() {

    private var hasLoadedInitialData = false

    private val eventsChannel = Channel<LoginEvent>()
    val events = eventsChannel.receiveAsFlow()

    val emailTextFieldState = TextFieldState()
    val passwordTextFieldState = TextFieldState()
    private val _state = MutableStateFlow(LoginState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                observeTextFieldStates()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = LoginState()
        )

    private val emailValidityFlow = snapshotFlow { emailTextFieldState.text.toString() }
        .map(EmailValidator::validate)
        .distinctUntilChanged()

    private val isPasswordNotBlankFlow = snapshotFlow { passwordTextFieldState.text.toString() }
        .map{ it.isNotBlank() }
        .distinctUntilChanged()

    fun onAction(action: LoginAction) {
        when (action) {
            LoginAction.OnLoginClick -> login()
            LoginAction.OnTogglePasswordVisibility -> {
                _state.update { it.copy(
                    isPasswordVisible = !it.isPasswordVisible
                ) }
            }
            else -> Unit
        }
    }

    private fun observeTextFieldStates() {
        emailValidityFlow
            .combine(isPasswordNotBlankFlow) { isEmailValid, isPasswordNotBlank ->
                _state.update { it.copy(
                    canLogin = isEmailValid && isPasswordNotBlank,
                ) }
            }
            .launchIn(viewModelScope)
    }

    private fun login() {
        if (!state.value.canLogin || state.value.isLoggingIn) {
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(
                isLoggingIn = true,
                error = null
            ) }

            val email = emailTextFieldState.text.toString()
            val password = passwordTextFieldState.text.toString()

            authService
                .login(
                    email = email,
                    password = password
                )
                .onSuccess { authInfo ->
                    sessionStorage.set(authInfo)
                    _state.update { it.copy(
                        isLoggingIn = false
                    ) }
                    eventsChannel.send(LoginEvent.Success)
                }
                .onFailure { error ->
                    val errorMessage = when(error) {
                        DataError.Remote.UNAUTHORIZED -> UiText.Resource(Res.string.error_invalid_credentials)
                        DataError.Remote.FORBIDDEN -> UiText.Resource(Res.string.error_email_not_verified)
                        else -> error.toUiText()
                    }

                    _state.update { it.copy(
                        error = errorMessage,
                        isLoggingIn = false
                    ) }
                }
        }
    }

}