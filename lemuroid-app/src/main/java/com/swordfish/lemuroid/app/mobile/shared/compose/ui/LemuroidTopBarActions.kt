package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.swordfish.lemuroid.R

@Composable
fun LemuroidActionHelp(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.Outlined.Info, contentDescription = stringResource(R.string.mobile_settings_help))
    }
}

@Composable
fun LemuroidActionSync(
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(Icons.Outlined.CloudSync, contentDescription = stringResource(R.string.save_sync))
    }
}
