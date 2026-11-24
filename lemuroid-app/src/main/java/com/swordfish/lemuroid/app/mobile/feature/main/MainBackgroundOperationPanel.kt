package com.swordfish.lemuroid.app.mobile.feature.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Downloading
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.app.mobile.shared.background.BackgroundOperation
import com.swordfish.lemuroid.app.mobile.shared.background.BackgroundOperationAction
import com.swordfish.lemuroid.app.shared.library.PendingOperationsMonitor

@Composable
fun MainBackgroundOperationPanel(
    operation: MainViewModel.ActiveBackgroundOperation?,
    onAction: (BackgroundOperationAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val icon =
        when (operation?.type) {
            PendingOperationsMonitor.Operation.LIBRARY_INDEX -> Icons.Outlined.Folder
            PendingOperationsMonitor.Operation.CORE_UPDATE -> Icons.Outlined.Downloading
            PendingOperationsMonitor.Operation.SAVES_SYNC_PERIODIC,
            PendingOperationsMonitor.Operation.SAVES_SYNC_ONE_SHOT,
            -> Icons.Outlined.CloudSync
            null -> Icons.Outlined.CloudSync
        }

    val presentation = operation?.details ?: BackgroundOperation("", "")
    BackgroundOperationNotification(presentation, icon, onAction, modifier)
}

@Composable
private fun BackgroundOperationNotification(
    presentation: BackgroundOperation,
    icon: ImageVector,
    onAction: (BackgroundOperationAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = BottomAppBarDefaults.containerColor,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = presentation.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = presentation.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                presentation.actions
                    .asReversed()
                    .forEach { action ->
                        TextButton(onClick = { onAction(action) }) {
                            Text(text = action.title, maxLines = 1)
                        }
                    }
            }
        }
    }
}
