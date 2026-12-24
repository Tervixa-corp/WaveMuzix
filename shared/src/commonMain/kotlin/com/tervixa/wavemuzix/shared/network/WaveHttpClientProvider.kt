package com.tervixa.wavemuzix.shared.network

import com.tervixa.wavemuzix.shared.model.DohProvider
import com.tervixa.wavemuzix.shared.model.LyricsLine
import com.tervixa.wavemuzix.shared.model.ProxyConfig
import com.tervixa.wavemuzix.shared.platform.createPlatformHttpClient
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText

/**
 * Multiplatform HTTP client coordinator backed by Ktor 3.1.0:
 * - Android & Desktop: OkHttp engine with HTTP/SOCKS5 proxy + DoH
 * - iOS: Darwin engine with system/proxy support
 */
class WaveHttpClientProvider(
    private var proxyConfig: ProxyConfig = ProxyConfig(),
    private var dohProvider: DohProvider = DohProvider.DISABLED
) {
    private var client: HttpClient = createPlatformHttpClient(proxyConfig, dohProvider)

    fun currentClient(): HttpClient = client

    fun reconfigure(newProxy: ProxyConfig, newDoh: DohProvider) {
        if (newProxy == proxyConfig && newDoh == dohProvider) return
        proxyConfig = newProxy
        dohProvider = newDoh
        runCatching { client.close() }
        client = createPlatformHttpClient(proxyConfig, dohProvider)
    }

    suspend fun resolveHostViaDoh(hostname: String): Result<String> = runCatching {
        if (dohProvider == DohProvider.DISABLED || dohProvider.endpoint.isBlank()) {
            return@runCatching hostname
        }
        val response = client.get(dohProvider.endpoint) {
            parameter("name", hostname)
            parameter("type", "A")
            header("Accept", "application/dns-json")
        }
        response.bodyAsText()
    }

    fun close() {
        runCatching { client.close() }
    }
}

/**
 * Pure Kotlin LRC timestamp parser shared across all 5 OS targets.
 * Avoids per-recomposition Regex compilation by hoisting compiled patterns.
 */
object LrcParser {
    private val LRC_LINE_REGEX = Regex("""\[(\d{2}):(\d{2})\.(\d{2,3})](.*)""")
    private val WORD_TAG_REGEX = Regex("""<\d{2}:\d{2}\.\d{2,3}>""")

    fun parse(lrcText: String): List<LyricsLine> {
        if (lrcText.isBlank()) return emptyList()
        return lrcText.lineSequence()
            .mapNotNull { rawLine ->
                val match = LRC_LINE_REGEX.find(rawLine.trim()) ?: return@mapNotNull null
                val min = match.groupValues[1].toLongOrNull() ?: 0L
                val sec = match.groupValues[2].toLongOrNull() ?: 0L
                val fracRaw = match.groupValues[3]
                val ms = if (fracRaw.length == 2) (fracRaw.toLongOrNull() ?: 0L) * 10L
                else (fracRaw.toLongOrNull() ?: 0L)
                val cleaned = WORD_TAG_REGEX.replace(match.groupValues[4], "").trim()
                if (cleaned.isEmpty()) return@mapNotNull null
                LyricsLine(timestampMs = min * 60_000L + sec * 1_000L + ms, text = cleaned)
            }
            .sortedBy { it.timestampMs }
            .toList()
    }
}
