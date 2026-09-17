package com.roko.chat.presentation.mappers

import com.roko.chat.domain.models.MessageWithSender
import com.roko.chat.presentation.models.MessageUi
import com.roko.chat.presentation.util.DateUtils

fun List<MessageWithSender>.toUiList(localUserId: String): List<MessageUi> {
    return this
        .sortedByDescending { it.message.createdAt }
        .map { it.toUi(localUserId) }
}

fun MessageWithSender.toUi(localUserId: String): MessageUi = when {

    localUserId == this.sender.userId -> MessageUi.LocalUserMessage(
        id = message.id,
        content = message.content,
        deliveryStatus = message.deliveryStatus,
        formattedSentTime = DateUtils.formatMessageTime(instant = message.createdAt),
    )
    else -> MessageUi.OtherUserMessage(
        id = message.id,
        content = message.content,
        formattedSentTime = DateUtils.formatMessageTime(instant = message.createdAt),
        sender = sender.toUi()
    )
}
 
 
 