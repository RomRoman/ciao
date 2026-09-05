package com.roko.chat.presentation.manage_chat

import com.roko.core.presentation.util.UiText
import com.roko.designsystem.components.avatar.ChatParticipantUi

data class ManageChatState(
    val selectedChatParticipants: List<ChatParticipantUi> = emptyList(),
    val existingChatParticipants: List<ChatParticipantUi> = emptyList(),
    val isSearching: Boolean = false,
    val canAddParticipant: Boolean = false,
    val currentSearchResult: ChatParticipantUi? = null,
    val searchError: UiText? = null,
    val isCreatingChat: Boolean = false,
    val createChatError: UiText? = null
)