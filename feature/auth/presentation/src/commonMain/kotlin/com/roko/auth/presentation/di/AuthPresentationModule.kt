package com.roko.auth.presentation.di

import com.roko.auth.presentation.email_verification.EmailVerificationViewModel
import com.roko.auth.presentation.forgot_password.ForgotPasswordViewModel
import com.roko.auth.presentation.login.LoginViewModel
import com.roko.auth.presentation.register.RegisterViewModel
import com.roko.auth.presentation.register_success.RegisterSuccessViewModel
import com.roko.auth.presentation.reset_password.ResetPasswordViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val authPresentationModule = module {

    viewModelOf(::RegisterViewModel)
    viewModelOf(::RegisterSuccessViewModel)
    viewModelOf(::EmailVerificationViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::ForgotPasswordViewModel)
    viewModelOf(::ResetPasswordViewModel)

}
 
 
 