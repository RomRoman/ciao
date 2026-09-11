package com.roko.chat.domain.error

import com.roko.core.domain.util.Error


enum class ConnectionError: Error {
    NOT_CONNECTED,
    MESSAGE_SEND_FAILED
}