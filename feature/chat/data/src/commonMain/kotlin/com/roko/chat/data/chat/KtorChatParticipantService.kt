package com.roko.chat.data.chat

import com.roko.chat.data.dto.ChatParticipantDto
import com.roko.chat.data.mappers.toDomain
import com.roko.chat.domain.chat.ChatParticipantService
import com.roko.chat.domain.models.ChatParticipant
import com.roko.core.data.networking.get
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.Result
import com.roko.core.domain.util.map
import io.ktor.client.HttpClient


class KtorChatParticipantService(
    private val httpClient: HttpClient
): ChatParticipantService {

    override suspend fun searchParticipant(query: String): Result<ChatParticipant, DataError.Remote> {
        return httpClient.get<ChatParticipantDto>(
            route = "/participants",
            queryParams = mapOf(
                "query" to query
            )
        ).map { it.toDomain() }
    }
}