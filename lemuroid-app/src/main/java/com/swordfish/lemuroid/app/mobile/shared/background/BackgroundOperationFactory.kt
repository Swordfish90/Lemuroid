package com.swordfish.lemuroid.app.mobile.shared.background

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.shared.library.CoreUpdateBroadcastReceiver
import com.swordfish.lemuroid.app.shared.library.LibraryIndexBroadcastReceiver
import com.swordfish.lemuroid.app.shared.library.PendingOperationsMonitor

class BackgroundOperationFactory(
    private val applicationContext: Context,
) {
    fun create(
        operation: PendingOperationsMonitor.ActiveOperation,
        openStoreAction: Intent? = null,
    ): BackgroundOperation =
        when (operation.operation) {
            PendingOperationsMonitor.Operation.LIBRARY_INDEX ->
                libraryIndexingPresentation(
                    operation.message ?: applicationContext.getString(R.string.library_index_notification_message),
                )
            PendingOperationsMonitor.Operation.CORE_UPDATE ->
                installingCoresPresentation(
                    operation.message
                        ?: applicationContext.getString(
                            com.swordfish.lemuroid.ext.R.string.installing_core_notification_message,
                        ),
                    openStoreAction,
                )
            PendingOperationsMonitor.Operation.SAVES_SYNC_PERIODIC,
            PendingOperationsMonitor.Operation.SAVES_SYNC_ONE_SHOT,
            ->
                saveSyncPresentation(
                    operation.message ?: applicationContext.getString(R.string.save_sync_notification_message),
                )
        }

    fun libraryIndexingPresentation(message: String): BackgroundOperation =
        BackgroundOperation(
            title = applicationContext.getString(R.string.library_index_notification_title),
            message = message,
            actions = listOf(cancelAction(LibraryIndexBroadcastReceiver::class.java)),
        )

    fun installingCoresPresentation(
        message: String,
        openStoreAction: Intent? = null,
    ): BackgroundOperation {
        val actions = mutableListOf(cancelAction(CoreUpdateBroadcastReceiver::class.java))
        openStoreAction?.let {
            actions.add(
                BackgroundOperationAction(
                    title = applicationContext.getString(R.string.background_open_play),
                    intent = PendingIntent.getActivity(applicationContext, 0, it, PendingIntent.FLAG_IMMUTABLE),
                ),
            )
        }
        return BackgroundOperation(
            title =
                applicationContext.getString(
                    com.swordfish.lemuroid.ext.R.string.installing_core_notification_title,
                ),
            message = message,
            actions = actions,
        )
    }

    fun saveSyncPresentation(message: String): BackgroundOperation =
        BackgroundOperation(
            title = applicationContext.getString(R.string.save_sync_notification_title),
            message = message,
        )

    private fun cancelAction(receiver: Class<*>): BackgroundOperationAction =
        BackgroundOperationAction(
            title = applicationContext.getString(R.string.cancel),
            intent =
                PendingIntent.getBroadcast(
                    applicationContext,
                    0,
                    Intent(applicationContext, receiver),
                    PendingIntent.FLAG_IMMUTABLE,
                ),
        )
}
