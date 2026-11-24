package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip

@Composable
fun LemuroidCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    image: @Composable () -> Unit,
    texts: @Composable () -> Unit,
) {
    val shape = CardDefaults.elevatedShape
    ElevatedCard(modifier = modifier, shape = shape) {
        Column(
            modifier =
                Modifier.combinedClickable(
                    interactionSource = null,
                    indication = ripple(focusRingShape = shape),
                    onClick = onClick,
                    onLongClick = onLongClick,
                ),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(shape),
            ) {
                image()
            }
            texts()
        }
    }
}
