package com.roko.chat.domain.prticipant

import com.roko.chat.domain.models.ChatParticipant
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.Result

interface ChatParticipantRepository {
    suspend fun fetchLocalParticipant(): Result<ChatParticipant, DataError>
}