package com.roko.designsystem.preview

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import com.roko.designsystem.components.brand.CiaoBrandLogo
import com.roko.designsystem.components.layouts.CiaoAdaptiveFormLayout
import com.roko.designsystem.theme.CiaoTheme

@Composable
@PreviewLightDark
@PreviewScreenSizes
fun CiaoAdaptiveFormLayoutDarkPreview() {
    CiaoTheme{
        CiaoAdaptiveFormLayout(
            headerText = "Welcome to Ciao!",
            errorText = "Login failed",
            logo = { CiaoBrandLogo() },
            formContent = {
                Text(
                    text = "Content of a Form",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Content of a Form second",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        )
    }
}