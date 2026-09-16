package com.roko.chat.presentation.chat_list

sealed interface ChatListAction {
    data object OnUserAvatarClick: ChatListAction
    data object OnDismissUserMenu: ChatListAction
    data object OnDismissLogoutDialog: ChatListAction
    data object OnProfileSettingsClick: ChatListAction
    data object OnLogoutClick: ChatListAction
    data object OnConfirmLogout: ChatListAction
    data class OnChatSelected(val chatId: String?): ChatListAction
    data object OnCreateChatClick: ChatListAction
}