package com.roko.ciao

import androidx.compose.runtime.Composable
import com.roko.auth.presentation.register.RegisterRoot
import com.roko.designsystem.theme.CiaoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    CiaoTheme {
        RegisterRoot(
            onRegisterSuccess = { }
        )
    }
}