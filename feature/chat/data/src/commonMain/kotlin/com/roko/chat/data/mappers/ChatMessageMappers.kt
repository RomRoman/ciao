package com.roko.chat.data.mappers

import com.roko.chat.data.dto.ChatMessageDto
import com.roko.chat.database.entities.ChatMessageEntity
import com.roko.chat.database.view.LastMessageView
import com.roko.chat.domain.models.ChatMessage
import com.roko.chat.domain.models.ChatMessageDeliveryStatus
import kotlin.time.Instant

fun ChatMessageDto.toDomain() = ChatMessage(
    id = id,
    chatId = chatId,
    content = content,
    createdAt = Instant.parse(createdAt),
    senderId = senderId,
    deliveryStatus = ChatMessageDeliveryStatus.SENT
)

fun ChatMessageEntity.toDomain() = ChatMessage(
    id = messageId,
    chatId = chatId,
    content = content,
    createdAt = Instant.fromEpochMilliseconds(timestamp),
    senderId = senderId,
    deliveryStatus = ChatMessageDeliveryStatus.SENT
)

fun LastMessageView.toDomain() = ChatMessage(
    id = messageId,
    chatId = chatId,
    content = content,
    createdAt = Instant.fromEpochMilliseconds(timestamp),
    senderId = senderId,
    deliveryStatus = ChatMessageDeliveryStatus.valueOf(deliveryStatus)
)

fun ChatMessage.toEntity() = ChatMessageEntity(
    messageId = id,
    chatId = chatId,
    senderId = senderId,
    content = content,
    timestamp = createdAt.toEpochMilliseconds(),
    deliveryStatus = deliveryStatus.name
)

fun ChatMessage.toLastMessageView() = LastMessageView(
    messageId = id,
    chatId = chatId,
    senderId = senderId,
    content = content,
    timestamp = createdAt.toEpochMilliseconds(),
    deliveryStatus = deliveryStatus.name
)