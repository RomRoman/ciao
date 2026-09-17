package com.roko.chat.presentation.chat_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ciao.feature.chat.presentation.generated.resources.Res
import ciao.feature.chat.presentation.generated.resources.no_messages
import ciao.feature.chat.presentation.generated.resources.no_messages_subtitle
import ciao.feature.chat.presentation.generated.resources.retry
import com.roko.chat.domain.models.ChatMessageDeliveryStatus
import com.roko.chat.presentation.components.EmptyListSection
import com.roko.chat.presentation.models.MessageUi
import com.roko.core.presentation.util.UiText
import com.roko.designsystem.components.avatar.ChatParticipantUi
import com.roko.designsystem.components.buttons.CiaoButton
import com.roko.designsystem.components.buttons.CiaoButtonStyle
import com.roko.designsystem.theme.CiaoTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun MessageList(
    messages: List<MessageUi>,
    paginationError: String?,
    isPaginationLoading: Boolean,
    listState: LazyListState,
    messageWithOpenMenu: MessageUi.LocalUserMessage?,
    onMessageLongClick: (MessageUi.LocalUserMessage) -> Unit,
    onMessageRetryClick: (MessageUi.LocalUserMessage) -> Unit,
    onDeleteMessageClick: (MessageUi.LocalUserMessage) -> Unit,
    onRetryPaginationClick: () -> Unit,
    onDismissMessageMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (messages.isEmpty()) {
        Box(
            modifier = modifier
                .padding(vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            EmptyListSection(
                title = stringResource(Res.string.no_messages),
                description = stringResource(Res.string.no_messages_subtitle),
            )
        }
    } else {
        LazyColumn(
            modifier = modifier,
            state = listState,
            contentPadding = PaddingValues(16.dp),
            reverseLayout = true,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(
                items = messages,
                key = { it.id },
            ) { message ->
                MessageListItemUi(
                    messageUi = message,
                    messageWithOpenMenu = messageWithOpenMenu,
                    onMessageLongClick = onMessageLongClick,
                    onDismissMessageMenuClick = onDismissMessageMenuClick,
                    onDeleteClick = onDeleteMessageClick,
                    onRetryClick = onMessageRetryClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()

                )
            }

            when {
                isPaginationLoading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                paginationError != null -> {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CiaoButton(
                                text = stringResource(Res.string.retry),
                                onClick = onRetryPaginationClick,
                                style = CiaoButtonStyle.SECONDARY
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = paginationError,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

        }
    }
}

@Preview
@Composable
private fun MessageListPreview() {
    CiaoTheme {
        Surface(
            modifier = Modifier.fillMaxSize()
        ) {
            MessageList(
                messages = listOf(
                    MessageUi.OtherUserMessage(
                        id = "2",
                        content = "How are you?",
                        formattedSentTime = UiText.DynamicString("12.08 13:24"),
                        sender = ChatParticipantUi(
                            id = "1",
                            username = "Rick",
                            initials = "RS",
                        )
                    ),
                    MessageUi.LocalUserMessage(
                        id = "12",
                        content = "Hi",
                        deliveryStatus = ChatMessageDeliveryStatus.SENT,
                        formattedSentTime = UiText.DynamicString("12.08 13:24")
                    ),
                    MessageUi.OtherUserMessage(
                        id = "1",
                        content = "Hello",
                        formattedSentTime = UiText.DynamicString("12.08 13:23"),
                        sender = ChatParticipantUi(
                            id = "1",
                            username = "Rick",
                            initials = "RS",
                        )
                    ),
                ),
                messageWithOpenMenu = null,
                listState = rememberLazyListState(),
                onMessageLongClick = {},
                onMessageRetryClick = {},
                onDeleteMessageClick = {},
                onDismissMessageMenuClick = {},
                isPaginationLoading = false,
                onRetryPaginationClick = {},
                paginationError = null
            )

        }
    }
}
 
 
 