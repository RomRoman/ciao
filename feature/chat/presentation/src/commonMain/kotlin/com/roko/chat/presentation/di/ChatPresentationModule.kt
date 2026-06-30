package com.roko.chat.presentation.di

import com.roko.chat.presentation.chat_list.ChatViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val chatPresentationModule = module {
    viewModelOf(::ChatViewModel)
}