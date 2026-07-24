package com.roko.chat.presentation.chat_list

import com.roko.chat.presentation.models.ChatUi

sealed interface ChatListAction {
    data object OnUserAvatarClick: ChatListAction
    data object OnDismissUserMenu: ChatListAction
    data object OnDismissLogoutDialog: ChatListAction
    data object OnProfileSettingsClick: ChatListAction
    data object OnLogoutClick: ChatListAction
    data object OnConfirmLogout: ChatListAction
    data class OnChatSelected(val chat: ChatUi): ChatListAction
    data object OnCreateChatClick: ChatListAction
}