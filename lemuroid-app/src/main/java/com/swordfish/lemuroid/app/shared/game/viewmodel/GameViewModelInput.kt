package com.swordfish.lemuroid.app.shared.game.viewmodel

import android.content.Context
import android.graphics.PointF
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.shared.input.BindingScope
import com.swordfish.lemuroid.app.shared.input.GamePadKeyAliases
import com.swordfish.lemuroid.app.shared.input.StickTargets
import com.swordfish.lemuroid.app.shared.input.InputDeviceManager
import com.swordfish.lemuroid.app.shared.input.InputKey
import com.swordfish.lemuroid.app.shared.input.RetroKey
import com.swordfish.lemuroid.app.shared.input.inputclass.getInputClass
import com.swordfish.lemuroid.app.shared.settings.ControllerConfigsManager
import com.swordfish.lemuroid.app.shared.settings.GameShortcutType
import com.swordfish.lemuroid.common.coroutines.launchOnState
import com.swordfish.lemuroid.common.coroutines.safeCollect
import com.swordfish.lemuroid.common.kotlin.NTuple3
import com.swordfish.lemuroid.common.kotlin.NTuple4
import com.swordfish.lemuroid.common.kotlin.filterNotNullValues
import com.swordfish.lemuroid.common.kotlin.toIndexedMap
import com.swordfish.lemuroid.common.kotlin.zipOnKeys
import com.swordfish.lemuroid.lib.controller.ControllerConfig
import com.swordfish.lemuroid.lib.library.GameSystem
import com.swordfish.lemuroid.lib.library.SystemCoreConfig
import com.swordfish.libretrodroid.Controller
import com.swordfish.libretrodroid.GLRetroView
import com.swordfish.libretrodroid.GLRetroView.Companion.MOTION_SOURCE_ANALOG_LEFT
import com.swordfish.libretrodroid.GLRetroView.Companion.MOTION_SOURCE_ANALOG_RIGHT
import com.swordfish.libretrodroid.GLRetroView.Companion.MOTION_SOURCE_DPAD
import com.swordfish.touchinput.radial.sensors.TiltConfiguration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.launch
import timber.log.Timber
import kotlin.math.abs

class GameViewModelInput(
    private val appContext: Context,
    private val system: GameSystem,
    gameId: Int,
    private val systemCoreConfig: SystemCoreConfig,
    private val inputDeviceManager: InputDeviceManager,
    private val controllerConfigsManager: ControllerConfigsManager,
    private val retroGameView: GameViewModelRetroGameView,
    private val tilt: GameViewModelTilt,
    private val sideEffects: GameViewModelSideEffects,
    private val scope: CoroutineScope,
) : DefaultLifecycleObserver {
    private data class SingleAxisEvent(val axis: Int, val action: Int, val keyCode: Int, val port: Int)

    /** Mapping scope for this game: its own mapping, else its system's, else the global one. */
    private val bindingScope = BindingScope.Game(system.id.dbname, gameId)

    /** Right-stick directions currently held through buttons mapped to [StickTargets], per port. */
    private val heldStickTargets = mutableMapOf<Int, MutableSet<Int>>()

    private val controllerConfigsState = MutableStateFlow<Map<Int, ControllerConfig>>(mapOf())
    private val keyEventsFlow: MutableSharedFlow<KeyEvent?> = MutableSharedFlow()
    private val motionEventsFlow: MutableSharedFlow<MotionEvent> = MutableSharedFlow()

    fun getAllTiltConfigurations(): List<TiltConfiguration> {
        return controllerConfigsState.value[0]
            ?.tiltConfigurations
            ?: emptyList()
    }

    fun getControllerConfigState(): Flow<Map<Int, ControllerConfig>> {
        return controllerConfigsState
    }

    private fun sendStickMotions(
        event: MotionEvent,
        port: Int,
        hatThroughBindings: Boolean,
    ) {
        if (port < 0) return
        when (event.source) {
            InputDevice.SOURCE_JOYSTICK -> {
                if (controllerConfigsState.value[port]?.mergeDPADAndLeftStickEvents == true) {
                    sendMergedMotionEvents(event, port, hatThroughBindings)
                } else {
                    sendSeparateMotionEvents(event, port, hatThroughBindings)
                }
            }
        }
    }

    private fun sendMergedMotionEvents(
        event: MotionEvent,
        port: Int,
        hatThroughBindings: Boolean,
    ) {
        val hat =
            if (hatThroughBindings) {
                PointF(0f, 0f)
            } else {
                retrieveCoordinates(event, MotionEvent.AXIS_HAT_X, MotionEvent.AXIS_HAT_Y)
            }
        val events = listOf(hat, retrieveCoordinates(event, MotionEvent.AXIS_X, MotionEvent.AXIS_Y))

        val xVal = events.maxByOrNull { abs(it.x) }?.x ?: 0f
        val yVal = events.maxByOrNull { abs(it.y) }?.y ?: 0f

        retroGameView.retroGameView?.sendMotionEvent(MOTION_SOURCE_DPAD, xVal, yVal, port)
        retroGameView.retroGameView?.sendMotionEvent(MOTION_SOURCE_ANALOG_LEFT, xVal, yVal, port)

        sendStickMotion(
            event,
            MOTION_SOURCE_ANALOG_RIGHT,
            MotionEvent.AXIS_Z,
            MotionEvent.AXIS_RZ,
            port,
        )
    }

    private fun sendStickMotion(
        event: MotionEvent,
        source: Int,
        xAxis: Int,
        yAxis: Int,
        port: Int,
    ) {
        val coords = retrieveCoordinates(event, xAxis, yAxis)
        val held = heldStickTargets[port].orEmpty()
        if (source == MOTION_SOURCE_ANALOG_RIGHT && held.isNotEmpty()) {
            // Buttons mapped to right-stick directions (N64 C-buttons) win over the physical stick
            // on the axes they hold, so moving another stick does not release them.
            val (heldX, heldY) = StickTargets.position(held)
            val x = if (heldX != 0f) heldX else coords.x
            val y = if (heldY != 0f) heldY else coords.y
            retroGameView.retroGameView?.sendMotionEvent(source, x, y, port)
            return
        }
        retroGameView.retroGameView?.sendMotionEvent(source, coords.x, coords.y, port)
    }

    private fun sendDPADMotion(
        event: MotionEvent,
        source: Int,
        xAxis: Int,
        yAxis: Int,
        port: Int,
    ) {
        retroGameView.retroGameView?.sendMotionEvent(
            source,
            event.getAxisValue(xAxis),
            event.getAxisValue(yAxis),
            port,
        )
    }

    private fun sendSeparateMotionEvents(
        event: MotionEvent,
        port: Int,
        hatThroughBindings: Boolean,
    ) {
        // A remapped d-pad is sent as button presses instead (see initializeVirtualGamePadMotionsFlow).
        if (!hatThroughBindings) {
            sendDPADMotion(
                event,
                MOTION_SOURCE_DPAD,
                MotionEvent.AXIS_HAT_X,
                MotionEvent.AXIS_HAT_Y,
                port,
            )
        }
        sendStickMotion(
            event,
            MOTION_SOURCE_ANALOG_LEFT,
            MotionEvent.AXIS_X,
            MotionEvent.AXIS_Y,
            port,
        )
        sendStickMotion(
            event,
            MOTION_SOURCE_ANALOG_RIGHT,
            MotionEvent.AXIS_Z,
            MotionEvent.AXIS_RZ,
            port,
        )
    }

    private fun retrieveCoordinates(
        event: MotionEvent,
        xAxis: Int,
        yAxis: Int,
    ): PointF {
        return PointF(event.getAxisValue(xAxis), event.getAxisValue(yAxis))
    }

    fun sendKeyEvent(
        keyCode: Int,
        event: KeyEvent,
    ): Boolean {
        val gamePadKeyCode = GamePadKeyAliases.normalize(event.device, keyCode)
        if (InputKey(gamePadKeyCode) in event.device.getInputClass().getInputKeys()) {
            scope.launch {
                keyEventsFlow.emit(event)
            }
            return true
        }
        return false
    }

    fun requestMenu() {
        sideEffects.showMenu(tilt, this)
    }

    fun sendMotionEvent(event: MotionEvent): Boolean {
        scope.launch {
            motionEventsFlow.emit(event)
        }
        return true
    }

    fun getEnabledInputDevices(): Flow<List<InputDevice>> {
        return inputDeviceManager.getEnabledInputsObservable()
    }

    private fun updateControllers(controllers: Map<Int, ControllerConfig>) {
        retroGameView.retroGameView
            ?.getControllers()?.toIndexedMap()
            ?.zipOnKeys(controllers, this::findControllerId)
            ?.filterNotNullValues()
            ?.forEach { (port, controllerId) ->
                Timber.i("Controls setting $port to $controllerId")
                retroGameView.retroGameView?.setControllerType(port, controllerId)
            }
    }

    private fun findControllerId(
        supported: Array<Controller>,
        controllerConfig: ControllerConfig,
    ): Int? {
        return supported
            .firstOrNull { controller ->
                sequenceOf(
                    controller.id == controllerConfig.libretroId,
                    controller.description == controllerConfig.libretroDescriptor,
                ).any { it }
            }?.id
    }

    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)

        owner.launchOnState(Lifecycle.State.CREATED) {
            initializeControllerConfigsFlow()
        }

        owner.launchOnState(Lifecycle.State.CREATED) {
            initializeGamePadShortcutsFlow()
        }

        owner.launchOnState(Lifecycle.State.CREATED) {
            initializeGamePadKeysFlow()
        }

        owner.launchOnState(Lifecycle.State.CREATED) {
            initializeVirtualGamePadMotionsFlow()
        }

        owner.launchOnState(Lifecycle.State.CREATED) {
            initializeGamePadMotionsFlow()
        }

        owner.launchOnState(Lifecycle.State.RESUMED) {
            initializeControllersConfigFlow()
        }
    }

    private suspend fun initializeControllerConfigsFlow() {
        retroGameView.waitGLEvent<GLRetroView.GLRetroEvents.FrameRendered>()
        controllerConfigsState.safeCollect {
            updateControllers(it)
        }
    }

    private suspend fun initializeGamePadShortcutsFlow() {
        inputDeviceManager.getGameShortcutsObservable()
            .distinctUntilChanged()
            .safeCollect { allShortcuts ->
                allShortcuts.values
                    .firstNotNullOfOrNull { shortcuts ->
                        shortcuts.firstOrNull { it.type == GameShortcutType.MENU }
                    }
                    ?.let {
                        val message =
                            appContext.resources.getString(
                                R.string.game_toast_settings_button_using_gamepad,
                                it.name,
                            )
                        sideEffects.showToast(message)
                    }
            }
    }

    private suspend fun initializeGamePadKeysFlow() {
        val pressedKeys = mutableSetOf<Int>()

        val filteredKeyEvents =
            keyEventsFlow
                .filterNotNull()
                .filter { it.repeatCount == 0 }
                .map { Triple(it.device, it.action, GamePadKeyAliases.normalize(it.device, it.keyCode)) }
                .distinctUntilChanged()

        val combinedObservable =
            combine(
                inputDeviceManager.getGameShortcutsObservable(),
                inputDeviceManager.getGamePadsPortMapperObservable(),
                inputDeviceManager.getInputBindingsObservable(bindingScope),
                filteredKeyEvents,
                ::NTuple4,
            )

        combinedObservable
            .onStart { pressedKeys.clear() }
            .onCompletion { pressedKeys.clear() }
            .safeCollect { (shortcuts, ports, bindings, event) ->
                val (device, action, keyCode) = event
                val port = ports(device)
                val bindKeyCode = mappedKeyCode(bindings(device), keyCode)

                if (port == 0) {
                    if (bindKeyCode == KeyEvent.KEYCODE_BUTTON_MODE && action == KeyEvent.ACTION_DOWN) {
                        sideEffects.showMenu(tilt, this)
                        return@safeCollect
                    }

                    if (action == KeyEvent.ACTION_DOWN) {
                        pressedKeys.add(keyCode)
                    } else if (action == KeyEvent.ACTION_UP) {
                        pressedKeys.remove(keyCode)
                    }

                    shortcuts[device]?.forEach { shortcut ->
                        if (shortcut.keys.isNotEmpty() && pressedKeys.containsAll(shortcut.keys)) {
                            when (shortcut.type) {
                                GameShortcutType.MENU -> sideEffects.showMenu(tilt, this)
                                GameShortcutType.QUICK_LOAD -> sideEffects.loadQuickSave()
                                GameShortcutType.QUICK_SAVE -> sideEffects.saveQuickSave()
                                GameShortcutType.TOGGLE_FAST_FORWARD -> sideEffects.toggleFastForward()
                            }
                            return@safeCollect
                        }
                    }
                }

                port?.let { sendMappedKey(action, bindKeyCode, it) }
            }
    }

    /**
     * Sends a mapped input to the core: a regular virtual pad button, or a right-stick push for
     * [StickTargets] (used for the N64 C-buttons when they are mapped to controller buttons).
     */
    private fun sendMappedKey(
        action: Int,
        keyCode: Int,
        port: Int,
    ) {
        if (!StickTargets.isStickTarget(keyCode)) {
            retroGameView.retroGameView?.sendKeyEvent(action, keyCode, port)
            return
        }
        val held = heldStickTargets.getOrPut(port) { mutableSetOf() }
        if (action == KeyEvent.ACTION_DOWN) held.add(keyCode) else held.remove(keyCode)
        val (x, y) = StickTargets.position(held)
        retroGameView.retroGameView?.sendMotionEvent(MOTION_SOURCE_ANALOG_RIGHT, x, y, port)
    }

    /** Turns analog triggers into L2/R2 presses, passed through the player's mapping. */
    private suspend fun initializeVirtualGamePadMotionsFlow() {
        val events =
            combine(
                inputDeviceManager.getGamePadsPortMapperObservable(),
                inputDeviceManager.getInputBindingsObservable(bindingScope),
                motionEventsFlow,
            ) { ports, bindings, event -> Triple(ports, bindings, event) }

        events
            .mapNotNull { (ports, bindings, event) ->
                ports(event.device)?.let { Triple(it, bindings(event.device), event) }
            }
            .map { (port, deviceBindings, event) ->
                val axes = event.device.getInputClass().getAxesMap().entries

                axes.map { (axis, button) ->
                    val action =
                        if (event.getAxisValue(axis) > 0.5) {
                            KeyEvent.ACTION_DOWN
                        } else {
                            KeyEvent.ACTION_UP
                        }
                    val mappedKeyCode = deviceBindings[InputKey(button)]?.keyCode ?: button
                    SingleAxisEvent(axis, action, mappedKeyCode, port)
                }.toSet() + hatButtonEvents(event, deviceBindings, port)
            }
            .scan(emptySet<SingleAxisEvent>()) { prev, next ->
                next.minus(prev).forEach { sendMappedKey(it.action, it.keyCode, it.port) }
                next
            }
            .safeCollect { }
    }

    /**
     * When the player has remapped the d-pad, the controller's hat (d-pad axes) is turned into
     * d-pad button presses that go through their mapping, like any other button.
     */
    private fun hatButtonEvents(
        event: MotionEvent,
        deviceBindings: Map<InputKey, RetroKey>,
        port: Int,
    ): Set<SingleAxisEvent> {
        if (!isDpadRemapped(deviceBindings)) return emptySet()
        val x = event.getAxisValue(MotionEvent.AXIS_HAT_X)
        val y = event.getAxisValue(MotionEvent.AXIS_HAT_Y)
        val pressed =
            mapOf(
                KeyEvent.KEYCODE_DPAD_LEFT to (x < -HAT_THRESHOLD),
                KeyEvent.KEYCODE_DPAD_RIGHT to (x > HAT_THRESHOLD),
                KeyEvent.KEYCODE_DPAD_UP to (y < -HAT_THRESHOLD),
                KeyEvent.KEYCODE_DPAD_DOWN to (y > HAT_THRESHOLD),
            )
        return pressed.map { (direction, isPressed) ->
            val action = if (isPressed) KeyEvent.ACTION_DOWN else KeyEvent.ACTION_UP
            SingleAxisEvent(HAT_PSEUDO_AXIS_BASE + direction, action, mappedKeyCode(deviceBindings, direction), port)
        }.toSet()
    }

    private fun isDpadRemapped(deviceBindings: Map<InputKey, RetroKey>): Boolean {
        return deviceBindings.any { (input, retro) ->
            retro.keyCode != KeyEvent.KEYCODE_UNKNOWN &&
                input.keyCode != retro.keyCode &&
                (input.keyCode in DPAD_KEYS || retro.keyCode in DPAD_KEYS)
        }
    }

    /**
     * The virtual pad input for a controller input. D-pad directions keep their meaning unless the
     * player moved them: older saved mappings list them as unmapped because the d-pad was axes.
     */
    private fun mappedKeyCode(
        deviceBindings: Map<InputKey, RetroKey>,
        keyCode: Int,
    ): Int {
        val mapped = deviceBindings[InputKey(keyCode)]?.keyCode ?: return keyCode
        return if (mapped == KeyEvent.KEYCODE_UNKNOWN && keyCode in DPAD_KEYS) keyCode else mapped
    }

    private suspend fun initializeGamePadMotionsFlow() {
        val events =
            combine(
                inputDeviceManager.getGamePadsPortMapperObservable(),
                inputDeviceManager.getInputBindingsObservable(bindingScope),
                motionEventsFlow,
                ::NTuple3,
            )

        events
            .safeCollect { (ports, bindings, event) ->
                ports(event.device)?.let {
                    sendStickMotions(event, it, isDpadRemapped(bindings(event.device)))
                }
            }
    }

    private suspend fun initializeControllersConfigFlow() {
        try {
            retroGameView.waitRetroGameViewInitialized()
            val controllers = controllerConfigsManager.getControllerConfigs(system.id, systemCoreConfig)
            controllerConfigsState.value = controllers
        } catch (e: Exception) {
            Timber.e(e)
        }
    }

    companion object {
        private const val HAT_THRESHOLD = 0.5f

        /** Keeps hat directions apart from real axis ids in [SingleAxisEvent]. */
        private const val HAT_PSEUDO_AXIS_BASE = 1000

        private val DPAD_KEYS =
            setOf(
                KeyEvent.KEYCODE_DPAD_UP,
                KeyEvent.KEYCODE_DPAD_DOWN,
                KeyEvent.KEYCODE_DPAD_LEFT,
                KeyEvent.KEYCODE_DPAD_RIGHT,
            )
    }
}
