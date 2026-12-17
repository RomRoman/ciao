@file:OptIn(ExperimentalComposeUiApi::class)

package com.roko.chat.presentation.chat_detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ciao.feature.chat.presentation.generated.resources.Res
import ciao.feature.chat.presentation.generated.resources.no_chat_selected
import ciao.feature.chat.presentation.generated.resources.selected_a_chat
import com.roko.chat.domain.models.ChatMessage
import com.roko.chat.domain.models.ChatMessageDeliveryStatus
import com.roko.chat.presentation.chat_detail.components.ChatDetailHeader
import com.roko.chat.presentation.chat_detail.components.DateChip
import com.roko.chat.presentation.chat_detail.components.MessageBannerListener
import com.roko.chat.presentation.chat_detail.components.MessageBox
import com.roko.chat.presentation.chat_detail.components.MessageList
import com.roko.chat.presentation.chat_detail.components.PaginationScrollListener
import com.roko.chat.presentation.components.ChatHeader
import com.roko.chat.presentation.components.EmptyListSection
import com.roko.chat.presentation.models.ChatUi
import com.roko.chat.presentation.models.MessageUi
import com.roko.core.presentation.util.ObserveAsEvents
import com.roko.core.presentation.util.UiText
import com.roko.core.presentation.util.clearFocusOnTap
import com.roko.core.presentation.util.currentDeviceConfiguration
import com.roko.designsystem.components.avatar.ChatParticipantUi
import com.roko.designsystem.theme.CiaoTheme
import com.roko.designsystem.theme.extended
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import kotlin.random.Random
import kotlin.time.Clock

@Composable
fun ChatDetailRoot(
    chatId: String?,
    isDetailPresent: Boolean,
    onBack: () -> Unit,
    onChatMembersClick: () -> Unit,
    viewModel: ChatDetailViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val snackbarState = remember { SnackbarHostState() }
    val messageListState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    ObserveAsEvents(viewModel.events) { event ->
        when(event) {
            ChatDetailEvent.OnChatLeft -> onBack()
            is ChatDetailEvent.OnError -> {
                snackbarState.showSnackbar(event.error.asStringAsync())
            }
            ChatDetailEvent.OnNewMessage -> {
                scope.launch {
                    messageListState.animateScrollToItem(0)
                }
            }
        }
    }

    LaunchedEffect(chatId) {
        viewModel.onAction(ChatDetailAction.OnSelectedChat(chatId))
    }

    // help to remove the messages overlapping bug
    // when switching between different chats on the tablet
    LaunchedEffect(chatId, state.messages) {
        if (state.messages.isNotEmpty()) {
            messageListState.scrollToItem(0)
        }
    }


    BackHandler(
        enabled = !isDetailPresent
    ) {
        scope.launch {
            // Add artificial delay to prevent detail back animation from showing
            // an unselected chat the moment we go back
            delay(300)
            viewModel.onAction(ChatDetailAction.OnSelectedChat(null))
        }
        onBack()
    }


    ChatDetailScreen(
        state = state,
        messageTextFieldState = viewModel.messageTextFieldState,
        messageListState = messageListState,
        isDetailPresent = isDetailPresent,
        snackbarState = snackbarState,
        onAction = { action ->
            when (action) {
                is ChatDetailAction.OnBackClick -> onBack()
                ChatDetailAction.OnChatMembersClick -> onChatMembersClick()
                else -> Unit
            }
            viewModel.onAction(action)
        },
    )
}

@Composable
fun ChatDetailScreen(
    state: ChatDetailState,
    messageTextFieldState: TextFieldState,
    messageListState: LazyListState,
    isDetailPresent: Boolean,
    snackbarState: SnackbarHostState,
    onAction: (ChatDetailAction) -> Unit,
) {

    val configuration = currentDeviceConfiguration()

    val messageItemCount = remember(state.messages) {
        state.messages.filterNot { it is MessageUi.DateSeparator }.size
    }

    LaunchedEffect(messageListState) {
        snapshotFlow {
            messageListState.firstVisibleItemIndex to messageListState.layoutInfo.totalItemsCount
        }.filter { (firstVisibleIndex, totalItems) ->
            firstVisibleIndex >= 0 && totalItems > 0
        }.collect { (firstVisibleIndex, _) ->
            onAction(ChatDetailAction.OnFirstVisibleIndexChanged(firstVisibleIndex))
        }
    }

    MessageBannerListener(
        lazyListState = messageListState,
        messages = state.messages,
        isBannerVisible = state.dateBannerState.isVisible,
        onShowBanner = { index ->
            onAction(ChatDetailAction.OnTopVisibleIndexChanged(index))
        },
        onHide = {
            onAction(ChatDetailAction.OnHideBanner)
        }
    )

    PaginationScrollListener(
        lazyListState = messageListState,
        itemCount = messageItemCount,
        isPaginationLoading = state.isPaginationLoading,
        isEndReached = state.endReached,
        onNearTop = {
            onAction(ChatDetailAction.OnScrollToTop)
        },

    )

    var headerHeight by remember {
        mutableStateOf(0.dp)
    }

    val density = LocalDensity.current

    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        containerColor = if (!configuration.isWideScreen) {
            MaterialTheme.colorScheme.surface
        } else {
            MaterialTheme.colorScheme.extended.surfaceLower
        },
        snackbarHost = { SnackbarHost(snackbarState) }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .clearFocusOnTap()
                .padding(innerPadding)
                .then(
                    if (configuration.isWideScreen) {
                        Modifier.padding(horizontal = 8.dp)
                    } else Modifier
                )
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DynamicRoundedCornerColumn(
                    isCornersRounded = configuration.isWideScreen,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (state.chatUi == null) {
                        EmptyListSection(
                            title = stringResource(Res.string.no_chat_selected),
                            description = stringResource(Res.string.selected_a_chat),
                            modifier = Modifier
                                .fillMaxSize()
                        )
                    } else {
                        ChatHeader(
                            modifier = Modifier
                                .onSizeChanged { newSize ->
                                    headerHeight = with(density) {
                                        newSize.height.toDp()
                                    }
                                }
                        ) {
                            ChatDetailHeader(
                                chatUi = state.chatUi,
                                isDetailPresent = isDetailPresent,
                                isChatOptionsDropDownOpen = state.isChatOptionsOpen,
                                onChatOptionsClick = {
                                    onAction(ChatDetailAction.OnChatOptionsClick)
                                },
                                onDismissChatOptions = {
                                    onAction(ChatDetailAction.OnDismissChatOptions)
                                },
                                onManageChatClick = {
                                    onAction(ChatDetailAction.OnChatMembersClick)
                                },
                                onLeaveChatClick = {
                                    onAction(ChatDetailAction.OnLeaveChatClick)
                                },
                                onBackClick = {
                                    onAction(ChatDetailAction.OnBackClick)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()

                            )
                        }
                        MessageList(
                            messages = state.messages,
                            listState = messageListState,
                            messageWithOpenMenu = state.messageWithOpenMenu,
                            isPaginationLoading = state.isPaginationLoading,
                            paginationError = state.paginationError?.asString(),
                            onMessageLongClick = { message ->
                                onAction(ChatDetailAction.OnMessageLongClick(message))
                            },
                            onMessageRetryClick = { message ->
                                onAction(ChatDetailAction.OnRetryClick(message))
                            },
                            onDismissMessageMenuClick = {
                                onAction(ChatDetailAction.OnDismissChatOptions)
                            },
                            onDeleteMessageClick = { message ->
                                onAction(ChatDetailAction.OnDeleteMessageClick(message))
                            },
                            onRetryPaginationClick = {
                                onAction(ChatDetailAction.OnRetryPaginationClick)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                        AnimatedVisibility(
                            visible = !configuration.isWideScreen
                        ) {
                            MessageBox(
                                messageTextFieldState = messageTextFieldState,
                                isSendButtonEnabled = state.canSendMessage,
                                connectionState = state.connectionState,
                                onSendClick = {
                                    onAction(ChatDetailAction.OnSendMessageClick)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .imePadding()
                                    .padding(
                                        vertical = 8.dp,
                                        horizontal = 16.dp
                                    )
                            )
                        }
                    }
                }

                if (configuration.isWideScreen) {
                    Spacer(modifier = Modifier.height(8.dp))
                }

                AnimatedVisibility(
                    visible = configuration.isWideScreen && state.chatUi != null
                ) {
                    DynamicRoundedCornerColumn(
                        isCornersRounded = configuration.isWideScreen
                    ) {
                        MessageBox(
                            messageTextFieldState = messageTextFieldState,
                            isSendButtonEnabled = state.canSendMessage,
                            connectionState = state.connectionState,
                            onSendClick = {
                                onAction(ChatDetailAction.OnSendMessageClick)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .imePadding()
                                .padding(8.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = state.dateBannerState.isVisible,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = headerHeight + 16.dp),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                if (state.dateBannerState.formattedState != null) {
                    DateChip(
                        date = state.dateBannerState.formattedState.asString()
                    )
                }
            }
        }
    }
}

@Composable
fun DynamicRoundedCornerColumn(
    isCornersRounded: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .shadow(
                elevation = if (isCornersRounded) 8.dp else 0.dp,
                shape = if (isCornersRounded) RoundedCornerShape(24.dp) else RectangleShape,
                spotColor = Color.Black.copy(alpha = 0.2f)
            )
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = if (isCornersRounded) RoundedCornerShape(24.dp) else RectangleShape,
            )
    ) {
        content()
    }
}

@Preview
@Composable
private fun ChatDetailEmptyPreview() {
    CiaoTheme {
        ChatDetailScreen(
            state = ChatDetailState(),
            messageTextFieldState = remember { TextFieldState() },
            messageListState = rememberLazyListState(),
            isDetailPresent = false,
            onAction = { },
            snackbarState = remember { SnackbarHostState() }
        )
    }
}

@Preview
@Composable
private fun ChatDetailMessagesPreview() {
    CiaoTheme {
        ChatDetailScreen(
            state = ChatDetailState(
                canSendMessage = true,
                chatUi = ChatUi(
                    id ="1",
                    localParticipant = ChatParticipantUi(
                        id = "2",
                        username = "Roman",
                        initials = "RR",
                    ),
                    otherParticipants = listOf(
                        ChatParticipantUi(
                            id = "1",
                            username = "Kate",
                            initials = "KT",
                        ),
                        ChatParticipantUi(
                            id = "3",
                            username = "Phillip",
                            initials = "PL",
                        ),
//                    ChatParticipantUi(
//                        id = "4",
//                        username = "Kate",
//                        initials = "KT",
//                    ),
//                    ChatParticipantUi(
//                        id = "5",
//                        username = "Nemo",
//                        initials = "NP",
//                    ),
                    ),
                    lastMessage = ChatMessage(
                        id = "1",
                        chatId = "1",
                        content = "Last message in the chat for demonstration purpose",
                        createdAt = Clock.System.now(),
                        senderId = "1",
                        deliveryStatus = ChatMessageDeliveryStatus.SENT
                    ),
                    lastMessageSenderUsername = "John"
                ),
                messages = (1 .. 20).map {
                    val showLocalMessage = Random.nextBoolean()
                    if (showLocalMessage && it % 2 == 0) {
                        MessageUi.LocalUserMessage(
                            id = it.toString(),
                            content = "Hello , hru?",
                            deliveryStatus = ChatMessageDeliveryStatus.SENT,
                            formattedSentTime = UiText.DynamicString("Friday, Aug 21")
                        )
                    } else {
                        MessageUi.OtherUserMessage(
                            id = it.toString(),
                            content = "Hello , hru?",
                            sender = ChatParticipantUi(
                                id = "1",
                                username = "Kate",
                                initials = "KT",
                            ),
                            formattedSentTime = UiText.DynamicString("Friday, Aug 21")
                        )
                    }
                }
            ),
            messageTextFieldState = remember { TextFieldState() },
            messageListState = rememberLazyListState(),
            isDetailPresent = false,
            onAction = { },
            snackbarState = remember { SnackbarHostState() }
        )
    }
}
 
 