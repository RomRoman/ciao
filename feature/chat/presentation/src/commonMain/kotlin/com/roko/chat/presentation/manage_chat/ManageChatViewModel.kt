@file:OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)

package com.roko.chat.presentation.manage_chat

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ciao.feature.chat.presentation.generated.resources.Res
import ciao.feature.chat.presentation.generated.resources.error_participant_not_found
import com.roko.chat.domain.prticipant.ChatParticipantService
import com.roko.chat.domain.chat.ChatRepository
import com.roko.chat.presentation.mappers.toUi
import com.roko.core.domain.util.DataError
import com.roko.core.domain.util.onFailure
import com.roko.core.domain.util.onSuccess
import com.roko.core.presentation.util.UiText
import com.roko.core.presentation.util.toUiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

class ManageChatViewModel(
    private val chatRepository: ChatRepository,
    private val chatParticipantService: ChatParticipantService
): ViewModel() {

    private var hasLoadedInitialData = false
    private val _chatId = MutableStateFlow<String?>(null)
    private val _state = MutableStateFlow(ManageChatState())
    val state = _chatId
        .flatMapLatest { id ->
            if (id != null) {
                chatRepository.getActiveParticipantsByChatId(id)
            } else emptyFlow()
        }
        .combine(_state) { activeParticipants, currentState ->
            currentState.copy(
                existingChatParticipants = activeParticipants.map { it.toUi() }
            )
        }
        .onStart {
            if (!hasLoadedInitialData) {
                searchFlow.launchIn(viewModelScope)
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ManageChatState()
        )

    private val eventsChannel = Channel<ManageChatEvent>()
    val events = eventsChannel.receiveAsFlow()

    private val searchFlow = snapshotFlow { queryTextFieldState.text.toString() }
        .debounce(0.5.seconds)
        .onEach { query ->
            performSearch(query)
        }

    val queryTextFieldState = TextFieldState()

    fun onAction(action: ManageChatAction) {
        when(action) {
            ManageChatAction.OnAddClick -> addParticipant()
            ManageChatAction.OnPrimaryActionClick -> addParticipantsToChat()
            is ManageChatAction.ChatParticipants.OnSelectChat -> {
                _chatId.update { action.chatId }
            }
            else -> Unit
        }
    }

    private fun addParticipant() {
        state.value.currentSearchResult?.let { participantFromSearch ->
            val isAlreadySelected = state.value.selectedChatParticipants.any {
                it.id == participantFromSearch.id
            }
            val isAlreadyInChat = state.value.existingChatParticipants.any {
                it.id == participantFromSearch.id
            }
            val updatedParticipants = if (isAlreadyInChat || isAlreadySelected) {
                state.value.selectedChatParticipants
            } else state.value.selectedChatParticipants + participantFromSearch

            queryTextFieldState.clearText()
            _state.update { it.copy(
                selectedChatParticipants = updatedParticipants,
                canAddParticipant = false,
                currentSearchResult = null
            ) }
        }
    }

    private fun addParticipantsToChat() {
        if (state.value.selectedChatParticipants.isEmpty()) return

        val chatId = _chatId.value ?: return

        val selectedParticipants = state.value.selectedChatParticipants
        val selectedUserIds = selectedParticipants.map { it.id }

        viewModelScope.launch {
            chatRepository
                .addParticipantsToChat(
                    chatId = chatId,
                    userIds = selectedUserIds
                )
                .onSuccess {
                    eventsChannel.send(ManageChatEvent.OnMembersAdded)
                }
                .onFailure {  error ->
                    _state.update { it.copy(
                        isSubmitting = false,
                        submitError = error.toUiText()
                    ) }
                }
        }
    }

    private fun performSearch(query: String) {
        if (query.isBlank()) {
            _state.update {
                it.copy(
                    currentSearchResult = null,
                    canAddParticipant = false,
                    searchError = null
                )
            }
            return
        }
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isSearching = true,
                    canAddParticipant = false
                )
            }
            chatParticipantService
                .searchParticipant(query)
                .onSuccess { participant ->
                    _state.update { it.copy(
                        currentSearchResult = participant.toUi(),
                        isSearching = false,
                        canAddParticipant = true,
                        searchError = null
                    ) }
                }
                .onFailure { error ->
                    val errorMessage = when(error) {
                        DataError.Remote.NOT_FOUND -> UiText.Resource(Res.string.error_participant_not_found)
                        else -> error.toUiText()
                    }
                    _state.update { it.copy(
                        currentSearchResult = null,
                        isSearching = false,
                        canAddParticipant = false,
                        searchError = errorMessage
                    ) }
                }
        }
    }
}