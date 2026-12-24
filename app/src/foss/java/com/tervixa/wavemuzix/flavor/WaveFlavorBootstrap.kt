package com.tervixa.wavemuzix.flavor

import android.content.Context
import com.tervixa.wavemuzix.shared.core.NoOpCastController
import com.tervixa.wavemuzix.shared.core.NoOpCrashReporter
import com.tervixa.wavemuzix.shared.core.WaveCastController
import com.tervixa.wavemuzix.shared.core.WaveCrashReporter
import com.tervixa.wavemuzix.shared.core.WaveServiceLocator

object WaveFlavorBootstrap {
    fun register(context: Context) {
        WaveServiceLocator.registerSingleton(WaveCrashReporter::class, NoOpCrashReporter)
        WaveServiceLocator.registerSingleton(WaveCastController::class, NoOpCastController)
    }
}
