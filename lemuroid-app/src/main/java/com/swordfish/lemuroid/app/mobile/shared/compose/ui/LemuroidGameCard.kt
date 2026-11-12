package com.swordfish.lemuroid.app.mobile.shared.compose.ui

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
    LemuroidCard(
        modifier = modifier,
        onClick = onClick,
        onLongClick = onLongClick,
        image = { LemuroidGameImage(game = game) },
        texts = { LemuroidGameTexts(game = game) },
    )
}
