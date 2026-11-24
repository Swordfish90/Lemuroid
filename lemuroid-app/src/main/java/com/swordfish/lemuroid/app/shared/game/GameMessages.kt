package com.swordfish.lemuroid.app.shared.game

import android.content.Context
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.lib.game.GameLoaderError
import com.swordfish.libretrodroid.session.LibretroDroidSession

internal object GameMessages {
    fun sessionError(errorCode: Int): GameLoaderError =
        when (errorCode) {
            LibretroDroidSession.ERROR_GL_NOT_COMPATIBLE -> GameLoaderError.GLIncompatible
            LibretroDroidSession.ERROR_LOAD_GAME -> GameLoaderError.LoadGame
            LibretroDroidSession.ERROR_LOAD_LIBRARY -> GameLoaderError.LoadCore
            else -> GameLoaderError.Generic
        }

    fun gameErrorMessage(
        context: Context,
        error: GameLoaderError,
    ): String =
        when (error) {
            GameLoaderError.GLIncompatible -> context.getString(R.string.game_loader_error_gl_incompatible)
            GameLoaderError.Generic -> context.getString(R.string.game_loader_error_generic)
            GameLoaderError.LoadCore ->
                context.getString(
                    com.swordfish.lemuroid.ext.R.string.game_loader_error_load_core,
                )
            GameLoaderError.LoadGame -> context.getString(R.string.game_loader_error_load_game)
            GameLoaderError.Saves -> context.getString(R.string.game_loader_error_save)
            GameLoaderError.UnsupportedArchitecture ->
                context.getString(
                    R.string.game_loader_error_unsupported_architecture,
                )
            is GameLoaderError.MissingBiosFiles ->
                context.getString(
                    R.string.game_loader_error_missing_bios,
                    error.missingFiles,
                )
        }
}
