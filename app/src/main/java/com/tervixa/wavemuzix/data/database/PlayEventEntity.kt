package com.tervixa.wavemuzix.data.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Timestamped listening event table powering real period-filtered Analytics
 * (Listening Clock, Weekly/Monthly/Yearly totals, Audio vs Video ratio, and Recent Timeline).
 */
@Entity(
    tableName = "play_events",
    indices = [Index(value = ["playedAt"]), Index(value = ["videoId"])]
)
data class PlayEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoId: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String,
    val artistId: String? = null,
    val durationPlayedMs: Long = 0L,
    val isVideo: Boolean = false,
    val playedAt: Long = System.currentTimeMillis()
)
