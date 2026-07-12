package com.roko.chat.domain.chat

import com.roko.chat.domain.models.ChatParticipant
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.Result

interface ChatParticipantService {
    suspend fun searchParticipant(
        query: String
    ): Result<ChatParticipant, DataError.Remote>
    
}