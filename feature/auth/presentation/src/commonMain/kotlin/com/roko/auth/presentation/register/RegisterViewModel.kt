package com.roko.auth.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ciao.feature.auth.presentation.generated.resources.Res
import ciao.feature.auth.presentation.generated.resources.error_invalid_email
import ciao.feature.auth.presentation.generated.resources.error_invalid_password
import ciao.feature.auth.presentation.generated.resources.error_invalid_username
import com.roko.auth.domain.EmailValidator
import com.roko.core.domain.validation.PasswordValidator
import com.roko.core.domain.validation.UsernameValidator
import com.roko.core.presentation.util.UiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class RegisterViewModel : ViewModel() {

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(RegisterState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                /** Load initial data here **/
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = RegisterState()
        )

    fun onAction(action: RegisterAction) {
        when (action) {
            is RegisterAction.OnInputTextFocusGain -> clearTextFieldError(action.formField)
            RegisterAction.OnLoginClick -> isFormInputsValid()
            else -> Unit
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