package com.roko.chat.domain.message

import com.roko.chat.domain.models.ChatMessage
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.EmptyResult
import com.roko.core.domain.util.Result

interface ChatMessageService {

    suspend fun fetchMessages(
        chatId: String,
        before: String? = null
    ): Result<List<ChatMessage>, DataError.Remote>

    suspend fun deleteMessage(messageId: String): EmptyResult<DataError.Remote>
}