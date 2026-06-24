package com.roko.designsystem.components.brand

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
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
fun CiaoFailureImage(
    modifier: Modifier = Modifier
) {
    Icon(
        imageVector = Icons.Default.Close,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.error,
        modifier = modifier,
    )
}