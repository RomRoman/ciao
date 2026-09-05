package com.roko.chat.presentation.components.manage_chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import ciao.feature.chat.presentation.generated.resources.Res
import ciao.feature.chat.presentation.generated.resources.cancel
import com.roko.chat.presentation.components.ChatParticipantSearchTextSection
import com.roko.chat.presentation.components.ChatParticipantSelectionSection
import com.roko.chat.presentation.components.ManageChatButtonSection
import com.roko.chat.presentation.components.ManageChatHeaderRow
import com.roko.chat.presentation.manage_chat.ManageChatAction
import com.roko.chat.presentation.manage_chat.ManageChatState
import com.roko.core.presentation.util.DeviceConfiguration
import com.roko.core.presentation.util.clearFocusOnTap
import com.roko.core.presentation.util.currentDeviceConfiguration
import com.roko.designsystem.components.brand.CiaoHorizontalDivider
import com.roko.designsystem.components.buttons.CiaoButton
import com.roko.designsystem.components.buttons.CiaoButtonStyle
import org.jetbrains.compose.resources.stringResource

@Composable
fun ManageChatScreen(
    headerText: String,
    primaryButtonText: String,
    queryTextFieldState: TextFieldState,
    state: ManageChatState,
    onAction: (ManageChatAction) -> Unit,
) {

    var isTextFieldFocused by remember { mutableStateOf(false) }
    val imeHeight = WindowInsets.ime.getBottom(LocalDensity.current)
    val isKeyboardVisible = imeHeight > 0
    val configuration = currentDeviceConfiguration()

    val shouldHideHeader = configuration == DeviceConfiguration.MOBILE_LANDSCAPE
            || (isKeyboardVisible && configuration != DeviceConfiguration.DESKTOP) || isTextFieldFocused


    Column(
        modifier = Modifier
            .clearFocusOnTap()
            .fillMaxWidth()
            .wrapContentHeight()
            .imePadding()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
    ) {
        AnimatedVisibility(
            visible = !shouldHideHeader
        ) {
            Column {
                ManageChatHeaderRow(
                    title = headerText,
                    onCloseClick = {
                        onAction(ManageChatAction.OnDismissDialog)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                CiaoHorizontalDivider()
            }
        }
        ChatParticipantSearchTextSection(
            queryState = queryTextFieldState,
            onAddClick = {
                onAction(ManageChatAction.OnAddClick)
            },
            onFocusChanged = {
                isTextFieldFocused = it
            },
            isSearchEnabled = state.canAddParticipant,
            isLoading = state.isSearching,
            modifier = Modifier.fillMaxWidth(),
            errorText = state.searchError
        )
        CiaoHorizontalDivider()
        ChatParticipantSelectionSection(
            selectedParticipants = state.selectedChatParticipants,
            existingParticipants = state.existingChatParticipants,
            modifier = Modifier
                .fillMaxWidth(),
            searchResult = state.currentSearchResult
        )
        CiaoHorizontalDivider()
        ManageChatButtonSection(
            primaryButton = {
                CiaoButton(
                    text = primaryButtonText,
                    onClick = {
                        onAction(ManageChatAction.OnPrimaryActionClick)
                    },
                    enabled = state.selectedChatParticipants.isNotEmpty(),
                    isLoading = state.isCreatingChat
                )
            },
            secondaryButton = {
                CiaoButton(
                    text = stringResource(Res.string.cancel),
                    onClick = {
                        onAction(ManageChatAction.OnDismissDialog)
                    },
                    style = CiaoButtonStyle.SECONDARY
                )
            },
            errorText = state.createChatError?.asString(),
            modifier = Modifier.fillMaxWidth()

        )

    }

}