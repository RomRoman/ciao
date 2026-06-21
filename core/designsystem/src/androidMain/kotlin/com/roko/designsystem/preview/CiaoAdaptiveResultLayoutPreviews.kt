package com.roko.designsystem.preview

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import com.roko.designsystem.components.brand.CiaoSuccessImage
import com.roko.designsystem.components.layouts.CiaoAdaptiveResultLayout
import com.roko.designsystem.theme.CiaoTheme

@Composable
@PreviewLightDark
@PreviewScreenSizes
fun CiaoAdaptiveResultLayoutPreview() {
    CiaoTheme {
        CiaoAdaptiveResultLayout(
            modifier = Modifier
                .fillMaxSize(),
            content = {
                CiaoSuccessImage(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally),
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