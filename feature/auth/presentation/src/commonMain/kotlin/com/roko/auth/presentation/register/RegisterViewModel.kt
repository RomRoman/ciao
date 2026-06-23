package com.roko.auth.presentation.register

import androidx.compose.foundation.text.input.TextFieldState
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

    val usernameFieldState = TextFieldState()
    val emailFieldState = TextFieldState()
    val passwordFieldState = TextFieldState()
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

    private val usernameValidityFlow = snapshotFlow { usernameFieldState.text.toString() }
        .map(UsernameValidator::validate)
        .distinctUntilChanged()

    private val emailValidityFlow = snapshotFlow { emailFieldState.text.toString() }
        .map(EmailValidator::validate)
        .distinctUntilChanged()


    private val passwordValidityFlow = snapshotFlow { passwordFieldState.text.toString() }
        .map(PasswordValidator::validate)
        .map { it.isPasswordValid }
        .distinctUntilChanged()

    private fun observeValidationStates() {
        combine(
            usernameValidityFlow,
            emailValidityFlow,
            passwordValidityFlow,
        ) { isUsernameValid, isEmailValid, isPasswordValid ->
            _state.update { it.copy(
                isUsernameValid = isUsernameValid,
                isEmailValid = isEmailValid,
                isPasswordValid = isPasswordValid,
                canRegister = isUsernameValid && isEmailValid && isPasswordValid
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
        _state.update { currentState ->
            val errorText = if (isFocused) {
                null
            } else {
                getValidationErrorTextOf(field = formField, screenState = currentState)
            }
            currentState.copyWithFieldErrorText(
                field = formField,
                errorText = errorText
            )
        }
    }

    private fun register() {
        if (!isFormInputsValid()) {
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(
                isRegistering = true,
                registrationError = null
            ) }

            val username = usernameFieldState.text.toString()
            val email = emailFieldState.text.toString()
            val password = passwordFieldState.text.toString()
            authService.register(
                username = username,
                email = email,
                password = password
            )
            .onSuccess {
                _state.update { it.copy(isRegistering = false) }
                eventChannel.send(
                    RegisterEvent.Success(email)
                )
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

    private fun RegisterState.copyWithFieldErrorText(
        field: FormField,
        errorText: UiText?
    ): RegisterState = when (field) {
            FormField.USERNAME -> copy(usernameError = errorText)
            FormField.EMAIL -> copy(emailError = errorText)
            FormField.PASSWORD -> copy(passwordError = errorText)
    }

    private fun getValidationErrorTextOf(
        field: FormField,
        screenState: RegisterState
    ): UiText? = when(field) {
            FormField.USERNAME -> {
                deriveErrorText(
                    value = usernameFieldState.text.toString(),
                    isValid = screenState.isUsernameValid,
                    errorText = UiText.Resource(Res.string.error_invalid_username)
                )
            }
            FormField.EMAIL -> {
                deriveErrorText(
                    value = emailFieldState.text.toString(),
                    isValid = screenState.isEmailValid,
                    errorText = UiText.Resource(Res.string.error_invalid_email)
                )
            }
            FormField.PASSWORD -> {
                deriveErrorText(
                    value = passwordFieldState.text.toString(),
                    isValid = screenState.isPasswordValid,
                    errorText = UiText.Resource(Res.string.error_invalid_password)
                )
            }
    }

    private fun deriveErrorText(
        value: String,
        isValid: Boolean,
        errorText: UiText
    ): UiText? = if (value.isEmpty() || isValid) {
        null
    } else errorText

}