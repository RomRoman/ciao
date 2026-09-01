package com.roko.chat.domain.chat

import com.roko.chat.domain.models.Chat
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.Result
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun getChats(): Flow<List<Chat>>
    suspend fun fetchChats(): Result<List<Chat>, DataError.Remote>
}