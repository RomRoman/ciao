package com.roko.chat.presentation.create_chat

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
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ciao.feature.chat.presentation.generated.resources.Res
import ciao.feature.chat.presentation.generated.resources.cancel
import ciao.feature.chat.presentation.generated.resources.create_chat
import com.roko.chat.domain.models.Chat
import com.roko.chat.presentation.components.ChatParticipantSearchTextSection
import com.roko.chat.presentation.components.ChatParticipantSelectionSection
import com.roko.chat.presentation.components.ManageChatButtonSection
import com.roko.chat.presentation.components.ManageChatHeaderRow
import com.roko.core.presentation.util.DeviceConfiguration
import com.roko.core.presentation.util.ObserveAsEvents
import com.roko.core.presentation.util.clearFocusOnTap
import com.roko.core.presentation.util.currentDeviceConfiguration
import com.roko.designsystem.components.brand.CiaoHorizontalDivider
import com.roko.designsystem.components.buttons.CiaoButton
import com.roko.designsystem.components.buttons.CiaoButtonStyle
import com.roko.designsystem.components.dialogs.CiaoAdaptiveDialogSheetLayout
import com.roko.designsystem.theme.CiaoTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CreateChatRoot(
    onChatCreated: (Chat) -> Unit,
    onDismiss: () -> Unit,
    viewModel: CreateChatViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val queryTextFieldState = viewModel.queryTextFieldState

    ObserveAsEvents(viewModel.events) { event ->
        when(event) {
            is CreateChatEvent.OnChatCreated -> onChatCreated(event.chat)
        }
    }

    CiaoAdaptiveDialogSheetLayout(
        onDismiss = onDismiss
    ) {
        CreateChatScreen(
            queryTextFieldState = queryTextFieldState,
            state = state,
            onAction = { action ->
                when(action) {
                    CreateChatAction.OnDismissDialog -> onDismiss()
                    else -> Unit
                }
                viewModel.onAction(action)
            }
        )
    }
}

@Composable
fun CreateChatScreen(
    queryTextFieldState: TextFieldState,
    state: CreateChatState,
    onAction: (CreateChatAction) -> Unit,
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
                    title = stringResource(Res.string.create_chat),
                    onCloseClick = {
                        onAction(CreateChatAction.OnDismissDialog)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                CiaoHorizontalDivider()
            }
        }
        ChatParticipantSearchTextSection(
            queryState = queryTextFieldState,
            onAddClick = {
                onAction(CreateChatAction.OnAddClick)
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
            modifier = Modifier
                .fillMaxWidth(),
            searchResult = state.currentSearchResult
        )
        CiaoHorizontalDivider()
        ManageChatButtonSection(
            primaryButton = {
                CiaoButton(
                    text = stringResource(Res.string.create_chat),
                    onClick = {
                        onAction(CreateChatAction.OnCreateChatClick)
                    },
                    enabled = state.selectedChatParticipants.isNotEmpty(),
                    isLoading = state.isCreatingChat
                )
            },
            secondaryButton = {
                CiaoButton(
                    text = stringResource(Res.string.cancel),
                    onClick = {
                        onAction(CreateChatAction.OnDismissDialog)
                    },
                    style = CiaoButtonStyle.SECONDARY
                )
            },
            errorText = state.createChatError?.asString(),
            modifier = Modifier.fillMaxWidth()

        )

    }

}

@Preview
@Composable
private fun Preview() {
    CiaoTheme {
        CreateChatScreen(
            queryTextFieldState = rememberTextFieldState(),
            state = CreateChatState(),
            onAction = {}
        )
    }
}