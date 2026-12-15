package com.swordfish.lemuroid.app.mobile.shared.compose.utils

import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.runtime.Composable
import androidx.paging.compose.LazyPagingItems
import com.swordfish.lemuroid.app.mobile.shared.compose.layout.LazyWeightedGridScope
import com.swordfish.lemuroid.lib.library.CoverArtPolicy
import com.swordfish.lemuroid.lib.library.db.entity.Game

fun LazyListScope.games(
    games: LazyPagingItems<Game>,
    baseKey: String = "game",
    content: @Composable LazyItemScope.(Game?) -> Unit,
) {
    items(
        count = games.itemCount,
        contentType = { "game" },
        key = { index ->
            games.peekOrNull(index)?.let { "$baseKey:${it.id}" } ?: "$baseKey:placeholder:$index"
        },
    ) { index ->
        content(games.getOrNull(index))
    }
}

fun LazyWeightedGridScope.games(
    games: LazyPagingItems<Game>,
    baseKey: String = "games",
    content: @Composable LazyGridItemScope.(Game?) -> Unit,
) {
    items(
        count = games.itemCount,
        key = { index ->
            games.peekOrNull(index)?.let { "$baseKey:game:${it.id}" } ?: "$baseKey:placeholder:$index"
        },
        contentType = { "game" },
        itemRowWeight = { index ->
            games.peekOrNull(index)?.let(CoverArtPolicy::aspectRatio) ?: 1f
        },
    ) { index ->
        content(games.getOrNull(index))
    }
}

fun <T : Any> LazyPagingItems<T>.getOrNull(index: Int): T? = if (index in 0 until itemCount) get(index) else null

private fun <T : Any> LazyPagingItems<T>.peekOrNull(index: Int): T? = if (index in 0 until itemCount) peek(index) else null
