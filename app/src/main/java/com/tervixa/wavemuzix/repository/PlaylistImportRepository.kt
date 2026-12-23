package com.tervixa.wavemuzix.repository

import android.util.Log
import com.tervixa.wavemuzix.data.RetrofitClient
import com.tervixa.wavemuzix.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

/**
 * Imports public Spotify and Apple Music playlists by URL.
 * Extracts track titles + artists from public embed / JSON-LD metadata and resolves
 * each track to a playable YouTube Music `Song`.
 */
class PlaylistImportRepository(
    private val youtubeRepository: YouTubeRepository = YouTubeRepository(),
) {
    data class ImportedPlaylistResult(
        val playlistName: String,
        val sourcePlatform: String,
        val matchedSongs: List<Song>,
        val totalFound: Int,
    )

    suspend fun importFromUrl(
        rawUrl: String,
        onProgress: (matched: Int, total: Int) -> Unit = { _, _ -> },
    ): ImportedPlaylistResult? = withContext(Dispatchers.IO) {
        val url = rawUrl.trim()
        val parsed = url.toHttpUrlOrNull()
        if (parsed == null || !parsed.isHttps) return@withContext null
        val host = parsed.host.lowercase()
        val isSpotify = host == "open.spotify.com" || host == "spotify.com" || host.endsWith(".spotify.com")
        val isApple = host == "music.apple.com" || host.endsWith(".apple.com")
        if (!isSpotify && !isApple) return@withContext null

        val (playlistTitle, trackQueries) = when {
            isSpotify -> fetchSpotifyTracks(url)
            else -> fetchAppleMusicTracks(url)
        }

        if (trackQueries.isEmpty()) return@withContext null

        val matched = mutableListOf<Song>()
        val total = trackQueries.size
        trackQueries.forEachIndexed { idx, query ->
            runCatching {
                val songs = youtubeRepository.searchSongs(query, cookies = null)
                songs.firstOrNull()?.let { matched.add(it) }
            }
            onProgress(idx + 1, total)
        }

        ImportedPlaylistResult(
            playlistName = playlistTitle.ifBlank { if (isSpotify) "Spotify Import" else "Apple Music Import" },
            sourcePlatform = if (isSpotify) "Spotify" else "Apple Music",
            matchedSongs = matched,
            totalFound = total,
        )
    }

    private fun fetchSpotifyTracks(url: String): Pair<String, List<String>> {
        // Use Spotify's public embed page which contains structured track JSON without OAuth
        val playlistId = Regex("playlist/([A-Za-z0-9]+)").find(url)?.groupValues?.getOrNull(1)
            ?: return "" to emptyList()
        val embedUrl = "https://open.spotify.com/embed/playlist/$playlistId"
        val html = fetchHtml(embedUrl) ?: return "" to emptyList()

        val tracks = mutableListOf<String>()
        var title = "Spotify Playlist"

        // Parse __NEXT_DATA__ JSON payload embedded by Spotify
        val nextDataMatch = Regex("""<script id="__NEXT_DATA__" type="application/json">(.*?)</script>""", RegexOption.DOT_MATCHES_ALL)
            .find(html)?.groupValues?.getOrNull(1)
        if (!nextDataMatch.isNullOrBlank()) {
            runCatching {
                val root = JSONObject(nextDataMatch)
                val entity = root.optJSONObject("props")
                    ?.optJSONObject("pageProps")
                    ?.optJSONObject("state")
                    ?.optJSONObject("data")
                    ?.optJSONObject("entity")
                title = entity?.optString("name").orEmpty().ifBlank { title }
                val trackList = entity?.optJSONArray("trackList") ?: JSONArray()
                for (i in 0 until trackList.length()) {
                    val item = trackList.optJSONObject(i) ?: continue
                    val name = item.optString("title").trim()
                    val artist = item.optString("subtitle").trim()
                    if (name.isNotBlank()) {
                        tracks.add(if (artist.isNotBlank()) "$name $artist" else name)
                    }
                }
            }.onFailure { Log.w("PlaylistImport", "Spotify JSON parse failed: ${it.message}") }
        }
        return title to tracks.take(100)
    }

    private fun fetchAppleMusicTracks(url: String): Pair<String, List<String>> {
        val html = fetchHtml(url) ?: return "" to emptyList()
        val tracks = mutableListOf<String>()
        var title = "Apple Music Playlist"

        // Extract JSON-LD schema (MusicPlaylist -> track array)
        val ldMatches = Regex("""<script[^>]*type="application/ld\+json"[^>]*>(.*?)</script>""", RegexOption.DOT_MATCHES_ALL)
            .findAll(html)
        for (match in ldMatches) {
            val rawJson = match.groupValues.getOrNull(1)?.trim() ?: continue
            runCatching {
                val obj = JSONObject(rawJson)
                if (obj.optString("@type").equals("MusicPlaylist", ignoreCase = true)) {
                    title = obj.optString("name").ifBlank { title }
                    val arr = obj.optJSONArray("track") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val t = arr.optJSONObject(i) ?: continue
                        val name = t.optString("name").trim()
                        val byArtist = t.optJSONObject("byArtist")?.optString("name")
                            ?: t.optJSONArray("byArtist")?.optJSONObject(0)?.optString("name")
                            ?: ""
                        if (name.isNotBlank()) {
                            tracks.add(if (byArtist.isNotBlank()) "$name $byArtist" else name)
                        }
                    }
                }
            }
        }
        return title to tracks.take(100)
    }

    private fun fetchHtml(url: String): String? {
        return runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36")
                .build()
            com.tervixa.wavemuzix.data.NetworkClientProvider.getClient(connectTimeoutSec = 15L, readTimeoutSec = 20L).newCall(req).execute().use { resp ->
                if (resp.isSuccessful) resp.body?.string() else null
            }
        }.getOrNull()
    }
}
