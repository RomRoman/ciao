package com.roko.ciao.di

import com.roko.auth.presentation.di.authPresentationModule
import com.roko.chat.presentation.di.chatPresentationModule
import com.roko.core.data.di.coreDataModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(
            appModule,
            coreDataModule,
            authPresentationModule,
            chatPresentationModule
        )
    }
}
 
 
 