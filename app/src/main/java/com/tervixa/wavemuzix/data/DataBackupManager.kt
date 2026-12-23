package com.tervixa.wavemuzix.data

import android.content.Context
import android.util.Log
import com.tervixa.wavemuzix.data.database.AppDatabase
import com.tervixa.wavemuzix.data.database.FavoriteSongEntity
import com.tervixa.wavemuzix.data.database.PlaylistEntity
import com.tervixa.wavemuzix.data.database.PlaylistSongEntity
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File

object DataBackupManager {
    private const val BACKUP_DIR = "app_metadata"
    private const val FAVORITES_FILE = "favorites.json"
    private const val PLAYLISTS_FILE = "playlists.json"
    private const val PLAYLIST_SONGS_FILE = "playlist_songs.json"

    private fun getBackupDir(context: Context): File {
        val dir = File(context.filesDir, BACKUP_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    suspend fun backupAll(context: Context) {
        withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                val songDao = db.songDao()
                val playlistDao = db.playlistDao()
                val gson = Gson()
                val dir = getBackupDir(context)

                // Backup Favorites
                val favorites = songDao.getAllFavorites().first()
                File(dir, FAVORITES_FILE).writeText(gson.toJson(favorites))

                // Backup Playlists
                val playlists = playlistDao.getAllPlaylists().first()
                File(dir, PLAYLISTS_FILE).writeText(gson.toJson(playlists))

                // Backup Playlist Songs (Flattened for simplicity)
                val allPlaylistSongs = mutableListOf<PlaylistSongEntity>()
                playlists.forEach { playlist ->
                    val songs = playlistDao.getSongsInPlaylist(playlist.id).first()
                    allPlaylistSongs.addAll(songs)
                }
                File(dir, PLAYLIST_SONGS_FILE).writeText(gson.toJson(allPlaylistSongs))

                // Backup non-secret WaveMuzix settings (strictly excluding secrets & large feed caches)
                fun isSafeSettingKey(k: String): Boolean {
                    val lower = k.lowercase()
                    return !lower.contains("token") &&
                        !lower.contains("cookie") &&
                        !lower.contains("session") &&
                        !lower.contains("api_key") &&
                        !lower.contains("apikey") &&
                        !lower.contains("sp_dc") &&
                        !lower.contains("secret") &&
                        !lower.contains("password") &&
                        !lower.contains("credential") &&
                        !lower.contains("bearer") &&
                        !lower.contains("private_key") &&
                        !lower.contains("auth") &&
                        lower != "home_feed_cache"
                }
                val rawPrefs = context.getSharedPreferences("wave_settings", Context.MODE_PRIVATE).all
                val safePrefs = rawPrefs.filterKeys { isSafeSettingKey(it) }
                val settingsTmp = File(dir, "settings.json.tmp")
                settingsTmp.writeText(gson.toJson(safePrefs))
                settingsTmp.renameTo(File(dir, "settings.json"))

                // Also sync to Firebase if user is logged in
                FirebaseSyncManager.syncToFirebase(context)
                
                Log.d("DataBackupManager", "All data backed up successfully to internal storage and Firebase.")
            } catch (e: Exception) {
                Log.e("DataBackupManager", "Backup failed", e)
            }
        }
    }

    suspend fun restoreAll(context: Context) {
        withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                val songDao = db.songDao()
                val playlistDao = db.playlistDao()
                val gson = Gson()
                val dir = getBackupDir(context)

                // 1. Restore Favorites
                val favFile = File(dir, FAVORITES_FILE)
                if (favFile.exists()) {
                    runCatching {
                        gson.fromJson(favFile.readText(), Array<FavoriteSongEntity>::class.java)?.forEach { songDao.insertFavorite(it) }
                    }
                }

                // 2. Restore Playlists
                val pFile = File(dir, PLAYLISTS_FILE)
                if (pFile.exists()) {
                    runCatching {
                        gson.fromJson(pFile.readText(), Array<PlaylistEntity>::class.java)?.forEach { playlistDao.createPlaylist(it) }
                    }
                }

                // 3. Restore Playlist Songs
                val sFile = File(dir, PLAYLIST_SONGS_FILE)
                if (sFile.exists()) {
                    runCatching {
                        gson.fromJson(sFile.readText(), Array<PlaylistSongEntity>::class.java)?.forEach { playlistDao.addSongToPlaylist(it) }
                    }
                }

                // 4. Restore Settings & hydrate live Compose states
                val settingsFile = File(dir, "settings.json")
                if (settingsFile.exists()) {
                    try {
                        val mapType = object : com.google.gson.reflect.TypeToken<Map<String, Any>>() {}.type
                        val restored: Map<String, Any> = gson.fromJson(settingsFile.readText(), mapType) ?: emptyMap()
                        val longKeys = setOf("last_played_position_ms", "network_buffer_size_ms", "last_sync_timestamp")
                        val editor = context.getSharedPreferences("wave_settings", Context.MODE_PRIVATE).edit()
                        restored.forEach { (k, v) ->
                            val lower = k.lowercase()
                            val blocked = lower.contains("token") || lower.contains("cookie") || lower.contains("session") ||
                                lower.contains("api_key") || lower.contains("apikey") || lower.contains("sp_dc") ||
                                lower.contains("secret") || lower.contains("password") || lower.contains("credential") ||
                                lower.contains("bearer") || lower.contains("private_key") || lower.contains("auth")
                            if (blocked) return@forEach
                            when (v) {
                                is Boolean -> editor.putBoolean(k, v)
                                is String -> editor.putString(k, v)
                                is Double -> {
                                    if (k in longKeys || (v % 1.0 == 0.0 && (v > Int.MAX_VALUE || v < Int.MIN_VALUE))) {
                                        editor.putLong(k, v.toLong())
                                    } else if (v % 1.0 == 0.0) {
                                        editor.putInt(k, v.toInt())
                                    } else {
                                        editor.putFloat(k, v.toFloat())
                                    }
                                }
                                is List<*> -> editor.putStringSet(k, v.mapNotNull { it?.toString() }.toSet())
                            }
                        }
                        editor.apply()
                        SettingsManager(context).hydrateReactiveState()
                        NetworkClientProvider.invalidate()
                    } catch (se: Exception) {
                        Log.e("DataBackupManager", "Settings restore skipped", se)
                    }
                }

                // 5. Restore Downloads (Syncing with files)
                DownloadManager.syncWithStorage(context)
                
                Log.d("DataBackupManager", "All data restored from internal storage backup.")
            } catch (e: Exception) {
                Log.e("DataBackupManager", "Restore failed", e)
            }
        }
    }
}
