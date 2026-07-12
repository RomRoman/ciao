package com.roko.chat.data.di

import com.roko.chat.data.chat.KtorChatParticipantService
import com.roko.chat.data.chat.KtorChatService
import com.roko.chat.domain.chat.ChatParticipantService
import com.roko.chat.domain.chat.ChatService
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
 
val chatDataModule = module {
    singleOf(::KtorChatParticipantService) bind ChatParticipantService::class
    singleOf(::KtorChatService) bind ChatService::class
}