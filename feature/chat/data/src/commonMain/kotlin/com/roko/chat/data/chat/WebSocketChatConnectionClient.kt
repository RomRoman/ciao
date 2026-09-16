package com.roko.chat.data.chat

import com.roko.chat.data.dto.websocket.IncomingWebSocketDto
import com.roko.chat.data.dto.websocket.IncomingWebSocketType
import com.roko.chat.data.dto.websocket.WebSocketMessageDto
import com.roko.chat.data.mappers.toDomain
import com.roko.chat.data.mappers.toEntity
import com.roko.chat.data.network.KtorWebSocketConnector
import com.roko.chat.database.CiaoChatDatabase
import com.roko.chat.domain.chat.ChatConnectionClient
import com.roko.chat.domain.chat.ChatRepository
import com.roko.chat.domain.models.ChatMessage
import com.roko.core.domain.auth.SessionStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.shareIn
import kotlinx.serialization.json.Json

class WebSocketChatConnectionClient(
    private val webSocketConnector: KtorWebSocketConnector,
    private val chatRepository: ChatRepository,
    private val database: CiaoChatDatabase,
    private val sessionStorage: SessionStorage,
    private val json: Json,
    private val applicationScope: CoroutineScope
): ChatConnectionClient  {

    override val chatMessages: Flow<ChatMessage> = webSocketConnector
        .messages
        .mapNotNull { parseIncomingMessage(it) }
        .onEach { handleIncomingMessage(it) }
        .filterIsInstance<IncomingWebSocketDto.NewMessageDto>()
        .mapNotNull {
            database.chatMessageDao.getMessageById(it.id)?.toDomain()
        }
        .shareIn(
            applicationScope,
            SharingStarted.WhileSubscribed(5_000L)
        )


    override val connectionState = webSocketConnector.connectionState

    private fun parseIncomingMessage(message: WebSocketMessageDto): IncomingWebSocketDto? = when(message.type) {
        IncomingWebSocketType.NEW_MESSAGE.name -> {
            json.decodeFromString<IncomingWebSocketDto.NewMessageDto>(message.payload)
        }
        IncomingWebSocketType.MESSAGE_DELETED.name -> {
            json.decodeFromString<IncomingWebSocketDto.MessageDeletedDto>(message.payload)
        }
        IncomingWebSocketType.PROFILE_PICTURE_UPDATED.name -> {
            json.decodeFromString<IncomingWebSocketDto.ProfilePictureUpdatedDto>(message.payload)
        }
        IncomingWebSocketType.CHAT_PARTICIPANTS_CHANGED.name -> {
            json.decodeFromString<IncomingWebSocketDto.ChatParticipantsChangedDto>(message.payload)
        }
        else -> null
    }

    private suspend fun handleIncomingMessage(socketMessageDto: IncomingWebSocketDto) = when(socketMessageDto) {
        is IncomingWebSocketDto.ChatParticipantsChangedDto -> refreshChat(socketMessageDto)
        is IncomingWebSocketDto.MessageDeletedDto -> deleteMessage(socketMessageDto)
        is IncomingWebSocketDto.NewMessageDto -> handleNewMessage(socketMessageDto)
        is IncomingWebSocketDto.ProfilePictureUpdatedDto -> updateProfilePicture(socketMessageDto)
    }

    private suspend fun updateProfilePicture(messageDto: IncomingWebSocketDto.ProfilePictureUpdatedDto) {
        database.chatParticipantDao.updateProfilePictureUrl(
            userId = messageDto.userId,
            newUrl = messageDto.newUrl
        )

        val authInfo = sessionStorage.observeAuthInfo().firstOrNull()
        if (authInfo != null && authInfo.user.id == messageDto.userId) {
            sessionStorage.set(
                info = authInfo.copy(
                    user = authInfo.user.copy(
                        profilePictureUrl = messageDto.newUrl
                    )
                )
            )
        }
    }

    private suspend fun handleNewMessage(messageDto: IncomingWebSocketDto.NewMessageDto) {
        val chatExists = database.chatDao.getChatById(messageDto.chatId) != null
        if (!chatExists) {
            chatRepository.fetchChatById(messageDto.chatId)
        }

        val entity = messageDto.toEntity()
        database.chatMessageDao.upsertMessage(entity)
    }

    private suspend fun deleteMessage(messageDto: IncomingWebSocketDto.MessageDeletedDto) {
        database.chatMessageDao.deleteMessageById(messageDto.messageId)
    }

    private suspend fun refreshChat(messageDto: IncomingWebSocketDto.ChatParticipantsChangedDto) {
        chatRepository.fetchChatById(messageDto.chatId)
    }


}