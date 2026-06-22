package com.roko.core.domain.validation

data class PasswordValidationState(
    val hasMinLength: Boolean = false,
    val hasDigit: Boolean = false,
    val hasUppercase: Boolean = false,
) {
    val isPasswordValid: Boolean
        get() = hasMinLength && hasDigit && hasUppercase
}
