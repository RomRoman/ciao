package com.roko.chat.presentation.create_chat

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.roko.designsystem.theme.CiaoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CreateChatRoot(
    viewModel: CreateChatViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    CreateChatScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
fun CreateChatScreen(
    state: CreateChatState,
    onAction: (CreateChatAction) -> Unit,
) {

    Column(
        modifier = Modifier
    ) {

    }

}

@Preview
@Composable
private fun Preview() {
    CiaoTheme {
        CreateChatScreen(
            state = CreateChatState(),
            onAction = {}
        )
    }
}