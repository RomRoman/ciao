package com.roko.ciao



sealed interface MainEvent {
    data object OnSessionExpired: MainEvent
}