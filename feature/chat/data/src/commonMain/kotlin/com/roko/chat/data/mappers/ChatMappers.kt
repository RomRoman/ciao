package com.roko.chat.data.mappers

import com.roko.chat.data.dto.ChatDto
import com.roko.chat.database.entities.ChatEntity
import com.roko.chat.database.entities.ChatInfoEntity
import com.roko.chat.database.entities.ChatWithParticipants
import com.roko.chat.domain.models.Chat
import com.roko.chat.domain.models.ChatInfo
import com.roko.chat.domain.models.ChatMessage
import com.roko.chat.domain.models.ChatMessageDeliveryStatus
import com.roko.chat.domain.models.ChatParticipant
import com.roko.chat.domain.models.MessageWithSender
import kotlin.time.Instant

typealias DataMessageWithSender = com.roko.chat.database.entities.MessageWithSender
typealias DomainMessageWithSender = MessageWithSender

fun ChatDto.toDomain() = Chat(
    id = id,
    participants = participants.map { it.toDomain() },
    lastActiveAt = Instant.parse(lastActivityAt),
    lastMessage = lastMessage?.toDomain()
)

fun ChatEntity.toDomain(
    participants: List<ChatParticipant>,
    lastMessage: ChatMessage? = null
) = Chat(
    id = chatId,
    participants = participants,
    lastActiveAt = Instant.fromEpochMilliseconds(lastActivityAt),
    lastMessage = lastMessage
)

fun ChatWithParticipants.toDomain() = Chat(
    id = chat.chatId,
    participants = participants.map { it.toDomain() },
    lastActiveAt = Instant.fromEpochMilliseconds(chat.lastActivityAt),
    lastMessage = lastMessage?.toDomain()
)

fun Chat.toEntity() = ChatEntity(
    chatId = id,
    lastActivityAt = lastActiveAt.toEpochMilliseconds()
)

fun DataMessageWithSender.toDomain() = DomainMessageWithSender(
    message = message.toDomain(),
    sender = sender.toDomain(),
    deliveryStatus = ChatMessageDeliveryStatus.valueOf(message.deliveryStatus)
)

fun ChatInfoEntity.toDomain() = ChatInfo(
    chat = chat.toDomain(
        participants = this.participants.map { it.toDomain() },
    ),
    messages = messagesWithSenders.map { it.toDomain() }
)