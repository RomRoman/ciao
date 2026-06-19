package com.roko.core.data.networking

import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.Result
import io.ktor.client.statement.HttpResponse

actual suspend fun <T> platformSafeCall(
    execute: suspend () -> io.ktor.client.statement.HttpResponse,
    handleResponse: suspend (io.ktor.client.statement.HttpResponse) -> com.roko.core.domain.util.Result<T, com.roko.core.domain.util.DataError.Remote>
): com.roko.core.domain.util.Result<T, com.roko.core.domain.util.DataError.Remote> {
    TODO("Not yet implemented")
}