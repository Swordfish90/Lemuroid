package com.swordfish.lemuroid.netplay.transport

import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import okio.ByteString.Companion.toByteString
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

/** Where the relay server lives. Rooms are listed and played through it, so players don't need the same network. */
object RelayConfig {
    const val DEFAULT_URL = "https://lemuroid.onrender.com"
}

data class RelayRoom(
    val id: String,
    val hostName: String,
    val game: String,
    val system: String,
    val sha: String,
    val sizeBytes: Long,
    val locked: Boolean,
    val full: Boolean,
)

private val relayHttp: OkHttpClient by lazy {
    OkHttpClient.Builder()
        .pingInterval(20, TimeUnit.SECONDS)
        .connectTimeout(70, TimeUnit.SECONDS) // a sleeping free server needs a minute to wake up
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()
}

object RelayApi {
    /** Blocking. The first call can take about a minute if the server was asleep. */
    @Throws(IOException::class)
    fun listRooms(baseUrl: String = RelayConfig.DEFAULT_URL): List<RelayRoom> {
        val url = baseUrl.toHttpUrl().newBuilder().addPathSegment("rooms").build()
        relayHttp.newCall(Request.Builder().url(url).build()).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Server answered ${response.code}")
            val body = response.body?.string() ?: throw IOException("Empty answer")
            return try {
                val array = JSONObject(body).getJSONArray("rooms")
                (0 until array.length()).map {
                    val o = array.getJSONObject(it)
                    RelayRoom(
                        id = o.getString("id"),
                        hostName = o.optString("name"),
                        game = o.optString("game"),
                        system = o.optString("system"),
                        sha = o.optString("sha"),
                        sizeBytes = o.optString("size").toLongOrNull() ?: 0L,
                        locked = o.optBoolean("locked"),
                        full = o.optBoolean("full"),
                    )
                }
            } catch (e: org.json.JSONException) {
                throw IOException("Unexpected answer from the server", e)
            }
        }
    }
}

private fun webSocketRequest(
    baseUrl: String,
    path: String,
    params: Map<String, String>,
): Request {
    val builder = baseUrl.toHttpUrl().newBuilder().addPathSegment(path)
    params.forEach { (key, value) -> builder.addQueryParameter(key, value) }
    return Request.Builder().url(builder.build()).build()
}

/**
 * A room created on the relay by the host. It lives as long as the host's game: sessions come and go on it (a guest
 * that drops and comes back) while the room keeps its code.
 */
class RelayHostRoom(
    private val baseUrl: String,
    private val hostName: String,
    private val game: String,
    private val system: String,
    private val sha: String,
    private val sizeBytes: Long,
    private val password: String,
) {
    private val guests = LinkedBlockingQueue<RelayConnection>()

    @Volatile
    private var socket: WebSocket? = null

    @Volatile
    private var current: RelayConnection? = null

    @Volatile
    var code: String? = null
        private set

    @Volatile
    private var dead = false

    private val created = CountDownLatch(1)

    @Volatile
    private var failure: String? = null

    /** Blocking: creates the room on the server and returns its code. */
    @Synchronized
    @Throws(IOException::class)
    fun create(): String {
        code?.let { return it }

        val request =
            webSocketRequest(
                baseUrl,
                "host",
                mapOf(
                    "name" to hostName,
                    "game" to game,
                    "system" to system,
                    "sha" to sha,
                    "size" to sizeBytes.toString(),
                    "pass" to password,
                ),
            )
        socket = relayHttp.newWebSocket(request, HostListener())
        if (!created.await(70, TimeUnit.SECONDS)) {
            close()
            throw IOException("The server did not answer")
        }
        return code ?: throw IOException(failure ?: "Could not create the room")
    }

    /** Blocks until a guest is in the room. Throws if the room is gone or [cancelled] becomes true. */
    @Throws(IOException::class)
    fun awaitGuest(cancelled: () -> Boolean): Connection {
        while (true) {
            if (dead) throw IOException("The room is closed")
            if (cancelled()) throw IOException("Cancelled")
            val guest = guests.poll(200, TimeUnit.MILLISECONDS) ?: continue
            current = guest
            return guest
        }
    }

    fun close() {
        dead = true
        socket?.close(1000, null)
        current?.remoteClosed()
        created.countDown()
    }

    private inner class HostListener : WebSocketListener() {
        override fun onMessage(
            webSocket: WebSocket,
            text: String,
        ) {
            val json = runCatching { JSONObject(text) }.getOrNull() ?: return
            when (json.optString("op")) {
                "created" -> {
                    code = json.optString("id")
                    created.countDown()
                }
                "error" -> {
                    failure = json.optString("reason")
                    created.countDown()
                }
                "peer_joined" -> {
                    val name = json.optString("name", "Guest")
                    val connection =
                        RelayConnection(name, { webSocket.send(it.toByteString()) }, {})
                    // A guest that was still there is replaced by the new one.
                    current?.remoteClosed()
                    current = connection
                    guests.add(connection)
                }
                "peer_left" -> current?.remoteClosed()
            }
        }

        override fun onMessage(
            webSocket: WebSocket,
            bytes: ByteString,
        ) {
            current?.deliver(bytes.toByteArray())
        }

        override fun onClosed(
            webSocket: WebSocket,
            code: Int,
            reason: String,
        ) = gone()

        override fun onFailure(
            webSocket: WebSocket,
            t: Throwable,
            response: Response?,
        ) {
            failure = t.message
            gone()
        }

        private fun gone() {
            dead = true
            current?.remoteClosed()
            created.countDown()
        }
    }
}

/** Host side of one session: waits for the guest of the room. The room itself outlives the provider. */
class RelayHostProvider(private val room: RelayHostRoom) : ConnectionProvider {
    @Volatile
    private var closed = false

    override fun open(): Connection = room.awaitGuest { closed }

    override fun close() {
        closed = true
    }
}

/** Guest side: joins the room [roomCode]. */
class RelayGuestProvider(
    private val baseUrl: String,
    private val roomCode: String,
    private val password: String,
    private val guestName: String,
) : ConnectionProvider {
    @Volatile
    private var socket: WebSocket? = null

    @Volatile
    private var closed = false

    override fun open(): Connection {
        if (closed) throw IOException("Closed")

        val joined = CountDownLatch(1)
        val error = arrayOfNulls<String>(1)
        var connection: RelayConnection? = null

        val request =
            webSocketRequest(
                baseUrl,
                "join",
                mapOf("id" to roomCode, "pass" to password, "name" to guestName),
            )
        val ws =
            relayHttp.newWebSocket(
                request,
                object : WebSocketListener() {
                    override fun onMessage(
                        webSocket: WebSocket,
                        text: String,
                    ) {
                        val json = runCatching { JSONObject(text) }.getOrNull() ?: return
                        when (json.optString("op")) {
                            "joined" -> {
                                connection =
                                    RelayConnection("Room $roomCode", { webSocket.send(it.toByteString()) }, {
                                        webSocket.close(1000, null)
                                    })
                                joined.countDown()
                            }
                            "error" -> {
                                error[0] = json.optString("reason")
                                joined.countDown()
                            }
                            "host_left" -> connection?.remoteClosed()
                        }
                    }

                    override fun onMessage(
                        webSocket: WebSocket,
                        bytes: ByteString,
                    ) {
                        connection?.deliver(bytes.toByteArray())
                    }

                    override fun onClosed(
                        webSocket: WebSocket,
                        code: Int,
                        reason: String,
                    ) {
                        connection?.remoteClosed()
                        joined.countDown()
                    }

                    override fun onFailure(
                        webSocket: WebSocket,
                        t: Throwable,
                        response: Response?,
                    ) {
                        error[0] = error[0] ?: t.message
                        connection?.remoteClosed()
                        joined.countDown()
                    }
                },
            )
        socket = ws

        if (!joined.await(70, TimeUnit.SECONDS)) {
            ws.cancel()
            throw IOException("The server did not answer")
        }
        return connection ?: run {
            ws.cancel()
            throw IOException(error[0] ?: "Could not join the room")
        }
    }

    override fun close() {
        closed = true
        socket?.cancel()
    }
}
