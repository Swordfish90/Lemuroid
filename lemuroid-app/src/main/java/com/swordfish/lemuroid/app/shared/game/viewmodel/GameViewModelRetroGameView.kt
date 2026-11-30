package com.swordfish.lemuroid.app.shared.game.viewmodel

import android.content.Context
import java.io.File
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.swordfish.lemuroid.BuildConfig
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.feature.settings.SettingsManager
import com.swordfish.lemuroid.app.shared.game.ShaderChooser
import com.swordfish.lemuroid.app.shared.rumble.RumbleManager
import com.swordfish.lemuroid.app.shared.settings.HDModeQuality
import com.swordfish.lemuroid.common.coroutines.MutableStateProperty
import com.swordfish.lemuroid.common.coroutines.launchOnState
import com.swordfish.lemuroid.common.view.disableTouchEvents
import com.swordfish.lemuroid.lib.core.CoreVariable
import com.swordfish.lemuroid.lib.core.CoreVariablesManager
import com.swordfish.lemuroid.lib.game.GameLoader
import com.swordfish.lemuroid.lib.game.GameLoaderError
import com.swordfish.lemuroid.lib.game.GameLoaderException
import com.swordfish.lemuroid.lib.library.GameSystem
import com.swordfish.lemuroid.lib.library.SystemCoreConfig
import com.swordfish.lemuroid.lib.library.db.entity.Game
import com.swordfish.lemuroid.lib.storage.RomFiles
import com.swordfish.libretrodroid.GLRetroView
import com.swordfish.libretrodroid.GLRetroViewData
import com.swordfish.libretrodroid.ImmersiveMode
import com.swordfish.libretrodroid.Variable
import com.swordfish.libretrodroid.ViewportAlignment
import com.swordfish.libretrodroid.VirtualFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Duration.Companion.seconds

@OptIn(FlowPreview::class)
class GameViewModelRetroGameView(
    private val appContext: Context,
    private val system: GameSystem,
    private val systemCoreConfig: SystemCoreConfig,
    private val settingsManager: SettingsManager,
    private val coreVariablesManager: CoreVariablesManager,
    private val sideEffects: GameViewModelSideEffects,
    private val rumbleManager: RumbleManager,
    private val scope: CoroutineScope,
) : DefaultLifecycleObserver {
    sealed interface GameState {
        data object Uninitialized : GameState

        data class Loading(val message: String) : GameState

        data class Loaded(
            val gameData: GameLoader.GameData,
            val retroViewData: GLRetroViewData,
        ) : GameState

        data object Ready : GameState
    }

    private val gameState: MutableStateFlow<GameState> = MutableStateFlow(GameState.Uninitialized)
    private val loadingTimeoutReported = AtomicBoolean(false)

    private val retroGameViewFlow = MutableStateFlow<GLRetroView?>(null)
    var retroGameView: GLRetroView? by MutableStateProperty(retroGameViewFlow)

    fun getGameState(): Flow<GameState> {
        return gameState.debounce(200)
    }

    suspend fun initialize(
        applicationContext: Context,
        game: Game,
        systemCoreConfig: SystemCoreConfig,
        gameLoader: GameLoader,
        requestLoadSave: Boolean,
    ) {
        val currentState = gameState.value
        if (currentState != GameState.Uninitialized) return

        val autoSaveEnabled = settingsManager.autoSave()
        val filter = settingsManager.screenFilter()
        val hdMode = settingsManager.hdMode()
        val hdModeQuality = settingsManager.hdModeQuality()
        val alignment = settingsManager.viewportAlignment()
        val lowLatencyAudio = settingsManager.lowLatencyAudio()
        val enableRumble = settingsManager.enableRumble()
        val directLoad = settingsManager.allowDirectGameLoad()
        val useVirtualFiles = systemCoreConfig.supportsLibretroVFS && directLoad
        val enableImmersiveMode = settingsManager.enableImmersiveMode()

        val hasMicrophonePermission =
            ContextCompat.checkSelfPermission(
                applicationContext,
                android.Manifest.permission.RECORD_AUDIO,
            ) == PackageManager.PERMISSION_GRANTED

        val enableMicrophone = systemCoreConfig.supportsMicrophone && hasMicrophonePermission

        val loadingStatesFlow =
            gameLoader.load(
                applicationContext,
                game,
                requestLoadSave && autoSaveEnabled,
                systemCoreConfig,
                directLoad,
            )

        // Report a useful failure instead of leaving the user on an endless
        // "Preparing game" screen when GameLoader does not reach Ready in time.
        scope.launch {
            gameState.first { it is GameState.Loading }
            val loadingStartedAt = System.currentTimeMillis()
            var lastProgressAt = loadingStartedAt
            var lastCopiedBytes = -1L
            var lastReportedThirtySeconds = false

            // SAF may need several minutes to copy a multi-gigabyte PS2 ISO from an SD card.
            // Do not treat elapsed time alone as a hang: monitor the temporary ROM file and
            // only fail after a long period without byte progress, with a hard upper bound.
            while (gameState.value is GameState.Loading) {
                delay(5.seconds)
                val now = System.currentTimeMillis()
                val cacheRoot = File(appContext.cacheDir, "storage-framework-games")
                val partialRom =
                    if (cacheRoot.exists()) {
                        cacheRoot.walkTopDown()
                            .firstOrNull { it.isFile && it.name.endsWith(".part") }
                    } else {
                        null
                    }
                val copiedBytes = partialRom?.length() ?: -1L

                if (copiedBytes > lastCopiedBytes) {
                    lastCopiedBytes = copiedBytes
                    lastProgressAt = now
                }

                val elapsedMs = now - loadingStartedAt
                if (elapsedMs >= 30_000L && !lastReportedThirtySeconds) {
                    Timber.w(
                        "PS2/SAF loading still active after 30s; partial ROM=%s, copied=%d bytes",
                        partialRom?.name ?: "not-created-or-copy-finished",
                        copiedBytes,
                    )
                    lastReportedThirtySeconds = true
                }

                val stalledMs = now - lastProgressAt
                // Virtual SAF files do not create a .part file; only apply the copy-stall watchdog to cached copies.
                val stalled = !useVirtualFiles && stalledMs >= 180_000L
                val exceededMaximum = elapsedMs >= 900_000L
                if ((stalled || exceededMaximum) &&
                    gameState.value is GameState.Loading &&
                    loadingTimeoutReported.compareAndSet(false, true)
                ) {
                    val currentState = gameState.value as GameState.Loading
                    val diagnostics =
                        buildString {
                            appendLine("Origem: GameLoader SAF progress watchdog")
                            appendLine("Motivo: ${if (exceededMaximum) "tempo máximo de 15 minutos excedido" else "sem progresso de leitura/cópia por 180 segundos"}")
                            appendLine("Etapa atual: ${currentState.message}")
                            appendLine("Sistema: ${system.id.name}")
                            appendLine("Núcleo: ${systemCoreConfig.coreID.coreName}")
                            appendLine("Modo de leitura: ${if (useVirtualFiles) "VFS direto (sem cópia)" else "cópia SAF/cache"}")
                            appendLine("Jogo: ${game.fileName}")
                            appendLine("Android API: ${Build.VERSION.SDK_INT}")
                            appendLine("Arquiteturas: ${Build.SUPPORTED_ABIS.joinToString()}")
                            appendLine("Tempo total: ${elapsedMs / 1000} segundos")
                            appendLine("Tempo sem progresso: ${stalledMs / 1000} segundos")
                            appendLine("Arquivo temporário: ${partialRom?.absolutePath ?: "não encontrado"}")
                            appendLine("Bytes copiados: ${copiedBytes.coerceAtLeast(0)}")
                            appendLine("Cache: ${appContext.cacheDir.absolutePath}")
                            appendLine("Espaço livre no cache: ${appContext.cacheDir.usableSpace} bytes")
                            appendLine("Tamanho total do cache: ${appContext.cacheDir.totalSpace} bytes")
                            appendLine()
                            appendLine("O carregamento pode ter travado ao abrir ou ler o documento SAF do cartão SD.")
                        }
                    Timber.e("Game loading stalled:\\n$diagnostics")
                    sideEffects.requestFailureFinish(
                        "A leitura do jogo no cartão SD ficou sem progresso por muito tempo.",
                        diagnostics,
                    )
                    break
                }
            }
        }

        loadingStatesFlow
            .flowOn(Dispatchers.IO)
            .catch { exception ->
                val message =
                    if (exception is GameLoaderException) {
                        getErrorMessage(exception.error)
                    } else {
                        ""
                    }
                val diagnostics =
                    buildString {
                        appendLine("Origem: GameLoader.load()")
                        appendLine("Exceção: ${exception.javaClass.name}")
                        appendLine("Mensagem: ${exception.message ?: "sem mensagem"}")
                        appendLine("Sistema: ${system.id.name}")
                        appendLine("Núcleo: ${systemCoreConfig.coreID.coreName}")
                        appendLine("Android API: ${Build.VERSION.SDK_INT}")
                        appendLine("Arquiteturas: ${Build.SUPPORTED_ABIS.joinToString()}")
                        var rootCause = exception.cause
                        var causeLevel = 1
                        while (rootCause != null && causeLevel <= 10) {
                            appendLine("Causa $causeLevel: ${rootCause.javaClass.name}: ${rootCause.message ?: "sem mensagem"}")
                            rootCause = rootCause.cause
                            causeLevel++
                        }
                        appendLine()
                        appendLine("Stack trace da exceção:")
                        appendLine(exception.stackTraceToString())
                        exception.cause?.let {
                            appendLine()
                            appendLine("Stack trace da causa original:")
                            appendLine(it.stackTraceToString())
                        }
                    }
                Timber.e(exception, "GameLoader failed before Libretro initialization")
                sideEffects.requestFailureFinish(message, diagnostics)
            }
            .debounce(200)
            .collect { loadingState ->
                gameState.value =
                    if (loadingState is GameLoader.LoadingState.Ready) {
                        Timber.i("Setting state to loaded")
                        val retroViewData =
                            buildRetroViewData(
                                applicationContext,
                                systemCoreConfig,
                                loadingState.gameData,
                                hdMode,
                                hdModeQuality,
                                filter,
                                alignment,
                                lowLatencyAudio,
                                enableRumble,
                                enableMicrophone,
                                enableImmersiveMode,
                            )
                        GameState.Loaded(
                            gameData = loadingState.gameData,
                            retroViewData = retroViewData,
                        )
                    } else {
                        GameState.Loading(getLoadingMessage(loadingState))
                    }
            }
    }

    fun createRetroView(
        context: Context,
        lifecycle: LifecycleOwner,
    ): Pair<GameLoader.GameData, GLRetroView> {
        val currentState = gameState.value
        if (currentState !is GameState.Loaded) throw IllegalStateException("Game is not loaded.")

        val result =
            GLRetroView(context, currentState.retroViewData)
                .apply {
                    isFocusable = false
                    isFocusableInTouchMode = false
                }

        if (!system.hasTouchScreen) {
            result.disableTouchEvents()
        }

        lifecycle.lifecycle.addObserver(result)

        if (BuildConfig.DEBUG) {
            runCatching {
                printRetroVariables(result)
            }
        }

        retroGameViewFlow.value = result
        gameState.value = GameState.Ready

        return currentState.gameData to result
    }

    suspend fun retroGameViewFlow() =
        retroGameViewFlow
            .filterNotNull()
            .first()

    suspend fun waitRetroGameViewInitialized() {
        retroGameViewFlow()
    }

    suspend inline fun <reified T> waitGLEvent() {
        val retroView = retroGameViewFlow()
        retroView.getGLRetroEvents()
            .filterIsInstance<T>()
            .first()
    }

    private fun buildRetroViewData(
        appContext: Context,
        systemCoreConfig: SystemCoreConfig,
        gameData: GameLoader.GameData,
        hdMode: Boolean,
        hdModeQuality: HDModeQuality,
        screenFilter: String,
        alignment: String,
        lowLatencyAudio: Boolean,
        requestRumble: Boolean,
        requestMicrophone: Boolean,
        enableImmersiveMode: Boolean,
    ): GLRetroViewData {
        return GLRetroViewData(appContext).apply {
            coreFilePath = gameData.coreLibrary

            when (val gameFiles = gameData.gameFiles) {
                is RomFiles.Standard -> {
                    gameFilePath = gameFiles.files.first().absolutePath
                }

                is RomFiles.Virtual -> {
                    gameVirtualFiles = gameFiles.files.map { VirtualFile(it.filePath, it.fd) }
                }
            }

            systemDirectory = gameData.systemDirectory.absolutePath
            savesDirectory = gameData.savesDirectory.absolutePath
            variables = gameData.coreVariables.map { Variable(it.key, it.value) }.toTypedArray()
            saveRAMState = gameData.saveRAMData
            shader =
                ShaderChooser.getShaderForSystem(
                    appContext,
                    hdMode,
                    hdModeQuality,
                    screenFilter,
                    GameSystem.findById(gameData.game.systemId),
                )
            viewportAlignment =
                when (alignment) {
                    "top" -> ViewportAlignment.TOP
                    "bottom" -> ViewportAlignment.BOTTOM
                    else -> ViewportAlignment.CENTER
                }
            preferLowLatencyAudio = lowLatencyAudio
            rumbleEventsEnabled = requestRumble
            skipDuplicateFrames = systemCoreConfig.skipDuplicateFrames
            enableMicrophone = requestMicrophone
            immersiveMode = buildImmersiveModeConfiguration(enableImmersiveMode)
        }
    }

    private fun buildImmersiveModeConfiguration(enableImmersiveMode: Boolean): ImmersiveMode? {
        return if (enableImmersiveMode) {
            ImmersiveMode(blendFactor = 0.05f)
        } else {
            null
        }
    }

    private fun getLoadingMessage(loadingState: GameLoader.LoadingState): String {
        return when (loadingState) {
            is GameLoader.LoadingState.LoadingCore -> {
                appContext.getString(com.swordfish.lemuroid.ext.R.string.game_loading_download_core)
            }

            is GameLoader.LoadingState.LoadingGame -> {
                appContext.getString(R.string.game_loading_preparing_game)
            }

            else -> ""
        }
    }

    private fun printRetroVariables(retroGameView: GLRetroView) {
        scope.launch {
            // Some cores do not immediately call SET_VARIABLES so we might need to wait a little bit
            delay(1.seconds)
            retroGameView.getVariables().forEach {
                Timber.i("Libretro variable: $it")
            }
        }
    }

    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)

        owner.launchOnState(Lifecycle.State.STARTED) {
            initializeRetroGameViewErrorsFlow()
        }

        owner.launchOnState(Lifecycle.State.RESUMED) {
            initializeCoreVariablesFlow()
        }

        owner.launchOnState(Lifecycle.State.RESUMED) {
            initializeRumbleFlow()
        }
    }

    private suspend fun initializeCoreVariablesFlow() {
        try {
            waitRetroGameViewInitialized()
            val options = coreVariablesManager.getOptionsForCore(system.id, systemCoreConfig)
            updateCoreVariables(options)
        } catch (e: Exception) {
            Timber.e(e)
        }
    }

    private suspend fun initializeRumbleFlow() {
        val retroGameView = retroGameViewFlow()
        val rumbleEvents = retroGameView.getRumbleEvents()
        rumbleManager.collectAndProcessRumbleEvents(systemCoreConfig, rumbleEvents)
    }

    private suspend fun initializeRetroGameViewErrorsFlow() {
        retroGameViewFlow().getGLRetroErrors()
            .catch { Timber.e(it, "Exception in GLRetroErrors. Ironic.") }
            .collect { handleRetroViewError(it) }
    }

    private fun updateCoreVariables(options: List<CoreVariable>) {
        val updatedVariables =
            options.map { Variable(it.key, it.value) }
                .toTypedArray()

        updatedVariables.forEach {
            Timber.i("Updating core variable: ${it.key} ${it.value}")
        }

        retroGameView?.updateVariables(*updatedVariables)
    }

    private fun handleRetroViewError(errorCode: Int) {
        Timber.e("Error in GLRetroView $errorCode")
        val gameLoaderError =
            when (errorCode) {
                GLRetroView.ERROR_GL_NOT_COMPATIBLE -> GameLoaderError.GLIncompatible
                GLRetroView.ERROR_LOAD_GAME -> GameLoaderError.LoadGame
                GLRetroView.ERROR_LOAD_LIBRARY -> GameLoaderError.LoadCore
                GLRetroView.ERROR_SERIALIZATION -> GameLoaderError.Saves
                else -> GameLoaderError.Generic
            }

        val gameData = (gameState.value as? GameState.Loaded)?.gameData
        val diagnostics =
            buildString {
                appendLine("Origem: GLRetroView.getGLRetroErrors()")
                appendLine("Código bruto do erro: $errorCode")
                appendLine("Sistema: ${system.id.name}")
                appendLine("Núcleo: ${systemCoreConfig.coreID.coreName}")
                appendLine("Biblioteca nativa: ${gameData?.coreLibrary ?: "indisponível"}")
                appendLine("Arquiteturas do dispositivo: ${Build.SUPPORTED_ABIS.joinToString()}")
                appendLine("Android API: ${Build.VERSION.SDK_INT}")
                appendLine("Renderer configurado: ${gameData?.coreVariables?.firstOrNull { it.key == "armsx2_renderer" }?.value ?: "padrão/não informado"}")
                appendLine("Diretório do sistema: ${gameData?.systemDirectory?.absolutePath ?: "indisponível"}")
                appendLine("ROM: ${gameData?.gameFiles?.let { files ->
                    when (files) {
                        is RomFiles.Standard -> files.files.firstOrNull()?.absolutePath
                        is RomFiles.Virtual -> files.files.firstOrNull()?.filePath
                    }
                } ?: "indisponível"}")
                appendLine("Jogo: ${gameData?.game?.fileName ?: "indisponível"}")
            }
        Timber.e("Libretro error diagnostics:\n$diagnostics")
        sideEffects.requestFailureFinish(getErrorMessage(gameLoaderError), diagnostics)
    }

    private fun getErrorMessage(gameError: GameLoaderError): String {
        val message =
            when (gameError) {
                is GameLoaderError.GLIncompatible -> {
                    appContext.getString(R.string.game_loader_error_gl_incompatible)
                }
                is GameLoaderError.Generic -> {
                    appContext.getString(R.string.game_loader_error_generic)
                }
                is GameLoaderError.LoadCore -> {
                    appContext.getString(com.swordfish.lemuroid.ext.R.string.game_loader_error_load_core)
                }
                is GameLoaderError.LoadGame -> {
                    appContext.getString(R.string.game_loader_error_load_game)
                }
                is GameLoaderError.Saves -> {
                    appContext.getString(R.string.game_loader_error_save)
                }
                is GameLoaderError.UnsupportedArchitecture -> {
                    appContext.getString(R.string.game_loader_error_unsupported_architecture)
                }
                is GameLoaderError.MissingBiosFiles -> {
                    appContext.getString(R.string.game_loader_error_missing_bios, gameError.missingFiles)
                }
            }

        return message
    }
}
