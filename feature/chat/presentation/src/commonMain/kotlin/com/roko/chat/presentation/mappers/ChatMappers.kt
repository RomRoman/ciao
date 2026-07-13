package com.roko.chat.presentation.mappers

import com.roko.chat.domain.models.Chat
import com.roko.chat.presentation.models.ChatUi

fun Chat.toUi(localParticipantId: String) = ChatUi(
    id = id,
    localParticipant = participants.first { it.userId == localParticipantId }.toUi(),
    otherParticipants = participants.filterNot { it.userId == localParticipantId }.map { it.toUi() },
    lastMessage = lastMessage,
    lastMessageSenderUsername = participants
        .find { it.userId == lastMessage?.senderId }
        ?.username
)