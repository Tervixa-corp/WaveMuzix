package com.tervixa.wavemuzix.repository

import com.tervixa.wavemuzix.model.Song
import java.io.Serializable

/**
 * Exact YouTube Music FEmusic_home mood/category filter chips + WaveMuzix Rain & Ambient chip.
 * Each official chip carries the exact Innertube protobuf `params` string so switching chips
 * fetches authentic personalized YouTube Music home shelves.
 */
enum class HomeFilterChip(
    val id: String,
    val label: String,
    val ytParams: String?,
    val fallbackQuery: String? = null,
    val isQueryBacked: Boolean = false,
) {
    ALL("all", "All", null, null, false),
    RELAX("relax", "Relax", "ggMGCgQIgxI%3D", "Relaxing Chill Music", false),
    SLEEP("sleep", "Sleep", "ggMGCgQIkhI%3D", "Deep Sleep Calm Music", false),
    ENERGIZE("energize", "Energize", "ggMGCgQIkBI%3D", "Upbeat Energize Hits", false),
    SAD("sad", "Sad", "ggMGCgQIjhI%3D", "Emotional Sad Songs", false),
    ROMANCE("romance", "Romance", "ggMGCgQIkxI%3D", "Romantic Love Songs", false),
    FEEL_GOOD("feel_good", "Feel good", "ggMGCgQIjBI%3D", "Feel Good Happy Songs", false),
    WORKOUT("workout", "Workout", "ggMGCgQIlBI%3D", "Workout Gym Hits", false),
    PARTY("party", "Party", "ggMGCgQIkRI%3D", "Party Dance Club Hits", false),
    COMMUTE("commute", "Commute", "ggMGCgQIlxI%3D", "Driving Commute Playlist", false),
    FOCUS("focus", "Focus", "ggMGCgQIkxM%3D", "Focus Study Instrumental", false),
    RAIN_AMBIENT("rain_ambient", "Rain & Ambient", null, "Rain sounds ambient lo-fi study sleep", true);

    companion object {
        val moodChips: List<HomeFilterChip> = entries.filter { it != ALL }

        fun fromId(id: String?): HomeFilterChip =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: ALL
    }
}

/**
 * Mood & Moment card model for the 4-row colored-stripe horizontal grid.
 */
data class HomeMoodCategory(
    val title: String,
    val browseId: String = "",
    val params: String? = null,
    val accentColorHex: Long = 0xFF6366F1L,
    val chipMatch: HomeFilterChip? = null,
) : Serializable

/**
 * Chart track item (Top Songs / Top Music Videos) with rank and rank delta indicator.
 */
data class HomeChartTrack(
    val rank: Int,
    val song: Song,
    val rankDelta: Int = 0, // >0 up, <0 down, 0 steady
    val viewsText: String? = null,
) : Serializable

/**
 * Chart artist item with rank, subscriber text, and browse ID.
 */
data class HomeChartArtist(
    val rank: Int,
    val name: String,
    val browseId: String,
    val thumbnailUrl: String,
    val subscribersText: String? = null,
    val rankDelta: Int = 0,
) : Serializable

/**
 * Aggregated country-scoped Charts response.
 */
data class HomeChartResponse(
    val countryCode: String,
    val topTracks: List<HomeChartTrack> = emptyList(),
    val topVideos: List<HomeChartTrack> = emptyList(),
    val topArtists: List<HomeChartArtist> = emptyList(),
) : Serializable

/**
 * Supported chart country entries for the Home Charts dropdown selector.
 */
data class ChartCountryOption(
    val code: String,
    val label: String,
)

object WaveChartCountries {
    val options: List<ChartCountryOption> = listOf(
        ChartCountryOption("ZZ", "Global"),
        ChartCountryOption("IN", "India"),
        ChartCountryOption("US", "United States"),
        ChartCountryOption("GB", "United Kingdom"),
        ChartCountryOption("CA", "Canada"),
        ChartCountryOption("AU", "Australia"),
        ChartCountryOption("DE", "Germany"),
        ChartCountryOption("FR", "France"),
        ChartCountryOption("JP", "Japan"),
        ChartCountryOption("KR", "South Korea"),
        ChartCountryOption("BR", "Brazil"),
        ChartCountryOption("MX", "Mexico"),
        ChartCountryOption("ES", "Spain"),
        ChartCountryOption("IT", "Italy"),
        ChartCountryOption("ID", "Indonesia"),
        ChartCountryOption("PH", "Philippines"),
        ChartCountryOption("VN", "Vietnam"),
    )

    fun labelFor(code: String): String =
        options.firstOrNull { it.code.equals(code, ignoreCase = true) }?.label ?: code
}

/**
 * Thread-safe bounded LRU cache (16 entries, 15-minute TTL) for filtered Home feeds so
 * switching between chips feels instantaneous and avoids redundant Innertube requests.
 */
class HomeFilterLruCache(
    private val maxEntries: Int = 16,
    private val ttlMillis: Long = 15L * 60L * 1000L,
) {
    private data class Entry(
        val response: HomeResponse,
        val timestampMs: Long,
    )

    private val map = object : LinkedHashMap<String, Entry>(maxEntries + 1, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Entry>?): Boolean =
            size > maxEntries
    }

    @Synchronized
    fun get(key: String): HomeResponse? {
        val entry = map[key] ?: return null
        if (System.currentTimeMillis() - entry.timestampMs > ttlMillis) {
            map.remove(key)
            return null
        }
        return entry.response
    }

    @Synchronized
    fun put(key: String, response: HomeResponse) {
        map[key] = Entry(response, System.currentTimeMillis())
    }

    @Synchronized
    fun clear() {
        map.clear()
    }
}
