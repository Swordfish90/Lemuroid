package com.swordfish.lemuroid.app.mobile.feature.app

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidTheme

val LocalReservedBottomSpace = staticCompositionLocalOf { 0.dp }

@Composable
fun LemuroidApp(
    viewModel: LemuroidAppViewModel,
    content: @Composable () -> Unit,
) {
    val bottomSpace by viewModel.bottomSpace.collectAsState()
    val isPortrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT

    LemuroidTheme {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val reservedSpace = if (isPortrait) {
                bottomSpace.dp.coerceIn(0.dp, maxHeight * 0.5f)
            } else {
                0.dp
            }

            CompositionLocalProvider(LocalReservedBottomSpace provides reservedSpace) {
                Column(Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        content()
                    }
                    if (reservedSpace > 0.dp) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(reservedSpace)
                                .background(Color.Black),
                            contentAlignment = Alignment.Center,
                        ) {

                            IconButton(
                                onClick = viewModel::resetBottomSpace,
                                modifier = Modifier.focusProperties { canFocus = false },
                                colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White),
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = stringResource(R.string.reset_bottom_space)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
