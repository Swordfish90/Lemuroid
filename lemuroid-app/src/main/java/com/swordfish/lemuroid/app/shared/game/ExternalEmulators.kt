package com.swordfish.lemuroid.app.shared.game

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.swordfish.lemuroid.lib.library.SystemID
import com.swordfish.lemuroid.lib.library.db.RetrogradeDatabase
import com.swordfish.lemuroid.lib.library.db.entity.Game
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Hands games over to a standalone emulator when one is installed and runs them better than the
 * built-in cores. DS games go to DraStic: on these tablets' low-power CPUs every DS core inside
 * Lemuroid runs below full speed, while DraStic keeps up.
 *
 * Games are still picked in Lemuroid; DraStic is started inside Lemuroid's task with the game's
 * file, so leaving DraStic returns to Lemuroid.
 */
object ExternalEmulators {
    private const val DRASTIC_PACKAGE = "com.dsemu.drastic"
    private const val DRASTIC_ACTIVITY = "com.dsemu.drastic.DraSticActivity"
    private const val ROM_MIME_TYPE = "application/octet-stream"

    /** Starts [game] in an external emulator if one handles it. False means "launch it normally". */
    fun launchIfHandled(
        activity: Activity,
        game: Game,
        retrogradeDb: RetrogradeDatabase,
    ): Boolean {
        if (game.systemId != SystemID.NDS.dbname || !isDrasticInstalled(activity)) return false

        val intent =
            Intent(Intent.ACTION_VIEW).apply {
                setClassName(DRASTIC_PACKAGE, DRASTIC_ACTIVITY)
                setDataAndType(Uri.parse(game.fileUri), ROM_MIME_TYPE)
                // Lemuroid holds the permission for the games folder; pass read access on.
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

        return try {
            activity.startActivity(intent)
            markPlayed(game, retrogradeDb)
            true
        } catch (e: ActivityNotFoundException) {
            Timber.e(e, "DraStic could not be started, using the built-in DS core")
            false
        } catch (e: SecurityException) {
            Timber.e(e, "DraStic could not be given the game file, using the built-in DS core")
            false
        }
    }

    private fun isDrasticInstalled(context: Context): Boolean {
        return try {
            context.packageManager.getPackageInfo(DRASTIC_PACKAGE, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    /** Keeps the home screen's "recently played first" order working for externally played games. */
    @OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
    private fun markPlayed(
        game: Game,
        retrogradeDb: RetrogradeDatabase,
    ) {
        GlobalScope.launch(Dispatchers.IO) {
            runCatching { retrogradeDb.gameDao().update(game.copy(lastPlayedAt = System.currentTimeMillis())) }
                .onFailure { Timber.e(it, "Could not record that ${game.title} was played") }
        }
    }
}
