package com.roko.chat.presentation.mappers

import com.roko.chat.domain.models.ChatParticipant
import com.roko.designsystem.components.avatar.ChatParticipantUi
 
fun ChatParticipant.toUi() = ChatParticipantUi(
    id = userId,
    username = username,
    initials = initials,
    imageUrl = profilePictureUrl
)