package com.tervixa.wavemuzix

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.tervixa.wavemuzix.shared.platform.PlatformTarget
import com.tervixa.wavemuzix.shared.platform.currentPlatformTarget
import com.tervixa.wavemuzix.shared.ui.WaveMuzixApp
import java.awt.Dimension

fun main() = application {
    val windowState = rememberWindowState(
        size = DpSize(1200.dp, 800.dp),
        position = WindowPosition(Alignment.Center)
    )

    Window(
        onCloseRequest = ::exitApplication,
        state = windowState,
        title = "WaveMuzix"
    ) {
        LaunchedEffect(window.rootPane) {
            window.minimumSize = Dimension(820, 600)
            if (currentPlatformTarget() == PlatformTarget.MACOS) {
                // Unified macOS full-window transparent titlebar parity
                window.rootPane.putClientProperty("apple.awt.fullWindowContent", true)
                window.rootPane.putClientProperty("apple.awt.transparentTitleBar", true)
                window.rootPane.putClientProperty("apple.awt.windowTitleVisible", false)
            }
        }

        WaveMuzixApp()
    }
}
