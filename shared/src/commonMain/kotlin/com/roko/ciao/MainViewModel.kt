package com.roko.ciao

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roko.chat.domain.notifications.DeviceTokenService
import com.roko.chat.domain.notifications.PushNotificationService
import com.roko.core.data.util.PlatformUtils
import com.roko.core.domain.auth.SessionStorage
import com.roko.core.domain.util.onFailure
import com.roko.core.domain.util.onSuccess
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
    private val sessionStorage: SessionStorage,
    private val pushNotificationService: PushNotificationService,
    private val deviceTokenService: DeviceTokenService
): ViewModel() {

    private var previousRefreshToken: String? = null
    private var previousDeviceToken: String? = null
    private var currentDeviceToken: String? = null
    private var hasLoadedInitialData: Boolean = false

    private val eventsChannel = Channel<MainEvent>()
    val events = eventsChannel.receiveAsFlow()

    private val _state = MutableStateFlow(MainState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                observeSession()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = MainState()
        )

    init {
        viewModelScope.launch {
            val authInfo = sessionStorage.observeAuthInfo().firstOrNull()
            _state.update { it.copy(
                isCheckingAuth = false,
                isLoggedIn = authInfo != null
            ) }
        }
    }

    private fun observeSession() {
        sessionStorage
            .observeAuthInfo()
            .onEach { authInfo ->
                val currentRefreshToken = authInfo?.refreshToken
                val isSessionExpired = previousRefreshToken != null
                        && currentRefreshToken == null

                if (isSessionExpired) {
//                    sessionStorage.set(null)
                    _state.update { it.copy(
                        isLoggedIn = false
                    ) }
                    currentDeviceToken?.let {
                        deviceTokenService.unregisterToken(it)
                    }
                    eventsChannel.send(MainEvent.OnSessionExpired)
                }
                previousRefreshToken = currentRefreshToken
            }
            .combine(pushNotificationService.observeDeviceToken()
            ) { authInfo, deviceToken ->
                currentDeviceToken = deviceToken
                if (authInfo != null && deviceToken != null && deviceToken != previousDeviceToken) {
                    deviceTokenService
                        .registerToken(
                            token = deviceToken,
                            platform = PlatformUtils.getOSName()
                        )
                }
            }
            .launchIn(viewModelScope)
    }

}