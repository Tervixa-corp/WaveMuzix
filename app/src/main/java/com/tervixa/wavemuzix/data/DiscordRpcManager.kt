package com.tervixa.wavemuzix.data

import android.content.Context
import android.util.Log
import com.tervixa.wavemuzix.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight Discord Gateway Rich Presence manager honoring
 * `SettingsManager.isDiscordConnected` and `SettingsManager.discordToken`.
 */
object DiscordRpcManager {
    private const val TAG = "DiscordRpcManager"
    private const val GATEWAY_URL = "wss://gateway.discord.gg/?v=10&encoding=json"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    private var activeSocket: WebSocket? = null
    @Volatile
    private var lastSentSongId: String? = null

    fun updatePresence(context: Context, song: Song?, isPlaying: Boolean) {
        val settings = SettingsManager(context)
        if (!settings.isDiscordConnected || settings.discordToken.isBlank()) {
            clearPresence()
            return
        }
        val token = settings.discordToken.trim()
        if (song == null || !isPlaying) {
            clearPresence()
            return
        }
        if (lastSentSongId == song.videoId && activeSocket != null) return
        lastSentSongId = song.videoId

        scope.launch {
            try {
                activeSocket?.close(1000, "Updating presence")
                val client = NetworkClientProvider.getClient(context)
                    .newBuilder()
                    .pingInterval(30, java.util.concurrent.TimeUnit.SECONDS)
                    .build()
                val req = Request.Builder().url(GATEWAY_URL).build()
                activeSocket = client.newWebSocket(req, object : WebSocketListener() {
                    override fun onOpen(webSocket: WebSocket, response: Response) {
                        val activity = JSONObject().apply {
                            put("name", "WaveMuzix")
                            put("type", 2) // Listening
                            put("details", song.title.take(120))
                            put("state", "by ${song.displayArtists.ifBlank { song.artist }}".take(120))
                        }
                        val identify = JSONObject().apply {
                            put("op", 2)
                            put("d", JSONObject().apply {
                                put("token", token)
                                put("intents", 0)
                                put("properties", JSONObject().apply {
                                    put("os", "android")
                                    put("browser", "WaveMuzix")
                                    put("device", "WaveMuzix")
                                })
                                put("presence", JSONObject().apply {
                                    put("activities", JSONArray().put(activity))
                                    put("status", "online")
                                    put("afk", false)
                                })
                            })
                        }
                        webSocket.send(identify.toString())
                    }

                    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                        if (activeSocket === webSocket) {
                            activeSocket = null
                            lastSentSongId = null
                        }
                        Log.w(TAG, "Discord RPC connection skipped: ${t.message}")
                    }

                    override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                        if (activeSocket === webSocket) {
                            activeSocket = null
                            lastSentSongId = null
                        }
                    }
                })
            } catch (e: Exception) {
                Log.w(TAG, "Discord RPC update failed: ${e.message}")
            }
        }
    }

    fun clearPresence() {
        lastSentSongId = null
        try {
            activeSocket?.close(1000, "Playback stopped")
        } catch (_: Exception) {
        }
        activeSocket = null
    }
}
