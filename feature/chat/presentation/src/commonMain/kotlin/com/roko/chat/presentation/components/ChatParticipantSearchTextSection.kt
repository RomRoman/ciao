package com.roko.chat.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ciao.feature.chat.presentation.generated.resources.Res
import ciao.feature.chat.presentation.generated.resources.add
import ciao.feature.chat.presentation.generated.resources.email_or_username
import com.roko.core.presentation.util.UiText
import com.roko.designsystem.components.buttons.CiaoButton
import com.roko.designsystem.components.buttons.CiaoButtonStyle
import com.roko.designsystem.components.textfields.CiaoTextField
import com.roko.designsystem.theme.CiaoTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun ChatParticipantSearchTextSection(
    queryState: TextFieldState,
    onAddClick: () -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    isSearchEnabled: Boolean,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    errorText: UiText? = null,
) {
    Row(
        modifier = modifier
            .padding(
                horizontal = 20.dp,
                vertical = 16.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CiaoTextField(
            state = queryState,
            modifier = Modifier.weight(1f),
            placeholder = stringResource(Res.string.email_or_username),
            supportingText = errorText?.asString(),
            isError = errorText != null,
            keyboardType = KeyboardType.Email,
            onFocusChanged = onFocusChanged
        )

        CiaoButton(
            text = stringResource(Res.string.add),
            onClick = onAddClick,
            style = CiaoButtonStyle.SECONDARY,
            enabled = isSearchEnabled,
            isLoading = isLoading
        )
    }
}

@Composable
@Preview
fun ChaParticipantSearchTextSectionPreview() {
    CiaoTheme {
        ChatParticipantSearchTextSection(
            queryState = rememberTextFieldState(),
            onAddClick = {},
            isSearchEnabled = true,
            isLoading = false,
            onFocusChanged = {}
        )
    }
}