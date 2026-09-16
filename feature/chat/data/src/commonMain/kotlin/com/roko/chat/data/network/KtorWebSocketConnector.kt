@file:OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)

package com.roko.chat.data.network

import com.roko.chat.data.dto.websocket.WebSocketMessageDto
import com.roko.chat.data.lifecycle.AppLifecycleObserver
import com.roko.chat.domain.models.ConnectionState
import com.roko.core.data.networking.UrlConstants
import com.roko.core.domain.auth.SessionStorage
import com.roko.core.domain.logging.CiaoLogger
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.EmptyResult
import com.roko.core.domain.util.Result
import com.roko.feature.chat.data.BuildKonfig
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.client.request.header
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.close
import io.ktor.websocket.readText
import io.ktor.websocket.send
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.seconds

class KtorWebSocketConnector(
    private val httpClient: HttpClient,
    private val applicationScope: CoroutineScope,
    private val sessionStorage: SessionStorage,
    private val json: Json,
    private val connectionErrorHandler: ConnectionErrorHandler,
    private val connectionRetryHandler: ConnectionRetryHandler,
    private val appLifecycleObserver: AppLifecycleObserver,
    private val connectivityObserver: ConnectivityObserver,
    private val logger: CiaoLogger
) {
    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState = _connectionState.asStateFlow()

    private var currentSession: WebSocketSession? = null

    private val isConnected = connectivityObserver
        .isConnected
        .debounce(0.5.seconds)
        .stateIn(
            applicationScope,
            SharingStarted.WhileSubscribed(5_000L),
            false
        )

    private val isInForeground = appLifecycleObserver
        .isInForeground
        .onEach { isInForeground ->
            if (isInForeground) {
                connectionRetryHandler.resetDelay()
            }
        }
        .stateIn(
            applicationScope,
            SharingStarted.WhileSubscribed(5_000L),
            false
        )

    val messages = combine(
        sessionStorage.observeAuthInfo(),
        isConnected,
        isInForeground
    ) { authInfo, isConnected, isInForeground ->
        when {
            authInfo == null -> {
                logger.info("No authentication details. Clearing session and disconnecting...")
                closeSession(ConnectionState.DISCONNECTED)
                connectionRetryHandler.resetDelay()
                null
            }
            !isInForeground -> {
                logger.info("App in background, disconnecting socket proactively...")
                closeSession(ConnectionState.DISCONNECTED)
                connectionRetryHandler.resetDelay()
                null
            }
            !isConnected -> {
                logger.info("Device is disconnected, closing websocket connection.")
                closeSession(ConnectionState.ERROR_NETWORK)
                connectionRetryHandler.resetDelay()
                null
            }
            else -> {
                logger.info("App is in foreground and connected. Establishing connection...")
                if(_connectionState.value !in listOf(
                        ConnectionState.CONNECTING,
                        ConnectionState.CONNECTED)
                ) {
                    _connectionState.value = ConnectionState.CONNECTING
                }
                authInfo
            }
        }
    }.flatMapLatest { authInfo ->
        if (authInfo == null) {
            emptyFlow()
        } else {
            createWebSocketFlow(authInfo.accessToken)
                // Catch block to transform exceptions for platform compatibility
                .catch { e ->
                    logger.error("Exception in WebSocket", e)

                    closeSession(ConnectionState.ERROR_NETWORK)
                    val transformedException = connectionErrorHandler.transformException(e)
                    throw transformedException
                }
                .retryWhen { cause, attempt ->
                    logger.info("Connection failed on attempt: $attempt")
                    val shouldRetry = connectionRetryHandler.shouldRetry(cause, attempt)
                    if (shouldRetry) {
                        _connectionState.value = ConnectionState.CONNECTING
                        connectionRetryHandler.applyRetryDelay(attempt)
                    }

                    shouldRetry
                }
                // Catch block for non-retriable errors
                .catch { e ->
                    logger.error("Unhandled websocket error", e)
                    closeSession(
                        withState = connectionErrorHandler.getConnectionStateForError(e)
                    )
                }
        }
    }

    suspend fun sendMessage(message: String): EmptyResult<DataError.Connection> {
        val connectionState = connectionState.value

        if (currentSession == null || connectionState != ConnectionState.CONNECTED) {
            return Result.Failure(DataError.Connection.NOT_CONNECTED)
        }

        return try {
            currentSession?.send(message)
            Result.Success(Unit)
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            logger.error("Unable to send message", e)
            Result.Failure(DataError.Connection.MESSAGE_SEND_FAILED)
        }


    }

    private fun createWebSocketFlow(accessToken: String): Flow<WebSocketMessageDto> = callbackFlow {
        _connectionState.value = ConnectionState.CONNECTING

        currentSession = httpClient.webSocketSession(
            urlString = "${UrlConstants.BASE_URL_WS}/chat"
        ) {
            header("Authorization", "Bearer $accessToken")
            header("X-API-Key", BuildKonfig.API_KEY)
        }

        currentSession?.let { session ->
            _connectionState.value = ConnectionState.CONNECTED

            session
                .incoming
                .consumeAsFlow()
                .buffer(
                    capacity = 100
                )
                .collect { frame ->
                    when(frame) {
                        is Frame.Text -> {
                            val text = frame.readText()
                            logger.info("Received raw text frame: $text")

                            val messageDto = json.decodeFromString<WebSocketMessageDto>(text)
                            send(messageDto)
                        }
                        is Frame.Ping -> {
                            logger.debug("Received ping from server. Sending pong...")
                            session.send(Frame.Pong(frame.data))
                        }
                        else -> Unit
                    }
                }
        } ?: throw Exception("Failed to establish WebSocket connection")

        awaitClose {
            applicationScope.launch {
                withContext(NonCancellable) {
                    logger.info("Disconnecting from WebSocket session...")
                    closeSession(ConnectionState.DISCONNECTED)
                }
            }
        }

    }

    private suspend fun closeSession(withState: ConnectionState) {
        _connectionState.value = withState
        currentSession?.close()
        currentSession = null
    }

}