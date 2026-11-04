package com.swordfish.lemuroid.app.mobile.feature.search

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.saveable
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import com.swordfish.lemuroid.lib.library.db.RetrogradeDatabase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class SearchViewModel(private val retrogradeDb: RetrogradeDatabase, savedState: SavedStateHandle) : ViewModel() {
    class Factory(val retrogradeDb: RetrogradeDatabase, val savedState: SavedStateHandle) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SearchViewModel(retrogradeDb, savedState) as T
        }
    }

    enum class UIState { Idle, Loading, Ready }

    @OptIn(SavedStateHandleSaveableApi::class)
    val query by savedState.saveable(saver = TextFieldState.Saver) { TextFieldState() }

    private val queryText = snapshotFlow { query.text.toString() }

    val searchResults =
        queryText
            .debounce(400.milliseconds)
            .flatMapLatest {
                Pager(PagingConfig(20)) { retrogradeDb.gameSearchDao().search(it) }.flow
            }
            .cachedIn(viewModelScope)

    val searchState: Flow<UIState> = queryText.flatMapLatest { searchStatesForQuery(it) }

    private fun searchStatesForQuery(query: String): Flow<UIState> {
        if (query.isEmpty()) {
            return flowOf(UIState.Idle)
        }

        return flow {
            emit(UIState.Loading)
            delay(500)
            emit(UIState.Ready)
        }
    }
}
