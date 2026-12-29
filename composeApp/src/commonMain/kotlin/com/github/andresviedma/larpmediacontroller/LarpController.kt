package com.github.andresviedma.larpmediacontroller

import com.github.andresviedma.larpmediacontroller.fog.FogController
import com.github.andresviedma.larpmediacontroller.gui.decreaseSystemVolume
import com.github.andresviedma.larpmediacontroller.gui.getPlatform
import com.github.andresviedma.larpmediacontroller.gui.increaseSystemVolume
import com.github.andresviedma.larpmediacontroller.lights.LightsController
import com.github.andresviedma.larpmediacontroller.projector.ProjectorController
import com.github.andresviedma.larpmediacontroller.projector.ProjectorMediaConfig
import com.github.andresviedma.larpmediacontroller.projector.omxplayer.OmxPlayerProjectorController
import com.github.andresviedma.larpmediacontroller.projector.vlc.VlcProjectorController
import com.github.andresviedma.larpmediacontroller.remote.RemoteController
import com.github.andresviedma.larpmediacontroller.sound.MusicController
import com.github.andresviedma.larpmediacontroller.sound.MusicControllerConfig
import com.github.andresviedma.larpmediacontroller.sound.SoundController
import com.github.andresviedma.larpmediacontroller.sound.SoundControllerConfig
import com.github.omarmiatello.yeelight.YeelightManager
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import larp_media_controller.composeapp.generated.resources.Res
import net.mamoe.yamlkt.Yaml
import org.jetbrains.compose.resources.ExperimentalResourceApi
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalResourceApi::class)
class LarpController private constructor(
    private val larpFileName: String,
) {
    lateinit var larp: Larp
    lateinit var baseLarpDir: String
    private var loaded = false

    lateinit var lightsController: LightsController
    lateinit var musicController: MusicController
    lateinit var soundController: SoundController
    var remoteVideoController: ProjectorController? = null
    var remoteMusicController: ProjectorController? = null
    var remoteSoundController: ProjectorController? = null
    var remoteController: RemoteController? = null
    var fogController: FogController? = null

    fun getFirstScenePosition(): ScenePosition =
        ScenePosition(1, larp.numberOfScenes).takeIf { larp.hasScenes }
            ?: throw RuntimeException("Larp with no scenes")

    fun getSceneInfo(position: ScenePosition): LarpScene =
        if (larp.hasScenes) larp.scenes[position.number - 1] else throw RuntimeException("Invalid scene position")

    suspend fun runSceneSettings(position: ScenePosition) {
        runDevicesSettings(getSceneInfo(position).settings)
    }

    suspend fun runDevicesSettings(settings: DevicesSettings?) {
        val actualSettings = settings.withFilledPresets()

        coroutineScope {
            (
                listOfNotNull(
                    actualSettings?.music?.let { async { musicController.play(it) } },
                    async {
                        actualSettings?.lightsoff?.let { lightsController.offBulbs(it) }
                        actualSettings?.lightson?.let { lightsController.onBulbs(it) }
                        actualSettings?.effectiveLightColors?.let { lightsController.setBulbColors(it) }
                        actualSettings?.lightwhites?.let { lightsController.setWhites(it) }
                        actualSettings?.lightflows?.let { lightsController.setBulbFlows(it) }
                    },
                    actualSettings?.remoteButtons?.let { async { remoteController?.pushButtons(it) } },
                    actualSettings?.fog?.let { async { fogController?.send(it.forMillis) } },
                    actualSettings?.sound?.let { async { soundController.play(it) } },
                    actualSettings?.remoteVideo?.let { async { remoteVideoController?.play(it) } },
                    actualSettings?.remoteMusic?.let { async { remoteVideoController?.play(it) } },

                ) + actualSettings?.delayed?.values.orEmpty().map { delayed ->
                    async {
                        delay(delayed.afterMillis.milliseconds)
                        runDevicesSettings(delayed.settings)
                    }
                }
            ).awaitAll()
        }
    }

    suspend fun runPresetSettings(preset: String) {
        runDevicesSettings(getPresetSettings(preset))
    }

    suspend fun runSceneAction(position: ScenePosition, action: String) {
        getSceneInfo(position).actions[action]?.let { actionDef ->
            runDevicesSettings(actionDef.settings)
            actionDef.sound?.let { soundController.play(it) }
        }
    }

    fun getPresetSettings(preset: String): DevicesSettings? =
        larp.presets[preset]?.withFilledPresets()

    suspend fun reset() {
        // Cancel everything unfinished
        asyncLauncher.coroutineContext.cancelChildren()

        withContext(Job()) {
            coroutineScope {
                awaitAll(
                    async { musicController.reset() },
                    async { lightsController.reset() },
                    async { remoteVideoController?.reset() },
                    async { remoteMusicController?.reset() },
                    async { remoteSoundController?.reset() },
                    async { remoteController?.reset() },
                    async { fogController?.reset() },
                )
            }
        }
    }

    suspend fun endOfScene() {
        // Cancel everything unfinished
        asyncLauncher.coroutineContext.cancelChildren()

        withContext(Job()) {
            coroutineScope {
                awaitAll(
                    async {
                        lightsController.off()
                        delay(2000.milliseconds)
                        lightsController.reset()
                    },
                    async { musicController.reset() },
                    async { remoteVideoController?.reset() },
                    async { remoteMusicController?.reset() },
                    async { remoteSoundController?.reset() },
                    async { remoteController?.reset() },
                    async { fogController?.reset() },
                )
            }
        }
    }

    suspend fun off() {
        // Cancel everything unfinished
        asyncLauncher.coroutineContext.cancelChildren()

        withContext(Job()) {
            coroutineScope {
                awaitAll(
                    async {
                        musicController.off()
                        lightsController.off()
                    },
                    async {
                        runCatching { remoteMusicController?.reset() }
                        runCatching { remoteSoundController?.reset() }
                        runCatching { remoteVideoController?.off() }
                        runCatching { remoteController?.close() }
                        runCatching { fogController?.reset() }
                    }
                )
            }
        }
    }

    suspend fun shortcutAction(keyCode: Int, position: ScenePosition): Boolean {
        try {
            val action = larp.shortcuts[keyCode] ?: return false
            logger.info { "Shortcut $keyCode - action $action" }
            when (action.trim()) {
                "volume-up" -> increaseSystemVolume()
                "volume-down" -> decreaseSystemVolume()
                "playpause" -> musicController.togglePlay()
                "end-of-scene" -> endOfScene()
                "noop" -> {}

                "scene-trigger" -> {
                    getSceneInfo(position).shortcutAction?.let {
                        runSceneAction(position, it)
                    }
                }

                else -> {
                    // Preset
                    if (larp.presets.containsKey(action)) {
                        runPresetSettings(action)
                    } else {
                        return false
                    }
                }
            }
            return true
        } catch (exception: Exception) {
            logger.error(exception) { "ERROR in shortcut: ${exception.message}" }
            return false
        }
    }

    private fun DevicesSettings?.withFilledPresets(): DevicesSettings? = when {
        this == null -> null
        preset == null -> this
        else -> {
            val baseSettings = larp.presets[preset]?.withFilledPresets()
            baseSettings?.overridenWith(this.copy(preset = null)) ?: this
        }
    }

    private suspend fun load() {
        if (!loaded) {
            loadLarpInfo()

            val yeelightManager = YeelightManager(enableLog = true)
            lightsController = LightsController(
                lightsInfo = larp.devices.yeelight?.bulbs.orEmpty().filter { it.active },
                yeelight = yeelightManager
            )
            lightsController.refresh()
            musicController = MusicController(
                baseLarpDir = baseLarpDir,
                config = MusicControllerConfig(
                    files = larp.devices.music?.files
                )
            )
            soundController = SoundController(
                baseLarpDir = baseLarpDir,
                config = SoundControllerConfig(
                    files = larp.devices.sound?.files
                )
            )
            larp.devices.projector?.takeIf { !it.disabled }?.let {
                remoteVideoController = projectorController("video", it)
                remoteMusicController = projectorController("music", it)
                remoteSoundController = projectorController("sound", it)
            }
            larp.devices.remote?.let { remoteController = RemoteController(it) }
            larp.devices.fogMachine?.let { fogController = FogController(it) }

            loaded = true
        }
    }

    private fun projectorController(name: String, config: ProjectorMediaConfig): ProjectorController =
        when {
            config.vlc != null -> VlcProjectorController(name, config)
            else -> OmxPlayerProjectorController(name, config)
        }

    private suspend fun loadLarpInfo() {
        val (baseDir, yaml) = if (larpFileName.contains('/')) {
            getPlatform().vfs[larpFileName].let {
                it.absolutePath to it["larp.yaml"].readBytes().toString(Charsets.UTF_8)
            }
        } else {
            "" to Res.readBytes("files/$larpFileName.yaml").toString(Charsets.UTF_8)
        }
        val larp0 = Yaml.decodeFromString(Larp.serializer(), yaml)
        val devicesEnv = runCatching {
            val yamlEnv = Res.readBytes("files/$larpFileName-${getPlatform().name}.yaml").toString(Charsets.UTF_8)
            Yaml.decodeFromString(LarpDevicesConfig.serializer(), yamlEnv)
        }.getOrNull()
        larp = larp0.copy(devices = larp0.devices.overridenWith(devicesEnv))
        baseLarpDir = baseDir
    }

    companion object {
        private val logger = KotlinLogging.logger {}

        suspend fun loadLarp(name: String): LarpController =
            LarpController(name).also {
                logger.info { "Loading LARP $name" }
                it.load()
                logger.info { "Loading LARP $name DONE" }
            }
    }
}
