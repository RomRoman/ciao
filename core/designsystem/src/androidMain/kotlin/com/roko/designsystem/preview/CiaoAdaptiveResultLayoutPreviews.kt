package com.roko.designsystem.preview

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import ciao.core.designsystem.generated.resources.Res
import ciao.core.designsystem.generated.resources.success_checkmark
import com.roko.designsystem.components.layouts.CiaoAdaptiveResultLayout
import com.roko.designsystem.theme.CiaoTheme
import com.roko.designsystem.theme.extended
import org.jetbrains.compose.resources.vectorResource

@Composable
@PreviewLightDark
@PreviewScreenSizes
fun CiaoAdaptiveResultLayoutPreview() {
    CiaoTheme {
        CiaoAdaptiveResultLayout(
            modifier = Modifier
                .fillMaxSize(),
            content = {
                Icon(
                    imageVector = vectorResource(Res.drawable.success_checkmark),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally),
                    tint = MaterialTheme.colorScheme.extended.success
                )
                Text(
                    text = "Registration successful!",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        )
    }
}