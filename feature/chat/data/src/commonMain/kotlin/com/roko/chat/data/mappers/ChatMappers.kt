package com.roko.chat.data.mappers

import com.roko.chat.data.dto.ChatDto
import com.roko.chat.domain.models.Chat
import kotlin.time.Instant

fun ChatDto.toDomain() = Chat(
    id = id,
    participants = participants.map { it.toDomain() },
    lastActiveAt = Instant.parse(lastActiveAt),
    lastMessage = lastMessage?.toDomain()
)