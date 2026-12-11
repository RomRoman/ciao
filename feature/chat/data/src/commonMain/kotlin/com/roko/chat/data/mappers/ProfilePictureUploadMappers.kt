package com.roko.chat.data.mappers

import com.roko.chat.data.dto.response.ProfilePictureUploadUrlsResponse
import com.roko.chat.domain.models.ProfilePictureUploadUrls

fun ProfilePictureUploadUrlsResponse.toDomain() = ProfilePictureUploadUrls(
    uploadUrl = uploadUrl,
    publicUrl = publicUrl,
    headers = headers
)
 
 
 