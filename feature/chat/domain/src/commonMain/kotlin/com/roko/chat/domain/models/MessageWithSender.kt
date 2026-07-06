package com.roko.chat.domain.models

data class MessageWithSender(
    val message: String,
    val sender: ChatParticipant,
    val deliveryStatus: ChatMessageDeliveryStatus?
)
