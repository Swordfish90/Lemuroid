package com.swordfish.lemuroid.app.mobile.feature.home

import android.Manifest
import android.app.Notification
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.shared.NotificationsManager
import com.swordfish.lemuroid.app.shared.library.PendingOperationsMonitor
import com.swordfish.lemuroid.app.shared.settings.StorageFrameworkPickerLauncher
import com.swordfish.lemuroid.common.paging.buildFlowPaging
import com.swordfish.lemuroid.lib.core.CoresSelection
import com.swordfish.lemuroid.lib.core.CoreUpdater
import com.swordfish.lemuroid.lib.library.CoreID
import com.swordfish.lemuroid.lib.library.SystemID
import com.swordfish.lemuroid.lib.library.db.RetrogradeDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
class HomeViewModel(
    private val appContext: Context,
    retrogradeDb: RetrogradeDatabase,
    private val coresSelection: CoresSelection,
    coreUpdater: CoreUpdater,
    private val notificationsManager: NotificationsManager,
) : ViewModel() {
    companion object {
        val DEBOUNCE_DURATION = 100.milliseconds
    }

    class Factory(
        val appContext: Context,
        val retrogradeDb: RetrogradeDatabase,
        val coresSelection: CoresSelection,
        val coreUpdater: CoreUpdater,
        val notificationsManager: NotificationsManager,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(appContext, retrogradeDb, coresSelection, coreUpdater, notificationsManager) as T
        }
    }

    data class UIState(
        val indexInProgress: Boolean = true,
        val showNoNotificationPermissionCard: Boolean = false,
        val showNoMicrophonePermissionCard: Boolean = false,
        val showNoGamesCard: Boolean = false,
        val showDesmumeDeprecatedCard: Boolean = false,
        val activeOperation: PendingOperationsMonitor.ActiveOperation? = null,
        val operationNotification: Notification? = null,
    )

    val games = buildFlowPaging(20, viewModelScope) { retrogradeDb.gameDao().selectByLastPlayed() }

    private val microphonePermissionEnabledState = MutableStateFlow(true)
    private val openStoreAction = coreUpdater.openStoreAction(appContext)
    private val notificationsPermissionEnabledState = MutableStateFlow(true)
    private val uiStates = MutableStateFlow(UIState())

    fun getViewStates(): Flow<UIState> {
        return uiStates
    }

    fun changeLocalStorageFolder(context: Context) {
        StorageFrameworkPickerLauncher.pickFolder(context)
    }

    fun updatePermissions(context: Context) {
        notificationsPermissionEnabledState.value = isNotificationsPermissionGranted(context)
        microphonePermissionEnabledState.value = isMicrophonePermissionGranted(context)
    }

    private fun isNotificationsPermissionGranted(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true
        }

        val permissionResult =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            )

        return permissionResult == PackageManager.PERMISSION_GRANTED
    }

    private fun isMicrophonePermissionGranted(context: Context): Boolean {
        val permissionResult =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO,
            )

        return permissionResult == PackageManager.PERMISSION_GRANTED
    }

    private fun buildViewState(
        noGames: Boolean,
        operations: Pair<Boolean, PendingOperationsMonitor.ActiveOperation?>,
        notificationsPermissionEnabled: Boolean,
        showMicrophoneCard: Boolean,
        showDesmumeWarning: Boolean,
    ): UIState {
        return UIState(
            indexInProgress = operations.first,
            showNoNotificationPermissionCard = !notificationsPermissionEnabled,
            showNoMicrophonePermissionCard = showMicrophoneCard,
            showNoGamesCard = noGames,
            showDesmumeDeprecatedCard = showDesmumeWarning,
            activeOperation = operations.second,
            operationNotification = operations.second?.let(::buildOperationNotification),
        )
    }

    private fun buildOperationNotification(active: PendingOperationsMonitor.ActiveOperation): Notification {
        return when (active.operation) {
            PendingOperationsMonitor.Operation.LIBRARY_INDEX ->
                notificationsManager.libraryIndexingNotification(
                    active.message ?: appContext.getString(R.string.library_index_notification_message),
                )
            PendingOperationsMonitor.Operation.CORE_UPDATE ->
                notificationsManager.installingCoresNotification(
                    active.message ?: appContext.getString(com.swordfish.lemuroid.ext.R.string.installing_core_notification_message),
                    openStoreAction,
                )
            PendingOperationsMonitor.Operation.SAVES_SYNC_PERIODIC,
            PendingOperationsMonitor.Operation.SAVES_SYNC_ONE_SHOT ->
                notificationsManager.saveSyncNotification(
                    active.message ?: appContext.getString(R.string.save_sync_notification_message),
                )
        }
    }

    init {
        viewModelScope.launch {
            val uiStatesFlow =
                combine(
                    retrogradeDb.gameDao().selectSystemsWithCount().map { it.isEmpty() },
                    pendingOperations(appContext),
                    notificationsPermissionEnabledState,
                    microphoneNotification(retrogradeDb),
                    desmumeWarningNotification(),
                    ::buildViewState,
                )

            uiStatesFlow
                .debounce(DEBOUNCE_DURATION)
                .flowOn(Dispatchers.IO)
                .collect { uiStates.value = it }
        }
    }

    private fun pendingOperations(appContext: Context): Flow<Pair<Boolean, PendingOperationsMonitor.ActiveOperation?>> {
        return PendingOperationsMonitor(appContext).activeOperations().map { operations ->
            val indexing = operations.any {
                it.operation == PendingOperationsMonitor.Operation.LIBRARY_INDEX ||
                    it.operation == PendingOperationsMonitor.Operation.CORE_UPDATE
            }
            indexing to operations.firstOrNull()
        }
    }

    private fun dsGamesCount(retrogradeDb: RetrogradeDatabase): Flow<Int> {
        return retrogradeDb.gameDao().selectSystemsWithCount()
            .map { systems ->
                systems
                    .firstOrNull { it.systemId == SystemID.NDS.dbname }
                    ?.count
                    ?: 0
            }
            .distinctUntilChanged()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun microphoneNotification(db: RetrogradeDatabase): Flow<Boolean> {
        return microphonePermissionEnabledState
            .flatMapLatest { isMicrophoneEnabled ->
                if (isMicrophoneEnabled) {
                    flowOf(false)
                } else {
                    combine(
                        coresSelection.getSelectedCores(),
                        dsGamesCount(db),
                    ) { cores, dsCount ->
                        cores.any { it.coreConfig.supportsMicrophone } &&
                            dsCount > 0
                    }
                }
                    .distinctUntilChanged()
            }
    }

    private fun desmumeWarningNotification(): Flow<Boolean> {
        return coresSelection.getSelectedCores()
            .map { cores -> cores.any { it.coreConfig.coreID == CoreID.DESMUME } }
            .distinctUntilChanged()
    }
}
