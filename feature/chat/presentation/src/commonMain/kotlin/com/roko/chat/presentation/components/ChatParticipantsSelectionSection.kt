package com.roko.chat.presentation.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.roko.core.presentation.util.DeviceConfiguration
import com.roko.core.presentation.util.currentDeviceConfiguration
import com.roko.designsystem.components.avatar.AvatarSize
import com.roko.designsystem.components.avatar.ChatParticipantUi
import com.roko.designsystem.components.avatar.CiaoAvatarPhoto
import com.roko.designsystem.components.brand.CiaoHorizontalDivider
import com.roko.designsystem.theme.CiaoTheme
import com.roko.designsystem.theme.extended
import com.roko.designsystem.theme.titleXSmall
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun ColumnScope.ChatParticipantSelectionSection(
    selectedParticipants: List<ChatParticipantUi>,
    existingParticipants: List<ChatParticipantUi>,
    modifier: Modifier = Modifier,
    searchResult: ChatParticipantUi? = null
) {
    val deviceConfiguration = currentDeviceConfiguration()
    val rootHeightModifier = when(deviceConfiguration) {
        DeviceConfiguration.TABLET_PORTRAIT,
        DeviceConfiguration.TABLET_LANDSCAPE,
        DeviceConfiguration.DESKTOP -> {
            Modifier
                .animateContentSize()
                .heightIn(min = 200.dp, max = 300.dp)
        }
        else -> Modifier.weight(1f)
    }
    Box(
        modifier = rootHeightModifier
            .then(modifier)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            items(
                items = existingParticipants,
                key = { "existing_${it.id}" }
            ) { participantUi ->
                ChatParticipantListItem(
                    participantUi = participantUi,
                    modifier = Modifier
                        .fillMaxWidth()
                )
            }

            if (existingParticipants.isNotEmpty()) {
                item {
                    CiaoHorizontalDivider()
                }
            }

            searchResult?.let {
                item {
                    ChatParticipantListItem(
                        participantUi = it,
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                }
            }
            if (selectedParticipants.isNotEmpty() && searchResult == null) {
                items(
                    items = selectedParticipants,
                    key = { it.id },
                ) { participant ->
                    ChatParticipantListItem(
                        participantUi = participant,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

}

@Composable
fun ChatParticipantListItem(
    participantUi: ChatParticipantUi,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CiaoAvatarPhoto(
            displayText = participantUi.initials,
            size = AvatarSize.SMALL,
            imageUrl = participantUi.imageUrl
        )
        Text(
            text = participantUi.username,
            style = MaterialTheme.typography.titleXSmall,
            color = MaterialTheme.colorScheme.extended.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }

}

private fun createParticipantUi(
    id: String,
    username: String,
    initials: String
) = ChatParticipantUi(
    id = id,
    username = username,
    initials = initials
)

@Composable
@Preview
fun ChatParticipantSelectionSectionPreview() {
    CiaoTheme {
        Column {
            ChatParticipantSelectionSection(
                existingParticipants = emptyList(),
                selectedParticipants = listOf(createParticipantUi(id = "1", username = "Man 12", initials = "MN")),
            )
        }
    }
}

@Preview
@Composable
private fun ChatParticipantListItemPreview() {
    CiaoTheme {
        ChatParticipantListItem(
            createParticipantUi(
                id = "1",
                username = "Romka",
                initials = "RR"
            )
        )
    }
}

