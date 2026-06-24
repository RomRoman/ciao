package com.roko.ciao

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.roko.ciao.navigation.DeepLinkListener
import com.roko.ciao.navigation.NavigationRoot
import com.roko.designsystem.theme.CiaoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {

    val navController = rememberNavController()

    DeepLinkListener(navController)

    CiaoTheme {
        NavigationRoot(navController)
    }
}