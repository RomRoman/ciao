package com.roko.chat.presentation.manage_chat

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

class ManageChatViewModel: ViewModel() {

    private val _state = MutableStateFlow(ManageChatState())
    val state = _state.asStateFlow()

    private val eventsChannel = Channel<ManageChatEvent>()
    val events = eventsChannel.receiveAsFlow()

    val queryTextFieldState = TextFieldState()

    fun onAction(action: ManageChatAction) {
        when(action) {
            ManageChatAction.OnPrimaryActionClick -> TODO()
            else -> Unit
        }
    }
}