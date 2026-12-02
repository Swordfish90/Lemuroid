package com.swordfish.lemuroid.app.mobile.feature.home

import android.Manifest
import android.content.pm.PackageManager
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.feature.library.LibraryTab
import com.swordfish.lemuroid.app.mobile.feature.main.MainRoute
import com.swordfish.lemuroid.lib.library.SystemID
import com.swordfish.lemuroid.lib.library.db.entity.Game
import kotlinx.coroutines.delay
import java.util.Date

private val TILE_SIZE = 210.dp
private val BUTTON_SIZE = 72.dp
private const val CLOCK_REFRESH_MS = 15_000L

/** How many games the home row shows before the "All games" tile, like a console's home. */
private const val CAROUSEL_GAMES = 12

/** Where a round shortcut button leads. */
private sealed interface ShortcutTarget {
    data class Route(val route: MainRoute) : ShortcutTarget

    data class Library(val tab: LibraryTab, val search: Boolean = false) : ShortcutTarget
}

/** A shortcut in the round button row under the games. */
private data class HomeShortcut(
    val icon: ImageVector,
    @StringRes val labelId: Int,
    val tint: Color,
    val target: ShortcutTarget,
)

private val SHORTCUTS =
    listOf(
        HomeShortcut(
            Icons.Filled.VideogameAsset,
            R.string.title_systems,
            Color(0xFFFF5A5F),
            ShortcutTarget.Library(LibraryTab.SYSTEMS),
        ),
        HomeShortcut(Icons.Filled.Favorite, R.string.favorites, Color(0xFFFF8FB8), ShortcutTarget.Library(LibraryTab.FAVORITES)),
        HomeShortcut(
            Icons.Filled.Search,
            R.string.title_search,
            ConsoleColors.ACCENT,
            ShortcutTarget.Library(LibraryTab.ALL, search = true),
        ),
        HomeShortcut(
            Icons.Filled.SportsEsports,
            R.string.home_button_controllers,
            Color(0xFFFFB648),
            ShortcutTarget.Route(MainRoute.SETTINGS_INPUT_DEVICES),
        ),
        HomeShortcut(
            Icons.Filled.Settings,
            R.string.title_settings,
            Color(0xFFD6D7DB),
            ShortcutTarget.Route(MainRoute.SETTINGS),
        ),
    )

/**
 * Console-style home: a row of large covers (the 12 most recently played, topped up A-Z, then an
 * "All games" tile) with the selected game's name above it, and round shortcut buttons below.
 * Works with touch and with a controller: the d-pad moves, A plays, X or Y opens the game's options.
 */
@Composable
fun ConsoleHomeScreen(
    viewModel: ConsoleHomeViewModel,
    onGameClick: (Game) -> Unit,
    onGameLongClick: (Game) -> Unit,
    onOpenRoute: (MainRoute) -> Unit,
    onOpenLibrary: (tab: LibraryTab, search: Boolean) -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    RequestMicrophoneForDsGames(state.games)

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(ConsoleColors.BACKGROUND)
                .systemBarsPadding(),
    ) {
        HomeTopRow(indexInProgress = state.indexInProgress)
        Spacer(modifier = Modifier.weight(1f))

        if (state.isLoaded && state.games.isEmpty()) {
            NoGamesMessage()
        } else {
            GamesCarousel(
                games = state.games.take(CAROUSEL_GAMES),
                onGameClick = onGameClick,
                onGameLongClick = onGameLongClick,
                onAllGames = { onOpenLibrary(LibraryTab.ALL, false) },
            )
        }

        Spacer(modifier = Modifier.weight(1f))
        ShortcutsRow(
            onOpen = { target ->
                when (target) {
                    is ShortcutTarget.Route -> onOpenRoute(target.route)
                    is ShortcutTarget.Library -> onOpenLibrary(target.tab, target.search)
                }
            },
        )
        Spacer(modifier = Modifier.height(20.dp))
    }
}

/**
 * DS games use the microphone (blowing, shouting). The old home screen asked for the permission
 * with a card; ask directly once the library contains DS games, so in-game microphone works.
 */
@Composable
private fun RequestMicrophoneForDsGames(games: List<Game>) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val hasDsGames = games.any { it.systemId == SystemID.NDS.dbname }

    LaunchedEffect(hasDsGames) {
        val granted =
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        if (hasDsGames && !granted) launcher.launch(Manifest.permission.RECORD_AUDIO)
    }
}

@Composable
private fun HomeTopRow(indexInProgress: Boolean) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.home_console_title),
            style = MaterialTheme.typography.titleMedium,
            color = ConsoleColors.SECONDARY_TEXT,
        )
        Spacer(modifier = Modifier.weight(1f))
        if (indexInProgress) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ConsoleColors.ACCENT, strokeWidth = 2.dp)
            Spacer(modifier = Modifier.size(16.dp))
        }
        Clock()
    }
}

@Composable
private fun Clock() {
    val context = LocalContext.current
    val time by produceState(initialValue = DateFormat.getTimeFormat(context).format(Date())) {
        while (true) {
            value = DateFormat.getTimeFormat(context).format(Date())
            delay(CLOCK_REFRESH_MS)
        }
    }
    Text(text = time, style = MaterialTheme.typography.titleLarge, color = Color.White)
}

@Composable
private fun GamesCarousel(
    games: List<Game>,
    onGameClick: (Game) -> Unit,
    onGameLongClick: (Game) -> Unit,
    onAllGames: () -> Unit,
) {
    // games.size means the "All games" tile is selected.
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val firstTileFocus = remember { FocusRequester() }
    val listState = rememberLazyListState()

    // Start on the first (most recently played) game, as a console does after closing a game.
    val firstGameId = games.firstOrNull()?.id
    LaunchedEffect(firstGameId) {
        if (firstGameId == null) return@LaunchedEffect
        selectedIndex = 0
        listState.scrollToItem(0)
    }
    RequestInitialFocus(key = firstGameId, target = firstTileFocus)

    Column {
        val selectedGame = games.getOrNull(selectedIndex)
        if (selectedIndex == games.size) {
            AllGamesTitle()
        } else {
            ConsoleGameTitle(selectedGame ?: games.firstOrNull(), Modifier.padding(start = 52.dp, end = 52.dp, bottom = 4.dp))
        }

        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 48.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            itemsIndexed(games, key = { _, game -> game.id }) { index, game ->
                ConsoleGameTile(
                    game = game,
                    modifier =
                        Modifier
                            .size(TILE_SIZE)
                            .then(if (index == 0) Modifier.focusRequester(firstTileFocus) else Modifier),
                    onFocused = { selectedIndex = index },
                    onClick = { onGameClick(game) },
                    onLongClick = { onGameLongClick(game) },
                )
            }
            item(key = "all-games") {
                AllGamesTile(onFocused = { selectedIndex = games.size }, onClick = onAllGames)
            }
        }
    }
}

@Composable
private fun AllGamesTitle() {
    Column(modifier = Modifier.padding(start = 52.dp, end = 52.dp, bottom = 4.dp)) {
        Text(
            text = stringResource(R.string.library_all_games),
            style = MaterialTheme.typography.headlineSmall,
            color = ConsoleColors.ACCENT,
        )
        Text(text = "", style = MaterialTheme.typography.bodyMedium)
    }
}

/** The tile at the end of the home row that opens the full library. */
@Composable
private fun AllGamesTile(
    onFocused: () -> Unit,
    onClick: () -> Unit,
) {
    ConsoleSelectable(
        modifier = Modifier.size(TILE_SIZE),
        background = ConsoleColors.CARD_BACKGROUND,
        onFocused = onFocused,
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Filled.Apps,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(64.dp),
            )
            Text(
                text = stringResource(R.string.library_all_games),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

@Composable
private fun ShortcutsRow(onOpen: (ShortcutTarget) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
    ) {
        SHORTCUTS.forEach { shortcut ->
            ShortcutButton(shortcut, onClick = { onOpen(shortcut.target) })
        }
    }
}

@Composable
private fun ShortcutButton(
    shortcut: HomeShortcut,
    onClick: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val label = stringResource(shortcut.labelId)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ConsoleSelectable(
            modifier = Modifier.size(BUTTON_SIZE),
            shape = CircleShape,
            outline = 3.dp,
            background = ConsoleColors.BUTTON_BACKGROUND,
            onFocused = { isFocused = true },
            onClick = onClick,
        ) { focused ->
            isFocused = focused
            Icon(
                imageVector = shortcut.icon,
                contentDescription = label,
                tint = shortcut.tint,
                modifier = Modifier.size(32.dp).align(Alignment.Center),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isFocused) Color.White else ConsoleColors.SECONDARY_TEXT,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun NoGamesMessage() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.home_empty_title),
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
        )
        Text(
            text = stringResource(R.string.home_console_no_games),
            style = MaterialTheme.typography.bodyLarge,
            color = ConsoleColors.SECONDARY_TEXT,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
