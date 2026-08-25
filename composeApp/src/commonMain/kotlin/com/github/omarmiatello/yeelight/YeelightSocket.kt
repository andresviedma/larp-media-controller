package com.github.omarmiatello.yeelight

import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.network.sockets.Socket
import io.ktor.network.sockets.SocketTimeoutException
import io.ktor.network.sockets.aSocket
import io.ktor.network.sockets.openReadChannel
import io.ktor.network.sockets.openWriteChannel
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.ByteWriteChannel
import io.ktor.utils.io.errors.IOException
import io.ktor.utils.io.readUTF8Line
import io.ktor.utils.io.writeStringUtf8
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/** Thrown when the device itself reports an error for a command (not a transport failure -- not retried). */
class YeelightCommandException(val id: Int, val error: JsonObject) :
    Exception("Yeelight device returned an error for request $id: $error")

/**
 * Persistent TCP connection to a Yeelight-style device.
 *
 * A single background coroutine owns the read side of the socket. Each line
 * it reads is either:
 *  - a response to a pending [sendCommand] call (has "id") -> completes that
 *    call's deferred result, or
 *  - an unsolicited device notification (no "id") -> published on [notifications].
 *
 * Callers never read from the channel directly, so there's no race between
 * multiple consumers pulling lines off the same connection.
 *
 * Reconnection is automatic: transport failures (timeouts, IOExceptions, a
 * dead reader loop) invalidate the current connection and retry with
 * exponential backoff, up to [retries] attempts. Device-reported command
 * errors ([YeelightCommandException]) are NOT retried, since retrying an
 * "invalid params" response would just fail again.
 */
class YeelightSocket(
    private val ip: String,
    private val port: Int,
    private val timeout: Duration = 4.seconds,
    private val retries: Int = 5,
    private val baseBackoff: Duration = 200.milliseconds,
    private val maxBackoff: Duration = 5.seconds,
) {
    private data class PendingRequest(val epoch: Int, val deferred: CompletableDeferred<JsonObject>)

    private var socket: Socket? = null
    private var writeChannel: ByteWriteChannel? = null
    private var readerJob: Job? = null

    /** Bumped every time the current connection is torn down (successfully replaced or found dead). */
    private var connectionEpoch = 0

    private val connectionMutex = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val nextId = AtomicInteger(1)
    private val pending = ConcurrentHashMap<Int, PendingRequest>()

    private val json = Json { ignoreUnknownKeys = true }

    private val _notifications = MutableSharedFlow<JsonObject>(extraBufferCapacity = 64)

    /** Unsolicited "props"-style updates pushed by the device, outside of any command/response. */
    val notifications: SharedFlow<JsonObject> = _notifications.asSharedFlow()

    private val logger = KotlinLogging.logger {}

    private var keepingAlive = false

    /**
     * Sends `{"id": <auto>, "method": method, "params": params}` and suspends for the
     * matching response. Retries transport failures with backoff; rethrows immediately
     * on [YeelightCommandException] or any non-transport error.
     */
    suspend fun sendCommand(method: String, params: JsonArray = JsonArray(emptyList()), waitResponse: Boolean = true): JsonObject {
        var attemptsLeft = retries
        var attemptNumber = 0

        while (true) {
            val handle = ensureConnected()
            val id = nextId.getAndIncrement()
            val deferred = CompletableDeferred<JsonObject>()
            pending[id] = PendingRequest(handle.epoch, deferred)

            try {
                val payload = buildJsonObject {
                    put("id", id)
                    put("method", method)
                    put("params", params)
                }
                handle.writeChannel.writeStringUtf8(payload.toString() + "\r\n")
                return if (waitResponse) {
                    withTimeout(timeout) { deferred.await() }
                } else {
                    JsonObject(emptyMap())
                }
            } catch (exception: Exception) {
                pending.remove(id)

                val retryable = exception is IOException ||
                        exception is TimeoutCancellationException
                if (!retryable) throw exception

                if (attemptsLeft <= 0) {
                    logger.error(exception) { "Giving up on '$method' to $ip:$port after $attemptNumber retries" }
                    throw exception
                }

                invalidateConnection(handle.epoch, exception)
                val backoff = backoffFor(attemptNumber)
                logger.warn(exception) {
                    "'$method' to $ip:$port failed (retries left: $attemptsLeft), reconnecting in $backoff"
                }
                delay(backoff)
                attemptsLeft--
                attemptNumber++
            }
        }
    }

    suspend fun keepAlive() {
        if (!keepingAlive) {
            keepingAlive = true
            startKeepAliveLoop()
        }
    }

    /** Closes the connection and stops the reader loop. Safe to call multiple times. */
    suspend fun shutdown() {
        connectionMutex.withLock { closeLocked() }
        pending.values.toList().forEach { it.deferred.completeExceptionally(CancellationException("Socket shut down")) }
        pending.clear()
        scope.cancel()
    }

    private data class ConnectionHandle(val writeChannel: ByteWriteChannel, val epoch: Int)

    private suspend fun ensureConnected(): ConnectionHandle =
        connectionMutex.withLock {
            if (socket == null) reconnectLocked()
            ConnectionHandle(writeChannel!!, connectionEpoch)
        }

    /** Tears down the connection if it's still the one identified by [epoch], and fails its pending requests. */
    private suspend fun invalidateConnection(epoch: Int, cause: Throwable) {
        connectionMutex.withLock {
            if (epoch == connectionEpoch) closeLocked()
        }
        pending.entries
            .filter { it.value.epoch == epoch }
            .forEach { (id, request) ->
                pending.remove(id, request)
                request.deferred.completeExceptionally(cause)
            }
    }

    private fun backoffFor(attemptNumber: Int): Duration {
        val exponential = baseBackoff.inWholeMilliseconds * 2.0.pow(attemptNumber)
        val capped = min(exponential, maxBackoff.inWholeMilliseconds.toDouble())
        val withJitter = capped * Random.nextDouble(0.85, 1.15)
        return withJitter.toLong().milliseconds
    }

    /** Must be called while holding [connectionMutex]. */
    private suspend fun reconnectLocked() {
        closeLocked()

        val newSocket = aSocket(YeelightManager.ioSelector).tcp()
            .connect(ip, port)

        val newWriteChannel = newSocket.openWriteChannel(autoFlush = true)
        val newReadChannel = newSocket.openReadChannel()

        socket = newSocket
        writeChannel = newWriteChannel
        readerJob = startReaderLoop(newReadChannel, connectionEpoch)

        logger.info { "Connected to $ip:$port" }
    }

    /** Must be called while holding [connectionMutex]. Bumps [connectionEpoch] so stale handles are detected. */
    private fun closeLocked() {
        readerJob?.cancel()
        readerJob = null
        socket?.let {
            try {
                it.close()
            } catch (exception: Exception) {
                logger.warn(exception) { "Error closing socket to $ip:$port" }
            }
        }
        socket = null
        writeChannel = null
        connectionEpoch++
    }

    /** The single reader for this connection generation: dispatches responses and notifications. */
    private fun startReaderLoop(channel: ByteReadChannel, epoch: Int): Job = scope.launch {
        val failure: Throwable = try {
            while (isActive) {
                val line = channel.readUTF8Line() ?: throw IOException("Connection to $ip:$port closed by peer")
                handleLine(line)
            }
            return@launch
        } catch (exception: CancellationException) {
            return@launch // normal teardown via reconnect()/shutdown(), not a failure
        } catch (exception: Exception) {
            exception
        }

        logger.warn(failure) { "Reader loop for $ip:$port terminated" }
        invalidateConnection(epoch, failure)
    }

    private fun startKeepAliveLoop(): Job = scope.launch {
        logger.info { "Starting keep-alive loop for device $ip" }
        while (isActive) {
            delay(2000)
            runCatching {
                sendCommand("get_prop", JsonArray(listOf(JsonPrimitive("name"))), waitResponse = false)
            }
        }
    }

    private fun handleLine(line: String) {
        val element = try {
            json.parseToJsonElement(line)
        } catch (exception: Exception) {
            logger.warn(exception) { "Malformed line from $ip:$port: $line" }
            return
        }
        val obj = element as? JsonObject ?: return

        val id = obj["id"]?.jsonPrimitive?.intOrNull
        if (id == null) {
            if (!_notifications.tryEmit(obj)) {
                logger.warn { "Notification buffer full, dropping message from $ip:$port: $line" }
            }
            return
        }

        val request = pending.remove(id) ?: return // already timed out, retried elsewhere, or unknown id
        val error = obj["error"] as? JsonObject
        if (error != null) {
            request.deferred.completeExceptionally(YeelightCommandException(id, error))
        } else {
            request.deferred.complete(obj)
        }
    }
}
