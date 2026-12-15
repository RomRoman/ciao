package com.roko.chat.data.notifications

import com.roko.chat.data.dto.request.RegisterDeviceTokenRequest
import com.roko.chat.domain.notifications.DeviceTokenService
import com.roko.core.data.networking.delete
import com.roko.core.data.networking.post
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.EmptyResult
import io.ktor.client.HttpClient

class KtorDeviceTokenService(
    private val httpClient: HttpClient
): DeviceTokenService {

    override suspend fun registerToken(
        token: String,
        platform: String
    ): EmptyResult<DataError.Remote> {
        return httpClient.post(
            route = "/notifiction/register",
            body = RegisterDeviceTokenRequest(token, platform)
        )
    }

    override suspend fun unregisterToken(token: String): EmptyResult<DataError.Remote> {
        return httpClient.delete(
            route = "/notifiction/$token"
        )
    }
}