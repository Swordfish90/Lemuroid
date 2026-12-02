package com.swordfish.lemuroid.app.mobile.feature.library

import android.content.Context
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.lib.library.GameSystem
import com.swordfish.lemuroid.lib.library.SystemID
import com.swordfish.lemuroid.lib.library.db.RetrogradeDatabase
import com.swordfish.lemuroid.lib.library.db.entity.Game
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** The library screen's tabs, in display order. */
enum class LibraryTab(
    @StringRes val labelId: Int,
    val routeArg: String,
) {
    ALL(R.string.library_all_games, "all"),
    SYSTEMS(R.string.title_systems, "systems"),
    FAVORITES(R.string.favorites, "favorites"),
    ;

    companion object {
        fun fromRouteArg(arg: String?): LibraryTab = values().firstOrNull { it.routeArg == arg } ?: ALL
    }
}

/** One console's games, for the Systems tab. */
data class SystemGroup(
    val systemId: String,
    val name: String,
    val games: List<Game>,
)

class LibraryViewModel(
    private val appContext: Context,
    retrogradeDb: RetrogradeDatabase,
) : ViewModel() {
    data class UiState(
        val allGames: List<Game> = emptyList(),
        val systems: List<SystemGroup> = emptyList(),
        val favorites: List<Game> = emptyList(),
        val isLoaded: Boolean = false,
    )

    val uiState: StateFlow<UiState> =
        retrogradeDb.gameDao().selectAllAlphabetical()
            .map { games ->
                UiState(
                    allGames = games,
                    systems = groupBySystem(games),
                    favorites = games.filter { it.isFavorite },
                    isLoaded = true,
                )
            }
            .flowOn(Dispatchers.IO)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState())

    private fun groupBySystem(games: List<Game>): List<SystemGroup> {
        return games
            .groupBy { it.systemId }
            .map { (systemId, systemGames) -> SystemGroup(systemId, systemName(systemId), systemGames) }
            .sortedBy { it.name.lowercase() }
    }

    private fun systemName(systemId: String): String {
        val system = runCatching { GameSystem.findById(systemId) }.getOrNull() ?: return systemId
        // The NES's full title is just "Nintendo", which reads oddly next to the other consoles.
        val titleId = if (system.id == SystemID.NES) system.shortTitleResId else system.titleResId
        return appContext.getString(titleId)
    }

    class Factory(
        private val appContext: Context,
        private val retrogradeDb: RetrogradeDatabase,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LibraryViewModel(appContext, retrogradeDb) as T
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
