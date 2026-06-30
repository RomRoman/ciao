package com.roko.auth.presentation.forgot_password

import com.roko.core.presentation.util.UiText

data class ForgotPasswordState(
    val isLoading: Boolean = false,
    val emailErrorText: UiText? = null,
    val errorText: UiText? = null,
    val isEmailSentSuccessfully: Boolean = false,
    val canSubmit: Boolean = false
)