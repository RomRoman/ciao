package com.roko.chat.presentation.chat_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ciao.feature.chat.presentation.generated.resources.Res
import ciao.feature.chat.presentation.generated.resources.delete_message
import ciao.feature.chat.presentation.generated.resources.icon_reload
import ciao.feature.chat.presentation.generated.resources.retry
import ciao.feature.chat.presentation.generated.resources.you
import com.roko.chat.domain.models.ChatMessageDeliveryStatus
import com.roko.chat.presentation.models.MessageUi
import com.roko.core.presentation.util.UiText
import com.roko.designsystem.components.chat.CiaoChatBubble
import com.roko.designsystem.components.chat.TrianglePosition
import com.roko.designsystem.components.dropdowns.CiaoDropDownMenu
import com.roko.designsystem.components.dropdowns.DropDownItem
import com.roko.designsystem.theme.CiaoTheme
import com.roko.designsystem.theme.extended
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun LocalUserMessage(
    message: MessageUi.LocalUserMessage,
    messageWithOpenMenu: MessageUi.LocalUserMessage?,
    onMessageLongClick: () -> Unit,
    onDismissMessageMenu: () -> Unit,
    onDeleteClick: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
    ) {
        Box {
            CiaoChatBubble(
                messageContent = message.content,
                sender = stringResource(Res.string.you),
                trianglePosition = TrianglePosition.RIGHT,
                formattedDateTime = message.formattedSentTime.asString(),
                messageStatus = {
                    MessageStatus(
                        status = message.deliveryStatus
                    )
                },
                onLongClick = {
                    onMessageLongClick()
                }
            )

            CiaoDropDownMenu(
                isOpen = messageWithOpenMenu?.id == message.id,
                onDismiss = onDismissMessageMenu,
                items = listOf(
                    DropDownItem(
                        title = stringResource(Res.string.delete_message),
                        icon = Icons.Default.Delete,
                        contentColor = MaterialTheme.colorScheme.extended.destructiveHover,
                        onClick = onDeleteClick
                    ),
                )
            )
        }

        if (message.deliveryStatus == ChatMessageDeliveryStatus.FAILED) {
            IconButton(
                onClick = onRetryClick
            ) {
                Icon(
                    imageVector = vectorResource(Res.drawable.icon_reload),
                    contentDescription = stringResource(Res.string.retry),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Preview
@Composable
private fun LocalUserMessagePreview() {
    CiaoTheme {
        LocalUserMessage(
            message = MessageUi.LocalUserMessage(
                id = "1",
                content = "This first message from other participant",
                formattedSentTime = UiText.DynamicString("12.07 13:32"),
                deliveryStatus = ChatMessageDeliveryStatus.FAILED,
            ),
            messageWithOpenMenu = null,
            onMessageLongClick = { },
            onDeleteClick = { },
            onDismissMessageMenu = { },
            onRetryClick = { },
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        )
    }
}