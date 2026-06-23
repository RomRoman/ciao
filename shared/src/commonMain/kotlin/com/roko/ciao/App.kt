package com.roko.ciao

import androidx.compose.runtime.Composable
import com.roko.ciao.navigation.NavigationRoot
import com.roko.designsystem.theme.CiaoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    CiaoTheme {
        NavigationRoot()
    }
}