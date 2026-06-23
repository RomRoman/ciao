package com.roko.auth.presentation.register

import androidx.compose.foundation.text.input.TextFieldState
import com.roko.core.presentation.util.UiText

data class RegisterState(
    val isEmailValid: Boolean = false,
    val emailError: UiText? = null,

    val isPasswordValid: Boolean = false,
    val isPasswordVisible: Boolean = false,
    val passwordError: UiText? = null,

    val isUsernameValid: Boolean = false,
    val usernameError: UiText? = null,

    val registrationError: UiText? = null,
    val isRegistering: Boolean = false,
    val canRegister: Boolean = false

)

enum class FormField {
    USERNAME, EMAIL, PASSWORD
}