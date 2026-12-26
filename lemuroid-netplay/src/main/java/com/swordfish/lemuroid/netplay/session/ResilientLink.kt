package com.swordfish.lemuroid.netplay.session

import com.swordfish.lemuroid.netplay.protocol.PeerRole
import com.swordfish.lemuroid.netplay.rom.GameFingerprint
import com.swordfish.lemuroid.netplay.sync.GameLink
import com.swordfish.lemuroid.netplay.sync.NetplayGameController
import com.swordfish.lemuroid.netplay.transport.ConnectionProvider
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

enum class LinkEnd {
    /** We left. */
    LOCAL,

    /** The other player left on purpose. */
    PEER_LEFT,

    /** The two phones don't have the same game. */
    MISMATCH,

    /** The link stayed down for too long. */
    GAVE_UP,
}

/**
 * Keeps a game connected: opens sessions one after the other, and when one dies (Wi-Fi hiccup, phone screen off, the
 * other phone restarting the app) it tries again until the other player is back or [maxOfflineMs] pass. The
 * [controller] is told when the link goes up or down, and it takes care of pausing and re-synchronizing.
 *
 * A fresh [ConnectionProvider] is requested from [providerFactory] for every attempt, since providers are single use.
 */
class ResilientLink(
    private val role: PeerRole,
    private val playerName: String,
    private val game: GameFingerprint,
    private val controller: NetplayGameController,
    private val providerFactory: () -> ConnectionProvider,
    private val timing: NetplaySession.Timing = NetplaySession.Timing(),
    private val attemptTimeoutMs: Long = 15_000,
    private val retryDelayMs: Long = 500,
    private val maxOfflineMs: Long = 120_000,
    private val onEnded: (LinkEnd) -> Unit,
) {
    @Volatile
    private var closed = false

    @Volatile
    private var currentSession: NetplaySession? = null

    private var started = false

    @Synchronized
    fun start() {
        check(!started) { "Already started" }
        started = true
        thread(name = "netplay-link", isDaemon = true) { loop() }
    }

    /** Leaves for good, telling the other player. */
    fun close() {
        closed = true
        currentSession?.close()
    }

    private fun loop() {
        var offlineSince = System.nanoTime()
        var failures = 0

        while (!closed) {
            val states = LinkedBlockingQueue<SessionState>()
            val session = NetplaySession(providerFactory(), role, playerName, game, timing) { states.add(it) }
            session.onGameMessage = { controller.onMessage(it) }
            currentSession = session
            session.start()

            val outcome = superviseAttempt(session, states)
            currentSession = null
            session.close()

            if (closed) break
            val end = outcome.end
            if (end != null) {
                controller.stop()
                onEnded(end)
                return
            }

            if (outcome.wasReady) {
                offlineSince = System.nanoTime()
                failures = 0
            } else {
                failures++
            }

            if (TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - offlineSince) > maxOfflineMs) {
                controller.stop()
                onEnded(LinkEnd.GAVE_UP)
                return
            }

            // Short pause so a dead network doesn't make us spin, longer after repeated failures.
            val pause = retryDelayMs * minOf(failures + 1, 6)
            try {
                Thread.sleep(pause)
            } catch (e: InterruptedException) {
                return
            }
        }

        controller.stop()
        onEnded(LinkEnd.LOCAL)
    }

    private class Outcome(val wasReady: Boolean, val end: LinkEnd?)

    /** Follows one session until it ends. Returns how, and whether it ever got to be ready. */
    private fun superviseAttempt(
        session: NetplaySession,
        states: LinkedBlockingQueue<SessionState>,
    ): Outcome {
        val startedAt = System.nanoTime()
        var ready = false

        while (true) {
            val state = states.poll(100, TimeUnit.MILLISECONDS)

            if (state == null) {
                val waited = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt)
                if (!ready && waited > attemptTimeoutMs) return Outcome(false, null)
                if (closed) return Outcome(ready, null)
                continue
            }

            when (state) {
                is SessionState.Ready -> {
                    if (!ready) {
                        ready = true
                        controller.onLinkUp(GameLink { session.sendGameMessage(it) })
                    }
                }
                is SessionState.Mismatch -> return Outcome(ready, LinkEnd.MISMATCH)
                is SessionState.Closed -> {
                    if (ready) controller.onLinkDown()
                    return Outcome(ready, if (state.reason == CloseReason.PEER_LEFT) LinkEnd.PEER_LEFT else null)
                }
                is SessionState.Failed -> {
                    if (ready) controller.onLinkDown()
                    return Outcome(ready, null)
                }
                else -> Unit
            }
        }
    }
}
