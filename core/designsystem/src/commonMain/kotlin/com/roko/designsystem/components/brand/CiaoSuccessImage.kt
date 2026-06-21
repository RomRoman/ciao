package com.roko.designsystem.components.brand

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ciao.core.designsystem.generated.resources.Res
import ciao.core.designsystem.generated.resources.logo_chirp
import ciao.core.designsystem.generated.resources.success_checkmark
import com.roko.designsystem.theme.extended
import org.jetbrains.compose.resources.vectorResource

@Composable
fun CiaoSuccessImage(
    modifier: Modifier = Modifier
) {
    Icon(
        imageVector = vectorResource(Res.drawable.success_checkmark),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.extended.success,
        modifier = modifier,
    )
}