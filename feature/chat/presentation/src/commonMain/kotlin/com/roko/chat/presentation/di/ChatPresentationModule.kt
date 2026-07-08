package com.roko.chat.presentation.di

import com.roko.chat.presentation.chat_list.ChatViewModel
import com.roko.chat.presentation.chat_list_detail.ChatListDetailViewModel
import com.roko.chat.presentation.create_chat.CreateChatViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val chatPresentationModule = module {
    viewModelOf(::ChatViewModel)
    viewModelOf(::ChatListDetailViewModel)
    viewModelOf(::CreateChatViewModel)
}