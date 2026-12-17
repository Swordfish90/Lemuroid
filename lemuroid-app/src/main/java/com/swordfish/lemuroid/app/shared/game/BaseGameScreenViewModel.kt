package com.swordfish.lemuroid.app.shared.game

import android.content.Context
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.unit.Density
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.swordfish.lemuroid.app.mobile.feature.game.GameService
import com.swordfish.lemuroid.app.mobile.feature.settings.SettingsManager
import com.swordfish.lemuroid.app.shared.game.viewmodel.GameViewModelInput
import com.swordfish.lemuroid.app.shared.game.viewmodel.GameViewModelSaves
import com.swordfish.lemuroid.app.shared.game.viewmodel.GameViewModelSideEffects
import com.swordfish.lemuroid.app.shared.game.viewmodel.GameViewModelTilt
import com.swordfish.lemuroid.app.shared.game.viewmodel.GameViewModelTouchControls
import com.swordfish.lemuroid.app.shared.input.InputDeviceManager
import com.swordfish.lemuroid.app.shared.rumble.RumbleManager
import com.swordfish.lemuroid.app.shared.settings.ControllerConfigsManager
import com.swordfish.lemuroid.app.shared.settings.HapticFeedbackMode
import com.swordfish.lemuroid.common.preferences.SharedPreferencesProvider
import com.swordfish.lemuroid.lib.controller.ControllerConfig
import com.swordfish.lemuroid.lib.core.CoreVariablesManager
import com.swordfish.lemuroid.lib.game.GameLoader
import com.swordfish.lemuroid.lib.game.GameLoaderError
import com.swordfish.lemuroid.lib.game.GameLoaderException
import com.swordfish.lemuroid.lib.library.GameSystem
import com.swordfish.lemuroid.lib.library.SystemCoreConfig
import com.swordfish.lemuroid.lib.library.db.entity.Game
import com.swordfish.lemuroid.lib.saves.SavesManager
import com.swordfish.lemuroid.lib.saves.StatesManager
import com.swordfish.lemuroid.lib.saves.StatesPreviewManager
import com.swordfish.libretrodroid.RetroException
import com.swordfish.libretrodroid.Variable
import com.swordfish.libretrodroid.session.LibretroDroidSession
import com.swordfish.libretrodroid.session.SessionState
import com.swordfish.touchinput.radial.sensors.TiltConfiguration
import com.swordfish.touchinput.radial.settings.TouchControllerSettingsManager
import gg.padkit.inputevents.InputEvent
import gg.padkit.inputstate.InputState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

class BaseGameScreenViewModel(
    private val appContext: Context,
    game: Game,
    private val settingsManager: SettingsManager,
    inputDeviceManager: InputDeviceManager,
    controllerConfigsManager: ControllerConfigsManager,
    private val system: GameSystem,
    private val systemCoreConfig: SystemCoreConfig,
    sharedPreferences: SharedPreferencesProvider,
    savesManager: SavesManager,
    statesManager: StatesManager,
    statesPreviewManager: StatesPreviewManager,
    private val coreVariablesManager: CoreVariablesManager,
    private val rumbleManager: RumbleManager,
    gameLoader: GameLoader,
    requestLoadSave: Boolean,
) : ViewModel() {
    private val sideEffects = GameViewModelSideEffects(viewModelScope)
    internal val tilt = GameViewModelTilt(appContext, settingsManager)
    internal val inputs =
        GameViewModelInput(
            appContext,
            system,
            systemCoreConfig,
            inputDeviceManager,
            controllerConfigsManager,
            tilt,
            sideEffects,
            viewModelScope,
        )
    internal val touchControls =
        GameViewModelTouchControls(
            settingsManager,
            TouchControllerSettingsManager(sharedPreferences),
            inputs,
            tilt,
            sideEffects,
            viewModelScope,
        )
    private val saves =
        GameViewModelSaves(
            appContext,
            system,
            game,
            systemCoreConfig,
            settingsManager,
            savesManager,
            statesManager,
            statesPreviewManager,
            sideEffects,
        )

    data class GameState(
        val session: SessionState = SessionState.Closed,
        val busy: Boolean = false,
        val exiting: Boolean = false,
    ) {
        val displayLoading: Boolean get() = session != SessionState.Ready || busy
        val displayOverlay: Boolean get() = session != SessionState.Ready
    }

    private val mutableState = MutableStateFlow(GameState())
    val state = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                startGame(gameLoader, game, requestLoadSave)
            } catch (e: Exception) {
                reportStartupError(e)
            }
        }
    }

    private suspend fun startGame(
        gameLoader: GameLoader,
        game: Game,
        requestLoadSave: Boolean,
    ) {
        val gameLoaderEvents =
            gameLoader.load(
                appContext,
                game,
                requestLoadSave && settingsManager.autoSave(),
                systemCoreConfig,
            )

        val data =
            gameLoaderEvents
                .filterIsInstance<GameLoader.LoadingState.Ready>()
                .first()
                .gameData

        val config = GameSessionConfig.build(appContext, data, systemCoreConfig, settingsManager)

        LibretroDroidSession.create(config, data.saveRAMData, data.initialState)

        observeSessionState()
    }

    private suspend fun observeSessionState() {
        LibretroDroidSession.state
            .collect { sessionState ->
                mutableState.update { it.copy(session = sessionState) }
                if (sessionState is SessionState.Failed) {
                    val errorCode = (sessionState.error as? RetroException)?.errorCode
                        ?: LibretroDroidSession.ERROR_GENERIC

                    sideEffects.requestFailureFinish(
                        GameMessages.gameErrorMessage(
                            appContext,
                            GameMessages.sessionError(errorCode),
                        ),
                    )
                }
            }
    }

    private fun reportStartupError(exception: Exception) {
        Timber.e(exception, "Could not start game")
        val error =
            when (exception) {
                is GameLoaderException -> exception.error
                is RetroException -> GameMessages.sessionError(exception.errorCode)
                else -> GameLoaderError.Generic
            }
        sideEffects.requestFailureFinish(GameMessages.gameErrorMessage(appContext, error))
    }

    private fun withLoading(block: suspend () -> Unit) {
        val currentState = state.value
        if (currentState.session != SessionState.Ready || currentState.busy) return
        viewModelScope.launch {
            mutableState.update { it.copy(busy = true) }
            runCatching { block() }
            mutableState.update { it.copy(busy = false) }
        }
    }

    fun getSideEffects(): Flow<GameViewModelSideEffects.UiEffect> = sideEffects.getUiEffects()

    fun getTiltConfiguration(): Flow<TiltConfiguration> = tilt.getTiltConfiguration()

    fun getSimulatedTiltEvents(): Flow<InputState> = tilt.getSimulatedTiltEvents()

    fun getTouchControlsSettings(
        density: Density,
        insets: WindowInsets,
    ): Flow<TouchControllerSettingsManager.Settings?> = touchControls.getTouchControlsSettings(density, insets)

    fun getTouchHapticFeedbackMode(): Flow<HapticFeedbackMode> = touchControls.getTouchHapticFeedbackMode()

    val hasTouchScreen: Boolean get() = system.hasTouchScreen

    fun showEditControls(show: Boolean) {
        touchControls.showEditControls(show)
    }

    fun isEditControlShown(): Flow<Boolean> = touchControls.isEditControlsShown()

    fun updateTouchControllerSettings(touchControllerSettings: TouchControllerSettingsManager.Settings) {
        touchControls.updateTouchControllerSettings(touchControllerSettings)
    }

    fun resetTouchControls() {
        touchControls.resetTouchControls()
    }

    fun onScreenOrientationChanged(orientation: TouchControllerSettingsManager.Orientation) {
        touchControls.updateScreenOrientation(orientation)
    }

    fun isTouchControllerVisible(): Flow<Boolean> = touchControls.isTouchControllerVisible()

    fun getTouchControllerConfig(): Flow<ControllerConfig> = touchControls.getTouchControllerConfig()

    fun changeTiltConfiguration(tiltConfig: TiltConfiguration) {
        tilt.changeTiltConfiguration(tiltConfig)
    }

    fun isMenuPressed(): Flow<Boolean> = touchControls.isMenuPressed()

    fun saveSlot(index: Int) {
        withLoading {
            saves.saveSlot(index)
        }
    }

    fun loadSlot(index: Int) {
        withLoading {
            saves.loadSlot(index)
        }
    }

    fun saveQuickSave() {
        withLoading {
            saves.saveQuickSave()
        }
    }

    fun loadQuickSave() {
        withLoading {
            saves.loadQuickSave()
        }
    }

    fun reset() {
        withLoading {
            LibretroDroidSession.reset()
        }
    }

    fun toggleFastForward() {
        if (state.value.session != SessionState.Ready) return
        LibretroDroidSession.apply {
            frameSpeed = if (frameSpeed == 1) 2 else 1
        }
    }

    fun requestFinish() {
        val currentState = state.value
        if (currentState.session != SessionState.Ready) {
            sideEffects.requestSuccessfulFinish()
            return
        }
        if (currentState.busy) return
        mutableState.update { it.copy(busy = true, exiting = true) }
        GameService.schedule {
            runCatching {
                saves.writeSaveSnapshot(saves.captureSaveSnapshot())
            }
            sideEffects.requestSuccessfulFinish()
        }
    }

    fun requestBackgroundSave() {
        val currentState = state.value
        if (currentState.session != SessionState.Ready || currentState.busy) return
        GameService.schedule {
            saves.writeSaveSnapshot(saves.captureSaveSnapshot())
        }
    }

    fun handleVirtualInputEvent(events: List<InputEvent>) {
        touchControls.handleVirtualInputEvent(events)
    }

    internal suspend fun updateCoreVariables() {
        try {
            val options = coreVariablesManager.getOptionsForCore(system.id, systemCoreConfig)
            val variables =
                options
                    .map { Variable(it.key, it.value) }
                    .toTypedArray()
            LibretroDroidSession.updateVariables(*variables)
        } catch (e: Exception) {
            Timber.e(e, "Could not update core variables")
        }
    }

    internal suspend fun processRumbleEvents() {
        rumbleManager.collectAndProcessRumbleEvents(
            systemCoreConfig,
            LibretroDroidSession.rumbleEvents,
        )
    }

    fun sendKeyEvent(
        keyCode: Int,
        event: KeyEvent,
    ): Boolean = inputs.sendKeyEvent(keyCode, event)

    fun sendMotionEvent(event: MotionEvent): Boolean = inputs.sendMotionEvent(event)
}
