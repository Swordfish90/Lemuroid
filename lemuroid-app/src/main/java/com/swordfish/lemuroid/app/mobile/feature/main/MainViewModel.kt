package com.swordfish.lemuroid.app.mobile.feature.main

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.swordfish.lemuroid.app.mobile.shared.background.BackgroundOperation
import com.swordfish.lemuroid.app.mobile.shared.background.BackgroundOperationAction
import com.swordfish.lemuroid.app.mobile.shared.background.BackgroundOperationFactory
import com.swordfish.lemuroid.app.shared.library.PendingOperationsMonitor
import com.swordfish.lemuroid.lib.core.CoreUpdater
import com.swordfish.lemuroid.lib.savesync.SaveSyncManager
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlin.time.Duration.Companion.seconds

class MainViewModel(
    private val appContext: Context,
    private val saveSyncManager: SaveSyncManager,
    coreUpdater: CoreUpdater,
) : ViewModel() {
    class Factory(
        private val appContext: Context,
        private val saveSyncManager: SaveSyncManager,
        private val coreUpdater: CoreUpdater,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            MainViewModel(appContext, saveSyncManager, coreUpdater) as T
    }

    data class ActiveBackgroundOperation(
        val type: PendingOperationsMonitor.Operation,
        val details: BackgroundOperation,
    )

    data class UiState(
        val operationInProgress: Boolean = false,
        val saveSyncEnabled: Boolean = false,
        val backgroundOperation: ActiveBackgroundOperation? = null,
    )

    private val saveSyncEnabledFlow = MutableStateFlow(false)
    private val operationFactory = BackgroundOperationFactory(appContext)
    private val openStoreAction = coreUpdater.openStoreAction(appContext)

    private val gameLaunchChannel = Channel<Unit>(Channel.CONFLATED)
    val gameLaunches = gameLaunchChannel.receiveAsFlow()

    val state = buildStateFlow()

    fun onGameLaunched() {
        gameLaunchChannel.trySend(Unit)
    }

    @OptIn(FlowPreview::class)
    private fun buildStateFlow(): StateFlow<UiState> {
        val operationsMonitor = PendingOperationsMonitor(appContext)

        val pendingOperationsFlow =
            operationsMonitor
                .activeOperations()
                .map { it.isNotEmpty() }
                .distinctUntilChanged()
                .onStart { emit(true) }

        val currentOperationFlow =
            operationsMonitor
                .activeOperations()
                .map { operations ->
                    val current = operations.firstOrNull() ?: return@map null
                    ActiveBackgroundOperation(
                        type = current.operation,
                        details = operationFactory.create(current, openStoreAction),
                    )
                }.debounce(1.seconds)

        val combinedFlows =
            combine(
                saveSyncEnabledFlow,
                pendingOperationsFlow,
                currentOperationFlow,
            ) { saveSyncEnabled, pendingOperations, backgroundOperation ->
                UiState(
                    operationInProgress = pendingOperations,
                    backgroundOperation = backgroundOperation,
                    saveSyncEnabled = saveSyncEnabled,
                )
            }

        return combinedFlows
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Lazily,
                initialValue = UiState(),
            )
    }

    fun refreshSaveSyncEnabled() {
        val current = saveSyncManager.isSupported() && saveSyncManager.isConfigured()
        saveSyncEnabledFlow.value = current
    }

    fun onBackgroundOperationAction(action: BackgroundOperationAction) {
        runCatching { action.intent.send() }
    }
}
