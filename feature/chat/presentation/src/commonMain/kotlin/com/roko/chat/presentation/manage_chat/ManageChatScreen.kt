package com.roko.chat.presentation.manage_chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ciao.feature.chat.presentation.generated.resources.Res
import ciao.feature.chat.presentation.generated.resources.chat_members
import ciao.feature.chat.presentation.generated.resources.save
import com.roko.chat.presentation.components.manage_chat.ManageChatScreen
import com.roko.core.presentation.util.ObserveAsEvents
import com.roko.designsystem.components.dialogs.CiaoAdaptiveDialogSheetLayout
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ManageChatRoot(
    chatId: String?,
    onMembersAdded: () -> Unit,
    onDismiss: () -> Unit,
    viewModel: ManageChatViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val queryTextFieldState = viewModel.queryTextFieldState

    LaunchedEffect(chatId) {
        viewModel.onAction(ManageChatAction.ChatParticipants.OnSelectChat(chatId))
    }

    ObserveAsEvents(viewModel.events) { event ->
        when(event) {
            ManageChatEvent.OnMembersAdded -> onMembersAdded()
        }
    }

    CiaoAdaptiveDialogSheetLayout(
        onDismiss = onDismiss
    ) {
        ManageChatScreen(
            headerText = stringResource(Res.string.chat_members),
            primaryButtonText = stringResource(Res.string.save),
            queryTextFieldState = queryTextFieldState,
            state = state,
            onAction = { action ->
                when(action) {
                    ManageChatAction.OnDismissDialog -> onDismiss()
                    else -> Unit
                }
                viewModel.onAction(action)
            }
        )
    }
}