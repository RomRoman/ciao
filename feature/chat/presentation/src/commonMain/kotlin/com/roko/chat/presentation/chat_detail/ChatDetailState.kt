package com.roko.chat.presentation.chat_detail

import com.roko.chat.domain.models.ConnectionState
import com.roko.chat.presentation.models.ChatUi
import com.roko.chat.presentation.models.MessageUi
import com.roko.core.presentation.util.UiText


data class ChatDetailState(
    val chatUi: ChatUi? = null,
    val isLoading: Boolean = false,
    val messages: List<MessageUi> = emptyList(),
    val error: UiText? = null,
    val canSendMessage: Boolean = false,
    val isPaginationLoading: Boolean = false,
    val paginationError: UiText? = null,
    val endReached: Boolean = false,
    val messageWithOpenMenu: MessageUi.LocalUserMessage? = null,
    val dateBannerState: BannerState = BannerState(),
    val isChatOptionsOpen: Boolean = false,
    val isNearBottom: Boolean = false,
    val connectionState: ConnectionState = ConnectionState.DISCONNECTED
)

data class BannerState(
    val formattedState: UiText? = null,
    val isVisible: Boolean = false
)