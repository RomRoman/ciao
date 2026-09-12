package com.roko.chat.domain.message

import com.roko.chat.domain.models.ChatMessageDeliveryStatus
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.EmptyResult

interface MessageRepository {
    suspend fun updateMessageDeliveryStatus(
        messageId: String,
        status: ChatMessageDeliveryStatus
    ): EmptyResult<DataError.Local>
}