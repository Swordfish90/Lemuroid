package com.swordfish.lemuroid.app.shared.game

import android.app.ActivityManager
import android.content.Context
import android.os.Process
import kotlinx.coroutines.delay
import java.io.File
import java.io.RandomAccessFile
import java.nio.channels.FileChannel
import java.nio.channels.FileLock

object GameProcessLock {
    private const val LOCK_FILE_NAME = "game_process.lock"
    private const val GAME_PROCESS_SUFFIX = ":game"
    private const val RELEASE_TIMEOUT_MS = 3000L
    private const val RELEASE_POLL_MS = 100L

    @Volatile
    private var channel: FileChannel? = null

    @Volatile
    private var lock: FileLock? = null

    fun acquire(appContext: Context) {
        if (lock != null) return
        val lockFile = File(appContext.filesDir, LOCK_FILE_NAME)
        channel = RandomAccessFile(lockFile, "rw").channel
        lock = channel?.tryLock()
    }

    /**
     * Ends the background game process that holds the lock. Its progress is already saved:
     * BaseGameActivity writes a background save in onStop when the game leaves the screen.
     */
    fun terminateHolder(appContext: Context) {
        val gameProcessName = "${appContext.packageName}$GAME_PROCESS_SUFFIX"
        val activityManager = appContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        activityManager.runningAppProcesses.orEmpty()
            .filter { it.processName == gameProcessName }
            .forEach { Process.killProcess(it.pid) }
    }

    /** Waits up to [timeoutMs] for the lock to be released; returns true once it is free. */
    suspend fun awaitRelease(
        appContext: Context,
        timeoutMs: Long = RELEASE_TIMEOUT_MS,
    ): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (!isHeldByAnotherProcess(appContext)) return true
            delay(RELEASE_POLL_MS)
        }
        return !isHeldByAnotherProcess(appContext)
    }

    fun isHeldByAnotherProcess(appContext: Context): Boolean {
        val lockFile = File(appContext.filesDir, LOCK_FILE_NAME)
        RandomAccessFile(lockFile, "rw").channel.use { ch ->
            val testLock = ch.tryLock()
            return if (testLock != null) {
                testLock.release()
                false
            } else {
                true
            }
        }
    }
}
