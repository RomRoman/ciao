package com.roko.chat.presentation.di

import com.roko.chat.presentation.chat_detail.ChatDetailViewModel
import com.roko.chat.presentation.chat_list.ChatListViewModel
import com.roko.chat.presentation.chat_list_detail.ChatListDetailViewModel
import com.roko.chat.presentation.create_chat.CreateChatViewModel
import com.roko.chat.presentation.manage_chat.ManageChatViewModel
import com.roko.chat.presentation.profile.ProfileViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val chatPresentationModule = module {
    viewModelOf(::ChatListViewModel)
    viewModelOf(::ChatListDetailViewModel)
    viewModelOf(::CreateChatViewModel)
    viewModelOf(::ChatDetailViewModel)
    viewModelOf(::ManageChatViewModel)
    viewModelOf(::ProfileViewModel)
}