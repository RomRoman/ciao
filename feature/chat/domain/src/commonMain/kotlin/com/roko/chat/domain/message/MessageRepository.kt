package com.roko.chat.domain.message

import com.roko.chat.domain.models.ChatMessage
import com.roko.chat.domain.models.ChatMessageDeliveryStatus
import com.roko.chat.domain.models.MessageWithSender
import com.roko.chat.domain.models.OutgoingNewMessage
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.EmptyResult
import com.roko.core.domain.util.Result
import kotlinx.coroutines.flow.Flow

interface MessageRepository {

    suspend fun updateMessageDeliveryStatus(
        messageId: String,
        status: ChatMessageDeliveryStatus
    ): EmptyResult<DataError.Local>

    suspend fun fetchMessages(
        chatId: String,
        before: String? = null
    ): Result<List<ChatMessage>, DataError>

    fun getMessagesForChat(chatId: String): Flow<List<MessageWithSender>>

    suspend fun deleteMessage(messageId: String): EmptyResult<DataError.Remote>

    suspend fun retryMessage(messageId: String): EmptyResult<DataError>

    suspend fun sendMessage(message: OutgoingNewMessage): EmptyResult<DataError>
}