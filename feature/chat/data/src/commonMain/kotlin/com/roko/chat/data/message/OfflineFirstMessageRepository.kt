package com.roko.chat.data.message

import com.roko.chat.data.dto.websocket.OutgoingWebSocketDto
import com.roko.chat.data.dto.websocket.WebSocketMessageDto
import com.roko.chat.data.mappers.toDomain
import com.roko.chat.data.mappers.toEntity
import com.roko.chat.data.mappers.toWebSocketDto
import com.roko.chat.data.network.KtorWebSocketConnector
import com.roko.chat.database.CiaoChatDatabase
import com.roko.chat.domain.message.ChatMessageService
import com.roko.chat.domain.message.MessageRepository
import com.roko.chat.domain.models.ChatMessage
import com.roko.chat.domain.models.ChatMessageDeliveryStatus
import com.roko.chat.domain.models.MessageWithSender
import com.roko.chat.domain.models.OutgoingNewMessage
import com.roko.core.data.database.safeDatabaseUpdate
import com.roko.core.domain.auth.SessionStorage
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.EmptyResult
import com.roko.core.domain.util.Result
import com.roko.core.domain.util.asEmptyResult
import com.roko.core.domain.util.onFailure
import com.roko.core.domain.util.onSuccess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlin.time.Clock


class OfflineFirstMessageRepository (
    private val database: CiaoChatDatabase,
    private val chatMessageService: ChatMessageService,
    private val sessionStorage: SessionStorage,
    private val json: Json,
    private val webSocketConnector: KtorWebSocketConnector,
    private val applicationScope: CoroutineScope
): MessageRepository {

    override suspend fun sendMessage(message: OutgoingNewMessage): EmptyResult<DataError> {
        return safeDatabaseUpdate {
            val dto = message.toWebSocketDto()
            val localUser = sessionStorage.observeAuthInfo().firstOrNull()?.user
                ?: return Result.Failure(DataError.Local.NOT_FOUND)

            val entity = dto.toEntity(
                senderId = localUser.id,
                deliveryStatus = ChatMessageDeliveryStatus.SENDING
            )
            database.chatMessageDao.upsertMessage(entity)

            return webSocketConnector
                .sendMessage(dto.toJsonPayload())
                .onFailure { error ->
                    applicationScope.launch {
                        updateMessageDeliveryStatus(
                            messageId = entity.messageId,
                            status = ChatMessageDeliveryStatus.FAILED
                        )
                    }.join()
                }


        }
    }

    override suspend fun retryMessage(messageId: String): EmptyResult<DataError> {
        return safeDatabaseUpdate {
            val message = database.chatMessageDao.getMessageById(messageId)
                ?: return Result.Failure(DataError.Local.NOT_FOUND)

            updateMessageDeliveryStatus(
                messageId = message.messageId,
                status = ChatMessageDeliveryStatus.SENDING
            )

            val outgoingNewMessage = OutgoingWebSocketDto.NewMessage(
                chatId = message.chatId,
                messageId = message.messageId,
                content = message.content
            )
            return webSocketConnector
                .sendMessage(outgoingNewMessage.toJsonPayload())
                .onFailure {
                    applicationScope.launch {
                        updateMessageDeliveryStatus(
                            messageId = message.messageId,
                            status = ChatMessageDeliveryStatus.FAILED
                        )
                    }.join()
                }
        }
    }

    override suspend fun deleteMessage(messageId: String): EmptyResult<DataError.Remote> {
        return chatMessageService
            .deleteMessage(messageId)
            .onSuccess {
                applicationScope.launch {
                    database.chatMessageDao.deleteMessageById(messageId)
                }.join()
            }
    }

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

    private fun OutgoingWebSocketDto.NewMessage.toJsonPayload(): String {
        val webSocketMessage = WebSocketMessageDto(
            type = type.name,
            payload = json.encodeToString(this)
        )

        return json.encodeToString(webSocketMessage)
    }
}