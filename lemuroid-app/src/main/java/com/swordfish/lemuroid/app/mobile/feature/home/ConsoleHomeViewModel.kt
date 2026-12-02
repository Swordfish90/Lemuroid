package com.swordfish.lemuroid.app.mobile.feature.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.swordfish.lemuroid.app.shared.library.PendingOperationsMonitor
import com.swordfish.lemuroid.lib.library.db.RetrogradeDatabase
import com.swordfish.lemuroid.lib.library.db.entity.Game
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

/** Data for the console-style home screen: every game in one row, recently played first. */
class ConsoleHomeViewModel(
    appContext: Context,
    retrogradeDb: RetrogradeDatabase,
) : ViewModel() {
    data class UiState(
        val games: List<Game> = emptyList(),
        val isLoaded: Boolean = false,
        val indexInProgress: Boolean = false,
    )

    val uiState: StateFlow<UiState> =
        combine(
            retrogradeDb.gameDao().selectAllForHome(),
            PendingOperationsMonitor(appContext).anyLibraryOperationInProgress(),
        ) { games, indexing -> UiState(games = games, isLoaded = true, indexInProgress = indexing) }
            .flowOn(Dispatchers.IO)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState())

    class Factory(
        private val appContext: Context,
        private val retrogradeDb: RetrogradeDatabase,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ConsoleHomeViewModel(appContext, retrogradeDb) as T
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
