package com.swordfish.lemuroid.netplay.sync

import com.swordfish.lemuroid.netplay.protocol.NetplayMessage
import com.swordfish.lemuroid.netplay.protocol.PlayerInput
import com.swordfish.lemuroid.netplay.protocol.SyncReason

/** What the controller needs from the emulator. All calls come from the emulation thread, at a frame boundary. */
interface EmulatorAccess {
    fun serialize(): ByteArray?

    fun unserialize(state: ByteArray): Boolean

    fun applyInput(
        port: Int,
        input: PlayerInput,
    )

    /** Releases every button and centers every stick of both ports. */
    fun clearInputs()
}

/** Where the host keeps the shared game ("guardar la partida hasta donde están"). */
interface SaveStore {
    fun write(state: ByteArray): Boolean

    fun read(): ByteArray?
}

/** Sends to the other phone through whatever link is currently up. Returns false if it couldn't. */
fun interface GameLink {
    fun send(message: NetplayMessage): Boolean
}

sealed class NetplayStatus {
    data object WaitingForPeer : NetplayStatus()

    data object Syncing : NetplayStatus()

    data object Playing : NetplayStatus()

    /** The link dropped; the game is paused until it comes back. */
    data object Reconnecting : NetplayStatus()

    data object Saved : NetplayStatus()

    data object SaveFailed : NetplayStatus()

    data object Loaded : NetplayStatus()

    data object NothingSaved : NetplayStatus()
}

/**
 * Drives the emulation of a "play together" game. The emulation thread calls [beforeFrame] before every frame: true
 * means "run it", false means "not now, call me again" (the emulator releases its locks in between).
 *
 * Both phones go through a "baseline": the host's emulator state is copied to the guest, and from that instant both
 * count frames from zero and exchange buttons ([LockstepEngine]). A baseline happens at start, after every
 * reconnection, when the host loads its saved game, and when the periodic check finds the emulators drifted.
 */
class NetplayGameController(
    val isHost: Boolean,
    private val emulator: EmulatorAccess,
    private val saveStore: SaveStore?,
    private val inputDelay: Int = LockstepEngine.DEFAULT_INPUT_DELAY,
    private val minDelay: Int = MIN_ADAPTIVE_DELAY,
    private val maxDelay: Int = MAX_ADAPTIVE_DELAY,
    private val checkIntervalFrames: Int = DEFAULT_CHECK_INTERVAL,
    private val adaptWindowFrames: Int = DEFAULT_ADAPT_WINDOW,
    private val onStatus: (NetplayStatus) -> Unit = {},
) {
    private val localPort = if (isHost) 0 else 1

    private val lock = Object()

    private enum class Phase { BASELINE, PLAYING, STOPPED }

    // Guarded by [lock].
    private var phase = Phase.BASELINE
    private var link: GameLink? = null
    private var nextTransferId = 1

    // Host baseline in progress.
    private var hostTransferId = 0
    private var hostWaitingAck = false
    private var hostAck: Boolean? = null
    private var baselineReason = SyncReason.START
    private var pendingLoad: ByteArray? = null
    private var saveRequested = false
    private var loadRequested = false
    private var resyncRequested: SyncReason? = null

    // Guest baseline in progress.
    private val assembler = StateTransfer.Assembler()
    private var guestReady: ByteArray? = null
    private var guestReadyId = 0
    private var guestApplyId = -1
    private var guestAnnouncedId = -1

    // Periodic check, guarded by [lock].
    private val localCrcs = HashMap<Long, Int>()
    private val remoteCrcs = HashMap<Long, Int>()
    private var mismatches = 0

    private var lastStatus: NetplayStatus? = null

    // Input delay that adapts to the quality of the link. The host decides; the guest follows [StateApply].
    private var hostDelay = inputDelay
    private var guestApplyDelay = inputDelay
    private var stalled = false
    private var stallEpisodes = 0
    private var windowFrames = 0
    private var calmWindows = 0

    /** Frames of delay in use right now. */
    val currentInputDelay: Int get() = engine.inputDelay

    private val engine =
        LockstepEngine(localPort, inputDelay) { epoch, frame, input ->
            val current = synchronized(lock) { link }
            current?.send(NetplayMessage.FrameInput(epoch, frame, input))
        }

    /** The buttons of the local player, from touch controls or a gamepad. Thread safe. */
    fun setLocalInput(input: PlayerInput) = engine.setLocalInput(input)

    val port: Int get() = localPort

    /** True while a game is really running (as opposed to starting, reconnecting or syncing). */
    val isPlaying: Boolean get() = synchronized(lock) { phase == Phase.PLAYING }

    fun onLinkUp(newLink: GameLink) {
        synchronized(lock) {
            if (phase == Phase.STOPPED) return
            link = newLink
            // Whatever was going on is void: both sides start over from a fresh baseline.
            beginBaselineLocked(SyncReason.RECONNECT.takeIf { reconnectNeeded } ?: SyncReason.START)
            lock.notifyAll()
        }
    }

    private var reconnectNeeded = false

    fun onLinkDown() {
        synchronized(lock) {
            if (phase == Phase.STOPPED) return
            link = null
            reconnectNeeded = true
            engine.deactivate()
            phase = Phase.BASELINE
            publish(NetplayStatus.Reconnecting)
            lock.notifyAll()
        }
    }

    fun stop() {
        synchronized(lock) {
            phase = Phase.STOPPED
            engine.deactivate()
            lock.notifyAll()
        }
    }

    /** Host only: save the shared game at the next frame boundary. */
    fun requestSave() {
        if (!isHost) return
        synchronized(lock) { saveRequested = true }
    }

    /** Host only: bring both phones back to the saved game. */
    fun requestLoad() {
        if (!isHost) return
        synchronized(lock) {
            loadRequested = true
            lock.notifyAll()
        }
    }

    fun onMessage(message: NetplayMessage) {
        synchronized(lock) {
            if (phase == Phase.STOPPED) return
            when (message) {
                is NetplayMessage.FrameInput -> engine.onRemoteInput(message.epoch, message.frame, message.input)
                is NetplayMessage.StateBegin -> if (!isHost) onStateBeginLocked(message)
                is NetplayMessage.StateChunk -> if (!isHost) onStateChunkLocked(message)
                is NetplayMessage.StateApply ->
                    if (!isHost) {
                        guestApplyId = message.transferId
                        guestApplyDelay = message.inputDelay
                    }
                is NetplayMessage.StateAck -> {
                    if (isHost && hostWaitingAck && message.transferId == hostTransferId) hostAck = message.ok
                }
                is NetplayMessage.Checksum -> onRemoteChecksumLocked(message)
                is NetplayMessage.SyncRequest -> {
                    if (isHost) resyncRequested = message.reason
                }
                else -> Unit
            }
            lock.notifyAll()
        }
    }

    /** Called by the emulation thread before each frame. Returns true if the frame must run. */
    fun beforeFrame(): Boolean {
        val currentPhase = synchronized(lock) { phase }
        return when (currentPhase) {
            Phase.STOPPED -> true
            Phase.BASELINE -> {
                if (isHost) hostBaselineStep() else guestBaselineStep()
                false
            }
            Phase.PLAYING -> playingStep()
        }
    }

    // ---- Playing ----

    private fun playingStep(): Boolean {
        if (isHost) {
            handleHostRequests()
            if (synchronized(lock) { phase } != Phase.PLAYING) return false
        }

        val inputs = engine.nextFrame(FRAME_WAIT_MS)
        if (inputs == null) {
            // The other side is late (or gone). Skip: the emulator releases its locks and calls us again.
            if (isHost && !stalled) {
                stalled = true
                stallEpisodes++
            }
            return false
        }
        stalled = false
        if (isHost) adaptDelay()

        emulator.applyInput(0, inputs.port0)
        emulator.applyInput(1, inputs.port1)
        checkDrift(inputs.frame)
        return true
    }

    /** Host: too many hiccups mean the link needs more margin; a long calm spell means it can do with less. */
    private fun adaptDelay() {
        windowFrames++
        if (windowFrames < adaptWindowFrames) return

        val episodes = stallEpisodes
        windowFrames = 0
        stallEpisodes = 0

        val newDelay =
            when {
                episodes >= STALLS_TO_RAISE -> {
                    calmWindows = 0
                    minOf(hostDelay + 1, maxDelay)
                }
                episodes == 0 -> {
                    calmWindows++
                    if (calmWindows >= CALM_WINDOWS_TO_LOWER) {
                        calmWindows = 0
                        maxOf(hostDelay - 1, minDelay)
                    } else {
                        hostDelay
                    }
                }
                else -> {
                    calmWindows = 0
                    hostDelay
                }
            }

        if (newDelay != hostDelay) {
            hostDelay = newDelay
            // A new baseline is how both phones switch to the new delay at the very same frame.
            synchronized(lock) { beginBaselineLocked(SyncReason.DESYNC) }
        }
    }

    private fun handleHostRequests() {
        val save: Boolean
        val load: Boolean
        val resync: SyncReason?
        synchronized(lock) {
            save = saveRequested
            load = loadRequested
            resync = resyncRequested
            saveRequested = false
            loadRequested = false
            resyncRequested = null
        }

        if (save) {
            val state = emulator.serialize()
            val stored = state != null && saveStore?.write(state) == true
            publish(if (stored) NetplayStatus.Saved else NetplayStatus.SaveFailed, remember = false)
        }

        if (load) {
            val stored = saveStore?.read()
            if (stored == null) {
                publish(NetplayStatus.NothingSaved, remember = false)
            } else {
                synchronized(lock) {
                    pendingLoad = stored
                    beginBaselineLocked(SyncReason.LOAD)
                }
                return
            }
        }

        if (resync != null && !load) {
            synchronized(lock) { beginBaselineLocked(SyncReason.DESYNC) }
        }
    }

    private fun checkDrift(frame: Int) {
        if (checkIntervalFrames <= 0 || frame == 0 || frame % checkIntervalFrames != 0) return
        val crc = emulator.serialize()?.let { StateTransfer.crc(it) } ?: return

        val epoch: Int
        val sendTo: GameLink?
        synchronized(lock) {
            epoch = engine.currentEpoch
            sendTo = link
            val key = checkKey(epoch, frame)
            localCrcs[key] = crc
            // Keep the maps tiny.
            if (localCrcs.size > 8) localCrcs.keys.minOrNull()?.let { localCrcs.remove(it) }
            compareLocked(key)
        }
        sendTo?.send(NetplayMessage.Checksum(epoch, frame, crc))
    }

    private fun onRemoteChecksumLocked(message: NetplayMessage.Checksum) {
        val key = checkKey(message.epoch, message.frame)
        remoteCrcs[key] = message.crc
        if (remoteCrcs.size > 8) remoteCrcs.keys.minOrNull()?.let { remoteCrcs.remove(it) }
        compareLocked(key)
    }

    private fun compareLocked(key: Long) {
        val mine = localCrcs[key] ?: return
        val theirs = remoteCrcs[key] ?: return
        localCrcs.remove(key)
        remoteCrcs.remove(key)

        if (mine == theirs) {
            mismatches = 0
            return
        }
        mismatches++
        // One mismatch could be a fluke, two in a row is real. Only the guest asks, the host decides.
        if (mismatches >= 2 && !isHost) {
            mismatches = 0
            link?.send(NetplayMessage.SyncRequest(SyncReason.DESYNC))
        }
    }

    private fun checkKey(
        epoch: Int,
        frame: Int,
    ): Long = (epoch.toLong() shl 32) or (frame.toLong() and 0xffffffffL)

    // ---- Baseline ----

    private fun beginBaselineLocked(reason: SyncReason) {
        phase = Phase.BASELINE
        baselineReason = reason
        engine.deactivate()
        hostWaitingAck = false
        hostAck = null
        guestReady = null
        guestApplyId = -1
        guestAnnouncedId = -1
        assembler.reset()
        localCrcs.clear()
        remoteCrcs.clear()
        mismatches = 0
        publish(if (link == null) NetplayStatus.WaitingForPeer else NetplayStatus.Syncing)
    }

    private fun hostBaselineStep() {
        var current: GameLink? = null
        var reason = SyncReason.START
        var waitingAck: Boolean
        var ack: Boolean?
        synchronized(lock) {
            current = link
            reason = baselineReason
            waitingAck = hostWaitingAck
            ack = hostAck
            if (current == null) {
                lock.wait(IDLE_WAIT_MS)
                return
            }
            if (waitingAck && ack == null) {
                lock.wait(IDLE_WAIT_MS)
                return
            }
        }
        val target = current ?: return

        if (!waitingAck) {
            // The host's state is the truth: either what it is right now, or the saved game being loaded.
            val state = synchronized(lock) { pendingLoad } ?: emulator.serialize()
            if (state == null) {
                // The core can't save states: nothing to synchronize from. Play from the current point.
                finishBaseline(target, 0)
                return
            }
            val id =
                synchronized(lock) {
                    hostTransferId = nextTransferId++
                    hostWaitingAck = true
                    hostAck = null
                    hostTransferId
                }
            publish(NetplayStatus.Syncing)
            val sent = StateTransfer.toMessages(id, reason, state).all { target.send(it) }
            if (!sent) synchronized(lock) { hostWaitingAck = false }
            return
        }

        val id = synchronized(lock) { hostTransferId }
        if (ack == true) {
            if (!target.send(NetplayMessage.StateApply(id, hostDelay))) {
                synchronized(lock) { hostWaitingAck = false }
                return
            }
            val load = synchronized(lock) { pendingLoad }
            if (load != null) {
                emulator.unserialize(load)
            }
            finishBaseline(target, id)
        } else {
            // The guest said the copy was damaged: send it again.
            synchronized(lock) {
                hostWaitingAck = false
                hostAck = null
            }
        }
    }

    private fun finishBaseline(
        target: GameLink,
        epoch: Int,
    ) {
        val wasLoad: Boolean
        synchronized(lock) {
            wasLoad = pendingLoad != null
            pendingLoad = null
            hostWaitingAck = false
            hostAck = null
            reconnectNeeded = false
        }
        emulator.clearInputs()
        synchronized(lock) {
            if (phase == Phase.STOPPED) return
            engine.reset(epoch, hostDelay)
            resetAdaptation()
            phase = Phase.PLAYING
        }
        publish(NetplayStatus.Playing)
        if (wasLoad) publish(NetplayStatus.Loaded, remember = false)
    }

    private fun resetAdaptation() {
        stalled = false
        stallEpisodes = 0
        windowFrames = 0
    }

    private fun onStateBeginLocked(message: NetplayMessage.StateBegin) {
        // The host decided to bring us to a new baseline (load, drift...): stop playing and receive it.
        if (phase == Phase.PLAYING) beginBaselineLocked(message.reason)
        guestReady = null
        guestApplyId = -1
        if (!assembler.begin(message)) {
            link?.send(NetplayMessage.StateAck(message.transferId, false))
            guestAnnouncedId = -1
        } else {
            guestAnnouncedId = message.transferId
            maybeCompleteLocked()
        }
    }

    private fun onStateChunkLocked(message: NetplayMessage.StateChunk) {
        if (message.transferId != guestAnnouncedId) return
        assembler.chunk(message)
        maybeCompleteLocked()
    }

    private fun maybeCompleteLocked() {
        if (!assembler.isComplete || guestReady != null) return
        val id = guestAnnouncedId
        val raw = assembler.result()
        if (raw == null) {
            link?.send(NetplayMessage.StateAck(id, false))
            guestAnnouncedId = -1
            assembler.reset()
        } else {
            guestReady = raw
            guestReadyId = id
            link?.send(NetplayMessage.StateAck(id, true))
        }
    }

    private fun guestBaselineStep() {
        val state: ByteArray
        val id: Int
        synchronized(lock) {
            val ready = guestReady
            if (ready == null || guestApplyId != guestReadyId) {
                lock.wait(IDLE_WAIT_MS)
                return
            }
            state = ready
            id = guestReadyId
            guestReady = null
        }
        emulator.unserialize(state)
        emulator.clearInputs()
        synchronized(lock) {
            if (phase == Phase.STOPPED) return
            reconnectNeeded = false
            engine.reset(id, guestApplyDelay.coerceIn(0, LockstepEngine.MAX_INPUT_DELAY))
            phase = Phase.PLAYING
        }
        publish(NetplayStatus.Playing)
    }

    private fun publish(
        status: NetplayStatus,
        remember: Boolean = true,
    ) {
        val changed: Boolean
        synchronized(lock) {
            changed = !remember || status != lastStatus
            if (remember) lastStatus = status
        }
        if (changed) onStatus(status)
    }

    companion object {
        const val DEFAULT_CHECK_INTERVAL = 300
        const val DEFAULT_ADAPT_WINDOW = 600
        private const val STALLS_TO_RAISE = 3
        private const val CALM_WINDOWS_TO_LOWER = 5
        private const val MIN_ADAPTIVE_DELAY = 2
        private const val MAX_ADAPTIVE_DELAY = 8
        private const val FRAME_WAIT_MS = 8L
        private const val IDLE_WAIT_MS = 10L
    }
}
