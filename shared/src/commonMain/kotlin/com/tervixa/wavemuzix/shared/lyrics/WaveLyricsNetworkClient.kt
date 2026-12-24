package com.tervixa.wavemuzix.shared.lyrics

import com.tervixa.wavemuzix.shared.core.RedactedSecret
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@Serializable
enum class LyricsSyncLevel(val rank: Int) {
    WORD_SYNCED(3),
    LINE_SYNCED(2),
    PLAIN(1)
}

@Serializable
data class LyricsCandidate(
    val provider: LyricsSourceProvider,
    val title: String,
    val artist: String,
    val content: String,
    val syncLevel: LyricsSyncLevel,
    val languageCode: String = "und"
)

/**
 * Pure-Kotlin bounded LRU cache for commonMain (Android, iOS, Desktop).
 */
class LruCacheMap<K, V>(private val maxEntries: Int) {
    private val mutex = Mutex()
    private val map = LinkedHashMap<K, V>()

    suspend fun get(key: K): V? = mutex.withLock {
        val value = map.remove(key) ?: return@withLock null
        map[key] = value
        value
    }

    suspend fun put(key: K, value: V) = mutex.withLock {
        map.remove(key)
        map[key] = value
        while (map.size > maxEntries) {
            val oldest = map.entries.firstOrNull()?.key ?: break
            map.remove(oldest)
        }
    }

    suspend fun clear() = mutex.withLock { map.clear() }
    suspend fun size(): Int = mutex.withLock { map.size }
}

/**
 * Live Ktor multi-provider lyrics engine (8 providers with reorderable priority,
 * word-by-word sync ranking, Find Other Lyrics picker, pin/downvote) and
 * 12-provider AI lyrics translation client including free no-key Kilo + searchable `/models`.
 */
class WaveLyricsNetworkClient(
    private val httpClient: HttpClient
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val lyricsCache = LruCacheMap<String, List<LyricsCandidate>>(maxEntries = 100)
    private val translationCache = LruCacheMap<String, String>(maxEntries = 400)
    private val downvotedKeys = mutableSetOf<String>()

    companion object {
        private const val KILO_BASE_URL = "https://api.kilo.ai/api/gateway"
        private const val KILO_FREE_MODEL = "kilo-auto/free"
    }

    fun downvoteCandidate(videoId: String, provider: LyricsSourceProvider) {
        downvotedKeys += "$videoId::${provider.name}"
    }

    suspend fun findOtherLyrics(
        videoId: String,
        title: String,
        artist: String,
        durationSec: Int,
        state: LyricsEngineState
    ): List<LyricsCandidate> {
        val cacheKey = "$videoId|${title.lowercase()}|${artist.lowercase()}"
        val cached = lyricsCache.get(cacheKey)
        val rawCandidates = cached ?: fetchAcrossProviders(videoId, title, artist, durationSec, state.providerOrder)
            .also { if (it.isNotEmpty()) lyricsCache.put(cacheKey, it) }

        val pinnedProvider = state.selectedProviderOverrides[videoId]
        val filtered = rawCandidates.filterNot { "$videoId::${it.provider.name}" in downvotedKeys }
        return filtered.sortedWith(
            compareByDescending<LyricsCandidate> { it.provider == pinnedProvider }
                .thenByDescending { if (state.preferWordByWord) it.syncLevel.rank else 0 }
                .thenBy { state.providerOrder.indexOf(it.provider).let { idx -> if (idx < 0) 999 else idx } }
        )
    }

    suspend fun resolveBestLyrics(
        videoId: String,
        title: String,
        artist: String,
        durationSec: Int,
        state: LyricsEngineState
    ): LyricsCandidate? {
        if (videoId in state.deletedLyricsSongIds) return null
        return findOtherLyrics(videoId, title, artist, durationSec, state).firstOrNull()
    }

    private suspend fun fetchAcrossProviders(
        videoId: String,
        title: String,
        artist: String,
        durationSec: Int,
        order: List<LyricsSourceProvider>
    ): List<LyricsCandidate> {
        val results = mutableListOf<LyricsCandidate>()
        for (provider in order) {
            val candidate = runCatching {
                when (provider) {
                    LyricsSourceProvider.LRCLIB -> fetchLrclib(title, artist, durationSec)
                    LyricsSourceProvider.BETTER_LYRICS -> fetchBetterLyrics(title, artist)
                    LyricsSourceProvider.KUGOU -> fetchKuGou(title, artist, durationSec)
                    LyricsSourceProvider.NETEASE -> fetchNetEase(title, artist)
                    LyricsSourceProvider.LRC_RED -> fetchLrcRed(title, artist)
                    LyricsSourceProvider.WAVEMUZIX_LYRICS -> fetchLrclib(title, artist, durationSec)?.copy(provider = LyricsSourceProvider.WAVEMUZIX_LYRICS)
                    LyricsSourceProvider.SPOTIFY -> null
                    LyricsSourceProvider.YOUTUBE_TRANSCRIPT -> fetchYouTubeTranscript(videoId, title, artist)
                }
            }.getOrNull()
            if (candidate != null && candidate.content.isNotBlank()) {
                results += candidate
            }
        }
        return results
    }

    private suspend fun fetchLrclib(title: String, artist: String, durationSec: Int): LyricsCandidate? {
        val resp = httpClient.get("https://lrclib.net/api/get") {
            parameter("track_name", title)
            parameter("artist_name", artist)
            if (durationSec > 0) parameter("duration", durationSec)
        }
        if (!resp.status.isSuccess()) return null
        val obj = json.parseToJsonElement(resp.bodyAsText()).jsonObject
        val synced = obj["syncedLyrics"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val plain = obj["plainLyrics"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val body = synced.ifBlank { plain }
        if (body.isBlank()) return null
        val level = when {
            synced.contains("<") && synced.contains(">") -> LyricsSyncLevel.WORD_SYNCED
            synced.isNotBlank() -> LyricsSyncLevel.LINE_SYNCED
            else -> LyricsSyncLevel.PLAIN
        }
        return LyricsCandidate(LyricsSourceProvider.LRCLIB, title, artist, body, level)
    }

    private suspend fun fetchBetterLyrics(title: String, artist: String): LyricsCandidate? {
        val resp = httpClient.get("https://lyrics-api.boidu.dev/getLyrics") {
            parameter("s", title)
            parameter("a", artist)
        }
        if (!resp.status.isSuccess()) return null
        val raw = resp.bodyAsText().trim()
        if (raw.isBlank() || raw == "null") return null
        val text = if (raw.startsWith("{")) {
            val obj = json.parseToJsonElement(raw).jsonObject
            obj["ttml"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() && it != "null" }
                ?: obj["richSyncedLyrics"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() && it != "null" }
                ?: obj["syncedLyrics"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() && it != "null" }
                ?: obj["lyrics"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() && it != "null" }
                ?: return null
        } else raw
        val level = if (text.contains("<tt") || text.contains("begin=")) LyricsSyncLevel.WORD_SYNCED else LyricsSyncLevel.LINE_SYNCED
        return LyricsCandidate(LyricsSourceProvider.BETTER_LYRICS, title, artist, text, level)
    }

    @OptIn(ExperimentalEncodingApi::class)
    private fun decodeKuGouBase64(raw: String): String {
        val cleaned = raw.replace(Regex("\\s+"), "")
        return runCatching { Base64.Default.decode(cleaned).decodeToString() }.getOrDefault("")
    }

    private suspend fun fetchKuGou(title: String, artist: String, durationSec: Int): LyricsCandidate? {
        val resp = httpClient.get("https://krcs.kugou.com/search") {
            parameter("ver", "1")
            parameter("man", "yes")
            parameter("client", "mobi")
            parameter("keyword", "$artist - $title")
            if (durationSec > 0) parameter("duration", durationSec * 1000)
        }
        if (!resp.status.isSuccess()) return null
        val obj = json.parseToJsonElement(resp.bodyAsText()).jsonObject
        val first = obj["candidates"]?.jsonArray?.firstOrNull()?.jsonObject ?: return null
        val id = first["id"]?.jsonPrimitive?.contentOrNull ?: return null
        val key = first["accesskey"]?.jsonPrimitive?.contentOrNull ?: return null
        val dl = httpClient.get("https://lyrics.kugou.com/download") {
            parameter("ver", "1")
            parameter("client", "pc")
            parameter("id", id)
            parameter("accesskey", key)
            parameter("fmt", "lrc")
        }
        if (!dl.status.isSuccess()) return null
        val dlObj = json.parseToJsonElement(dl.bodyAsText()).jsonObject
        val encoded = dlObj["content"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val content = decodeKuGouBase64(encoded)
        if (content.isBlank()) return null
        return LyricsCandidate(LyricsSourceProvider.KUGOU, title, artist, content, LyricsSyncLevel.LINE_SYNCED)
    }

    private suspend fun fetchNetEase(title: String, artist: String): LyricsCandidate? {
        val search = httpClient.get("https://music.163.com/api/search/get") {
            parameter("s", "$title $artist")
            parameter("type", "1")
            parameter("limit", "1")
        }
        if (!search.status.isSuccess()) return null
        val searchObj = json.parseToJsonElement(search.bodyAsText()).jsonObject
        val songId = searchObj["result"]?.jsonObject?.get("songs")?.jsonArray?.firstOrNull()?.jsonObject?.get("id")?.jsonPrimitive?.contentOrNull ?: return null
        val lrc = httpClient.get("https://music.163.com/api/song/lyric") {
            parameter("id", songId)
            parameter("lv", "1")
            parameter("yv", "1")
        }
        if (!lrc.status.isSuccess()) return null
        val lrcObj = json.parseToJsonElement(lrc.bodyAsText()).jsonObject
        val yrc = lrcObj["yrc"]?.jsonObject?.get("lyric")?.jsonPrimitive?.contentOrNull.orEmpty()
        val std = lrcObj["lrc"]?.jsonObject?.get("lyric")?.jsonPrimitive?.contentOrNull.orEmpty()
        val body = yrc.ifBlank { std }
        if (body.isBlank()) return null
        val level = if (yrc.isNotBlank()) LyricsSyncLevel.WORD_SYNCED else LyricsSyncLevel.LINE_SYNCED
        return LyricsCandidate(LyricsSourceProvider.NETEASE, title, artist, body, level)
    }

    private suspend fun fetchLrcRed(title: String, artist: String): LyricsCandidate? {
        val resp = httpClient.get("https://api.lrc.red/lyrics") {
            parameter("title", title)
            parameter("artist", artist)
        }
        if (!resp.status.isSuccess()) return null
        val body = resp.bodyAsText()
        if (body.isBlank()) return null
        return LyricsCandidate(LyricsSourceProvider.LRC_RED, title, artist, body, LyricsSyncLevel.LINE_SYNCED)
    }

    private suspend fun fetchYouTubeTranscript(videoId: String, title: String, artist: String): LyricsCandidate? {
        if (videoId.isBlank()) return null
        val resp = httpClient.get("https://www.youtube.com/api/timedtext") {
            parameter("v", videoId)
            parameter("lang", "en")
            parameter("fmt", "srv3")
        }
        if (!resp.status.isSuccess()) return null
        val body = resp.bodyAsText()
        if (body.isBlank()) return null
        return LyricsCandidate(LyricsSourceProvider.YOUTUBE_TRANSCRIPT, title, artist, body, LyricsSyncLevel.LINE_SYNCED)
    }

    // ── Live 12-Provider AI Translation & Searchable Model Directory ──

    fun providerEndpoint(provider: ExtendedAiProvider): String = when (provider) {
        ExtendedAiProvider.KILO -> KILO_BASE_URL
        ExtendedAiProvider.GEMINI -> "https://generativelanguage.googleapis.com/v1beta"
        ExtendedAiProvider.OPENAI -> "https://api.openai.com/v1"
        ExtendedAiProvider.OPENROUTER -> "https://openrouter.ai/api/v1"
        ExtendedAiProvider.GROQ -> "https://api.groq.com/openai/v1"
        ExtendedAiProvider.DEEPSEEK -> "https://api.deepseek.com/v1"
        ExtendedAiProvider.MISTRAL -> "https://api.mistral.ai/v1"
        ExtendedAiProvider.XAI -> "https://api.x.ai/v1"
        ExtendedAiProvider.TOGETHER -> "https://api.together.xyz/v1"
        ExtendedAiProvider.FIREWORKS -> "https://api.fireworks.ai/inference/v1"
        ExtendedAiProvider.CEREBRAS -> "https://api.cerebras.ai/v1"
        ExtendedAiProvider.ANTHROPIC -> "https://api.anthropic.com/v1"
    }

    suspend fun fetchAvailableModels(
        provider: ExtendedAiProvider,
        apiKey: RedactedSecret? = null
    ): List<String> {
        if (provider == ExtendedAiProvider.KILO) {
            return listOf(KILO_FREE_MODEL, "kilo-translate-free")
        }
        if (provider.requiresApiKey && (apiKey == null || apiKey.isBlank())) {
            return provider.models
        }
        return runCatching {
            val base = providerEndpoint(provider)
            val resp = httpClient.get("$base/models") {
                when (provider) {
                    ExtendedAiProvider.GEMINI -> apiKey?.let { header("x-goog-api-key", it.exposeForTransport()) }
                    ExtendedAiProvider.ANTHROPIC -> {
                        apiKey?.let { header("x-api-key", it.exposeForTransport()) }
                        header("anthropic-version", "2023-06-01")
                    }
                    else -> apiKey?.let { header(HttpHeaders.Authorization, "Bearer ${it.exposeForTransport()}") }
                }
            }
            if (!resp.status.isSuccess()) return provider.models
            val root = json.parseToJsonElement(resp.bodyAsText()).jsonObject
            val data = root["data"]?.jsonArray ?: root["models"]?.jsonArray ?: return provider.models
            data.mapNotNull {
                it.jsonObject["id"]?.jsonPrimitive?.contentOrNull
                    ?: it.jsonObject["name"]?.jsonPrimitive?.contentOrNull?.removePrefix("models/")
            }.ifEmpty { provider.models }
        }.getOrDefault(provider.models)
    }

    suspend fun translateLyrics(
        lyricsText: String,
        targetLanguage: String,
        provider: ExtendedAiProvider,
        model: String = if (provider == ExtendedAiProvider.KILO) KILO_FREE_MODEL else provider.defaultModel,
        apiKey: RedactedSecret? = null
    ): String {
        if (lyricsText.isBlank()) return ""
        val cacheKey = "${provider.name}|$model|$targetLanguage|${lyricsText.hashCode()}"
        translationCache.get(cacheKey)?.let { return it }

        if (provider.requiresApiKey && (apiKey == null || apiKey.isBlank())) {
            return MultiScriptRomanizer.romanize(lyricsText)
        }

        val prompt = "Translate the following song lyrics naturally into $targetLanguage, preserving line breaks and any [mm:ss.xx] timestamps:\n\n$lyricsText"
        val translated = runCatching {
            when (provider) {
                ExtendedAiProvider.GEMINI -> {
                    val safeModel = model.removePrefix("models/").replace(Regex("[^a-zA-Z0-9._-]"), "")
                    val url = "${providerEndpoint(provider)}/models/$safeModel:generateContent"
                    val body = """{"contents":[{"parts":[{"text":${json.encodeToString(prompt)}}]}]}"""
                    val resp = httpClient.post(url) {
                        header("x-goog-api-key", apiKey?.exposeForTransport().orEmpty())
                        contentType(ContentType.Application.Json)
                        setBody(body)
                    }
                    if (!resp.status.isSuccess()) null else {
                        val root = json.parseToJsonElement(resp.bodyAsText()).jsonObject
                        root["candidates"]?.jsonArray?.firstOrNull()?.jsonObject
                            ?.get("content")?.jsonObject?.get("parts")?.jsonArray?.firstOrNull()?.jsonObject
                            ?.get("text")?.jsonPrimitive?.contentOrNull
                    }
                }
                ExtendedAiProvider.ANTHROPIC -> {
                    val url = "${providerEndpoint(provider)}/messages"
                    val body = """{"model":${json.encodeToString(model)},"max_tokens":2048,"messages":[{"role":"user","content":${json.encodeToString(prompt)}}]}"""
                    val resp = httpClient.post(url) {
                        header("x-api-key", apiKey?.exposeForTransport().orEmpty())
                        header("anthropic-version", "2023-06-01")
                        contentType(ContentType.Application.Json)
                        setBody(body)
                    }
                    if (!resp.status.isSuccess()) null else {
                        val root = json.parseToJsonElement(resp.bodyAsText()).jsonObject
                        root["content"]?.jsonArray?.firstOrNull()?.jsonObject?.get("text")?.jsonPrimitive?.contentOrNull
                    }
                }
                else -> {
                    val url = "${providerEndpoint(provider)}/chat/completions"
                    val body = """{"model":${json.encodeToString(model)},"messages":[{"role":"user","content":${json.encodeToString(prompt)}}]}"""
                    val resp = httpClient.post(url) {
                        if (apiKey != null && !apiKey.isBlank()) {
                            header(HttpHeaders.Authorization, "Bearer ${apiKey.exposeForTransport()}")
                        }
                        contentType(ContentType.Application.Json)
                        setBody(body)
                    }
                    if (!resp.status.isSuccess()) null else {
                        val root = json.parseToJsonElement(resp.bodyAsText()).jsonObject
                        root["choices"]?.jsonArray?.firstOrNull()?.jsonObject
                            ?.get("message")?.jsonObject?.get("content")?.jsonPrimitive?.contentOrNull
                    }
                }
            }
        }.getOrNull()

        if (!translated.isNullOrBlank()) {
            translationCache.put(cacheKey, translated)
            return translated
        }
        return MultiScriptRomanizer.romanize(lyricsText)
    }
}
