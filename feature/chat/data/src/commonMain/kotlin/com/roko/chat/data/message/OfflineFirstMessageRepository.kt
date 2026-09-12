package com.roko.chat.data.message

import com.roko.chat.database.CiaoChatDatabase
import com.roko.chat.domain.message.MessageRepository
import com.roko.chat.domain.models.ChatMessageDeliveryStatus
import com.roko.core.data.database.safeDatabaseUpdate
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.EmptyResult
import com.roko.core.domain.util.asEmptyResult
import kotlin.time.Clock


class OfflineFirstMessageRepository (
    private val database: CiaoChatDatabase
): MessageRepository {

    override suspend fun updateMessageDeliveryStatus(
        messageId: String,
        status: ChatMessageDeliveryStatus
    ): EmptyResult<DataError.Local> {
        return safeDatabaseUpdate<Unit> {
            database.chatMessageDao.updateDeliveryStatus(
                messageId = messageId,
                status = status.name,
                timestamp = Clock.System.now().toEpochMilliseconds()
            )
        }.asEmptyResult()
    }
}