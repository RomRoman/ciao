package com.roko.chat.domain.prticipant

import com.roko.chat.domain.models.ChatParticipant
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.Result

interface ChatParticipantService {
    suspend fun searchParticipant(
        query: String
    ): Result<ChatParticipant, DataError.Remote>

    suspend fun getLocalParticipant(): Result<ChatParticipant, DataError.Remote>

}