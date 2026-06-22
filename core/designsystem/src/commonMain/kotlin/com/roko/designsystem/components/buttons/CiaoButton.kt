package com.roko.designsystem.components.buttons

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.roko.designsystem.theme.CiaoTheme
import com.roko.designsystem.theme.extended
import org.jetbrains.compose.ui.tooling.preview.Preview

enum class CiaoButtonStyle {
    PRIMARY,
    DESTRUCTIVE_PRIMARY,
    SECONDARY,
    DESTRUCTIVE_SECONDARY,
    TEXT
}

@Composable
fun CiaoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: CiaoButtonStyle = CiaoButtonStyle.PRIMARY,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: @Composable (() -> Unit)? = null,
) {

    val colors = when(style) {
        CiaoButtonStyle.PRIMARY -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.extended.disabledFill,
            disabledContentColor = MaterialTheme.colorScheme.extended.textDisabled,
        )
        CiaoButtonStyle.DESTRUCTIVE_PRIMARY -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
            disabledContainerColor = MaterialTheme.colorScheme.extended.disabledFill,
            disabledContentColor = MaterialTheme.colorScheme.extended.textDisabled,
        )
        CiaoButtonStyle.SECONDARY -> ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.extended.textSecondary,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = MaterialTheme.colorScheme.extended.textDisabled,
        )
        CiaoButtonStyle.DESTRUCTIVE_SECONDARY -> ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.error,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = MaterialTheme.colorScheme.extended.textDisabled,
        )
        CiaoButtonStyle.TEXT -> ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.tertiary,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = MaterialTheme.colorScheme.extended.textDisabled,
        )
    }

    val defaultBorderStroke = BorderStroke(
        width = 1.dp,
        color = MaterialTheme.colorScheme.extended.disabledOutline
    )

    val border = when {
        style == CiaoButtonStyle.PRIMARY && !enabled -> defaultBorderStroke
        style == CiaoButtonStyle.SECONDARY -> defaultBorderStroke
        style == CiaoButtonStyle.DESTRUCTIVE_PRIMARY && !enabled -> defaultBorderStroke
        style == CiaoButtonStyle.DESTRUCTIVE_SECONDARY -> {
            val borderColor = if (enabled) {
                MaterialTheme.colorScheme.extended.destructiveSecondaryOutline
            } else {
                MaterialTheme.colorScheme.extended.disabledOutline
            }
            BorderStroke(
                width = 1.dp,
                color = borderColor
            )
        }
        else -> null
    }

    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(8.dp),
        colors = colors,
        border = border
    ) {
        Box (
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(6.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(15.dp),
                    strokeWidth = 1.5.dp,
                    color = LocalContentColor.current
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(
                    8.dp,
                    Alignment.CenterHorizontally
                ),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.alpha(
                    if (isLoading) 0f else 1f
                )
            ) {
                leadingIcon?.invoke()
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Preview
@Composable
private fun CiaoButtonPrimaryPreview() {
    CiaoTheme(
        darkTheme = true
    ) {
        CiaoButton(
            text = "Hello world",
            onClick = {},
            style = CiaoButtonStyle.PRIMARY
        )
    }
}

@Preview
@Composable
private fun CiaoButtonSecondaryPreview() {
    CiaoTheme(
        darkTheme = true
    ) {
        CiaoButton(
            text = "Hello world",
            onClick = {},
            style = CiaoButtonStyle.SECONDARY
        )
    }
}

@Preview
@Composable
private fun CiaoButtonDestructivePrimaryPreview() {
    CiaoTheme(
        darkTheme = true
    ) {
        CiaoButton(
            text = "Hello world",
            onClick = {},
            style = CiaoButtonStyle.DESTRUCTIVE_PRIMARY
        )
    }
}

@Preview
@Composable
private fun CiaoButtonDestructiveSecondaryPreview() {
    CiaoTheme(
        darkTheme = true
    ) {
        CiaoButton(
            text = "Hello world",
            onClick = {},
            style = CiaoButtonStyle.DESTRUCTIVE_SECONDARY
        )
    }
}

@Preview
@Composable
private fun CiaoButtonTextPreview() {
    CiaoTheme(
        darkTheme = false
    ){
        CiaoButton(
            text = "Hello world",
            onClick = {},
            style = CiaoButtonStyle.TEXT
        )
    }
}