package com.tervixa.wavemuzix.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(song: FavoriteSongEntity)

    @Delete
    suspend fun deleteFavorite(song: FavoriteSongEntity)

    @Query("SELECT * FROM favorite_songs ORDER BY timestamp DESC")
    fun getAllFavorites(): Flow<List<FavoriteSongEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_songs WHERE videoId = :videoId)")
    suspend fun isFavorite(videoId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMostPlayed(song: MostPlayedSongEntity)

    @Query("SELECT * FROM most_played_songs WHERE videoId = :videoId")
    suspend fun getMostPlayedByVideoId(videoId: String): MostPlayedSongEntity?

    @Query("SELECT * FROM most_played_songs ORDER BY playCount DESC LIMIT 50")
    fun getMostPlayedSongs(): Flow<List<MostPlayedSongEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownload(song: DownloadedSongEntity)

    @Query("SELECT * FROM downloaded_songs ORDER BY downloadTimestamp DESC")
    fun getAllDownloads(): Flow<List<DownloadedSongEntity>>

    @Query("SELECT * FROM downloaded_songs WHERE videoId = :videoId")
    suspend fun getDownloadByVideoId(videoId: String): DownloadedSongEntity?

    @Query("DELETE FROM downloaded_songs WHERE videoId = :videoId")
    suspend fun deleteDownload(videoId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLyrics(lyrics: LyricsCacheEntity)

    @Query("SELECT * FROM lyrics_cache WHERE videoId = :videoId")
    suspend fun getLyricsByVideoId(videoId: String): LyricsCacheEntity?

    @Query("DELETE FROM lyrics_cache WHERE timestamp < :expiryTime")
    suspend fun clearOldLyrics(expiryTime: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSponsorSegments(segments: SponsorBlockCacheEntity)

    @Query("SELECT * FROM sponsor_block_cache WHERE videoId = :videoId")
    suspend fun getSponsorSegmentsByVideoId(videoId: String): SponsorBlockCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPalette(palette: PaletteCacheEntity)

    @Query("SELECT * FROM palette_cache WHERE videoId = :videoId")
    suspend fun getPaletteByVideoId(videoId: String): PaletteCacheEntity?

    // Timestamped Play Events for real Analytics
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayEvent(event: PlayEventEntity)

    @Query("SELECT * FROM play_events ORDER BY playedAt DESC LIMIT 2000")
    fun getAllPlayEvents(): Flow<List<PlayEventEntity>>

    @Query("SELECT * FROM play_events WHERE playedAt >= :sinceMs ORDER BY playedAt DESC")
    fun getPlayEventsSince(sinceMs: Long): Flow<List<PlayEventEntity>>

    @Query("SELECT * FROM play_events WHERE playedAt BETWEEN :startMs AND :endMs ORDER BY playedAt DESC")
    fun getPlayEventsInRange(startMs: Long, endMs: Long): Flow<List<PlayEventEntity>>

    @Transaction
    suspend fun incrementPlayCount(
        videoId: String,
        title: String,
        artist: String,
        thumbnailUrl: String,
        artistId: String?,
        durationPlayedMs: Long = 180_000L,
        isVideo: Boolean = false
    ) {
        val now = System.currentTimeMillis()
        val existing = getMostPlayedByVideoId(videoId)
        if (existing != null) {
            insertMostPlayed(
                existing.copy(
                    playCount = existing.playCount + 1,
                    lastPlayedTimestamp = now
                )
            )
        } else {
            insertMostPlayed(
                MostPlayedSongEntity(
                    videoId = videoId,
                    title = title,
                    artist = artist,
                    thumbnailUrl = thumbnailUrl,
                    artistId = artistId,
                    lastPlayedTimestamp = now
                )
            )
        }
        insertPlayEvent(
            PlayEventEntity(
                videoId = videoId,
                title = title,
                artist = artist,
                thumbnailUrl = thumbnailUrl,
                artistId = artistId,
                durationPlayedMs = durationPlayedMs.coerceAtLeast(15_000L),
                isVideo = isVideo,
                playedAt = now
            )
        )
    }

    // Followed Artists
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollowedArtist(artist: FollowedArtistEntity)

    @Delete
    suspend fun deleteFollowedArtist(artist: FollowedArtistEntity)

    @Query("SELECT * FROM followed_artists ORDER BY name ASC")
    fun getAllFollowedArtists(): Flow<List<FollowedArtistEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM followed_artists WHERE artistId = :artistId)")
    suspend fun isArtistFollowed(artistId: String): Boolean

    @Query("SELECT * FROM followed_artists WHERE artistId = :artistId")
    suspend fun getFollowedArtistById(artistId: String): FollowedArtistEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaybackState(state: PlaybackStateEntity)

    @Query("SELECT * FROM playback_state WHERE id = 0")
    suspend fun getPlaybackState(): PlaybackStateEntity?

    @Query("DELETE FROM playback_state")
    suspend fun deletePlaybackState()
}
