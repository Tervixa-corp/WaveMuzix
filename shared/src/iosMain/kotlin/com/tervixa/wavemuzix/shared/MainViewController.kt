package com.tervixa.wavemuzix.shared

import androidx.compose.ui.uikit.OnFocusBehavior
import androidx.compose.ui.window.ComposeUIViewController
import com.tervixa.wavemuzix.shared.ui.WaveMuzixApp
import platform.UIKit.UIViewController

/**
 * Native SwiftUI entry point for WaveMuzix iOS.
 * Configures OnFocusBehavior.DoNothing to avoid double IME padding on iOS 17/18+.
 */
fun MainViewController(): UIViewController = ComposeUIViewController(
    configure = {
        onFocusBehavior = OnFocusBehavior.DoNothing
    }
) {
    WaveMuzixApp()
}
