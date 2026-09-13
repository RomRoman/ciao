package com.roko.chat.data.message

import com.roko.chat.data.mappers.toDomain
import com.roko.chat.data.mappers.toEntity
import com.roko.chat.database.CiaoChatDatabase
import com.roko.chat.domain.message.ChatMessageService
import com.roko.chat.domain.message.MessageRepository
import com.roko.chat.domain.models.ChatMessage
import com.roko.chat.domain.models.ChatMessageDeliveryStatus
import com.roko.chat.domain.models.MessageWithSender
import com.roko.core.data.database.safeDatabaseUpdate
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.EmptyResult
import com.roko.core.domain.util.Result
import com.roko.core.domain.util.asEmptyResult
import com.roko.core.domain.util.onSuccess
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock


class OfflineFirstMessageRepository (
    private val database: CiaoChatDatabase,
    private val chatMessageService: ChatMessageService
): MessageRepository {

    override suspend fun updateMessageDeliveryStatus(
        messageId: String,
        status: ChatMessageDeliveryStatus
    ): EmptyResult<DataError.Local> {
        return safeDatabaseUpdate<Unit> {
            database.chatMessageDao.updateDeliveryStatus(
                messageId = messageId,
                status = status.name,
                timestamp = Clock.System.now().toEpochMilliseconds()
            )
        }.asEmptyResult()
    }

    override suspend fun fetchMessages(
        chatId: String,
        before: String?
    ): Result<List<ChatMessage>, DataError> {
        return chatMessageService
            .fetchMessages(chatId, before)
            .onSuccess { messages ->
                return safeDatabaseUpdate {
                    database
                        .chatMessageDao
                        .upsertMessagesAndSyncIfNecessary(
                            chatId = chatId,
                            serverMessages = messages.map { it.toEntity() },
                            pageSize = messages.size,
                            shouldSync = before == null // only sync for most recent page
                        )
                    messages
                }
            }
    }

    override fun getMessagesForChat(chatId: String): Flow<List<MessageWithSender>> {
        return database
            .chatMessageDao
            .getMessagesByChatId(chatId)
            .map { messages ->
                messages.map { it.toDomain() }
            }
    }
}