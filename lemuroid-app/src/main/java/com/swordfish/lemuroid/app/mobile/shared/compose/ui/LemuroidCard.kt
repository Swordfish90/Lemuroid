package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import com.swordfish.lemuroid.app.mobile.shared.compose.utils.saveFocus

@Composable
fun LemuroidCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    image: @Composable () -> Unit,
    texts: @Composable () -> Unit,
) {
    val shape = CardDefaults.elevatedShape
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(targetValue = if (isFocused) 1.05f else 1f)

    ElevatedCard(
        modifier =
            modifier
                .saveFocus()
                .zIndex(if (isFocused) 1f else 0f)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .indication(interactionSource, ripple(focusRingShape = shape)),
        shape = shape,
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
