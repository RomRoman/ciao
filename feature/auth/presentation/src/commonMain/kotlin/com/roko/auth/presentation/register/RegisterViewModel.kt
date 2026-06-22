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
//                observeValidationStates()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = RegisterState()
        )

//    private val isUsernameValidFlow = snapshotFlow { state.value.usernameTextState.text.toString() }
//        .map { username -> UsernameValidator.validate(username) }
//        .distinctUntilChanged()
//
//    private val isEmailValidFlow = snapshotFlow { state.value.emailTextState.text.toString() }
//        .map { email -> EmailValidator.validate(email) }
//        .distinctUntilChanged()
//
//    private val isPasswordValidFlow = snapshotFlow { state.value.passwordTextState.text.toString() }
//        .map { password -> PasswordValidator.validate(password).isPasswordValid }
//        .distinctUntilChanged()
//
//    private val isRegistering = state
//        .map { it.isRegistering }
//        .distinctUntilChanged()
//
//    private fun observeValidationStates() {
//        combine(
//            isUsernameValidFlow,
//            isEmailValidFlow,
//            isPasswordValidFlow,
//            isRegistering
//        ) { isEmailValid, isUsernameValid, isPasswordValid, isRegistering ->
//            val allFieldsValid = isEmailValid && isUsernameValid && isPasswordValid
//            _state.update { it.copy(
//                canRegister = !isRegistering && allFieldsValid
//            ) }
//        }.launchIn(viewModelScope)
//    }

    fun onAction(action: RegisterAction) {
        when (action) {
            is RegisterAction.OnInputTextFocusGain -> clearTextFieldError(action.formField)
            RegisterAction.OnRegisterClick -> register()
            RegisterAction.OnTogglePasswordVisibilityClick -> _state.update { it.copy(
                isPasswordVisible = !it.isPasswordVisible
            ) }
            else -> Unit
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

    private fun clearTextFieldError(formField: FormField) = when(formField) {
        FormField.USERNAME -> _state.update { it.copy(usernameError = null) }
        FormField.EMAIL -> _state.update { it.copy(emailError = null) }
        FormField.PASSWORD -> _state.update { it.copy(passwordError = null) }
    }

    private fun isFormInputsValid(): Boolean {
        val currentState = state.value

        val username = currentState.usernameTextState.text.toString()
        val email = currentState.emailTextState.text.toString()
        val password = currentState.passwordTextState.text.toString()

        val isEmailValid = EmailValidator.validate(email)
        val passwordValidationState = PasswordValidator.validate(password)
        val isUsernameValid = UsernameValidator.validate(username)

        val usernameError = if(!isUsernameValid) {
            UiText.Resource(Res.string.error_invalid_username)
        } else null

        val emailError = if(!isEmailValid) {
            UiText.Resource(Res.string.error_invalid_email)
        } else null

        val passwordError = if(!passwordValidationState.isPasswordValid) {
            UiText.Resource(Res.string.error_invalid_password)
        } else null

        _state.update { it.copy(
            passwordError = passwordError,
            emailError = emailError,
            usernameError = usernameError
        ) }

        return isUsernameValid &&
                isEmailValid &&
                passwordValidationState.isPasswordValid
    }

}