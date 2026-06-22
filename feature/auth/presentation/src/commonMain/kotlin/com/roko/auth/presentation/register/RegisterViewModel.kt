package com.roko.auth.presentation.register

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ciao.feature.auth.presentation.generated.resources.Res
import ciao.feature.auth.presentation.generated.resources.error_account_exists
import ciao.feature.auth.presentation.generated.resources.error_invalid_email
import ciao.feature.auth.presentation.generated.resources.error_invalid_password
import ciao.feature.auth.presentation.generated.resources.error_invalid_username
import com.roko.auth.domain.EmailValidator
import com.roko.core.domain.auth.AuthService
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.onFailure
import com.roko.core.domain.util.onSuccess
import com.roko.core.domain.validation.PasswordValidator
import com.roko.core.domain.validation.UsernameValidator
import com.roko.core.presentation.util.UiText
import com.roko.core.presentation.util.toUiText
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val authService: AuthService
) : ViewModel() {

    private val eventChannel = Channel<RegisterEvent>()
    val events = eventChannel.receiveAsFlow()

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(RegisterState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                observeValidationStates()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = RegisterState()
        )

    private val isUsernameValidFlow = snapshotFlow { state.value.usernameTextState.text.toString() }
        .map { username -> UsernameValidator.validate(username) }
        .onEach { isValid ->
            _state.update { it.copy(
                isUsernameValid = isValid
            ) }
        }
        .distinctUntilChanged()

    private val isEmailValidFlow = snapshotFlow { state.value.emailTextState.text.toString() }
        .map { email -> EmailValidator.validate(email) }
        .onEach { isValid ->
            _state.update { it.copy(
                isEmailValid = isValid
            ) }
        }
        .distinctUntilChanged()

    private val isPasswordValidFlow = snapshotFlow { state.value.passwordTextState.text.toString() }
        .map { password -> PasswordValidator.validate(password).isPasswordValid }
        .onEach { isValid ->
            _state.update { it.copy(
                isPasswordValid = isValid
            ) }
        }
        .distinctUntilChanged()

    private fun observeValidationStates() {
        combine(
            isUsernameValidFlow,
            isEmailValidFlow,
            isPasswordValidFlow,
        ) { isEmailValid, isUsernameValid, isPasswordValid ->
            _state.update { it.copy(
                canRegister = isEmailValid && isUsernameValid && isPasswordValid
            ) }
        }.launchIn(viewModelScope)
    }

    fun onAction(action: RegisterAction) {
        when (action) {
            is RegisterAction.OnInputTextFocusChanged -> onTextFieldFocusChanged(action.formField, action.isFocused)
            RegisterAction.OnRegisterClick -> register()
            RegisterAction.OnTogglePasswordVisibilityClick -> _state.update { it.copy(
                isPasswordVisible = !it.isPasswordVisible
            ) }
            else -> Unit
        }
    }

    private fun onTextFieldFocusChanged(
        formField: FormField,
        isFocused: Boolean
    ) {
        if (isFocused) {
            when (formField) {
                FormField.USERNAME -> _state.update { it.copy(usernameError = null) }
                FormField.EMAIL -> _state.update { it.copy(emailError = null) }
                FormField.PASSWORD -> _state.update { it.copy(passwordError = null) }
            }
        } else {
            when (formField) {
                FormField.USERNAME -> {
                    if (state.value.usernameTextState.text.toString().isEmpty()) return
                    if (!state.value.isUsernameValid) {
                        _state.update {
                            it.copy(
                                usernameError = UiText.Resource(Res.string.error_invalid_username)
                            )
                        }
                    }
                }
                FormField.EMAIL -> {
                    if (state.value.emailTextState.text.toString().isEmpty()) return
                    if (!state.value.isEmailValid) {
                        _state.update { it.copy(
                            emailError = UiText.Resource(Res.string.error_invalid_email)
                        ) }
                    }
                }
                FormField.PASSWORD -> {
                    if (state.value.passwordTextState.text.toString().isEmpty()) return
                    if (!state.value.isPasswordValid) {
                        _state.update { it.copy(
                            passwordError = UiText.Resource(Res.string.error_invalid_password)
                        ) }
                    }
                }
            }

        }
    }

    private fun register() {
        if (!isFormInputsValid()) {
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isRegistering = true) }

            val username = state.value.usernameTextState.text.toString()
            val email = state.value.emailTextState.text.toString()
            val password = state.value.passwordTextState.text.toString()
            authService.register(
                username = username,
                email = email,
                password = password
            )
            .onSuccess {
                _state.update { it.copy(isRegistering = false) }
            }
            .onFailure { error ->
                val registrationError = when(error) {
                    DataError.Remote.CONFLICT -> UiText.Resource(Res.string.error_account_exists)
                    else -> error.toUiText()
                }
                _state.update { it.copy(
                    isRegistering = false,
                    registrationError = registrationError
                ) }
            }
        }
    }

    private fun isFormInputsValid(): Boolean {
        val isUsernameValid = state.value.isUsernameValid
        val isEmailValid = state.value.isEmailValid
        val isPasswordValid = state.value.isPasswordValid

        return isUsernameValid &&
                isEmailValid &&
                isPasswordValid
    }

}