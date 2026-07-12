package com.roko.chat.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ChatDto(
    val id: String,
    val participants: List<ChatParticipantDto>,
    val lastActiveAt: String,
    val lastMessage: ChatMessageDto?
)
