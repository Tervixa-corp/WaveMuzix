package com.tervixa.wavemuzix.shared.social

import com.tervixa.wavemuzix.shared.core.WaveSecurityValidator
import com.tervixa.wavemuzix.shared.platform.PlatformStorage
import com.tervixa.wavemuzix.shared.platform.currentEpochMillis
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.Parameters
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

@Serializable
data class SignedRoomFrame(
    val roomCode: String,
    val senderId: String,
    val hostSequence: Long,
    val action: String, // "PLAY" | "PAUSE" | "SEEK" | "TRACK_CHANGE" | "PING"
    val videoId: String = "",
    val positionMs: Long = 0L,
    val timestampEpochMs: Long,
    val nonce: String,
    val signatureHex: String
)

private class PeerTokenBucket(
    private val capacity: Int = 10,
    private val refillPerSecond: Double = 10.0
) {
    private var tokens: Double = capacity.toDouble()
    private var lastRefillMs: Long = currentEpochMillis()

    fun tryConsume(): Boolean {
        val now = currentEpochMillis()
        val elapsedSec = ((now - lastRefillMs).coerceAtLeast(0L)) / 1000.0
        tokens = (tokens + elapsedSec * refillPerSecond).coerceAtMost(capacity.toDouble())
        lastRefillMs = now
        return if (tokens >= 1.0) {
            tokens -= 1.0
            true
        } else {
            false
        }
    }
}

/**
 * Hardened Ktor WebSocket client for Listen Together synced rooms.
 * Enforces:
 * - Strict `wss://` transport
 * - 16 KB max frame size guard
 * - 30-second replay window + 60-second seen-nonce cache
 * - Per-peer token bucket (10 frames/sec)
 * - Monotonic host sequence ordering
 * - Bounded exponential reconnect (max 5 attempts)
 */
class ListenTogetherWsClient(
    private val httpClient: HttpClient,
    private val relayBaseUrl: String = "wss://sync.wavemuzix.tervixa.in/v1/rooms"
) {
    companion object {
        private const val MAX_FRAME_BYTES = 16_384
        private const val MAX_RECONNECT_ATTEMPTS = 5
        private const val REPLAY_WINDOW_MS = 30_000L
        private const val NONCE_TTL_MS = 60_000L
        private const val MAX_SEEN_NONCES = 1_024
        private const val MAX_PEERS = 64
    }

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val _incomingFrames = MutableSharedFlow<SignedRoomFrame>(extraBufferCapacity = 32)
    val incomingFrames: SharedFlow<SignedRoomFrame> = _incomingFrames.asSharedFlow()

    private val _connected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = _connected.asStateFlow()

    private val seenNonces = LinkedHashMap<String, Long>()
    private val peerBuckets = mutableMapOf<String, PeerTokenBucket>()
    private var lastAcceptedHostSequence: Long = -1L
    private var activeSession: DefaultClientWebSocketSession? = null

    suspend fun connectRoom(roomCode: String, roomSecret: String) {
        val cleanCode = WaveSecurityValidator.normalizeAndValidateRoomCode(roomCode) ?: throw IllegalArgumentException("Invalid Listen Together room code")
        require(relayBaseUrl.startsWith("wss://")) { "ListenTogether requires TLS wss:// relay URL" }
        var attempt = 0
        while (attempt < MAX_RECONNECT_ATTEMPTS) {
            attempt++
            val result = runCatching {
                httpClient.webSocket("$relayBaseUrl/$cleanCode") {
                    activeSession = this
                    _connected.value = true
                    attempt = 0
                    for (frame in incoming) {
                        if (frame is Frame.Text) {
                            val raw = frame.readText()
                            if (raw.encodeToByteArray().size > MAX_FRAME_BYTES) continue
                            val parsed = runCatching { json.decodeFromString<SignedRoomFrame>(raw) }.getOrNull() ?: continue
                            if (validateFrame(parsed, cleanCode, roomSecret)) {
                                _incomingFrames.tryEmit(parsed)
                            }
                        }
                    }
                }
            }
            _connected.value = false
            activeSession = null
            if (result.isSuccess) break
            val backoffMs = (500L shl attempt.coerceAtMost(4)).coerceAtMost(10_000L)
            delay(backoffMs)
        }
    }

    suspend fun sendFrame(frame: SignedRoomFrame): Boolean {
        val session = activeSession ?: return false
        val payload = json.encodeToString(frame)
        if (payload.encodeToByteArray().size > MAX_FRAME_BYTES) return false
        return runCatching {
            session.send(Frame.Text(payload))
            true
        }.getOrDefault(false)
    }

    fun computeFrameSignature(frame: SignedRoomFrame, roomSecret: String): String {
        val canonical = "${frame.roomCode}|${frame.senderId}|${frame.hostSequence}|${frame.action}|${frame.videoId}|${frame.positionMs}|${frame.timestampEpochMs}|${frame.nonce}"
        return fnv1aKeyedHex(canonical, roomSecret)
    }

    private fun validateFrame(frame: SignedRoomFrame, expectedRoom: String, roomSecret: String): Boolean {
        if (frame.roomCode != expectedRoom) return false
        val now = currentEpochMillis()
        if (kotlin.math.abs(now - frame.timestampEpochMs) > REPLAY_WINDOW_MS) return false

        // Prune expired nonces
        val expiredKeys = seenNonces.entries.filter { now - it.value > NONCE_TTL_MS }.map { it.key }
        expiredKeys.forEach { seenNonces.remove(it) }
        if (frame.nonce.isBlank() || seenNonces.containsKey(frame.nonce)) return false
        if (seenNonces.size >= MAX_SEEN_NONCES) seenNonces.remove(seenNonces.entries.first().key)
        if (peerBuckets.size >= MAX_PEERS && frame.senderId !in peerBuckets) return false

        val bucket = peerBuckets.getOrPut(frame.senderId) { PeerTokenBucket() }
        if (!bucket.tryConsume()) return false

        val expectedSig = computeFrameSignature(frame, roomSecret)
        if (!constantTimeEquals(expectedSig, frame.signatureHex)) return false

        if (frame.hostSequence < lastAcceptedHostSequence) return false
        lastAcceptedHostSequence = frame.hostSequence
        seenNonces[frame.nonce] = now
        return true
    }

    private fun fnv1aKeyedHex(input: String, key: String): String {
        var h1 = -3750763034362895579L // FNV-1a 64-bit offset basis
        val prime = 1099511628211L
        val combined = "$key:$input:$key"
        for (b in combined.encodeToByteArray()) {
            h1 = (h1 xor (b.toLong() and 0xFFL)) * prime
        }
        return h1.toULong().toString(16).padStart(16, '0')
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].code xor b[i].code)
        }
        return diff == 0
    }
}

@Serializable
data class ScrobbleFlushResult(
    val submittedCount: Int,
    val remainingCount: Int,
    val failedServices: List<ScrobbleService> = emptyList()
)

/**
 * Persistent oldest-first offline scrobble queue (max 1,000 tracks) flushing in <=50-item batches
 * over HTTPS to Last.fm, Libre.fm, and ListenBrainz.
 */
class OfflineScrobbleQueue(
    private val storage: PlatformStorage,
    private val httpClient: HttpClient
) {
    companion object {
        private const val QUEUE_FILE = "offline_scrobble_queue_v1.json"
        private const val MAX_QUEUE_SIZE = 1_000
        private const val MAX_BATCH_SIZE = 50
        private const val LASTFM_ENDPOINT = "https://ws.audioscrobbler.com/2.0/"
        private const val LIBREFM_ENDPOINT = "https://libre.fm/2.0/"
        private const val LISTENBRAINZ_ENDPOINT = "https://api.listenbrainz.org/1/submit-listens"
    }

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    fun loadQueue(): List<PendingScrobble> {
        val raw = storage.readTextFile(QUEUE_FILE) ?: return emptyList()
        return runCatching { json.decodeFromString<List<PendingScrobble>>(raw) }.getOrDefault(emptyList())
    }

    fun enqueue(scrobble: PendingScrobble): Int {
        val updated = (loadQueue() + scrobble)
            .sortedBy { it.playedAtEpochMs }
            .takeLast(MAX_QUEUE_SIZE)
        persist(updated)
        return updated.size
    }

    suspend fun flushOldestFirst(
        lastFmSessionKey: String? = null,
        lastFmApiKey: String? = null,
        libreFmSessionKey: String? = null,
        listenBrainzToken: String? = null
    ): ScrobbleFlushResult {
        val queue = loadQueue().sortedBy { it.playedAtEpochMs }
        if (queue.isEmpty()) return ScrobbleFlushResult(0, 0)

        val remaining = mutableListOf<PendingScrobble>()
        val failedServices = mutableSetOf<ScrobbleService>()
        var submitted = 0

        for (service in ScrobbleService.entries) {
            val items = queue.filter { it.service == service }
            if (items.isEmpty()) continue
            val chunks = items.chunked(MAX_BATCH_SIZE)
            for (batch in chunks) {
                val ok = when (service) {
                    ScrobbleService.LAST_FM -> submitAudioscrobblerBatch(
                        endpoint = LASTFM_ENDPOINT,
                        apiKey = lastFmApiKey,
                        sessionKey = lastFmSessionKey,
                        batch = batch
                    )
                    ScrobbleService.LIBRE_FM -> submitAudioscrobblerBatch(
                        endpoint = LIBREFM_ENDPOINT,
                        apiKey = "wavemuzix-librefm",
                        sessionKey = libreFmSessionKey,
                        batch = batch
                    )
                    ScrobbleService.LISTENBRAINZ -> submitListenBrainzBatch(
                        token = listenBrainzToken,
                        batch = batch
                    )
                }
                if (ok) {
                    submitted += batch.size
                } else {
                    failedServices += service
                    remaining += batch
                }
            }
        }

        val sortedRemaining = remaining.sortedBy { it.playedAtEpochMs }.takeLast(MAX_QUEUE_SIZE)
        persist(sortedRemaining)
        return ScrobbleFlushResult(submitted, sortedRemaining.size, failedServices.toList())
    }

    private suspend fun submitAudioscrobblerBatch(
        endpoint: String,
        apiKey: String?,
        sessionKey: String?,
        batch: List<PendingScrobble>
    ): Boolean {
        if (apiKey.isNullOrBlank() || sessionKey.isNullOrBlank()) return false
        return runCatching {
            val response = httpClient.submitForm(
                url = endpoint,
                formParameters = Parameters.build {
                    append("method", "track.scrobble")
                    append("api_key", apiKey)
                    append("sk", sessionKey)
                    append("format", "json")
                    batch.forEachIndexed { idx, item ->
                        append("artist[$idx]", item.artist)
                        append("track[$idx]", item.title)
                        if (item.album.isNotBlank()) append("album[$idx]", item.album)
                        append("timestamp[$idx]", (item.playedAtEpochMs / 1000L).toString())
                    }
                }
            )
            response.status.isSuccess()
        }.getOrDefault(false)
    }

    private suspend fun submitListenBrainzBatch(
        token: String?,
        batch: List<PendingScrobble>
    ): Boolean {
        if (token.isNullOrBlank()) return false
        val payloadEntries = batch.joinToString(",") { item ->
            val ts = item.playedAtEpochMs / 1000L
            val artist = json.encodeToString(item.artist)
            val track = json.encodeToString(item.title)
            val album = json.encodeToString(item.album)
            """{"listened_at":$ts,"track_metadata":{"artist_name":$artist,"track_name":$track,"release_name":$album}}"""
        }
        val body = """{"listen_type":"import","payload":[$payloadEntries]}"""
        return runCatching {
            val response = httpClient.post(LISTENBRAINZ_ENDPOINT) {
                header(HttpHeaders.Authorization, "Token $token")
                contentType(ContentType.Application.Json)
                setBody(body)
            }
            response.status.isSuccess()
        }.getOrDefault(false)
    }

    private fun persist(list: List<PendingScrobble>) {
        runCatching {
            storage.writeTextFileAtomic(QUEUE_FILE, json.encodeToString(list))
        }
    }
}

@Serializable
data class ReturnYouTubeDislikeVotes(
    val videoId: String,
    val likes: Long = 0L,
    val dislikes: Long = 0L,
    val rating: Double = 5.0,
    val viewCount: Long = 0L
) {
    /**
     * Auto-skip heuristic for heavily disliked spam/low-quality tracks in Radio/Endless queue.
     */
    fun shouldAutoSkip(minVotes: Long = 200L, maxDislikeRatio: Double = 0.65): Boolean {
        val total = likes + dislikes
        if (total < minVotes) return false
        val ratio = dislikes.toDouble() / total.toDouble()
        return ratio >= maxDislikeRatio
    }
}

/**
 * Live Return YouTube Dislike + InnerTube YouTube Comments client.
 */
class YouTubeSocialClient(
    private val httpClient: HttpClient
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchDislikeVotes(videoId: String): ReturnYouTubeDislikeVotes? {
        val cleanId = videoId.trim()
        if (!Regex("^[A-Za-z0-9_-]{6,32}$").matches(cleanId)) return null
        return runCatching {
            val resp = httpClient.get("https://returnyoutubedislikeapi.com/votes") {
                parameter("videoId", cleanId)
            }
            if (!resp.status.isSuccess()) return null
            val obj = json.parseToJsonElement(resp.bodyAsText()).jsonObject
            ReturnYouTubeDislikeVotes(
                videoId = cleanId,
                likes = obj["likes"]?.jsonPrimitive?.longOrNull ?: 0L,
                dislikes = obj["dislikes"]?.jsonPrimitive?.longOrNull ?: 0L,
                rating = obj["rating"]?.jsonPrimitive?.contentOrNull?.toDoubleOrNull() ?: 5.0,
                viewCount = obj["viewCount"]?.jsonPrimitive?.longOrNull ?: 0L
            )
        }.getOrNull()
    }

    suspend fun fetchComments(videoId: String, maxResults: Int = 30): List<YouTubeCommentItem> {
        val cleanId = videoId.trim()
        if (!Regex("^[A-Za-z0-9_-]{6,32}$").matches(cleanId)) return emptyList()
        return runCatching {
            val payload = """{"context":{"client":{"clientName":"WEB_REMIX","clientVersion":"1.20250101.01.00"}},"videoId":${json.encodeToString(cleanId)}}"""
            val resp = httpClient.post("https://music.youtube.com/youtubei/v1/next") {
                contentType(ContentType.Application.Json)
                setBody(payload)
            }
            if (!resp.status.isSuccess()) return emptyList()
            val root = json.parseToJsonElement(resp.bodyAsText()).jsonObject
            val extracted = mutableListOf<YouTubeCommentItem>()
            collectCommentRenderers(root, extracted, maxResults.coerceIn(1, 100))
            extracted
        }.getOrDefault(emptyList())
    }

    private fun collectCommentRenderers(
        element: kotlinx.serialization.json.JsonElement,
        out: MutableList<YouTubeCommentItem>,
        limit: Int,
        depth: Int = 0
    ) {
        if (out.size >= limit || depth > 24) return
        when (element) {
            is JsonObject -> {
                val renderer = element["commentRenderer"]?.jsonObject
                if (renderer != null) {
                    val id = renderer["commentId"]?.jsonPrimitive?.contentOrNull ?: "c_${out.size}"
                    val author = renderer["authorText"]?.jsonObject?.get("simpleText")?.jsonPrimitive?.contentOrNull ?: "Listener"
                    val runs = renderer["contentText"]?.jsonObject?.get("runs")?.jsonArray
                    val text = runs?.mapNotNull { it.jsonObject["text"]?.jsonPrimitive?.contentOrNull }?.joinToString("")
                        ?: renderer["contentText"]?.jsonObject?.get("simpleText")?.jsonPrimitive?.contentOrNull
                        ?: ""
                    val likes = renderer["voteCount"]?.jsonObject?.get("simpleText")?.jsonPrimitive?.contentOrNull?.filter { it.isDigit() }?.toIntOrNull() ?: 0
                    val published = renderer["publishedTimeText"]?.jsonObject?.get("runs")?.jsonArray?.firstOrNull()?.jsonObject?.get("text")?.jsonPrimitive?.contentOrNull ?: ""
                    if (text.isNotBlank()) {
                        out += YouTubeCommentItem(id, author, text, likes, published)
                    }
                }
                element.values.forEach { collectCommentRenderers(it, out, limit, depth + 1) }
            }
            is JsonArray -> element.forEach { collectCommentRenderers(it, out, limit, depth + 1) }
            else -> Unit
        }
    }
}
