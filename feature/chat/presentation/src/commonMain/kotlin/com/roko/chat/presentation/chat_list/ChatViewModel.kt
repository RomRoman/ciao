package com.roko.chat.presentation.chat_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roko.core.domain.auth.SessionStorage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ChatViewModel(
    private val sessionStorage: SessionStorage
): ViewModel() {

    init {
        viewModelScope.launch {
            delay(5_000)
            sessionStorage.set(null)
        }
    }

}