package com.swordfish.lemuroid.app.mobile.feature.games

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidEmptyView
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidGameListRow
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidScaffold
import com.swordfish.lemuroid.app.mobile.shared.compose.utils.saveFocus
import com.swordfish.lemuroid.app.mobile.shared.compose.utils.games
import com.swordfish.lemuroid.lib.library.db.entity.Game

@Composable
fun GamesScreen(
    modifier: Modifier = Modifier,
    viewModel: GamesViewModel,
    onGameClick: (Game) -> Unit,
    onGameLongClick: (Game) -> Unit,
    onGameFavoriteToggle: (Game, Boolean) -> Unit,
    navController: NavController,
) {
    LemuroidScaffold(
        modifier = modifier,
        navController = navController,
        title = { Text(stringResource(R.string.title_games)) },
        content = { padding ->
            GamesScreenContent(
                modifier = Modifier.padding(padding),
                viewModel = viewModel,
                onGameClick = onGameClick,
                onGameLongClick = onGameLongClick,
                onGameFavoriteToggle = onGameFavoriteToggle,
            )
        },
    )
}

@Composable
private fun GamesScreenContent(
    modifier: Modifier = Modifier,
    viewModel: GamesViewModel,
    onGameClick: (Game) -> Unit,
    onGameLongClick: (Game) -> Unit,
    onGameFavoriteToggle: (Game, Boolean) -> Unit,
) {
    val games = viewModel.games.collectAsLazyPagingItems()

    if (games.itemCount == 0) {
        LemuroidEmptyView(modifier = modifier)
        return
    }

    LazyColumn(modifier = modifier.fillMaxSize()) {
        games(games) { game ->
            game ?: return@games

            LemuroidGameListRow(
                modifier = Modifier.saveFocus().animateItem(),
                game = game,
                onClick = { onGameClick(game) },
                onLongClick = { onGameLongClick(game) },
                onFavoriteToggle = { isFavorite -> onGameFavoriteToggle(game, isFavorite) },
            )
        }
    }
}
