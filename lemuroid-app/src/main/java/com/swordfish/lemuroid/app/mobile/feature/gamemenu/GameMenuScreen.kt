package com.swordfish.lemuroid.app.mobile.feature.gamemenu

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.swordfish.lemuroid.app.mobile.shared.compose.utils.FocusRestore
import com.swordfish.lemuroid.app.mobile.shared.compose.utils.restoreFocusOnEnter

@Composable
fun GameMenuScreen(content: @Composable () -> Unit) {
    FocusRestore {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .restoreFocusOnEnter()
                    .focusGroup()
        ) {
            content()
        }
    }
}
