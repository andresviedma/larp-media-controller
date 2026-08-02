package com.github.andresviedma.larpmediacontroller

import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import korlibs.io.async.launch
// import java.security.Security

fun main() = application {
    // Security.addProvider(BouncyCastleProvider())

    Window(
        onCloseRequest = ::exitApplication,
        title = "Larp Media Controller",
        icon = painterResource("icon.png"),
        onPreviewKeyEvent = {
            asyncLauncher.launch { triggerLarpKeyAction(it.key.nativeKeyCode) }
            true
        }
    ) {
        App()
    }
}
