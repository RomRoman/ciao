package com.roko.chat.presentation.create_chat

import com.roko.core.presentation.util.UiText
import com.roko.designsystem.components.avatar.ChatParticipantUi

data class CreateChatState(
    val selectedChatParticipants: List<ChatParticipantUi> = emptyList(),
    val isSearching: Boolean = false,
    val canAddParticipant: Boolean = false,
    val currentSearchResult: ChatParticipantUi? = null,
    val searchError: UiText? = null,
    val isCreatingChat: Boolean = false,
    val createChatError: UiText? = null
)