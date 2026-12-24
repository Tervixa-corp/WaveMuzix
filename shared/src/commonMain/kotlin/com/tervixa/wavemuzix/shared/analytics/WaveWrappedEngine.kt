package com.tervixa.wavemuzix.shared.analytics

import com.tervixa.wavemuzix.shared.model.Song
import com.tervixa.wavemuzix.shared.platform.currentEpochMillis
import kotlinx.serialization.Serializable

@Serializable
enum class AnalyticsDateRange(val label: String, val days: Int) {
    LAST_7_DAYS("7 Days", 7),
    LAST_30_DAYS("30 Days", 30),
    LAST_YEAR("This Year", 365),
    ALL_TIME("All Time", 3650)
}

@Serializable
data class CustomDateRange(
    val startEpochMs: Long,
    val endEpochMs: Long,
    val label: String = "Custom Range"
)

@Serializable
data class ArtistListeningInsight(
    val artistName: String,
    val totalPlays: Int,
    val totalMinutes: Int,
    val firstListenedEpochMs: Long,
    val mostPlayedSongTitle: String
)

@Serializable
data class WrappedSummary(
    val totalMinutes: Int,
    val totalTracksPlayed: Int,
    val uniqueArtistsCount: Int,
    val topArtist: String,
    val topSongTitle: String,
    val topGenre: String,
    val milestonesUnlocked: List<String>,
    val dailyHeatmapCounts: List<Int>,
    val yearlyHeatmapCounts: List<Int> = List(365) { 0 },
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val topArtistInsights: List<ArtistListeningInsight> = emptyList()
)

@Serializable
data class ShareImageCardData(
    val badge: String, // "SONG", "ALBUM", "PLAYLIST", "ARTIST", "LYRICS"
    val title: String,
    val subtitle: String,
    val footer: String = "WaveMuzix v2.4.0"
)

object WaveWrappedEngine {
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    fun computeWrapped(
        history: List<Song>,
        range: AnalyticsDateRange = AnalyticsDateRange.ALL_TIME,
        customRange: CustomDateRange? = null,
        nowEpochMs: Long = currentEpochMillis()
    ): WrappedSummary {
        val windowStart = customRange?.startEpochMs
            ?: if (range == AnalyticsDateRange.ALL_TIME) 0L else (nowEpochMs - range.days.toLong() * DAY_MS)
        val windowEnd = customRange?.endEpochMs ?: nowEpochMs

        val scoped = history.filter { song ->
            val ts = song.addedAtEpochMs
            ts == 0L || (ts in windowStart..windowEnd)
        }

        val totalPlays = scoped.sumOf { it.playCount.coerceAtLeast(1) }
        val totalMinutes = scoped.sumOf { (it.durationMs / 60_000L).coerceAtLeast(3L) * it.playCount.coerceAtLeast(1) }.toInt()
        val byArtist = scoped.groupBy { it.artist }.mapValues { (_, list) -> list.sumOf { it.playCount.coerceAtLeast(1) } }
        val topArtist = byArtist.maxByOrNull { it.value }?.key ?: "Your Top Artist"
        val topSong = scoped.maxByOrNull { it.playCount }?.title ?: "Your Top Track"

        // Real day-bucketed 365-day heatmap anchored to nowEpochMs
        val todayDayIndex = nowEpochMs / DAY_MS
        val dayBuckets = mutableMapOf<Long, Int>()
        scoped.forEach { song ->
            val ts = if (song.addedAtEpochMs > 0L) song.addedAtEpochMs else nowEpochMs
            val dayIdx = ts / DAY_MS
            dayBuckets[dayIdx] = (dayBuckets[dayIdx] ?: 0) + song.playCount.coerceAtLeast(1)
        }
        val yearlyHeatmap = List(365) { offset ->
            val dayIdx = todayDayIndex - (364 - offset)
            (dayBuckets[dayIdx] ?: 0).coerceIn(0, 50)
        }
        val last28Heatmap = yearlyHeatmap.takeLast(28)

        // Compute current and longest listening streaks across the 365-day window
        var longestStreak = 0
        var running = 0
        yearlyHeatmap.forEach { count ->
            if (count > 0) {
                running++
                if (running > longestStreak) longestStreak = running
            } else {
                running = 0
            }
        }
        var currentStreak = 0
        for (i in yearlyHeatmap.lastIndex downTo 0) {
            if (yearlyHeatmap[i] > 0) currentStreak++ else break
        }

        val topArtistInsights = byArtist.entries
            .sortedByDescending { it.value }
            .take(10)
            .map { (artistName, _) -> artistInsight(artistName, scoped) }

        val milestones = buildList {
            if (totalPlays >= 5) add("First 5 Plays")
            if (totalMinutes >= 60) add("1+ Hour Listener")
            if (byArtist.size >= 3) add("Multi-Artist Explorer")
            if (longestStreak >= 7) add("7-Day Listening Streak")
            if (totalMinutes >= 600) add("10-Hour Audiophile")
            if (isEmpty()) add("New Listener Journey")
        }

        return WrappedSummary(
            totalMinutes = totalMinutes,
            totalTracksPlayed = totalPlays,
            uniqueArtistsCount = byArtist.size,
            topArtist = topArtist,
            topSongTitle = topSong,
            topGenre = "Indie & Ambient",
            milestonesUnlocked = milestones,
            dailyHeatmapCounts = last28Heatmap,
            yearlyHeatmapCounts = yearlyHeatmap,
            currentStreakDays = currentStreak,
            longestStreakDays = longestStreak,
            topArtistInsights = topArtistInsights
        )
    }

    fun artistInsight(artistName: String, history: List<Song>): ArtistListeningInsight {
        val matching = history.filter { it.artist.equals(artistName, ignoreCase = true) }
        val plays = matching.sumOf { it.playCount.coerceAtLeast(1) }
        val minutes = matching.sumOf { (it.durationMs / 60_000L).coerceAtLeast(3L) * it.playCount.coerceAtLeast(1) }.toInt()
        val firstTs = matching.map { it.addedAtEpochMs }.filter { it > 0L }.minOrNull() ?: 0L
        val topSong = matching.maxByOrNull { it.playCount }?.title ?: "—"
        return ArtistListeningInsight(artistName, plays, minutes, firstTs, topSong)
    }

    fun buildShareCard(badge: String, title: String, subtitle: String): ShareImageCardData =
        ShareImageCardData(badge = badge.uppercase(), title = title, subtitle = subtitle)
}
