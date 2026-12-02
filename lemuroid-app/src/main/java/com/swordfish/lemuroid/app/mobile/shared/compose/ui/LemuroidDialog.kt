package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog as MaterialAlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog as ComposeDialog
import androidx.compose.ui.window.DialogProperties
import com.swordfish.lemuroid.app.mobile.feature.app.LocalReservedBottomSpace

@Composable
fun LemuroidAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
) {
    MaterialAlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        modifier = modifier.padding(bottom = LocalReservedBottomSpace.current),
        dismissButton = dismissButton,
        title = title,
        text = text,
    )
}

@Composable
fun LemuroidDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(),
    content: @Composable () -> Unit,
) {
    ComposeDialog(onDismissRequest = onDismissRequest, properties = properties) {
        Box(
            modifier = Modifier.fillMaxSize().padding(bottom = LocalReservedBottomSpace.current),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}
