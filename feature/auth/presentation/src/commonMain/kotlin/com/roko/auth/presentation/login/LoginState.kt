package com.roko.auth.presentation.login

import com.roko.core.presentation.util.UiText

data class LoginState(
    val isPasswordVisible: Boolean = false,
    val canLogin: Boolean = false,
    val isLoggingIn: Boolean = false,
    val error: UiText? = null
)