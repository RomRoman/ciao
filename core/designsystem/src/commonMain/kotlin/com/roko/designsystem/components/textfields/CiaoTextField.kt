package com.roko.designsystem.components.textfields

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.roko.designsystem.theme.CiaoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun CiaoTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    placeHolder: String? = null,
    title: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    singleLine: Boolean = false,
    leadingIcon: @Composable (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    onFocusChanged: (Boolean) -> Unit = {},
) {

    Column {

    }

}

@Composable
@Preview
fun CiaoTextFieldPreview() {
    CiaoTheme {
        CiaoTextField(
            state = rememberTextFieldState(),
            modifier = Modifier
                .width(300.dp),
            placeHolder = "some_email@address.com",
        )
    }
}