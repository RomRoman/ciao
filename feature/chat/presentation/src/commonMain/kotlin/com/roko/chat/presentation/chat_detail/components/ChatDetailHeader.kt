package com.roko.chat.presentation.chat_detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ciao.core.designsystem.generated.resources.Res as DesignSystemRes
import ciao.core.designsystem.generated.resources.icon_arrow_left
import ciao.core.designsystem.generated.resources.icon_dots
import ciao.core.designsystem.generated.resources.icon_log_out
import ciao.core.designsystem.generated.resources.icon_users
import ciao.feature.chat.presentation.generated.resources.Res
import ciao.feature.chat.presentation.generated.resources.chat_members
import ciao.feature.chat.presentation.generated.resources.go_back
import ciao.feature.chat.presentation.generated.resources.leave_chat
import ciao.feature.chat.presentation.generated.resources.open_chat_options_menu
import com.roko.chat.presentation.components.ChatHeader
import com.roko.chat.presentation.components.ChatItemHeaderRow
import com.roko.chat.presentation.models.ChatUi
import com.roko.designsystem.components.avatar.ChatParticipantUi
import com.roko.designsystem.components.buttons.CiaoIconButton
import com.roko.designsystem.components.dropdowns.CiaoDropDownMenu
import com.roko.designsystem.components.dropdowns.DropDownItem
import com.roko.designsystem.theme.CiaoTheme
import com.roko.designsystem.theme.extended
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.jetbrains.compose.ui.tooling.preview.Preview


@Composable
fun ChatDetailHeader(
    chatUi: ChatUi?,
    isDetailPresent: Boolean,
    isChatOptionsDropDownOpen: Boolean,
    onChatOptionsClick: () -> Unit,
    onDismissChatOptions: () -> Unit,
    onManageChatClick: () -> Unit,
    onLeaveChatClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surface
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if(!isDetailPresent) {
            CiaoIconButton(
                onClick = onBackClick,
            ) {
                Icon(
                    imageVector = vectorResource(DesignSystemRes.drawable.icon_arrow_left),
                    contentDescription = stringResource(Res.string.go_back),
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.extended.textSecondary
                )
            }
        }

        if (chatUi != null) {
            val isGroupChat = chatUi.otherParticipants.size > 1

            ChatItemHeaderRow(
                chat = chatUi,
                isGroupChat = isGroupChat,
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        onManageChatClick()
                    }
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        Box {
            CiaoIconButton(
                onClick = onChatOptionsClick
            ) {
                Icon(
                    imageVector = vectorResource(DesignSystemRes.drawable.icon_dots),
                    contentDescription = stringResource(Res.string.open_chat_options_menu),
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.extended.textSecondary
                )
            }
            CiaoDropDownMenu(
                isOpen = isChatOptionsDropDownOpen,
                onDismiss = onDismissChatOptions,
                items = listOf(
                    DropDownItem(
                        title = stringResource(Res.string.chat_members),
                        icon = vectorResource(DesignSystemRes.drawable.icon_users),
                        contentColor = MaterialTheme.colorScheme.extended.textSecondary,
                        onClick = onManageChatClick
                    ),
                    DropDownItem(
                        title = stringResource(Res.string.leave_chat),
                        icon = vectorResource(DesignSystemRes.drawable.icon_log_out),
                        contentColor = MaterialTheme.colorScheme.extended.destructiveHover,
                        onClick = onLeaveChatClick
                    ),
                )
            )
        }

    }
}

@Preview
@Composable
private fun ChatDetailHeaderPreview() {
    CiaoTheme {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            ChatHeader(
                modifier = Modifier.background(
                    color = MaterialTheme.colorScheme.surface
                )
            ) {
                ChatDetailHeader(
                    chatUi = ChatUi(
                        id ="1",
                        localParticipant = ChatParticipantUi(
                            id = "1",
                            username = "Roman",
                            initials = "RR",
                        ),
                        otherParticipants = listOf(
                            ChatParticipantUi(
                                id = "2",
                                username = "John",
                                initials = "JW",
                            ),
                            ChatParticipantUi(
                                id = "3",
                                username = "Phillip",
                                initials = "PL",
                            ),
                            ChatParticipantUi(
                                id = "4",
                                username = "Kate",
                                initials = "KT",
                            ),
//                    ChatParticipantUi(
//                        id = "5",
//                        username = "Nemo",
//                        initials = "NP",
//                    ),
                        ),
                        lastMessage = null,
                        lastMessageSenderUsername = null
                    ),
                    isDetailPresent = false,
                    isChatOptionsDropDownOpen = true,
                    onChatOptionsClick = {},
                    onDismissChatOptions = {},
                    onManageChatClick = {},
                    onLeaveChatClick = {},
                    onBackClick = {},
                )

            }

        }
    }
}
 
 
 