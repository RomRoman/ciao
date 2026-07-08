package com.roko.designsystem.components.avatar

data class ChatParticipantUi(
    val id: String,
    val username: String,
    val initials: String,
    val imagUrl: String? = null
)
