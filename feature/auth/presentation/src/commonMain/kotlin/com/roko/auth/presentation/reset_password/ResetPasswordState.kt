package com.roko.auth.presentation.reset_password

import com.roko.core.presentation.util.UiText

data class ResetPasswordState(
    val isLoading: Boolean = false,
    val isNewPasswordValid: Boolean = false,
    val newPasswordError: UiText? = null,
    val errorText : UiText? = null,
    val canSubmit: Boolean = false,
    val isResetSuccessful: Boolean = false
)