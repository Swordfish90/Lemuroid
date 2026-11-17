package com.swordfish.lemuroid.app.shared.game

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.view.WindowManager
import androidx.core.content.ContextCompat
import com.swordfish.lemuroid.app.mobile.feature.settings.SettingsManager
import com.swordfish.lemuroid.lib.game.GameLoader
import com.swordfish.lemuroid.lib.library.GameSystem
import com.swordfish.lemuroid.lib.library.SystemCoreConfig
import com.swordfish.lemuroid.lib.storage.RomFiles
import com.swordfish.libretrodroid.ImmersiveMode
import com.swordfish.libretrodroid.Variable
import com.swordfish.libretrodroid.ViewportAlignment
import com.swordfish.libretrodroid.VirtualFile
import com.swordfish.libretrodroid.session.SessionConfig

internal object GameSessionConfig {
    suspend fun build(
        context: Context,
        gameData: GameLoader.GameData,
        systemCoreConfig: SystemCoreConfig,
        settings: SettingsManager,
    ): SessionConfig {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val hasMicrophonePermission =
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.RECORD_AUDIO,
            ) == PackageManager.PERMISSION_GRANTED

        return SessionConfig(
            coreFilePath = gameData.coreLibrary,
            game =
                when (val files = gameData.gameFiles) {
                    is RomFiles.Standard -> SessionConfig.GameSource.Path(files.files.first().absolutePath)
                    is RomFiles.Virtual ->
                        SessionConfig.GameSource.VirtualFiles(
                            files.files.map { VirtualFile(it.filePath, it.fd) },
                        )
                },
            systemDirectory = gameData.systemDirectory.absolutePath,
            savesDirectory = gameData.savesDirectory.absolutePath,
            variables = gameData.coreVariables.map { Variable(it.key, it.value) }.toTypedArray(),
            shader =
                ShaderChooser.getShaderForSystem(
                    context,
                    settings.hdMode(),
                    settings.hdModeQuality(),
                    settings.screenFilter(),
                    GameSystem.findById(gameData.game.systemId),
                ),
            viewportAlignment =
                when (settings.viewportAlignment()) {
                    "top" -> ViewportAlignment.TOP
                    "bottom" -> ViewportAlignment.BOTTOM
                    else -> ViewportAlignment.CENTER
                },
            preferLowLatencyAudio = settings.lowLatencyAudio(),
            rumbleEventsEnabled = settings.enableRumble(),
            enableMicrophone = systemCoreConfig.supportsMicrophone && hasMicrophonePermission,
            immersiveMode = if (settings.enableImmersiveMode()) ImmersiveMode(blendFactor = 0.05f) else null,
            glesVersion =
                if (activityManager.deviceConfigurationInfo.reqGlEsVersion >= 0x30000) {
                    SessionConfig.GlesVersion.GLES_3
                } else {
                    SessionConfig.GlesVersion.GLES_2
                },
            refreshRate = windowManager.defaultDisplay.refreshRate,
        )
    }
}
