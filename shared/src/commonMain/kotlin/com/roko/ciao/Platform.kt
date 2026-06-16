package com.roko.ciao

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform