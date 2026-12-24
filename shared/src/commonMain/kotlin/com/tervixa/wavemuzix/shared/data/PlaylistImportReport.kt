package com.tervixa.wavemuzix.shared.data

import com.tervixa.wavemuzix.shared.platform.currentEpochMillis
import kotlinx.serialization.Serializable

@Serializable
data class UnmatchedTrackEntry(
    val sourceIndex: Int,
    val title: String,
    val artist: String,
    val reason: String
)

@Serializable
data class ImportedPlaylistReport(
    val sourcePlatform: String, // "Spotify" | "M3U" | "CSV" | "YouTube Music"
    val playlistName: String,
    val importedAtEpochMs: Long = currentEpochMillis(),
    val totalTracks: Int,
    val matchedCount: Int,
    val unmatchedTracks: List<UnmatchedTrackEntry> = emptyList()
) {
    val matchRatePercent: Int
        get() = if (totalTracks <= 0) 100 else ((matchedCount * 100) / totalTracks).coerceIn(0, 100)

    fun toPlainTextSummary(): String = buildString {
        appendLine("WaveMuzix Playlist Import Report")
        appendLine("Playlist: $playlistName ($sourcePlatform)")
        appendLine("Matched: $matchedCount / $totalTracks ($matchRatePercent%)")
        if (unmatchedTracks.isNotEmpty()) {
            appendLine()
            appendLine("Unmatched Tracks (${unmatchedTracks.size}):")
            unmatchedTracks.forEach { item ->
                appendLine("  #${item.sourceIndex + 1}: ${item.artist} - ${item.title} [${item.reason}]")
            }
        }
    }
}
