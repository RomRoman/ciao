package com.roko.chat.data.mappers

import com.roko.chat.data.dto.ChatMessageDto
import com.roko.chat.data.dto.websocket.IncomingWebSocketDto
import com.roko.chat.data.dto.websocket.OutgoingWebSocketDto
import com.roko.chat.database.entities.ChatMessageEntity
import com.roko.chat.database.view.LastMessageView
import com.roko.chat.domain.models.ChatMessage
import com.roko.chat.domain.models.ChatMessageDeliveryStatus
import com.roko.chat.domain.models.OutgoingNewMessage
import kotlin.time.Clock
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
    deliveryStatus = ChatMessageDeliveryStatus.valueOf(deliveryStatus)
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

fun ChatMessage.toNewMessage() = OutgoingWebSocketDto.NewMessage(
    messageId = id,
    chatId = chatId,
    content = content,
)

fun IncomingWebSocketDto.NewMessageDto.toEntity() = ChatMessageEntity(
    messageId = id,
    chatId = chatId,
    senderId = senderId,
    content = content,
    timestamp = Instant.parse(createdAt).toEpochMilliseconds(),
    deliveryStatus = ChatMessageDeliveryStatus.SENT.name
)

fun OutgoingNewMessage.toWebSocketDto(): OutgoingWebSocketDto.NewMessage {
    return OutgoingWebSocketDto.NewMessage(
        chatId = chatId,
        messageId = messageId,
        content = content
    )
}

fun OutgoingWebSocketDto.NewMessage.toEntity(
    senderId: String,
    deliveryStatus: ChatMessageDeliveryStatus
): ChatMessageEntity {
    return ChatMessageEntity(
        messageId = messageId,
        chatId = chatId,
        content = content,
        senderId = senderId,
        deliveryStatus = deliveryStatus.name,
        timestamp = Clock.System.now().toEpochMilliseconds()
    )
}