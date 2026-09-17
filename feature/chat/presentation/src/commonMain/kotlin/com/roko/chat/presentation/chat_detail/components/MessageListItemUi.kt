package com.roko.chat.presentation.chat_detail.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.roko.chat.domain.models.ChatMessageDeliveryStatus
import com.roko.chat.presentation.models.MessageUi
import com.roko.chat.presentation.util.getChatBubbleColorForUser
import com.roko.core.presentation.util.UiText
import com.roko.designsystem.components.avatar.ChatParticipantUi
import com.roko.designsystem.theme.CiaoTheme
import com.roko.designsystem.theme.extended
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun MessageListItemUi(
    messageUi: MessageUi,
    messageWithOpenMenu: MessageUi.LocalUserMessage?,
    onMessageLongClick: (MessageUi.LocalUserMessage) -> Unit,
    onDismissMessageMenuClick: () -> Unit,
    onDeleteClick: (MessageUi.LocalUserMessage) -> Unit,
    onRetryClick: (MessageUi.LocalUserMessage) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
    ) {
        when(messageUi) {
            is MessageUi.DateSeparator -> {
                DateSeparatorUi(
                    date = messageUi.date.asString()
                )
            }
            is MessageUi.LocalUserMessage -> {
                LocalUserMessage(
                    message = messageUi,
                    messageWithOpenMenu = messageWithOpenMenu,
                    onMessageLongClick = { onMessageLongClick(messageUi) },
                    onDeleteClick = { onDeleteClick(messageUi) },
                    onDismissMessageMenu = onDismissMessageMenuClick,
                    onRetryClick = { onRetryClick(messageUi) }
                )
            }
            is MessageUi.OtherUserMessage -> {
                OtherUserMessage(
                    message = messageUi,
                    color = getChatBubbleColorForUser(messageUi.sender.id)
                )
            }
        }
    }
}

@Composable
fun DateSeparatorUi(
    date: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f))
        Text(
            text = date,
            modifier = Modifier
                .padding(horizontal = 40.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.extended.textPlaceholder
        )
        HorizontalDivider(modifier = Modifier.weight(1f))
    }
}

@Preview
@Composable
private fun MessageListItemUiPreview() {
    CiaoTheme {
        Column(
            Modifier.fillMaxSize()
        ) {
            MessageListItemUi(
                messageUi = MessageUi.OtherUserMessage(
                    id = "1",
                    content = "This firs message from other participant",
                    formattedSentTime = UiText.DynamicString("12.07 13:32"),
                    sender = ChatParticipantUi(
                        id = "1",
                        username = "Roman Romanenko",
                        initials = "RR",
                    )
                ),
                onMessageLongClick = { },
                onDismissMessageMenuClick = { },
                onDeleteClick = { },
                onRetryClick = { },
                messageWithOpenMenu = null
            )
            Spacer(Modifier.height(8.dp))
            MessageListItemUi(
                messageUi = MessageUi.LocalUserMessage(
                    id = "1",
                    content = "This firs message ",
                    formattedSentTime = UiText.DynamicString("12.07 13:32"),
                    deliveryStatus = ChatMessageDeliveryStatus.FAILED,
                ),
                onMessageLongClick = { },
                onDismissMessageMenuClick = { },
                onDeleteClick = { },
                onRetryClick = { },
                messageWithOpenMenu = null
            )
        }
    }
}

 
 
 