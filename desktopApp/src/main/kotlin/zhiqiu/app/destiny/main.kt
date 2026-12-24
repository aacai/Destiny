package zhiqiu.app.destiny

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import io.github.vinceglb.filekit.FileKit
import java.awt.Desktop

private const val APP_NAME = "Destiny"

fun main() {
    // AWT reads the macOS application menu name during initialization.
    val isMac = System.getProperty("os.name").startsWith("Mac")
    val isWindows = System.getProperty("os.name").contains("Win", ignoreCase = true)
    if (isMac) {
        System.setProperty("apple.awt.application.name", APP_NAME)
    }

    application {
        FileKit.init(appId = "zhiqiu.app.destiny")
        Window(
            onCloseRequest = ::exitApplication,
            title = APP_NAME,
            undecorated = isWindows,
        ) {
            val aboutOpen = remember { mutableStateOf(false) }
            DisposableEffect(Unit) {
                val desktop = if (isMac && Desktop.isDesktopSupported()) Desktop.getDesktop() else null
                val aboutDesktop = desktop?.takeIf { it.isSupported(Desktop.Action.APP_ABOUT) }
                aboutDesktop?.setAboutHandler { aboutOpen.value = true }
                onDispose { aboutDesktop?.setAboutHandler(null) }
            }
            App(aboutOpen = aboutOpen)
        }
    }
}
