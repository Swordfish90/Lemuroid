package com.swordfish.lemuroid.netplay.sync

import com.swordfish.lemuroid.netplay.protocol.PlayerInput
import java.util.concurrent.TimeUnit

/** The buttons of both players for one frame, indexed by emulator port. */
data class FrameInputs(
    val frame: Int,
    val port0: PlayerInput,
    val port1: PlayerInput,
) {
    fun forPort(port: Int): PlayerInput = if (port == 0) port0 else port1
}

/**
 * The heart of the "play together" mode. Both phones run the same game; what keeps them identical is feeding them
 * exactly the same buttons at exactly the same frames. Nothing is predicted or rolled back: a phone only runs frame N
 * once it knows what both players pressed at frame N.
 *
 * To hide the network latency, the buttons pressed while running frame N are the ones played at frame
 * N + [inputDelay]. They travel while the next [inputDelay] frames are emulated, so the other phone already has them
 * when it gets there. With 4 frames of delay (about 67 ms at 60 fps) a connection with up to ~65 ms of one way latency
 * never makes anybody wait.
 *
 * Frame numbers restart from zero on every "epoch". An epoch begins whenever both emulators are brought to the same
 * state (see [reset]); inputs from older epochs, still travelling, are ignored.
 *
 * Thread safety: [setLocalInput] is called by the input thread, [onRemoteInput] by the network thread and
 * [nextFrame] by the emulation thread. [sendInput] is called by the emulation thread, outside any lock.
 */
class LockstepEngine(
    val localPort: Int,
    inputDelay: Int = DEFAULT_INPUT_DELAY,
    private val sendInput: (epoch: Int, frame: Int, input: PlayerInput) -> Unit,
) {
    init {
        require(localPort == 0 || localPort == 1) { "Only two players are supported" }
        require(inputDelay in 0..MAX_INPUT_DELAY) { "Input delay out of range: $inputDelay" }
    }

    /** Frames between pressing a button and seeing it. Changes only in [reset], on both phones at once. */
    @Volatile
    var inputDelay: Int = inputDelay
        private set

    private val lock = Object()

    // All of these are guarded by [lock].
    private var active = false
    private var epoch = 0
    private var nextFrame = 0
    private var publishedUpTo = -1
    private val localInputs = HashMap<Int, PlayerInput>()
    private val remoteInputs = HashMap<Long, PlayerInput>()

    @Volatile
    private var currentLocalInput = PlayerInput.NEUTRAL

    /** The buttons this player is holding right now. Taken into account for the next frames that are published. */
    fun setLocalInput(input: PlayerInput) {
        currentLocalInput = input
    }

    val localInput: PlayerInput get() = currentLocalInput

    /** True once [reset] was called for the first time. */
    val isActive: Boolean get() = synchronized(lock) { active }

    /** The next frame that will run. */
    val frame: Int get() = synchronized(lock) { nextFrame }

    val currentEpoch: Int get() = synchronized(lock) { epoch }

    /**
     * Starts counting frames from zero in [newEpoch]. Both phones must call this with the same epoch, with their
     * emulators in the very same state. The first [inputDelay] frames are played with no buttons on both sides.
     */
    fun reset(
        newEpoch: Int,
        newDelay: Int = inputDelay,
    ) {
        require(newDelay in 0..MAX_INPUT_DELAY) { "Input delay out of range: $newDelay" }
        synchronized(lock) {
            inputDelay = newDelay
            active = true
            epoch = newEpoch
            nextFrame = 0
            publishedUpTo = inputDelay - 1

            localInputs.clear()
            // Early messages of this very epoch are kept: the other phone may have started a bit before us.
            remoteInputs.keys.removeAll { epochOf(it) != newEpoch }
            for (frame in 0 until inputDelay) {
                localInputs[frame] = PlayerInput.NEUTRAL
                remoteInputs[keyOf(newEpoch, frame)] = PlayerInput.NEUTRAL
            }
            lock.notifyAll()
        }
    }

    /** Stops handing out frames (until the next [reset]) and wakes up whoever waits in [nextFrame]. */
    fun deactivate() {
        synchronized(lock) {
            active = false
            lock.notifyAll()
        }
    }

    /** Called when the other player's buttons arrive. */
    fun onRemoteInput(
        messageEpoch: Int,
        frame: Int,
        input: PlayerInput,
    ) {
        synchronized(lock) {
            // Older epochs are leftovers of a state that no longer exists. Newer ones may arrive before our reset.
            if (messageEpoch - epoch < 0) return
            if (messageEpoch == epoch && frame < nextFrame) return
            remoteInputs[keyOf(messageEpoch, frame)] = input
            lock.notifyAll()
        }
    }

    private class Outgoing(val epoch: Int, val frame: Int, val input: PlayerInput)

    /**
     * Gets the buttons of both players for the next frame, publishing the local ones for a future frame first.
     * Waits up to [timeoutMs] for the other player. Returns null if they didn't arrive in time (or the engine is
     * not active), without consuming the frame: just call it again.
     */
    fun nextFrame(timeoutMs: Long): FrameInputs? {
        // Sending is done outside the lock: a slow socket write must not block the network thread, which needs the
        // lock to deliver the other player's buttons.
        val outgoing = synchronized(lock) { if (active) publishLocked() else return null }
        outgoing?.let { sendInput(it.epoch, it.frame, it.input) }

        return synchronized(lock) { takeLocked(timeoutMs) }
    }

    private fun publishLocked(): Outgoing? {
        val publishFrame = nextFrame + inputDelay
        if (publishedUpTo >= publishFrame) return null

        val mine = currentLocalInput
        localInputs[publishFrame] = mine
        publishedUpTo = publishFrame
        return Outgoing(epoch, publishFrame, mine)
    }

    private fun takeLocked(timeoutMs: Long): FrameInputs? {
        val deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMs)
        while (active && !remoteInputs.containsKey(keyOf(epoch, nextFrame))) {
            val remainingMs = TimeUnit.NANOSECONDS.toMillis(deadline - System.nanoTime())
            if (remainingMs <= 0) break
            lock.wait(remainingMs)
        }

        if (!active) return null
        val frame = nextFrame
        val remote = remoteInputs.remove(keyOf(epoch, frame)) ?: return null
        val mine = localInputs.remove(frame) ?: PlayerInput.NEUTRAL
        nextFrame = frame + 1
        return if (localPort == 0) FrameInputs(frame, mine, remote) else FrameInputs(frame, remote, mine)
    }

    private fun keyOf(
        epoch: Int,
        frame: Int,
    ): Long = (epoch.toLong() shl 32) or (frame.toLong() and 0xFFFFFFFFL)

    private fun epochOf(key: Long): Int = (key shr 32).toInt()

    companion object {
        /** About 67 ms at 60 fps: enough for a good Wi-Fi link, small enough to feel immediate. */
        const val DEFAULT_INPUT_DELAY = 3
        const val MAX_INPUT_DELAY = 30
    }
}
