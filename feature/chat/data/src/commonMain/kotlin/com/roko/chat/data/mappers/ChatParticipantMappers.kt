package com.roko.chat.data.mappers

import com.roko.chat.data.dto.ChatParticipantDto
import com.roko.chat.database.entities.ChatParticipantEntity
import com.roko.chat.domain.models.ChatParticipant
import com.roko.core.domain.auth.User

fun ChatParticipantDto.toDomain() = ChatParticipant(
    userId = userId,
    username = username,
    profilePictureUrl = profilePictureUrl
)

fun ChatParticipantEntity.toDomain() = ChatParticipant (
    userId = userId,
    username = username,
    profilePictureUrl = profilePictureUrl
)

fun ChatParticipant.toEntity() = ChatParticipantEntity(
    userId = userId,
    username = username,
    profilePictureUrl = profilePictureUrl
)