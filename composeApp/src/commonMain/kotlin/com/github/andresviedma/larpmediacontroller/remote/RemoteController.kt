package com.github.andresviedma.larpmediacontroller.remote

import com.github.andresviedma.larpmediacontroller.DeviceController
import com.github.andresviedma.larpmediacontroller.utils.runLoggingError
import io.github.andresviedma.tinytuya.device.RFRemoteControlDevice
import io.github.andresviedma.tinytuya.network.DeviceConnectionConfig
import io.github.andresviedma.tinytuya.protocol.TuyaProtocolVersion
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds
import kotlin.use

class RemoteController(
    val config: RemotesConfig,
) : DeviceController {
    // private var device = newRfDevice()
    private val logger = KotlinLogging.logger {}

    override suspend fun reset() {
        config.resetPush.forEach {
            pushButton(it)
        }
    }

    override suspend fun off() {
        reset()
        close()
    }

    suspend fun pushButton(button: String, afterMillis: Long? = null) {
        logger.runLoggingError {
            config.rfButtons[button]?.let {
                newRfDevice().connect().use { device ->
                    device.pushDeviceButton(button, afterMillis)
                }
            }
        }
    }

    private suspend fun RFRemoteControlDevice.pushDeviceButton(button: String, afterMillis: Long? = null) {
        config.rfButtons[button]?.let { buttonCode ->
            afterMillis?.let { delay(it.milliseconds) }
            logger.info { "*** Pushing RF button $button" }
            rfSendButton(buttonCode)
        }
    }

    suspend fun pushButtons(buttons: Collection<RemoteButtonPress>) {
        logger.runLoggingError {
            newRfDevice().connect().use { device ->
                buttons.asyncProcess { device.pushDeviceButton(it.button, it.afterMillis) }
            }
        }
    }

    suspend fun close() {
        // device.close()
        // device = newRfDevice()
    }

    suspend fun refresh() = close()

    private fun newRfDevice(): RFRemoteControlDevice {
        val tuyaConfig = DeviceConnectionConfig(
            deviceId = config.device.deviceId,
            deviceLocalKey = config.device.localKey,
            host = config.device.host,
            version = TuyaProtocolVersion.fromString(config.device.version),
        )
        return RFRemoteControlDevice(tuyaConfig, controlType = config.device.controlType)
    }

    private suspend fun <T, C: Collection<T>> C.asyncProcess(block: suspend (T) -> Unit) {
        coroutineScope {
            map {
                async {
                    try {
                        block(it)
                    } catch (e: Exception) {
                        logger.error { "ERROR: ${e.message}" }
                    }
                }
            }.awaitAll()
        }
    }
}
