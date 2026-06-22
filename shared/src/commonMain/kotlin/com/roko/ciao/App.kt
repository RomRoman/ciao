package com.roko.ciao

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.painterResource

import ciao.shared.generated.resources.Res
import ciao.shared.generated.resources.compose_multiplatform
import com.roko.auth.presentation.register.RegisterRoot
import com.roko.auth.presentation.register.RegisterScreen
import com.roko.auth.presentation.register.RegisterState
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