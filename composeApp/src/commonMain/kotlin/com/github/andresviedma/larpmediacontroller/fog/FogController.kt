package com.github.andresviedma.larpmediacontroller.fog

import com.github.andresviedma.larpmediacontroller.DeviceController
import com.github.andresviedma.larpmediacontroller.utils.runLoggingError
import io.github.andresviedma.tinytuya.device.FogMachine
import io.github.andresviedma.tinytuya.network.DeviceConnectionConfig
import io.github.andresviedma.tinytuya.protocol.TuyaProtocolVersion
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class FogController(
    val config: FogMachineConfig,
) : DeviceController {
    private val logger = KotlinLogging.logger {}

    override suspend fun reset() {
        send { fogOff() }
    }

    override suspend fun off() {
        reset()
        close()
    }

    suspend fun send(forMillis: Long) {
        send { fogOn() }
        delay(forMillis.milliseconds)
        send { fogOff() }
    }

    suspend fun fogOn() {
        send { fogOn() }
    }

    suspend fun fogOff() {
        send { fogOff() }
    }

    suspend fun close() {
        // device.close()
        // device = newRfDevice()
    }

    suspend fun refresh() = close()

    private fun newFogDevice(): FogMachine {
        val tuyaConfig = DeviceConnectionConfig(
            deviceId = config.device.deviceId,
            deviceLocalKey = config.device.localKey,
            host = config.device.host,
            version = TuyaProtocolVersion.fromString(config.device.version),
        )
        return FogMachine(tuyaConfig)
    }

    private suspend fun send(block: suspend FogMachine.() -> Unit) {
        logger.runLoggingError {
            newFogDevice().connect().use {
                it.block()
            }
        }
    }
}
