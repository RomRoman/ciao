package com.roko.chat.data.di

import com.roko.chat.data.lifecycle.AppLifecycleObserver
import com.roko.chat.data.network.ConnectionErrorHandler
import com.roko.chat.data.network.ConnectivityObserver
import com.roko.chat.data.notifications.FirebasePushNotificationService
import com.roko.chat.database.DatabaseFactory
import com.roko.chat.domain.notifications.PushNotificationService
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val platformChatDataModule = module {
    single { DatabaseFactory(androidContext()) }
    singleOf(::AppLifecycleObserver)
    singleOf(::ConnectivityObserver)
    singleOf(::ConnectionErrorHandler)

    singleOf(::FirebasePushNotificationService) bind PushNotificationService::class
}