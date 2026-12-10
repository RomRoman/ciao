package com.roko.chat.data.participant

import com.roko.chat.domain.models.ChatParticipant
import com.roko.chat.domain.prticipant.ChatParticipantRepository
import com.roko.chat.domain.prticipant.ChatParticipantService
import com.roko.core.domain.auth.AuthInfo
import com.roko.core.domain.auth.SessionStorage
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.Result
import com.roko.core.domain.util.onSuccess
import kotlinx.coroutines.flow.first


class OfflineFirstChatParticipantRepository(
    private val sessionStorage: SessionStorage,
    private val chatParticipantService: ChatParticipantService
): ChatParticipantRepository {

    override suspend fun fetchLocalParticipant(): Result<ChatParticipant, DataError> {
        return chatParticipantService
            .getLocalParticipant()
            .onSuccess { participant ->
                val currentAuthInfo = sessionStorage.observeAuthInfo().first()
                sessionStorage.set(
                    currentAuthInfo?.copy(
                        user = currentAuthInfo.user.copy(
                            id = participant.userId,
                            username = participant.username,
                            profilePictureUrl = participant.profilePictureUrl
                        )
                    )
                )
            }
    }
}