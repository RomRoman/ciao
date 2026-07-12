package com.roko.chat.domain.models

import kotlin.time.Instant

data class Chat(
    val id: String,
    val participants: List<ChatParticipant>,
    val lastActiveAt: Instant,
    val lastMessage: ChatMessage?
)
