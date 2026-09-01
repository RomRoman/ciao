package com.roko.chat.presentation.mappers

import com.roko.chat.domain.models.ChatParticipant
import com.roko.core.domain.auth.User
import com.roko.designsystem.components.avatar.ChatParticipantUi
 
fun ChatParticipant.toUi() = ChatParticipantUi(
    id = userId,
    username = username,
    initials = initials,
    imageUrl = profilePictureUrl
)

fun User.toUi() = ChatParticipantUi(
    id = id,
    username = username,
    initials = username.take(2).uppercase(),
    imageUrl = profilePictureUrl
)