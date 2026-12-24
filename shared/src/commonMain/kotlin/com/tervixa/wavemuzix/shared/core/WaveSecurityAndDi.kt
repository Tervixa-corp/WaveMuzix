package com.tervixa.wavemuzix.shared.core

import kotlin.reflect.KClass

/**
 * Wraps sensitive credentials, cookies, or tokens so accidental string interpolation
 * or logging never exposes raw secret material.
 */
class RedactedSecret(private val rawValue: String) {
    fun exposeForTransport(): String = rawValue
    fun isBlank(): Boolean = rawValue.isBlank()
    override fun toString(): String = "[REDACTED]"
    override fun equals(other: Any?): Boolean =
        other is RedactedSecret && constantTimeEquals(rawValue, other.rawValue)
    override fun hashCode(): Int = 0
}

fun constantTimeEquals(a: String, b: String): Boolean {
    val aBytes = a.encodeToByteArray()
    val bBytes = b.encodeToByteArray()
    var diff = aBytes.size xor bBytes.size
    val maxLen = maxOf(aBytes.size, bBytes.size)
    for (i in 0 until maxLen) {
        val ab = if (i < aBytes.size) aBytes[i].toInt() else 0
        val bb = if (i < bBytes.size) bBytes[i].toInt() else 0
        diff = diff or (ab xor bb)
    }
    return diff == 0
}

/**
 * Lightweight, zero-reflection KMP dependency resolver compatible with Koin-style
 * bindings without forcing heavy DI bytecode into FOSS or iOS builds.
 */
interface WaveDependencyResolver {
    fun <T : Any> get(type: KClass<T>): T
    fun <T : Any> getOrNull(type: KClass<T>): T?
}

object WaveServiceLocator : WaveDependencyResolver {
    private val singletons = mutableMapOf<KClass<*>, Any>()
    private val factories = mutableMapOf<KClass<*>, () -> Any>()

    fun <T : Any> registerSingleton(type: KClass<T>, instance: T) {
        singletons[type] = instance
    }

    fun <T : Any> registerFactory(type: KClass<T>, factory: () -> T) {
        factories[type] = factory
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : Any> get(type: KClass<T>): T =
        getOrNull(type) ?: error("WaveServiceLocator: No binding registered for ${type.simpleName}")

    @Suppress("UNCHECKED_CAST")
    override fun <T : Any> getOrNull(type: KClass<T>): T? =
        (singletons[type] as? T) ?: (factories[type]?.invoke() as? T)

    fun reset() {
        singletons.clear()
        factories.clear()
    }
}

inline fun <reified T : Any> waveInject(): Lazy<T> = lazy {
    WaveServiceLocator.get(T::class)
}

/**
 * PII & secret scrubber applied locally before any breadcrumb, diagnostic log,
 * or opt-out crash report is stored or transmitted.
 */
object WavePiiScrubber {
    private val sensitiveKeys = setOf(
        "cookie", "set-cookie", "authorization", "auth", "token",
        "access_token", "refresh_token", "session", "sapisid", "psid",
        "email", "password", "passwd", "secret", "roomsecret", "nonce",
        "certfp256", "apikey", "api_key"
    )
    private val emailRegex = Regex("""[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,}""")
    private val authHeaderRegex = Regex(
        """(?i)(bearer\s+[a-z0-9\-._~+/]+=*|cookie\s*[:=]\s*[^;\r\n]+|sapisid=[a-z0-9/_\-]+)"""
    )
    private val urlQueryFragmentRegex = Regex("""(https?|wss?)://[^\s?#]+[?#][^\s]*""")

    fun scrubText(input: String): String = input
        .replace(urlQueryFragmentRegex) { match ->
            match.value.substringBefore('?').substringBefore('#') + "?[SCRUBBED]"
        }
        .replace(authHeaderRegex, "[REDACTED_AUTH]")
        .replace(emailRegex, "[REDACTED_EMAIL]")

    fun scrubMap(map: Map<String, String>): Map<String, String> =
        map.mapValues { (key, value) ->
            if (key.lowercase() in sensitiveKeys) "[REDACTED]" else scrubText(value)
        }
}

data class CrashReporterConfig(
    val dsn: String,
    val environment: String = "production",
    val releaseVersion: String = "2.4.0",
    val isFossBuild: Boolean = false
)

interface WaveCrashReporter {
    val isAvailableInBuild: Boolean
    var isUserEnabled: Boolean
    fun init(config: CrashReporterConfig)
    fun recordException(throwable: Throwable, tags: Map<String, String> = emptyMap())
    fun addBreadcrumb(category: String, message: String, data: Map<String, String> = emptyMap())
    fun setUserPreference(enabled: Boolean)
}

object NoOpCrashReporter : WaveCrashReporter {
    override val isAvailableInBuild: Boolean = false
    override var isUserEnabled: Boolean = false
    override fun init(config: CrashReporterConfig) = Unit
    override fun recordException(throwable: Throwable, tags: Map<String, String>) = Unit
    override fun addBreadcrumb(category: String, message: String, data: Map<String, String>) = Unit
    override fun setUserPreference(enabled: Boolean) {
        isUserEnabled = false
    }
}

interface WaveCastController {
    val isGoogleCastSupported: Boolean
    fun startDiscovery()
    fun stopDiscovery()
    fun disconnect()
}

object NoOpCastController : WaveCastController {
    override val isGoogleCastSupported: Boolean = false
    override fun startDiscovery() = Unit
    override fun stopDiscovery() = Unit
    override fun disconnect() = Unit
}

enum class IntegrityStatus {
    OFFICIAL,
    UNOFFICIAL_SIGNATURE,
    UNKNOWN_INSTALLER,
    MODIFIED_PACKAGE,
    DEBUG_SIDELOAD
}

data class QrPairingPayload(
    val version: Int,
    val host: String,
    val nonce: String,
    val certFp256: String,
    val expiresAtEpochSec: Long
)

sealed class ValidationOutcome {
    data object Valid : ValidationOutcome()
    data class Rejected(val reason: String) : ValidationOutcome()
}

/**
 * Security validation rules for Listen Together rooms, Android-to-Desktop QR Login Sync,
 * external deep links, and playback skew clamping.
 */
object WaveSecurityValidator {
    private val roomCodeRegex = Regex("^[A-HJ-NP-Z2-9]{8}$")
    private val base64UrlRegex = Regex("""^[A-Za-z0-9_\-]{32,128}$""")
    private val allowedDeepLinkHosts = setOf("wavemuzix.app", "www.wavemuzix.app", "wavemuzix.tervixa.in")
    private val allowedTrackIdRegex = Regex("""^[A-Za-z0-9_\-]{6,64}$""")

    const val MAX_FRAME_BYTES: Int = 16_384
    const val REPLAY_WINDOW_MS: Long = 30_000L
    const val MAX_QR_TTL_SECONDS: Long = 90L

    fun normalizeAndValidateRoomCode(raw: String): String? {
        val normalized = raw.trim().uppercase()
        return if (roomCodeRegex.matches(normalized)) normalized else null
    }

    fun validateWebSocketEndpoint(url: String, allowLocalDebug: Boolean = false): ValidationOutcome {
        val trimmed = url.trim()
        if (trimmed.contains('\n') || trimmed.contains('\n')) {
            return ValidationOutcome.Rejected("Control characters are not allowed in endpoint URLs.")
        }
        if (trimmed.startsWith("wss://", ignoreCase = true)) {
            return ValidationOutcome.Valid
        }
        if (allowLocalDebug && (trimmed.startsWith("ws://127.0.0.1") || trimmed.startsWith("ws://localhost"))) {
            return ValidationOutcome.Valid
        }
        return ValidationOutcome.Rejected("Listen Together requires encrypted wss:// transport.")
    }

    fun isTimestampWithinReplayWindow(nowMs: Long, frameTimestampMs: Long): Boolean {
        val diff = nowMs - frameTimestampMs
        return diff in -REPLAY_WINDOW_MS..REPLAY_WINDOW_MS
    }

    fun clampPlaybackPosition(positionMs: Long, durationMs: Long): Long {
        if (durationMs <= 0L) return positionMs.coerceAtLeast(0L)
        return positionMs.coerceIn(0L, durationMs)
    }

    fun isPrivateLanHost(hostWithOptionalPort: String): Boolean {
        val host = hostWithOptionalPort.substringBefore(':').trim()
        if (host == "localhost" || host == "127.0.0.1") return true
        val octets = host.split('.').mapNotNull { it.toIntOrNull() }
        if (octets.size != 4 || octets.any { it !in 0..255 }) return false
        return when (octets[0]) {
            10 -> true
            172 -> octets[1] in 16..31
            192 -> octets[1] == 168
            else -> false
        }
    }

    fun validateQrPairingPayload(payload: QrPairingPayload, nowEpochSec: Long): ValidationOutcome {
        if (payload.version != 1) return ValidationOutcome.Rejected("Unsupported QR pairing version.")
        if (!isPrivateLanHost(payload.host)) {
            return ValidationOutcome.Rejected("QR sync target is outside private local network (RFC 1918).")
        }
        if (!base64UrlRegex.matches(payload.nonce)) {
            return ValidationOutcome.Rejected("Invalid ephemeral nonce format.")
        }
        if (!base64UrlRegex.matches(payload.certFp256)) {
            return ValidationOutcome.Rejected("Missing or malformed SPKI SHA-256 certificate fingerprint.")
        }
        val remaining = payload.expiresAtEpochSec - nowEpochSec
        if (remaining <= 0L) return ValidationOutcome.Rejected("QR pairing code has expired.")
        if (remaining > MAX_QR_TTL_SECONDS) {
            return ValidationOutcome.Rejected("QR pairing TTL exceeds 90-second security limit.")
        }
        return ValidationOutcome.Valid
    }

    fun validateDeepLink(rawUri: String): ValidationOutcome {
        val uri = rawUri.trim()
        if (uri.isEmpty() || uri.length > 512) return ValidationOutcome.Rejected("Invalid deep link length.")
        if (uri.contains('\n') || uri.contains('\n')) return ValidationOutcome.Rejected("Rejected CRLF characters.")
        val lower = uri.lowercase()
        val forbiddenSchemes = listOf("javascript:", "file:", "content:", "data:")
        if (forbiddenSchemes.any { lower.startsWith(it) }) {
            return ValidationOutcome.Rejected("Blocked unsafe URI scheme.")
        }
        if (lower.startsWith("wavemuzix://")) {
            return ValidationOutcome.Valid
        }
        if (lower.startsWith("https://")) {
            val withoutScheme = uri.substringAfter("https://")
            val host = withoutScheme.substringBefore('/').lowercase()
            if (host !in allowedDeepLinkHosts) {
                return ValidationOutcome.Rejected("Unrecognized deep link host.")
            }
            val segments = withoutScheme.substringAfter('/', "").substringBefore('?').split('/')
            if (segments.size >= 2 && (segments[0] == "room" || segments[0] == "listen")) {
                return if (normalizeAndValidateRoomCode(segments[1]) != null) {
                    ValidationOutcome.Valid
                } else {
                    ValidationOutcome.Rejected("Invalid Listen Together room code in link.")
                }
            }
            if (segments.size >= 2 && segments[0] == "track") {
                return if (allowedTrackIdRegex.matches(segments[1])) {
                    ValidationOutcome.Valid
                } else {
                    ValidationOutcome.Rejected("Invalid track identifier in link.")
                }
            }
        }
        return ValidationOutcome.Rejected("Unsupported deep link path.")
    }
}
