package com.github.andresviedma.larpmediacontroller

import com.github.andresviedma.larpmediacontroller.gui.getPlatform
import io.github.oshai.kotlinlogging.KotlinLogging
import java.io.File

class LarpCatalog {
    private val logger = KotlinLogging.logger {}

    fun getAvailableLarps(): List<String> {
        val vfs = getPlatform().vfs
        return listOf(
            "Usr/Larps",
            "Usr",
            "",
            "Downloads/rol",
            "Downloads",
        ).flatMap { baseDir ->
            val file = File(vfs[baseDir].absolutePath)
            val subDirs = file.listFiles().orEmpty().filter { it.isDirectory }
            subDirs.mapNotNull { dir ->
                // dir/x/larp.yaml
                dir.takeIf { File(it, "larp.yaml").exists() }?.absolutePath
            } + subDirs.mapNotNull { dir ->
                // dir/x/larp/larp.yaml
                File(dir, "larp").takeIf { File(it, "larp.yaml").exists() }?.absolutePath
            }
        }.also { all ->
            all.forEach { logger.info { "Loading $it" } }
        } + listOf("test") // In resources, for easier testing
    }
}
