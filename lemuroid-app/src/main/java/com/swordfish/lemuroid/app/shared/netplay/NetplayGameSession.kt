package com.swordfish.lemuroid.app.shared.netplay

import android.content.Context
import android.view.KeyEvent
import com.swordfish.lemuroid.netplay.protocol.InputKeys
import com.swordfish.lemuroid.netplay.protocol.PeerRole
import com.swordfish.lemuroid.netplay.protocol.PlayerInput
import com.swordfish.lemuroid.netplay.rom.GameFingerprint
import com.swordfish.lemuroid.netplay.session.LinkEnd
import com.swordfish.lemuroid.netplay.session.ResilientLink
import com.swordfish.lemuroid.netplay.sync.EmulatorAccess
import com.swordfish.lemuroid.netplay.sync.LockstepEngine
import com.swordfish.lemuroid.netplay.sync.NetplayGameController
import com.swordfish.lemuroid.netplay.sync.NetplayStatus
import com.swordfish.lemuroid.netplay.sync.SaveStore
import com.swordfish.lemuroid.netplay.transport.BluetoothClientProvider
import com.swordfish.lemuroid.netplay.transport.BluetoothHostProvider
import com.swordfish.lemuroid.netplay.transport.BluetoothSupport
import com.swordfish.lemuroid.netplay.transport.ConnectionProvider
import com.swordfish.lemuroid.netplay.transport.RelayGuestProvider
import com.swordfish.lemuroid.netplay.transport.RelayHostProvider
import com.swordfish.lemuroid.netplay.transport.RelayHostRoom
import com.swordfish.lemuroid.netplay.transport.TcpClientProvider
import com.swordfish.lemuroid.netplay.transport.TcpHostProvider
import com.swordfish.libretrodroid.GLRetroView
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import timber.log.Timber
import java.io.File
import java.io.Serializable

/** Everything the game process needs to join the "play together" session the lobby agreed on. */
data class NetplayLaunchInfo(
    val isHost: Boolean,
    val bluetooth: Boolean,
    val address: String?,
    val port: Int,
    val bluetoothAddress: String?,
    val systemId: String,
    val sizeBytes: Long,
    val sha256: String,
    val playerName: String,
    /** Online play through the relay server instead of a direct link. */
    val internet: Boolean = false,
    val relayUrl: String = "",
    /** Guest: the room to join. Host: unused (the server hands out the code). */
    val roomCode: String = "",
    val roomPassword: String = "",
    val gameTitle: String = "",
) : Serializable {
    val fingerprint: GameFingerprint get() = GameFingerprint(systemId, sizeBytes, sha256)
}

/** The play-together session of this process (the game runs in its own process), if any. */
object NetplayRuntime {
    @Volatile
    var session: NetplayGameSession? = null
}

/**
 * Connects the emulator view with the lockstep controller and the reconnecting link. Lives as long as the game.
 */
class NetplayGameSession(private val context: Context, private val info: NetplayLaunchInfo) {
    val isHost: Boolean get() = info.isHost

    private val statusFlow = MutableStateFlow<NetplayStatus?>(null)
    val status: StateFlow<NetplayStatus?> = statusFlow

    private val endedFlow = MutableStateFlow<LinkEnd?>(null)
    val ended: StateFlow<LinkEnd?> = endedFlow

    @Volatile
    private var view: GLRetroView? = null

    private val localInputLock = Any()
    private var localInput = PlayerInput.NEUTRAL

    private val applied = arrayOf(PlayerInput.NEUTRAL, PlayerInput.NEUTRAL)

    private val emulator =
        object : EmulatorAccess {
            override fun serialize(): ByteArray? = view?.serializeStateInHook()

            override fun unserialize(state: ByteArray): Boolean = view?.unserializeStateInHook(state) ?: false

            override fun applyInput(
                port: Int,
                input: PlayerInput,
            ) = apply(port, input)

            override fun clearInputs() {
                apply(0, PlayerInput.NEUTRAL)
                apply(1, PlayerInput.NEUTRAL)
            }
        }

    @Volatile
    private var slot = 0

    private val slotStore =
        object : SaveStore {
            override fun write(state: ByteArray) = FileSaveStore(saveFile(slot)).write(state)

            override fun read() = FileSaveStore(saveFile(slot)).read()
        }

    private val controller =
        NetplayGameController(
            isHost = info.isHost,
            emulator = emulator,
            saveStore = if (info.isHost) slotStore else null,
            inputDelay = if (info.internet) 8 else LockstepEngine.DEFAULT_INPUT_DELAY,
            minDelay = if (info.internet) 6 else 2,
            maxDelay = if (info.internet) 24 else 8,
            onStatus = { statusFlow.value = it },
        )

    private val link =
        ResilientLink(
            role = if (info.isHost) PeerRole.HOST else PeerRole.GUEST,
            playerName = info.playerName,
            game = info.fingerprint,
            controller = controller,
            providerFactory = { createProvider() },
            onEnded = { endedFlow.value = it },
        )

    private fun saveFile(slot: Int): File {
        val dir = File(context.filesDir, "netplay").apply { mkdirs() }
        return File(dir, "shared-${info.systemId}-${info.sha256.take(16)}-$slot.state")
    }

    private val roomCodeFlow = MutableStateFlow<String?>(null)

    /** Online host only: the code friends type/pick to join, once the server created the room. */
    val roomCode: StateFlow<String?> = roomCodeFlow

    private val hostRoom: RelayHostRoom? by lazy {
        if (info.internet && info.isHost) {
            RelayHostRoom(
                baseUrl = info.relayUrl,
                hostName = info.playerName,
                game = info.gameTitle,
                system = info.systemId,
                sha = info.sha256,
                sizeBytes = info.sizeBytes,
                password = info.roomPassword,
            )
        } else {
            null
        }
    }

    private fun createProvider(): ConnectionProvider {
        if (info.internet) {
            val room = hostRoom
            if (room != null) {
                roomCodeFlow.value = room.create()
                return RelayHostProvider(room)
            }
            return RelayGuestProvider(info.relayUrl, info.roomCode, info.roomPassword, info.playerName)
        }
        val adapter = if (info.bluetooth) BluetoothSupport.adapter(context) else null
        return when {
            info.bluetooth && adapter == null -> throw java.io.IOException("Bluetooth not available")
            info.bluetooth && info.isHost -> BluetoothHostProvider(adapter!!)
            info.bluetooth -> BluetoothClientProvider(adapter!!.getRemoteDevice(info.bluetoothAddress.orEmpty()))
            info.isHost -> TcpHostProvider(info.port).also { it.bind() }
            else -> TcpClientProvider(info.address.orEmpty(), info.port)
        }
    }

    fun attach(retroView: GLRetroView) {
        view = retroView
        retroView.inputInterceptor =
            object : GLRetroView.InputInterceptor {
                override fun onKeyEvent(
                    action: Int,
                    keyCode: Int,
                    port: Int,
                ): Boolean {
                    onLocalKey(action == KeyEvent.ACTION_DOWN, keyCode)
                    return true
                }

                override fun onMotionEvent(
                    source: Int,
                    xAxis: Float,
                    yAxis: Float,
                    port: Int,
                ): Boolean {
                    onLocalMotion(source, xAxis, yAxis)
                    return true
                }
            }
        retroView.setFrameHook(
            object : GLRetroView.FrameHook {
                override fun beforeFrame(): Boolean =
                    try {
                        controller.beforeFrame()
                    } catch (e: Exception) {
                        Timber.e(e, "Netplay frame hook failed")
                        true
                    }
            },
        )
        link.start()
    }

    /** Host only: saves the shared game in [slotIndex]. The guest can't save or load. */
    fun requestSave(slotIndex: Int) {
        slot = slotIndex
        controller.requestSave()
    }

    /** Host only: both phones go back to the game saved in [slotIndex]. */
    fun requestLoad(slotIndex: Int) {
        slot = slotIndex
        controller.requestLoad()
    }

    /** Leaves for good (tells the other phone). */
    fun leave() {
        link.close()
        runCatching { hostRoom?.close() }
        view?.setFrameHook(null)
    }

    private fun onLocalKey(
        down: Boolean,
        keyCode: Int,
    ) {
        val bits = KEY_TO_BITS[keyCode] ?: return
        synchronized(localInputLock) {
            bits.forEach { localInput = localInput.withKey(it, down) }
            controller.setLocalInput(localInput)
        }
    }

    private fun onLocalMotion(
        source: Int,
        x: Float,
        y: Float,
    ) {
        val qx = PlayerInput.quantize(x)
        val qy = PlayerInput.quantize(y)
        synchronized(localInputLock) {
            localInput =
                when (source) {
                    GLRetroView.MOTION_SOURCE_DPAD -> localInput.copy(dpadX = qx, dpadY = qy)
                    GLRetroView.MOTION_SOURCE_ANALOG_LEFT -> localInput.copy(leftX = qx, leftY = qy)
                    GLRetroView.MOTION_SOURCE_ANALOG_RIGHT -> localInput.copy(rightX = qx, rightY = qy)
                    else -> localInput
                }
            controller.setLocalInput(localInput)
        }
    }

    /** Called on the emulation thread: sends to the core only what changed since the last frame. */
    private fun apply(
        port: Int,
        input: PlayerInput,
    ) {
        val target = view ?: return
        val before = applied[port]
        if (before == input) return

        val changed = before.keys xor input.keys
        if (changed != 0) {
            for (bit in 0 until InputKeys.COUNT) {
                if ((changed shr bit) and 1 == 0) continue
                val action = if (input.isPressed(bit)) KeyEvent.ACTION_DOWN else KeyEvent.ACTION_UP
                target.sendKeyEventDirect(action, BIT_TO_KEY[bit], port)
            }
        }
        if (before.dpadX != input.dpadX || before.dpadY != input.dpadY) {
            target.sendMotionEventDirect(
                GLRetroView.MOTION_SOURCE_DPAD,
                PlayerInput.dequantize(input.dpadX),
                PlayerInput.dequantize(input.dpadY),
                port,
            )
        }
        if (before.leftX != input.leftX || before.leftY != input.leftY) {
            target.sendMotionEventDirect(
                GLRetroView.MOTION_SOURCE_ANALOG_LEFT,
                PlayerInput.dequantize(input.leftX),
                PlayerInput.dequantize(input.leftY),
                port,
            )
        }
        if (before.rightX != input.rightX || before.rightY != input.rightY) {
            target.sendMotionEventDirect(
                GLRetroView.MOTION_SOURCE_ANALOG_RIGHT,
                PlayerInput.dequantize(input.rightX),
                PlayerInput.dequantize(input.rightY),
                port,
            )
        }
        applied[port] = input
    }

    private class FileSaveStore(private val file: File) : SaveStore {
        override fun write(state: ByteArray): Boolean =
            runCatching {
                val tmp = File(file.parentFile, file.name + ".tmp")
                tmp.writeBytes(state)
                tmp.renameTo(file)
            }.getOrDefault(false)

        override fun read(): ByteArray? = runCatching { if (file.exists()) file.readBytes() else null }.getOrNull()
    }

    private companion object {
        val BIT_TO_KEY =
            IntArray(InputKeys.COUNT).also {
                it[InputKeys.A] = KeyEvent.KEYCODE_BUTTON_A
                it[InputKeys.B] = KeyEvent.KEYCODE_BUTTON_B
                it[InputKeys.X] = KeyEvent.KEYCODE_BUTTON_X
                it[InputKeys.Y] = KeyEvent.KEYCODE_BUTTON_Y
                it[InputKeys.L1] = KeyEvent.KEYCODE_BUTTON_L1
                it[InputKeys.R1] = KeyEvent.KEYCODE_BUTTON_R1
                it[InputKeys.L2] = KeyEvent.KEYCODE_BUTTON_L2
                it[InputKeys.R2] = KeyEvent.KEYCODE_BUTTON_R2
                it[InputKeys.START] = KeyEvent.KEYCODE_BUTTON_START
                it[InputKeys.SELECT] = KeyEvent.KEYCODE_BUTTON_SELECT
                it[InputKeys.THUMB_L] = KeyEvent.KEYCODE_BUTTON_THUMBL
                it[InputKeys.THUMB_R] = KeyEvent.KEYCODE_BUTTON_THUMBR
                it[InputKeys.DPAD_UP] = KeyEvent.KEYCODE_DPAD_UP
                it[InputKeys.DPAD_DOWN] = KeyEvent.KEYCODE_DPAD_DOWN
                it[InputKeys.DPAD_LEFT] = KeyEvent.KEYCODE_DPAD_LEFT
                it[InputKeys.DPAD_RIGHT] = KeyEvent.KEYCODE_DPAD_RIGHT
            }

        val KEY_TO_BITS: Map<Int, List<Int>> =
            buildMap {
                BIT_TO_KEY.forEachIndexed { bit, key -> put(key, listOf(bit)) }
                put(KeyEvent.KEYCODE_DPAD_UP_LEFT, listOf(InputKeys.DPAD_UP, InputKeys.DPAD_LEFT))
                put(KeyEvent.KEYCODE_DPAD_UP_RIGHT, listOf(InputKeys.DPAD_UP, InputKeys.DPAD_RIGHT))
                put(KeyEvent.KEYCODE_DPAD_DOWN_LEFT, listOf(InputKeys.DPAD_DOWN, InputKeys.DPAD_LEFT))
                put(KeyEvent.KEYCODE_DPAD_DOWN_RIGHT, listOf(InputKeys.DPAD_DOWN, InputKeys.DPAD_RIGHT))
            }
    }
}
