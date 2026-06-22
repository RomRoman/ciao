package com.roko.auth.presentation.register

sealed interface RegisterAction {
    data object OnLoginClick: RegisterAction
    data class OnInputTextFocusChanged(val formField: FormField, val isFocused: Boolean): RegisterAction
    data object OnRegisterClick: RegisterAction
    data object OnTogglePasswordVisibilityClick: RegisterAction
}