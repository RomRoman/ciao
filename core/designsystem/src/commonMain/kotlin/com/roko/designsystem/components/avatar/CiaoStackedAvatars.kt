package com.roko.designsystem.components.avatar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.roko.designsystem.theme.CiaoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun CiaoStackedAvatars(
    avatars: List<ChatParticipantUi>,
    modifier: Modifier = Modifier,
    size: AvatarSize = AvatarSize.SMALL,
    maxVisible: Int = 2,
    overlapPercentage: Float = 0.4f
) {
    val overlapOffset = -(size.dp * overlapPercentage)

    val visibleAvatars = avatars.take(maxVisible)
    val remainingCount = (avatars.size - maxVisible).coerceAtLeast(0)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(overlapOffset),
        verticalAlignment = Alignment.CenterVertically
    ) {
        visibleAvatars.forEach { avatarUi ->
            CiaoAvatarPhoto(
                displayText = avatarUi.initials,
                imageUrl = avatarUi.imageUrl,
                size = size
            )
        }
        when(remainingCount) {
            0 -> Unit
            1 -> {
                val avatarUi = avatars.last()
                CiaoAvatarPhoto(
                    displayText = avatarUi.initials,
                    imageUrl = avatarUi.imageUrl,
                    size = size
                )
            }
            else -> {
                CiaoAvatarPhoto(
                    displayText = "+$remainingCount",
                    size = size,
                    textColor = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private val avatars = listOf(
    ChatParticipantUi(
        id = "1",
        username = "Roman",
        initials = "RR"
    ),
    ChatParticipantUi(
        id = "2",
        username = "Philipp",
        initials = "PL"
    ),
    ChatParticipantUi(
        id = "3",
        username = "John",
        initials = "JM"
    ),
    ChatParticipantUi(
        id = "4",
        username = "Anjella",
        initials = "AH"
    ),
)

@Composable
@Preview
fun CiaoStackedAvatarsPreview() {
    CiaoTheme {
        CiaoStackedAvatars(
            avatars = avatars
        )
    }
}