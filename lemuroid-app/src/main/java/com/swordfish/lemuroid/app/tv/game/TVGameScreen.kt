package com.swordfish.lemuroid.app.tv.game

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.swordfish.lemuroid.app.shared.game.BaseGameScreenViewModel
import com.swordfish.lemuroid.app.shared.game.GameSurface

@Composable
fun TVGameScreen(viewModel: BaseGameScreenViewModel) {
    GameSurface(viewModel, Modifier.fillMaxSize())
}
