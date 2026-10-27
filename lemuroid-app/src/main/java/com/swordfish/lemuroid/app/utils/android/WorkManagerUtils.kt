package com.swordfish.lemuroid.app.utils.android

import android.app.Notification
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.SystemClock
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.workDataOf
import com.swordfish.lemuroid.app.shared.library.PendingOperationsMonitor
import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

fun createSyncForegroundInfo(
    notificationId: Int,
    notification: Notification,
): ForegroundInfo {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        ForegroundInfo(notificationId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
    } else {
        ForegroundInfo(notificationId, notification)
    }
}

suspend fun CoroutineWorker.reportBackgroundProgress(
    messages: Flow<String>,
    notificationId: Int,
    notification: (String) -> Notification,
    minimumUpdateInterval: Duration = 1.seconds,
) {
    var lastUpdate: Long? = null
    messages.collect { message ->
        val now = SystemClock.elapsedRealtime()
        if (lastUpdate == null || (now - lastUpdate!!).milliseconds >= minimumUpdateInterval) {
            lastUpdate = now
            setProgress(workDataOf(PendingOperationsMonitor.PROGRESS_MESSAGE to message))
            setForeground(createSyncForegroundInfo(notificationId, notification(message)))
        }
    }
}
