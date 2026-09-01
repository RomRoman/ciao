package com.roko.chat.data.mappers

import com.roko.chat.data.dto.ChatDto
import com.roko.chat.database.entities.ChatEntity
import com.roko.chat.database.entities.ChatWithParticipants
import com.roko.chat.domain.models.Chat
import kotlin.time.Instant

fun ChatDto.toDomain() = Chat(
    id = id,
    participants = participants.map { it.toDomain() },
    lastActiveAt = Instant.parse(lastActiveAt),
    lastMessage = lastMessage?.toDomain()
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