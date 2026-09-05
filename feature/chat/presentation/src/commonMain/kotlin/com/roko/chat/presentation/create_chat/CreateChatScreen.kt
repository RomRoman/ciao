package com.roko.chat.presentation.create_chat

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ciao.feature.chat.presentation.generated.resources.Res
import ciao.feature.chat.presentation.generated.resources.create_chat
import com.roko.chat.domain.models.Chat
import com.roko.chat.presentation.components.manage_chat.ManageChatScreen
import com.roko.chat.presentation.manage_chat.ManageChatAction
import com.roko.chat.presentation.manage_chat.ManageChatState
import com.roko.core.presentation.util.ObserveAsEvents
import com.roko.designsystem.components.dialogs.CiaoAdaptiveDialogSheetLayout
import com.roko.designsystem.theme.CiaoTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CreateChatRoot(
    onChatCreated: (Chat) -> Unit,
    onDismiss: () -> Unit,
    viewModel: CreateChatViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val queryTextFieldState = viewModel.queryTextFieldState

    ObserveAsEvents(viewModel.events) { event ->
        when(event) {
            is CreateChatEvent.OnChatCreated -> onChatCreated(event.chat)
        }
    }

    CiaoAdaptiveDialogSheetLayout(
        onDismiss = onDismiss
    ) {
        ManageChatScreen(
            headerText = stringResource(Res.string.create_chat),
            primaryButtonText = stringResource(Res.string.create_chat),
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

@Preview
@Composable
private fun Preview() {
    CiaoTheme {
        ManageChatScreen(
            headerText = "Create new chat",
            primaryButtonText = "Create Chat",
            queryTextFieldState = rememberTextFieldState(),
            state = ManageChatState(),
            onAction = {}
        )
    }
}