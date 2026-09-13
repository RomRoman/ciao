package com.roko.chat.data.di

import com.roko.chat.data.lifecycle.AppLifecycleObserver
import com.roko.chat.data.network.ConnectionErrorHandler
import com.roko.chat.data.network.ConnectivityObserver
import com.roko.chat.database.DatabaseFactory
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

actual val platformChatDataModule = module {
    single { DatabaseFactory() }
    singleOf(::AppLifecycleObserver)
    singleOf(::ConnectivityObserver)
    singleOf(::ConnectionErrorHandler)

}