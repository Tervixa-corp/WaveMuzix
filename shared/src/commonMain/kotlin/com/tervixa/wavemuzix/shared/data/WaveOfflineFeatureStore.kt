package com.tervixa.wavemuzix.shared.data

import com.tervixa.wavemuzix.shared.analytics.WrappedSummary
import com.tervixa.wavemuzix.shared.audio.AutoEqProfile
import com.tervixa.wavemuzix.shared.audio.AudioOutputRoute
import com.tervixa.wavemuzix.shared.core.WavePiiScrubber
import com.tervixa.wavemuzix.shared.platform.PlatformPreferences
import com.tervixa.wavemuzix.shared.platform.PlatformStorage
import com.tervixa.wavemuzix.shared.platform.currentEpochMillis
import com.tervixa.wavemuzix.shared.social.RecognizedTrackRecord
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class AppLogEntry(
    val timestampEpochMs: Long,
    val level: String,
    val tag: String,
    val message: String
)

@Serializable
data class CachedAutoEqIndex(
    val updatedAtEpochMs: Long = 0L,
    val profileCount: Int = 0,
    val profiles: List<AutoEqProfile> = emptyList()
)

@Serializable
data class PersistedWrappedRecord(
    val updatedAtEpochMs: Long = 0L,
    val summary: WrappedSummary,
    val dailyPlayBuckets: Map<Long, Int> = emptyMap()
)

/**
 * Atomic JSON offline feature store backed by [PlatformStorage] and [PlatformPreferences].
 * Persists:
 * - AutoEq 8,850-profile offline index cache (`autoeq_index_v1.json`)
 * - 300-entry FIFO in-app diagnostic log ring buffer (`app_logs_ring.json`)
 * - 200-track deduplicated Song Recognition history (`recognition_history.json`)
 * - Wrapped 365-day heatmap & yearly stats (`wrapped_stats.json`)
 * - Per-output-route 10-band EQ curves (`eq_curve_<route>`)
 */
class WaveOfflineFeatureStore(
    private val storage: PlatformStorage,
    private val prefs: PlatformPreferences
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    companion object {
        private const val FILE_AUTOEQ_INDEX = "autoeq_index_v1.json"
        private const val FILE_APP_LOGS = "app_logs_ring.json"
        private const val FILE_RECOGNITION_HISTORY = "recognition_history.json"
        private const val FILE_WRAPPED_STATS = "wrapped_stats.json"
        private const val KEY_EQ_CURVE_PREFIX = "wave_eq_curve_v1_"
        private const val KEY_ACTIVE_EQ_ROUTE = "wave_eq_active_route_v1"
        private const val MAX_LOG_ENTRIES = 300
        private const val MAX_RECOGNITION_ITEMS = 200
        private const val MAX_AUTOEQ_PROFILES = 8_850
    }

    // ── AutoEq Offline Index Cache (up to 8,850 profiles) ──

    fun loadAutoEqCache(): CachedAutoEqIndex? {
        val raw = storage.readTextFile(FILE_AUTOEQ_INDEX) ?: return null
        return runCatching { json.decodeFromString<CachedAutoEqIndex>(raw) }.getOrNull()
    }

    fun saveAutoEqCache(profiles: List<AutoEqProfile>): Boolean {
        val bounded = profiles.take(MAX_AUTOEQ_PROFILES)
        val payload = CachedAutoEqIndex(
            updatedAtEpochMs = currentEpochMillis(),
            profileCount = bounded.size,
            profiles = bounded
        )
        return runCatching {
            storage.writeTextFileAtomic(FILE_AUTOEQ_INDEX, json.encodeToString(payload))
        }.getOrDefault(false)
    }

    // ── 300-Entry In-App Log Ring Buffer ──

    fun loadLogs(): List<AppLogEntry> {
        val raw = storage.readTextFile(FILE_APP_LOGS) ?: return emptyList()
        return runCatching { json.decodeFromString<List<AppLogEntry>>(raw) }.getOrDefault(emptyList())
    }

    fun appendLog(level: String, tag: String, message: String): List<AppLogEntry> {
        val current = loadLogs().toMutableList()
        current.add(
            0,
            AppLogEntry(
                timestampEpochMs = currentEpochMillis(),
                level = level.uppercase().take(8),
                tag = WavePiiScrubber.scrubText(tag).take(64),
                message = WavePiiScrubber.scrubText(message).take(1_024)
            )
        )
        val trimmed = current.take(MAX_LOG_ENTRIES)
        runCatching {
            storage.writeTextFileAtomic(FILE_APP_LOGS, json.encodeToString(trimmed))
        }
        return trimmed
    }

    fun clearLogs(): Boolean = storage.deleteFile(FILE_APP_LOGS)

    // ── 200-Track Deduplicated Song Recognition History ──

    fun loadRecognitionHistory(): List<RecognizedTrackRecord> {
        val raw = storage.readTextFile(FILE_RECOGNITION_HISTORY) ?: return emptyList()
        return runCatching { json.decodeFromString<List<RecognizedTrackRecord>>(raw) }.getOrDefault(emptyList())
    }

    fun recordRecognizedTrack(title: String, artist: String): List<RecognizedTrackRecord> {
        val cleanTitle = title.trim()
        val cleanArtist = artist.trim()
        if (cleanTitle.isBlank()) return loadRecognitionHistory()
        val existing = loadRecognitionHistory().filterNot {
            it.title.equals(cleanTitle, ignoreCase = true) && it.artist.equals(cleanArtist, ignoreCase = true)
        }
        val updated = (listOf(RecognizedTrackRecord(cleanTitle, cleanArtist, currentEpochMillis())) + existing)
            .take(MAX_RECOGNITION_ITEMS)
        runCatching {
            storage.writeTextFileAtomic(FILE_RECOGNITION_HISTORY, json.encodeToString(updated))
        }
        return updated
    }

    fun clearRecognitionHistory(): Boolean = storage.deleteFile(FILE_RECOGNITION_HISTORY)

    // ── Wrapped Stats & 365-Day Heatmap ──

    fun loadWrappedRecord(): PersistedWrappedRecord? {
        val raw = storage.readTextFile(FILE_WRAPPED_STATS) ?: return null
        return runCatching { json.decodeFromString<PersistedWrappedRecord>(raw) }.getOrNull()
    }

    fun saveWrappedRecord(summary: WrappedSummary, dailyPlayBuckets: Map<Long, Int>): Boolean {
        val maxDay = dailyPlayBuckets.keys.maxOrNull() ?: (currentEpochMillis() / 86_400_000L)
        val pruned = dailyPlayBuckets.filterKeys { it >= maxDay - 364L }
        val record = PersistedWrappedRecord(
            updatedAtEpochMs = currentEpochMillis(),
            summary = summary,
            dailyPlayBuckets = pruned
        )
        return runCatching {
            storage.writeTextFileAtomic(FILE_WRAPPED_STATS, json.encodeToString(record))
        }.getOrDefault(false)
    }

    // ── Per-Output 10-Band EQ Curves ──

    fun saveOutputEqCurve(route: AudioOutputRoute, gainsDb: List<Float>) {
        if (gainsDb.size != 10) return
        val encoded = gainsDb.joinToString(",") { g -> (if (g.isFinite()) g.coerceIn(-12f, 12f) else 0f).toString() }
        prefs.putString(KEY_EQ_CURVE_PREFIX + route.name, encoded)
    }

    fun loadOutputEqCurve(route: AudioOutputRoute): List<Float>? {
        val raw = prefs.getString(KEY_EQ_CURVE_PREFIX + route.name, "")
        if (raw.isBlank()) return null
        val parsed = raw.split(",").mapNotNull { it.trim().toFloatOrNull()?.coerceIn(-12f, 12f) }
        return if (parsed.size == 10) parsed else null
    }

    fun loadAllOutputEqCurves(): Map<AudioOutputRoute, List<Float>> {
        val out = mutableMapOf<AudioOutputRoute, List<Float>>()
        AudioOutputRoute.entries.forEach { route ->
            loadOutputEqCurve(route)?.let { out[route] = it }
        }
        return out
    }

    fun saveActiveEqRoute(route: AudioOutputRoute) {
        prefs.putString(KEY_ACTIVE_EQ_ROUTE, route.name)
    }

    fun loadActiveEqRoute(): AudioOutputRoute {
        val raw = prefs.getString(KEY_ACTIVE_EQ_ROUTE, AudioOutputRoute.SPEAKER.name)
        return AudioOutputRoute.entries.firstOrNull { it.name == raw } ?: AudioOutputRoute.SPEAKER
    }
}
