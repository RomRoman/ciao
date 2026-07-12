package com.roko.chat.data.mappers

import com.roko.chat.data.dto.ChatParticipantDto
import com.roko.chat.domain.models.ChatParticipant

fun ChatParticipantDto.toDomain() = ChatParticipant(
    userId = userId,
    username = username,
    profilePictureUrl = profilePictureUrl
)