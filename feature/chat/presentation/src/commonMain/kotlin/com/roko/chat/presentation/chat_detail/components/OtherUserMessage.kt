package com.roko.chat.presentation.chat_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.roko.chat.presentation.models.MessageUi
import com.roko.core.presentation.util.UiText
import com.roko.designsystem.components.avatar.ChatParticipantUi
import com.roko.designsystem.components.avatar.CiaoAvatarPhoto
import com.roko.designsystem.components.chat.CiaoChatBubble
import com.roko.designsystem.components.chat.TrianglePosition
import com.roko.designsystem.theme.CiaoTheme
import com.roko.designsystem.theme.extended
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun OtherUserMessage(
    message: MessageUi.OtherUserMessage,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CiaoAvatarPhoto(
            displayText = message.sender.initials,
            imageUrl = message.sender.imageUrl
        )
        CiaoChatBubble(
            messageContent = message.content,
            sender = message.sender.username,
            trianglePosition = TrianglePosition.LEFT,
            color = color,
            formattedDateTime = message.formattedSentTime.asString()
        )
    }
}

@Preview
@Composable
private fun Preview() {
    CiaoTheme {
        OtherUserMessage(
            message = MessageUi.OtherUserMessage(
                id = "1",
                content = "This firs message from other participant",
                formattedSentTime = UiText.DynamicString("12.07 13:32"),
                sender = ChatParticipantUi(
                    id = "1",
                    username = "Roman Romanenko",
                    initials = "RR",
                )
            ),
            color = MaterialTheme.colorScheme.extended.cakePurple
        )
    }
}