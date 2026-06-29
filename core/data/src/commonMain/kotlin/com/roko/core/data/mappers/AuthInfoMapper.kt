package com.roko.core.data.mappers

import com.roko.core.data.dto.AuthInfoSerializable
import com.roko.core.data.dto.UserSerializable
import com.roko.core.domain.auth.AuthInfo
import com.roko.core.domain.auth.User

fun AuthInfoSerializable.toDomain() = AuthInfo (
    accessToken = accessToken,
    refreshToken = refreshToken,
    user = user.toDomain()
)
 

fun UserSerializable.toDomain() = User(
    id = id,
    email = email,
    username = username,
    hasVerifiedEmail = hasVerifiedEmail,
    profilePictureUrl = profilePictureUrl
)

fun AuthInfo.toSerializable() = AuthInfoSerializable (
    accessToken = accessToken,
    refreshToken = refreshToken,
    user = user.toSerializable()
)


fun User.toSerializable() = UserSerializable(
    id = id,
    email = email,
    username = username,
    hasVerifiedEmail = hasVerifiedEmail,
    profilePictureUrl = profilePictureUrl
)