package com.tervixa.wavemuzix.repository

import com.tervixa.wavemuzix.model.Song

class UnifiedMusicRepository(
    private val youtubeRepository: YouTubeRepository,
    val audioStreamRepository: AudioStreamRepository,
) {

    /**
     * METADATA & UI NAVIGATION LAYER
     * All UI data fetching is routed directly to YouTubeRepository & SpotifyRepository.
     */

    suspend fun getSearchSuggestions(query: String, cookies: String?): List<String> =
        youtubeRepository.getSearchSuggestions(query, cookies)

    suspend fun getSearchSuggestionsWithItems(query: String, cookies: String?): SearchSuggestionsResponse =
        youtubeRepository.getSearchSuggestionsWithItems(query, cookies)

    suspend fun resolveTrueSingersForSong(song: Song, cookies: String? = null, spDcCookie: String? = null): Song =
        youtubeRepository.resolveTrueSingersForSong(song, cookies, spDcCookie)

    suspend fun searchAll(
        query: String,
        cookies: String?,
        filterVideos: Boolean = true,
        filterOnlyVideos: Boolean = false,
        filterOnlyAudio: Boolean = false,
    ): Triple<List<Song>, List<PlaylistDetail>, List<ArtistDetail>> =
        youtubeRepository.searchAll(query, cookies, filterVideos, filterOnlyVideos, filterOnlyAudio)

    suspend fun searchSongs(
        query: String,
        cookies: String?,
        filterVideos: Boolean = true,
        filterOnlyVideos: Boolean = false,
        filterOnlyAudio: Boolean = false,
    ): List<Song> =
        youtubeRepository.searchSongs(query, cookies, filterVideos, filterOnlyVideos, filterOnlyAudio)

    suspend fun searchPlaylists(query: String, cookies: String?): List<PlaylistDetail> =
        youtubeRepository.searchPlaylists(query, cookies)

    suspend fun searchArtists(query: String, cookies: String?, hl: String = "en"): List<ArtistDetail> =
        youtubeRepository.searchArtists(query, cookies, hl)

    suspend fun fetchHome(cookies: String?, selectedLanguages: Set<String> = emptySet(), location: String? = null): HomeResponse =
        youtubeRepository.fetchHome(cookies, selectedLanguages, location)

    suspend fun fetchHomeFiltered(
        chip: HomeFilterChip,
        cookies: String?,
        selectedLanguages: Set<String> = emptySet(),
        location: String? = null,
        forceRefresh: Boolean = false,
    ): HomeResponse = youtubeRepository.fetchHomeFiltered(chip, cookies, selectedLanguages, location, forceRefresh)

    suspend fun fetchHomeCharts(
        countryCode: String,
        cookies: String?,
    ): HomeChartResponse = youtubeRepository.fetchHomeCharts(countryCode, cookies)

    fun getCachedHomeFilter(chip: HomeFilterChip, location: String?): HomeResponse? =
        youtubeRepository.getCachedHomeFilter(chip, location)

    fun clearHomeFilterCache() = youtubeRepository.clearHomeFilterCache()

    suspend fun fetchHomeContinuation(
        continuation: String,
        cookies: String?,
        selectedLanguages: Set<String> = emptySet(),
        location: String? = null,
    ): HomeResponse =
        youtubeRepository.fetchHomeContinuation(continuation, cookies, selectedLanguages, location)

    suspend fun fetchArtist(artistId: String, cookies: String?): ArtistDetail? =
        youtubeRepository.fetchArtist(artistId, cookies)

    suspend fun getArtistChannel(artistName: String, cookies: String?): ArtistDetail? =
        youtubeRepository.getArtistChannel(artistName, cookies)

    suspend fun fetchArtistSongs(browseId: String, params: String?, cookies: String?): List<Song> =
        youtubeRepository.fetchArtistSongs(browseId, params, cookies)

    suspend fun fetchPlaylist(
        browseId: String,
        cookies: String?,
        selectedLanguages: Set<String> = emptySet(),
    ): PlaylistDetail? =
        youtubeRepository.fetchPlaylist(browseId, cookies, selectedLanguages)

    suspend fun fetchNextSongs(
        videoId: String,
        playlistId: String?,
        cookies: String?,
        continuation: String? = null,
        filterAudioOnly: Boolean = false,
    ): Pair<List<Song>, String?> =
        youtubeRepository.fetchNextSongs(videoId, playlistId, cookies, continuation, filterAudioOnly)

    suspend fun fetchTopMusicVideos(cookies: String?): List<Song> =
        youtubeRepository.fetchTopMusicVideos(cookies)

    suspend fun discoverArtistsByLanguage(language: String, limit: Int = 20): List<ArtistDetail> {
        return emptyList()
    }

    data class ArtistHDResult(
        val artist: ArtistDetail,
        val source: String,
    )

    suspend fun getArtistHDMetadata(artistName: String, albumName: String? = null, cookies: String? = null): ArtistHDResult? {
        val sanitizedName = artistName.replace(Regex("- Topic$", RegexOption.IGNORE_CASE), "").trim()

        val ytmArtist = youtubeRepository.searchOfficialArtist(sanitizedName, cookies)
        if (ytmArtist != null && ytmArtist.thumbnailUrl.isNotEmpty()) {
            return ArtistHDResult(ytmArtist, "YouTube Music")
        }

        return null
    }

    /**
     * AUDIO STREAM RESOLUTION LAYER
     */
    suspend fun getStreamingUrl(
        videoId: String,
        cookies: String?,
        failedClients: List<String> = emptyList(),
        targetBitrate: Int? = null,
        priority: String = "Force OPUS 160kbps",
        preferredVideoQuality: String = "auto",
    ): StreamingResult? = audioStreamRepository.getStreamingUrl(
        videoId = videoId,
        cookies = cookies,
        failedClients = failedClients,
        targetBitrate = targetBitrate,
        priority = priority,
        preferredVideoQuality = preferredVideoQuality,
    )

    suspend fun resolveOfficialMusicVideoStream(
        title: String,
        artist: String,
        currentVideoId: String,
        cookies: String? = null,
        preferredVideoQuality: String = "auto",
    ): Pair<String, String>? = youtubeRepository.resolveOfficialMusicVideoStream(
        title = title,
        artist = artist,
        currentVideoId = currentVideoId,
        cookies = cookies,
        preferredVideoQuality = preferredVideoQuality,
    )
}
