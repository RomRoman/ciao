package com.roko.chat.domain.chat

import com.roko.chat.domain.error.ConnectionError
import com.roko.chat.domain.models.ChatMessage
import com.roko.chat.domain.models.ConnectionState
import com.roko.core.domain.util.EmptyResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow


interface ChatConnectionClient {
    val chatMessages: Flow<ChatMessage>
    val connectionState: StateFlow<ConnectionState>
    suspend fun sendChatMessage(message: ChatMessage): EmptyResult<ConnectionError>
}