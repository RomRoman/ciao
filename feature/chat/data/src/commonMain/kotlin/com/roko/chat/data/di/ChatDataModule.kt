package com.roko.chat.data.di

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.roko.chat.data.chat.KtorChatParticipantService
import com.roko.chat.data.chat.KtorChatService
import com.roko.chat.data.chat.OfflineFirstChatRepository
import com.roko.chat.database.CiaoChatDatabase
import com.roko.chat.database.DatabaseFactory
import com.roko.chat.domain.chat.ChatParticipantService
import com.roko.chat.domain.chat.ChatRepository
import com.roko.chat.domain.chat.ChatService
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

expect val platformChatDataModule: Module

val chatDataModule = module {
    includes(platformChatDataModule)

    singleOf(::KtorChatParticipantService) bind ChatParticipantService::class
    singleOf(::KtorChatService) bind ChatService::class
    singleOf(::OfflineFirstChatRepository) bind ChatRepository::class
    single<CiaoChatDatabase> {
        get<DatabaseFactory>()
            .create()
            .setDriver(BundledSQLiteDriver())
            .build()
    }
}