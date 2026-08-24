package com.github.omarmiatello.yeelight

import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.network.sockets.Socket
import io.ktor.network.sockets.SocketTimeoutException
import io.ktor.network.sockets.aSocket
import io.ktor.network.sockets.openReadChannel
import io.ktor.network.sockets.openWriteChannel
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.ByteWriteChannel
import io.ktor.utils.io.readUTF8Line
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class PersistentSocket(
    private val ip: String,
    private val port: Int,
    private val timeout: Duration = 4.seconds,
    private val retries: Int = 5,
) {
    private var socket: Socket? = null
    private var writeChannel: ByteWriteChannel? = null
    private var readChannel: ByteReadChannel? = null
    private var loopJob: Job? = null

    private val mutex = Mutex()

    private val logger = KotlinLogging.logger {}

    suspend fun <T> withSocket(block: suspend (ByteWriteChannel, ByteReadChannel) -> T): T =
        mutex.withLock {
            withSocket(remainingRetries = retries, hasReconnected = false, block)
        }

    private suspend fun <T> withSocket(remainingRetries: Int = retries, hasReconnected: Boolean = false, block: suspend (ByteWriteChannel, ByteReadChannel) -> T): T {
        if (socket == null) reconnect()
        return try {
            block(writeChannel!!, readChannel!!)
        } catch (exception: SocketTimeoutException) {
            if (remainingRetries == 0) throw exception
            logger.error { "Timeout: remaining $remainingRetries" }
            reconnect()
            withSocket(remainingRetries = remainingRetries - 1, hasReconnected = true, block)
        } catch (exception: IOException) {
            if (hasReconnected) throw exception
            logger.error { "Reconnecting after: ${exception.message}" }
            reconnect()
            withSocket(remainingRetries = remainingRetries, hasReconnected = true, block)
        }
    }

    private suspend fun reconnect() {
        close()

        aSocket(YeelightManager.ioSelector).tcp()
            .connect(ip, port) {
                // socketTimeout = timeout.inWholeMilliseconds;
                logger.info { "** Before connect" }
            }
            .also {
                socket = it
                writeChannel = it.openWriteChannel(autoFlush = true)
                readChannel = it.openReadChannel()
            }

        if (loopJob == null) {
            loopJob = CoroutineScope(Dispatchers.IO).launch { readLoop() }
        }
    }

    private suspend fun close() {
        socket?.close()
        socket = null
        writeChannel = null
        readChannel = null
    }

    private suspend fun readLoop() {
        println("*** STARTING LOOP")
        while (true) {
            try {
                readChannel?.let {
                    val line = it.readUTF8Line()
                    println(line)
                }
            } catch (exception: Throwable) {
                println("****** ERROR IN LOOP: ${exception.message}")
                exception.printStackTrace()
            }
            delay(100)
        }
    }
}
