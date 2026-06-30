package com.roko.auth.presentation.reset_password

sealed interface ResetPasswordAction {
    data class OnNewPasswordFieldFocusChange(val isFocused: Boolean): ResetPasswordAction
    data object OnSubmitClick: ResetPasswordAction
}