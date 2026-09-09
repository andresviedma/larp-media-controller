package com.github.andresviedma.larpmediacontroller.remote

import kotlinx.serialization.Serializable

@Serializable
data class RemotesConfig(
    val device: TuyaDevice,
    val rfButtons: Map<String, String> = mapOf(),
    val resetPush: List<String> = emptyList(),
)

@Serializable
data class TuyaDevice(
    val deviceId: String,
    val localKey: String,
    val host: String, // scan?
    val port: Int = 6668, // default?
    val version: String = "3.4",
    val controlType: Int = 1,
)

@Serializable
data class RemoteButtonPress(
    val button: String,
    val afterMillis: Long? = null,
)
