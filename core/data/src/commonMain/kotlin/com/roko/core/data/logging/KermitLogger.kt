package com.roko.core.data.logging

import co.touchlab.kermit.Logger
import com.roko.core.domain.logging.CiaoLogger

object KermitLogger: CiaoLogger {
    override fun debug(message: String) {
        Logger.d(message)
    }

    override fun info(message: String) {
        Logger.i(message)
    }

    override fun warn(message: String) {
        Logger.w(message)
    }

    override fun error(message: String, throwable: Throwable?) {
        Logger.e(message, throwable)
    }
}