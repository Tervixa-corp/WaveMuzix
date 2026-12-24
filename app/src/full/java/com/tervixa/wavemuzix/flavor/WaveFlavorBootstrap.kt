package com.tervixa.wavemuzix.flavor

import android.content.Context
import com.google.android.gms.cast.CastMediaControlIntent
import com.google.android.gms.cast.framework.CastOptions
import com.google.android.gms.cast.framework.OptionsProvider
import com.google.android.gms.cast.framework.SessionProvider
import com.tervixa.wavemuzix.shared.core.CrashReporterConfig
import com.tervixa.wavemuzix.shared.core.WaveCastController
import com.tervixa.wavemuzix.shared.core.WaveCrashReporter
import com.tervixa.wavemuzix.shared.core.WavePiiScrubber
import com.tervixa.wavemuzix.shared.core.WaveServiceLocator
import io.sentry.Breadcrumb
import io.sentry.Sentry
import io.sentry.android.core.SentryAndroid

class WaveCastOptionsProvider : OptionsProvider {
    override fun getCastOptions(context: Context): CastOptions {
        return CastOptions.Builder()
            .setReceiverApplicationId(CastMediaControlIntent.DEFAULT_MEDIA_RECEIVER_APPLICATION_ID)
            .build()
    }

    override fun getAdditionalSessionProviders(context: Context): List<SessionProvider>? = null
}

class FullGoogleCastController : WaveCastController {
    override val isGoogleCastSupported: Boolean = true
    override fun startDiscovery() = Unit
    override fun stopDiscovery() = Unit
    override fun disconnect() = Unit
}

class SentryWaveCrashReporter(private val appContext: Context) : WaveCrashReporter {
    override val isAvailableInBuild: Boolean = true
    override var isUserEnabled: Boolean = true

    override fun init(config: CrashReporterConfig) {
        if (!isUserEnabled || config.dsn.isBlank()) return
        SentryAndroid.init(appContext) { options ->
            options.dsn = config.dsn
            options.environment = config.environment
            options.release = "wavemuzix@${config.releaseVersion}"
            options.isSendDefaultPii = false
            options.setBeforeBreadcrumb { breadcrumb, _ ->
                if (!isUserEnabled) return@setBeforeBreadcrumb null
                breadcrumb.message = breadcrumb.message?.let { WavePiiScrubber.scrubText(it) }
                breadcrumb
            }
            options.setBeforeSend { event, _ ->
                if (!isUserEnabled) return@setBeforeSend null
                event.user = null
                event.request?.let { req ->
                    req.cookies = null
                    req.headers = null
                    req.queryString = null
                    req.fragment = null
                }
                event
            }
        }
    }

    override fun recordException(throwable: Throwable, tags: Map<String, String>) {
        if (!isUserEnabled) return
        val safeTags = WavePiiScrubber.scrubMap(tags)
        Sentry.withScope { scope ->
            safeTags.forEach { (k, v) -> scope.setTag(k, v) }
            Sentry.captureException(throwable)
        }
    }

    override fun addBreadcrumb(category: String, message: String, data: Map<String, String>) {
        if (!isUserEnabled) return
        val crumb = Breadcrumb().apply {
            this.category = category
            this.message = WavePiiScrubber.scrubText(message)
            WavePiiScrubber.scrubMap(data).forEach { (k, v) -> setData(k, v) }
        }
        Sentry.addBreadcrumb(crumb)
    }

    override fun setUserPreference(enabled: Boolean) {
        isUserEnabled = enabled
        if (!enabled) {
            Sentry.close()
        }
    }
}

object WaveFlavorBootstrap {
    fun register(context: Context) {
        WaveServiceLocator.registerSingleton(WaveCrashReporter::class, SentryWaveCrashReporter(context.applicationContext))
        WaveServiceLocator.registerSingleton(WaveCastController::class, FullGoogleCastController())
    }
}
