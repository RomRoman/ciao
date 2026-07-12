package com.roko.chat.data.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class CreateChatRequest(
    val otherParticipantsIds: List<String>
)
