package com.swordfish.lemuroid.app.mobile.feature.library

import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.feature.home.ConsoleColors
import com.swordfish.lemuroid.app.mobile.feature.home.ConsoleGameTile
import com.swordfish.lemuroid.app.mobile.feature.home.ConsoleGameTitle
import com.swordfish.lemuroid.app.mobile.feature.home.ConsoleSelectable
import com.swordfish.lemuroid.app.mobile.feature.home.RequestInitialFocus
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidGameImage
import com.swordfish.lemuroid.lib.library.db.entity.Game

private val GAME_CELL = 150.dp
private val SYSTEM_CELL = 260.dp

/**
 * The full library in the console style, with three tabs: every game A-Z, games grouped by
 * console, and favourites. L1/R1 (or tapping a tab) switches tabs; B goes back.
 */
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    initialTab: LibraryTab,
    startWithSearch: Boolean,
    onGameClick: (Game) -> Unit,
    onGameLongClick: (Game) -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    var openSystemId by rememberSaveable { mutableStateOf<String?>(null) }
    var searchActive by rememberSaveable { mutableStateOf(startWithSearch) }
    var query by rememberSaveable { mutableStateOf("") }
    val openSystem = state.systems.firstOrNull { it.systemId == openSystemId }

    BackHandler(enabled = openSystemId != null) { openSystemId = null }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(ConsoleColors.BACKGROUND)
                .systemBarsPadding()
                .onPreviewKeyEvent { event ->
                    val step =
                        when (event.nativeKeyEvent.keyCode) {
                            KeyEvent.KEYCODE_BUTTON_L1 -> -1
                            KeyEvent.KEYCODE_BUTTON_R1 -> 1
                            else -> return@onPreviewKeyEvent false
                        }
                    if (event.type == KeyEventType.KeyUp) {
                        val tabs = LibraryTab.values()
                        tab = tabs[(tab.ordinal + step + tabs.size) % tabs.size]
                        openSystemId = null
                    }
                    true
                },
    ) {
        TabsRow(
            selected = tab,
            onSelect = {
                tab = it
                openSystemId = null
            },
            onSearch = {
                tab = LibraryTab.ALL
                openSystemId = null
                searchActive = true
            },
        )
        Divider()

        Box(modifier = Modifier.weight(1f)) {
            when {
                !state.isLoaded -> Unit
                tab == LibraryTab.ALL && searchActive ->
                    SearchableGames(
                        games = state.allGames,
                        query = query,
                        onQueryChange = { query = it },
                        onGameClick = onGameClick,
                        onGameLongClick = onGameLongClick,
                    )
                tab == LibraryTab.ALL -> GamesGrid(state.allGames, "all", onGameClick, onGameLongClick)
                tab == LibraryTab.FAVORITES ->
                    if (state.favorites.isEmpty()) {
                        EmptyMessage(R.string.library_no_favorites)
                    } else {
                        GamesGrid(state.favorites, "favorites", onGameClick, onGameLongClick)
                    }
                openSystem != null -> GamesGrid(openSystem.games, openSystem.systemId, onGameClick, onGameLongClick)
                else -> SystemsGrid(state.systems, onOpen = { openSystemId = it.systemId })
            }
        }

        Divider()
        ButtonHints()
    }
}

@Composable
private fun TabsRow(
    selected: LibraryTab,
    onSelect: (LibraryTab) -> Unit,
    onSearch: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(36.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ButtonChip("L")
        LibraryTab.values().forEach { tab ->
            val isSelected = tab == selected
            Column(
                // Tabs are for touch; controllers switch them with L/R, so the d-pad stays in the grid.
                modifier =
                    Modifier
                        .focusProperties { canFocus = false }
                        .clickable { onSelect(tab) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(tab.labelId),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isSelected) ConsoleColors.ACCENT else ConsoleColors.SECONDARY_TEXT,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier =
                        Modifier
                            .width(96.dp)
                            .height(3.dp)
                            .background(if (isSelected) ConsoleColors.ACCENT else Color.Transparent),
                )
            }
        }
        ButtonChip("R")
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = stringResource(R.string.title_search),
            tint = ConsoleColors.SECONDARY_TEXT,
            modifier =
                Modifier
                    .focusProperties { canFocus = false }
                    .clickable(onClick = onSearch)
                    .padding(6.dp)
                    .size(26.dp),
        )
    }
}

@Composable
private fun ButtonChip(label: String) {
    Box(
        modifier =
            Modifier
                .background(ConsoleColors.BUTTON_BACKGROUND, RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = ConsoleColors.SECONDARY_TEXT)
    }
}

@Composable
private fun Divider() {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(1.dp)
                .background(ConsoleColors.DIVIDER),
    )
}

/** All games with a search box above; the grid narrows to titles containing the search text. */
@Composable
private fun SearchableGames(
    games: List<Game>,
    query: String,
    onQueryChange: (String) -> Unit,
    onGameClick: (Game) -> Unit,
    onGameLongClick: (Game) -> Unit,
) {
    val fieldFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val filtered = remember(games, query) { games.filter { it.title.contains(query.trim(), ignoreCase = true) } }

    LaunchedEffect(Unit) {
        runCatching { fieldFocus.requestFocus() }
        keyboard?.show()
    }

    Column {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            placeholder = { Text(stringResource(R.string.library_search_hint)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions =
                KeyboardActions(onDone = {
                    keyboard?.hide()
                    focusManager.moveFocus(FocusDirection.Down)
                }),
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = ConsoleColors.ACCENT,
                    unfocusedBorderColor = ConsoleColors.DIVIDER,
                    focusedLeadingIconColor = ConsoleColors.ACCENT,
                    unfocusedLeadingIconColor = ConsoleColors.SECONDARY_TEXT,
                    focusedPlaceholderColor = ConsoleColors.SECONDARY_TEXT,
                    unfocusedPlaceholderColor = ConsoleColors.SECONDARY_TEXT,
                    cursorColor = ConsoleColors.ACCENT,
                ),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(start = 40.dp, end = 40.dp, top = 12.dp)
                    .focusRequester(fieldFocus),
        )
        if (filtered.isEmpty()) {
            EmptyMessage(R.string.library_no_results)
        } else {
            // Focus stays in the search box while typing; the d-pad or Done moves into the grid.
            GamesGrid(filtered, "search", onGameClick, onGameLongClick, autoFocus = false)
        }
    }
}

/** A grid of covers with the selected game's name above it. [listKey] resets the selection. */
@Composable
private fun GamesGrid(
    games: List<Game>,
    listKey: String,
    onGameClick: (Game) -> Unit,
    onGameLongClick: (Game) -> Unit,
    autoFocus: Boolean = true,
) {
    var selectedIndex by remember(listKey) { mutableIntStateOf(0) }
    val firstTileFocus = remember(listKey) { FocusRequester() }
    RequestInitialFocus(key = listKey.takeIf { autoFocus && games.isNotEmpty() }, target = firstTileFocus)

    Column {
        ConsoleGameTitle(
            game = games.getOrNull(selectedIndex),
            modifier = Modifier.padding(start = 40.dp, end = 40.dp, top = 12.dp),
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(GAME_CELL),
            contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(games, key = { _, game -> game.id }) { index, game ->
                ConsoleGameTile(
                    game = game,
                    modifier =
                        Modifier
                            .aspectRatio(1f)
                            .then(if (index == 0) Modifier.focusRequester(firstTileFocus) else Modifier),
                    onFocused = { selectedIndex = index },
                    onClick = { onGameClick(game) },
                    onLongClick = { onGameLongClick(game) },
                )
            }
        }
    }
}

@Composable
private fun SystemsGrid(
    systems: List<SystemGroup>,
    onOpen: (SystemGroup) -> Unit,
) {
    val firstCardFocus = remember { FocusRequester() }
    RequestInitialFocus(key = systems.firstOrNull()?.systemId, target = firstCardFocus)

    LazyVerticalGrid(
        columns = GridCells.Adaptive(SYSTEM_CELL),
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        itemsIndexed(systems, key = { _, system -> system.systemId }) { index, system ->
            SystemCard(
                system = system,
                modifier = if (index == 0) Modifier.focusRequester(firstCardFocus) else Modifier,
                onClick = { onOpen(system) },
            )
        }
    }
}

/** A console's card: one big cover and two small ones beside it, with the console's name. */
@Composable
private fun SystemCard(
    system: SystemGroup,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    ConsoleSelectable(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        background = ConsoleColors.CARD_BACKGROUND,
        onClick = onClick,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CoverOrBlank(system.games.getOrNull(0), Modifier.weight(2f))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CoverOrBlank(system.games.getOrNull(1), Modifier.fillMaxWidth())
                    CoverOrBlank(system.games.getOrNull(2), Modifier.fillMaxWidth())
                }
            }
            Text(
                text = system.name,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                text = pluralStringResource(R.plurals.library_game_count, system.games.size, system.games.size),
                style = MaterialTheme.typography.bodySmall,
                color = ConsoleColors.SECONDARY_TEXT,
            )
        }
    }
}

@Composable
private fun CoverOrBlank(
    game: Game?,
    modifier: Modifier,
) {
    Box(
        modifier =
            modifier
                .aspectRatio(1f)
                .background(ConsoleColors.TILE_BACKGROUND, RoundedCornerShape(4.dp)),
    ) {
        if (game != null) LemuroidGameImage(game = game)
    }
}

@Composable
private fun EmptyMessage(textId: Int) {
    Box(modifier = Modifier.fillMaxSize().padding(48.dp), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(textId),
            style = MaterialTheme.typography.titleMedium,
            color = ConsoleColors.SECONDARY_TEXT,
        )
    }
}

/** Controller hints along the bottom, like a console's footer. */
@Composable
private fun ButtonHints() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Hint("L / R", R.string.library_hint_tabs)
        Hint("Y", R.string.library_hint_options)
        Hint("B", R.string.library_hint_back)
        Hint("A", R.string.library_hint_play)
    }
}

@Composable
private fun Hint(
    button: String,
    labelId: Int,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier =
                Modifier
                    .size(width = if (button.length > 1) 40.dp else 22.dp, height = 22.dp)
                    .background(Color.White, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = button, style = MaterialTheme.typography.labelSmall, color = ConsoleColors.BACKGROUND)
        }
        Text(
            text = stringResource(labelId),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}
