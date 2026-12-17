package com.roko.chat.presentation.chat_list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ciao.feature.chat.presentation.generated.resources.Res
import ciao.feature.chat.presentation.generated.resources.cancel
import ciao.feature.chat.presentation.generated.resources.create_chat
import ciao.feature.chat.presentation.generated.resources.logout
import ciao.feature.chat.presentation.generated.resources.logout_dialog_description
import ciao.feature.chat.presentation.generated.resources.logout_dialog_title
import ciao.feature.chat.presentation.generated.resources.no_chats
import ciao.feature.chat.presentation.generated.resources.no_chats_subtitle
import com.roko.chat.presentation.chat_list.components.ChatListHeader
import com.roko.chat.presentation.chat_list.components.ChatListItemUi
import com.roko.chat.presentation.components.EmptyListSection
import com.roko.core.presentation.permissions.Permission
import com.roko.core.presentation.permissions.rememberPermissionController
import com.roko.core.presentation.util.ObserveAsEvents
import com.roko.designsystem.components.brand.CiaoHorizontalDivider
import com.roko.designsystem.components.buttons.CiaoFloatingActionButton
import com.roko.designsystem.components.dialogs.DestructiveConfirmationDialog
import com.roko.designsystem.theme.CiaoTheme
import com.roko.designsystem.theme.extended
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ChatListRoot(
    selectedChatId: String?,
    onChatClick: (String?) -> Unit,
    onSuccessfulLogout: () -> Unit,
    onCreateChatClick: () -> Unit,
    onProfileSettingsClick: () -> Unit,
    viewModel: ChatListViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(selectedChatId) {
        viewModel.onAction(ChatListAction.OnChatSelected(selectedChatId))
    }

    val scope = rememberCoroutineScope()
    ObserveAsEvents(viewModel.events) { event ->
        when(event) {
            is ChatListEvent.OnLogoutError -> {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = event.error.asStringAsync()
                    )
                }
            }
            ChatListEvent.OnLogoutSuccess -> onSuccessfulLogout()
        }
    }

    ChatListScreen(
        state = state,
        onAction = { action ->
            when(action) {
                is ChatListAction.OnChatSelected -> onChatClick(action.chatId)
                ChatListAction.OnConfirmLogout -> onSuccessfulLogout()
                ChatListAction.OnCreateChatClick -> onCreateChatClick()
                ChatListAction.OnProfileSettingsClick -> onProfileSettingsClick()
                else -> Unit
            }
            viewModel.onAction(action)
        },
        snackbarHostState
    )
}

@Composable
fun ChatListScreen(
    state: ChatListState,
    onAction: (ChatListAction) -> Unit,
    snackbarHostState: SnackbarHostState
) {

    val permissionController = rememberPermissionController()
    LaunchedEffect(true) {
        permissionController.requestPermission(Permission.NOTIFICATIONS)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.extended.surfaceLower,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            CiaoFloatingActionButton(
                onClick = {
                    onAction(ChatListAction.OnCreateChatClick)
                },
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(Res.string.create_chat)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ChatListHeader(
                localParticipant = state.localParticipant,
                isUserMenuOpen = state.isUserMenuOpen,
                onUserAvatarClick = {
                    onAction(ChatListAction.OnUserAvatarClick)
                },
                onLogoutClick = {
                    onAction(ChatListAction.OnLogoutClick)
                },
                onDismissMenu = {
                    onAction(ChatListAction.OnDismissUserMenu)
                },
                onProfileSettingsClick = {
                    onAction(ChatListAction.OnProfileSettingsClick)
                }
            )
            when {
                state.isLoading -> {
                    CircularProgressIndicator()
                }
                state.chats.isEmpty() -> {
                    EmptyListSection(
                        title = stringResource(Res.string.no_chats),
                        description = stringResource(Res.string.no_chats_subtitle),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(
                                horizontal = 8.dp
                            )
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        items(
                            items = state.chats,
                            key = { it.id }
                        ) { chatUi ->
                            ChatListItemUi(
                                chat = chatUi,
                                isSelected = state.selectedChatId == chatUi.id,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onAction(ChatListAction.OnChatSelected(chatUi.id))
                                    }
                            )
                            CiaoHorizontalDivider()
                        }
                    }
                }
            }
        }
    }
    if (state.showLogoutConfirmation) {
        DestructiveConfirmationDialog(
            title = stringResource(Res.string.logout_dialog_title),
            description = stringResource(Res.string.logout_dialog_description),
            confirmationButtonText = stringResource(Res.string.logout),
            cancelButtonText = stringResource(Res.string.cancel),
            onDismiss = {
                onAction(ChatListAction.OnDismissLogoutDialog)
            },
            onCancelClick = {
                onAction(ChatListAction.OnDismissLogoutDialog)
            },
            onConfirmClick = {
                onAction(ChatListAction.OnLogoutClick)
            },
        )
    }
}

@Preview
@Composable
private fun Preview() {
    CiaoTheme {
        ChatListScreen(
            state = ChatListState(),
            onAction = {},
            snackbarHostState = remember { SnackbarHostState() }
        )
    }
}