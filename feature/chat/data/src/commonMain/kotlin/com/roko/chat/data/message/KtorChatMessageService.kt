package com.roko.chat.data.message

import com.roko.chat.data.dto.ChatMessageDto
import com.roko.chat.data.mappers.toDomain
import com.roko.chat.domain.message.ChatMessageService
import com.roko.chat.domain.models.ChatMessage
import com.roko.core.data.networking.delete
import com.roko.core.data.networking.get
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.EmptyResult
import com.roko.core.domain.util.Result
import com.roko.core.domain.util.asEmptyResult
import com.roko.core.domain.util.map
import io.ktor.client.HttpClient

class KtorChatMessageService(
    private val httpClient: HttpClient
): ChatMessageService {

    override suspend fun fetchMessages(
        chatId: String,
        before: String?
    ): Result<List<ChatMessage>, DataError.Remote> {
        return httpClient.get<List<ChatMessageDto>>(
            route = "/chat/$chatId/messages",
            queryParams = buildMap {
                this["pageSize"] = ChatMessageConstants.PAGE_SIZE
                if (before != null) {
                    this["before"] = before
                }
            }
        ).map { messagesDto -> messagesDto.map { it.toDomain() } }
    }

    override suspend fun deleteMessage(messageId: String): EmptyResult<DataError.Remote> {
        return httpClient.delete<Unit>(
            route = "/messages/$messageId"
        ).asEmptyResult()
    }
}