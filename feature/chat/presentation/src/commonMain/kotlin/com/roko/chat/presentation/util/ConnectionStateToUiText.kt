package com.roko.chat.presentation.util

import ciao.feature.chat.presentation.generated.resources.Res
import ciao.feature.chat.presentation.generated.resources.network_error
import ciao.feature.chat.presentation.generated.resources.offline
import ciao.feature.chat.presentation.generated.resources.online
import ciao.feature.chat.presentation.generated.resources.reconnecting
import ciao.feature.chat.presentation.generated.resources.unknown_error
import com.roko.chat.domain.models.ConnectionState
import com.roko.core.presentation.util.UiText

fun ConnectionState.toUiText() = UiText.Resource(
    id = when(this) {
        ConnectionState.DISCONNECTED -> Res.string.offline
        ConnectionState.CONNECTED -> Res.string.reconnecting
        ConnectionState.CONNECTING -> Res.string.online
        ConnectionState.ERROR_NETWORK -> Res.string.network_error
        ConnectionState.ERROR_UNKNOWN -> Res.string.unknown_error
    }
)
 
 
 