package com.swordfish.lemuroid.app.shared.startup

import android.content.Context
import androidx.startup.Initializer
import com.swordfish.lemuroid.app.shared.game.GameProcessLock
import timber.log.Timber
import kotlin.concurrent.thread

class GameProcessInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        Timber.i("Requested initialization of game process tasks")
        val appContext = context.applicationContext
        thread(name = "GameProcessLock") {
            GameProcessLock.acquire(appContext)
        }
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = listOf(DebugInitializer::class.java)
}
