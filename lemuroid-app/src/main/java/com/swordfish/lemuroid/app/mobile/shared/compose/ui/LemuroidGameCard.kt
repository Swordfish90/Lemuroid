package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.foundation.combinedClickable
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.swordfish.lemuroid.lib.library.db.entity.Game

@Composable
fun LemuroidGameCard(
    modifier: Modifier = Modifier,
    game: Game,
    onClick: () -> Unit = { },
    onLongClick: () -> Unit = { },
) {
    val shape = CardDefaults.elevatedShape
    ElevatedCard(
        modifier =
            modifier.combinedClickable(
                interactionSource = null,
                indication = ripple(focusRingShape = shape),
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        shape = shape,
    ) {
        LemuroidGameImage(game = game)
        LemuroidGameTexts(game = game)
    }
}
