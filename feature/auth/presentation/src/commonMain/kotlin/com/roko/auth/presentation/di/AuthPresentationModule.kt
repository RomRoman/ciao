package com.roko.auth.presentation.di

import com.roko.auth.presentation.register.RegisterViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val authPresentationModule = module {

    viewModelOf(::RegisterViewModel)

}
 
 
 