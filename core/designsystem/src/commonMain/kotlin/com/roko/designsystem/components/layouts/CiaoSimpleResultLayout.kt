package com.roko.designsystem.components.layouts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.roko.designsystem.components.brand.CiaoSuccessImage
import com.roko.designsystem.components.buttons.CiaoButton
import com.roko.designsystem.components.buttons.CiaoButtonStyle
import com.roko.designsystem.theme.CiaoTheme
import com.roko.designsystem.theme.extended
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun CiaoSimpleResultLayout(
    title: String,
    description: String,
    icon: @Composable ColumnScope.() -> Unit,
    primaryButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    secondaryButton: @Composable (() -> Unit)? = null,
    secondaryError: String? = null,
) {
    Column(
        modifier = modifier
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        icon()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-25).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.extended.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.extended.textSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            primaryButton()

            if (secondaryButton != null) {
                secondaryButton()
                if (secondaryError != null) {
                    Text(
                        text = secondaryError,
                        modifier = Modifier
                            .fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
@Preview
fun CiaoSimpleSuccessLayoutLightPreview() {
    CiaoTheme(
        darkTheme = false
    ) {
        Surface {
            CiaoSimpleResultLayout(
                title = "Hello Success!",
                description = "Something about success operation",
                icon = {
                    CiaoSuccessImage()
                },
                primaryButton = {
                    CiaoButton(
                        text = "Next",
                        onClick = {},
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                },
                secondaryButton = {
                    CiaoButton(
                        text = "Back to home screen",
                        onClick = {},
                        style = CiaoButtonStyle.SECONDARY,
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                },
                secondaryError = "Error while resending an email"
            )
        }
    }
}

@Composable
@Preview
fun CiaoSimpleSuccessLayoutDarkPreview() {
    CiaoTheme(
        darkTheme = true
    ) {
        Surface {
            CiaoSimpleResultLayout(
                title = "Hello Success!",
                description = "Something about success operation",
                icon = {
                    CiaoSuccessImage()
                },
                primaryButton = {
                    CiaoButton(
                        text = "Next",
                        onClick = {},
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                },
                secondaryButton = {
                    CiaoButton(
                        text = "Back to home screen",
                        onClick = {},
                        style = CiaoButtonStyle.SECONDARY,
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                },
                secondaryError = "Error while resending an email"
            )
        }
    }
}