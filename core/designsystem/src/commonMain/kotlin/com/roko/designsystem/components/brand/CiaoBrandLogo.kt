package com.roko.designsystem.components.brand

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ciao.core.designsystem.generated.resources.Res
import ciao.core.designsystem.generated.resources.logo_chirp
import org.jetbrains.compose.resources.vectorResource

@Composable
fun CiaoBrandLogo(
    modifier: Modifier = Modifier
) {
    Icon(
        imageVector = vectorResource(Res.drawable.logo_chirp),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = modifier
    )
}