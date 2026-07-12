package com.roko.chat.data.mappers

import com.roko.chat.data.dto.ChatMessageDto
import com.roko.chat.domain.models.ChatMessage
import kotlin.time.Instant

fun ChatMessageDto.toDomain() = ChatMessage(
    id = id,
    chatId = chatId,
    content = content,
    createdAt = Instant.parse(createdAt),
    senderId = senderId
)