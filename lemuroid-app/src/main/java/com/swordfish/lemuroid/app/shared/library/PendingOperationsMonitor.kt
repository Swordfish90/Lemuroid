package com.swordfish.lemuroid.app.shared.library

import android.content.Context
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.swordfish.lemuroid.app.shared.savesync.SaveSyncWork
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlin.time.Duration.Companion.milliseconds

class PendingOperationsMonitor(private val appContext: Context) {
    enum class Operation(val uniqueId: String, val isPeriodic: Boolean) {
        LIBRARY_INDEX(LibraryIndexScheduler.LIBRARY_INDEX_WORK_ID, false),
        CORE_UPDATE(LibraryIndexScheduler.CORE_UPDATE_WORK_ID, false),
        SAVES_SYNC_PERIODIC(SaveSyncWork.UNIQUE_PERIODIC_WORK_ID, true),
        SAVES_SYNC_ONE_SHOT(SaveSyncWork.UNIQUE_WORK_ID, false),
    }

    data class ActiveOperation(val operation: Operation, val message: String?)

    fun activeOperations(): Flow<List<ActiveOperation>> {
        return activeOperations(*Operation.entries.toTypedArray())
    }

    private fun activeOperations(vararg operations: Operation): Flow<List<ActiveOperation>> {
        val operationFlows = operations.map { activeOperation(it) }
        return combine(operationFlows) { active -> active.filterNotNull() }
    }

    fun anyOperationInProgress(): Flow<Boolean> {
        return operationsInProgress(*Operation.entries.toTypedArray())
    }

    fun anySaveOperationInProgress(): Flow<Boolean> {
        return operationsInProgress(Operation.SAVES_SYNC_ONE_SHOT, Operation.SAVES_SYNC_PERIODIC)
    }

    fun anyLibraryOperationInProgress(): Flow<Boolean> {
        return operationsInProgress(Operation.LIBRARY_INDEX, Operation.CORE_UPDATE)
    }

    fun isDirectoryScanInProgress(): Flow<Boolean> {
        return operationsInProgress(Operation.LIBRARY_INDEX)
    }

    @OptIn(FlowPreview::class)
    private fun operationsInProgress(vararg operations: Operation): Flow<Boolean> {
        return activeOperations(*operations)
            .map { it.isNotEmpty() }
            .distinctUntilChanged()
            .debounce(100.milliseconds)
    }

    private fun activeOperation(operation: Operation): Flow<ActiveOperation?> {
        return WorkManager.getInstance(appContext)
            .getWorkInfosForUniqueWorkFlow(operation.uniqueId)
            .map { workInfos ->
                val running = workInfos.firstOrNull { it.state == WorkInfo.State.RUNNING }
                val enqueued = workInfos.firstOrNull { it.state == WorkInfo.State.ENQUEUED }
                val active = running ?: enqueued.takeUnless { operation.isPeriodic }
                active?.let { ActiveOperation(operation, it.progress.getString(PROGRESS_MESSAGE)) }
            }
    }

    companion object {
        const val PROGRESS_MESSAGE = "message"
    }
}
