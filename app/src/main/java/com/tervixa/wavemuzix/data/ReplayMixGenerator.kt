package com.tervixa.wavemuzix.data

import com.tervixa.wavemuzix.data.database.SongDao
import com.tervixa.wavemuzix.model.Song
import kotlinx.coroutines.flow.first

/**
 * Generates a daily-refreshing Replay Mix from Room `PlayEventEntity` history:
 * prioritizes top-played tracks from the last 7 days, then fills with top tracks
 * from the last 30 days, and falls back to overall most-played songs (SimpMusic v2.7.0 #2664).
 */
object ReplayMixGenerator {

    private const val DAY_MS = 24L * 60L * 60L * 1000L

    @Volatile
    private var cachedDayEpoch: Long = -1L

    @Volatile
    private var cachedMix: List<Song> = emptyList()

    suspend fun getDailyReplayMix(songDao: SongDao, maxTracks: Int = 30): List<Song> {
        val now = System.currentTimeMillis()
        val currentDay = now / DAY_MS
        if (cachedDayEpoch == currentDay && cachedMix.isNotEmpty()) {
            return cachedMix
        }

        val weekEvents = runCatching { songDao.getPlayEventsSince(now - 7L * DAY_MS).first() }.getOrDefault(emptyList())
        val monthEvents = runCatching { songDao.getPlayEventsSince(now - 30L * DAY_MS).first() }.getOrDefault(emptyList())

        val orderedSongs = linkedMapOf<String, Song>()

        fun rankEvents(events: List<com.tervixa.wavemuzix.data.database.PlayEventEntity>) {
            events.groupBy { it.videoId }
                .entries
                .sortedByDescending { it.value.size }
                .forEach { (videoId, list) ->
                    if (videoId.isNotBlank() && !orderedSongs.containsKey(videoId)) {
                        val latest = list.first()
                        orderedSongs[videoId] = Song(
                            id = videoId,
                            videoId = videoId,
                            title = latest.title,
                            artist = latest.artist,
                            thumbnailUrl = latest.thumbnailUrl,
                            artistId = latest.artistId,
                        )
                    }
                }
        }

        rankEvents(weekEvents)
        if (orderedSongs.size < maxTracks) {
            rankEvents(monthEvents)
        }

        if (orderedSongs.size < maxTracks) {
            val mostPlayed = runCatching { songDao.getMostPlayedSongs().first() }.getOrDefault(emptyList())
            mostPlayed.forEach { entity ->
                if (!orderedSongs.containsKey(entity.videoId) && orderedSongs.size < maxTracks) {
                    orderedSongs[entity.videoId] = Song(
                        id = entity.videoId,
                        videoId = entity.videoId,
                        title = entity.title,
                        artist = entity.artist,
                        thumbnailUrl = entity.thumbnailUrl,
                        artistId = entity.artistId,
                    )
                }
            }
        }

        val mix = orderedSongs.values.take(maxTracks)
        if (mix.isNotEmpty()) {
            cachedDayEpoch = currentDay
            cachedMix = mix
        }
        return mix
    }

    fun invalidateCache() {
        cachedDayEpoch = -1L
        cachedMix = emptyList()
    }
}
