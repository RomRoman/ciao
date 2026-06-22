package com.roko.auth.presentation.register

sealed interface RegisterAction {
    data object OnLoginClick: RegisterAction
    data class OnInputTextFocusGain(val formField: FormField): RegisterAction
    data object OnRegisterClick: RegisterAction
    data object OnTogglePasswordVisibilityClick: RegisterAction
}