package com.roko.designsystem.components.dialogs

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.roko.core.presentation.util.currentDeviceConfiguration

@Composable
fun CiaoAdaptiveDialogSheetLayout(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val configuration = currentDeviceConfiguration()
    if (configuration.isMobile) {
        CiaoBottomSheet(
            onDismiss = onDismiss,
            content = content,
            modifier = modifier
        )
    } else {
        CiaoDialogContent(
            onDismiss = onDismiss,
            content = content,
            modifier = modifier
        )
    }

}