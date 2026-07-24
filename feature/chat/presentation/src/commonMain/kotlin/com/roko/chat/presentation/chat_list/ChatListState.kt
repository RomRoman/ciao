package com.roko.chat.presentation.chat_list

import com.roko.chat.presentation.models.ChatUi
import com.roko.core.presentation.util.UiText
import com.roko.designsystem.components.avatar.ChatParticipantUi

data class ChatListState(
    val chats: List<ChatUi> = emptyList(),
    val errorText: UiText? = null,
    val localParticipant: ChatParticipantUi? = null,
    val isUserMenuOpen: Boolean = false,
    val showLogoutConfirmation: Boolean = false,
    val isLoading: Boolean = false,
    val selectedChatId: String? = null
)