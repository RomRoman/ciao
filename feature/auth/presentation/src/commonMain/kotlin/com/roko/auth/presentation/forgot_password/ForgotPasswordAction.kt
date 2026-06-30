package com.roko.auth.presentation.forgot_password

sealed interface ForgotPasswordAction {

    data object SubmitClicked: ForgotPasswordAction

}