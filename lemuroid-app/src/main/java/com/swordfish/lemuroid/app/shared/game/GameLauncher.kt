package com.swordfish.lemuroid.app.shared.game

import android.app.Activity
import android.app.AlertDialog
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.shared.main.GameLaunchTaskHandler
import com.swordfish.lemuroid.common.displayToast
import com.swordfish.lemuroid.lib.core.CoresSelection
import com.swordfish.lemuroid.lib.library.GameSystem
import com.swordfish.lemuroid.lib.library.db.entity.Game
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GameLauncher(
    private val coresSelection: CoresSelection,
    private val gameLaunchTaskHandler: GameLaunchTaskHandler,
) {
    /**
     * Starts [game]. If a previous game is still alive in the background game process, asks the
     * user whether to close it first instead of refusing to start.
     *
     * Returns true when the launch was started or the user was asked; [onCancelled] runs if the
     * user declines or the old game could not be closed.
     */
    fun launchGameAsync(
        activity: Activity,
        game: Game,
        loadSave: Boolean,
        leanback: Boolean,
        onCancelled: () -> Unit = {},
    ): Boolean {
        if (GameProcessLock.isHeldByAnotherProcess(activity.applicationContext)) {
            askToCloseRunningGame(activity, game, loadSave, leanback, onCancelled)
            return true
        }

        startGame(activity, game, loadSave, leanback)
        return true
    }

    private fun askToCloseRunningGame(
        activity: Activity,
        game: Game,
        loadSave: Boolean,
        leanback: Boolean,
        onCancelled: () -> Unit,
    ) {
        AlertDialog.Builder(activity)
            .setTitle(R.string.game_process_close_running_title)
            .setMessage(R.string.game_process_close_running_message)
            .setPositiveButton(R.string.game_process_close_running_confirm) { _, _ ->
                closeRunningGameThenStart(activity, game, loadSave, leanback, onCancelled)
            }
            .setNegativeButton(android.R.string.cancel) { _, _ -> onCancelled() }
            .setOnCancelListener { onCancelled() }
            .show()
    }

    @OptIn(DelicateCoroutinesApi::class)
    private fun closeRunningGameThenStart(
        activity: Activity,
        game: Game,
        loadSave: Boolean,
        leanback: Boolean,
        onCancelled: () -> Unit,
    ) {
        val appContext = activity.applicationContext
        GlobalScope.launch {
            GameProcessLock.terminateHolder(appContext)
            val released = GameProcessLock.awaitRelease(appContext)
            withContext(Dispatchers.Main) {
                if (released) {
                    startGame(activity, game, loadSave, leanback)
                } else {
                    activity.displayToast(R.string.game_process_another_game_running)
                    onCancelled()
                }
            }
        }
    }

    @OptIn(DelicateCoroutinesApi::class)
    private fun startGame(
        activity: Activity,
        game: Game,
        loadSave: Boolean,
        leanback: Boolean,
    ) {
        GlobalScope.launch {
            val system = GameSystem.findById(game.systemId)
            val coreConfig = coresSelection.getCoreConfigForSystem(system)
            gameLaunchTaskHandler.handleGameStart(activity.applicationContext)
            BaseGameActivity.launchGame(activity, coreConfig, game, loadSave, leanback)
        }
    }
}
