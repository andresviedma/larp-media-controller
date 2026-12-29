package com.github.andresviedma.larpmediacontroller.fog

import com.github.andresviedma.larpmediacontroller.remote.TuyaDevice
import kotlinx.serialization.Serializable

@Serializable
data class FogMachineConfig(
    val device: TuyaDevice,
)

@Serializable
data class Fog(
    val forMillis: Long = 1000,
)
