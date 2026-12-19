package com.swordfish.lemuroid.app.mobile.feature.search

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidEmptyView
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidGameListRow
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidScaffold
import com.swordfish.lemuroid.app.mobile.shared.compose.utils.saveFocus
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidSearchView
import com.swordfish.lemuroid.app.mobile.shared.compose.utils.games
import com.swordfish.lemuroid.lib.library.db.entity.Game

@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    commonActions: @Composable RowScope.() -> Unit,
    viewModel: SearchViewModel,
    onGameClick: (Game) -> Unit,
    onGameLongClick: (Game) -> Unit,
    onGameFavoriteToggle: (Game, Boolean) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(focusRequester) { focusRequester.requestFocus() }

    val searchResults = viewModel.searchResults.collectAsLazyPagingItems()
    val searchState = viewModel.searchState.collectAsState(SearchViewModel.UIState.Idle).value

    LemuroidScaffold(
        modifier = modifier,
        navController = navController,
        title = { LemuroidSearchView(viewModel.query, modifier = Modifier.focusRequester(focusRequester)) },
        loading = searchState == SearchViewModel.UIState.Loading,
        autoFocusContent = false,
        actions = commonActions,
        content = { padding ->
            SearchScreenContent(
                modifier = Modifier.padding(padding),
                searchGames = searchResults,
                onGameClick = onGameClick,
                onGameLongClick = onGameLongClick,
                onGameFavoriteToggle = onGameFavoriteToggle,
                searchState = searchState,
            )
        },
    )
}

@Composable
private fun SearchScreenContent(
    modifier: Modifier = Modifier,
    searchGames: LazyPagingItems<Game>,
    onGameClick: (Game) -> Unit,
    onGameLongClick: (Game) -> Unit,
    onGameFavoriteToggle: (Game, Boolean) -> Unit,
    searchState: SearchViewModel.UIState,
) {
    AnimatedContent(
        targetState = searchState,
        label = "SearchContent",
        transitionSpec = { fadeIn() togetherWith fadeOut() },
    ) { state ->
        when (state) {
            SearchViewModel.UIState.Idle -> {
                SearchEmptyView(modifier, stringResource(R.string.game_page_search_suggestion))
            }
            SearchViewModel.UIState.Loading -> {
                SearchEmptyView(modifier, "")
            }
            SearchViewModel.UIState.Ready if searchGames.itemCount == 0 -> {
                SearchEmptyView(modifier, stringResource(id = R.string.empty_view_default))
            }
            else -> {
                SearchResultsView(
                    modifier,
                    searchGames,
                    onGameClick,
                    onGameLongClick,
                    onGameFavoriteToggle,
                )
            }
        }
    }
}

@Composable
private fun SearchResultsView(
    modifier: Modifier,
    games: LazyPagingItems<Game>,
    onGameClick: (Game) -> Unit,
    onGameLongClick: (Game) -> Unit,
    onGameFavoriteToggle: (Game, Boolean) -> Unit,
) {
    LazyColumn(modifier = modifier) {
        games(games) { game ->
            game ?: return@games

            LemuroidGameListRow(
                modifier = Modifier.saveFocus().animateItem(),
                game = game,
                onClick = { onGameClick(game) },
                onLongClick = { onGameLongClick(game) },
                onFavoriteToggle = { isFavorite ->
                    onGameFavoriteToggle(game, isFavorite)
                },
            )
        }
    }
}

@Composable
private fun SearchEmptyView(
    modifier: Modifier,
    text: String,
) {
    LemuroidEmptyView(
        modifier = modifier,
        text = text,
    )
}
