package com.tervixa.wavemuzix.data

import android.util.Log
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.tervixa.wavemuzix.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Unified Remote Control / Command Center bridge for WaveMuzix.
 *
 * Today: reads updates, notifications, news, and feature flags from Firebase Firestore/RTDB
 * so the built-in AdminPortalScreen & NotificationPushScreen keep working seamlessly.
 *
 * Future Desktop Control Software: set `REMOTE_CONTROL_ENDPOINT` in `local.properties`
 * to your Tervixa Desktop Control Center API URL (returning JSON with `app_update`,
 * `notifications`, `news`, and `feature_flags`) to take full control from one desktop app
 * without rewriting WaveMuzix.
 */
object RemoteControlRepository {
    private const val TAG = "RemoteControlRepo"

    data class RemoteAnnouncement(
        val id: String,
        val title: String,
        val body: String,
        val imageUrl: String? = null,
        val actionUrl: String? = null,
        val timestamp: Long = System.currentTimeMillis()
    )

    data class RemoteControlSnapshot(
        val latestVersionCode: Int? = null,
        val latestVersionName: String? = null,
        val updateUrl: String? = null,
        val releaseNotes: String? = null,
        val announcements: List<RemoteAnnouncement> = emptyList(),
        val featureFlags: Map<String, Boolean> = emptyMap()
    )

    private val client
        get() = NetworkClientProvider.getClient(connectTimeoutSec = 6L, readTimeoutSec = 6L)

    private fun String.httpsOrNull(): String? =
        trim().takeIf { it.startsWith("https://", ignoreCase = true) }

    /**
     * Fetches a remote control snapshot from the Tervixa Desktop Control Center endpoint
     * if configured, or returns null so Firebase listeners remain authoritative.
     */
    suspend fun fetchFromControlCenter(): RemoteControlSnapshot? = withContext(Dispatchers.IO) {
        val endpoint = BuildConfig.REMOTE_CONTROL_ENDPOINT.trim()
        if (endpoint.isBlank() || !endpoint.startsWith("https://")) return@withContext null
        try {
            val req = Request.Builder()
                .url(endpoint)
                .header("X-App-Id", "com.tervixa.wavemuzix")
                .header("X-App-Version", BuildConfig.VERSION_NAME)
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val root = JSONObject(resp.body?.string().orEmpty())
                val upd = root.optJSONObject("app_update")
                val flagsObj = root.optJSONObject("feature_flags")
                val flags = mutableMapOf<String, Boolean>()
                if (flagsObj != null) {
                    val keys = flagsObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        flags[k] = flagsObj.optBoolean(k, false)
                    }
                }
                val newsArr = root.optJSONArray("news")
                val announcements = mutableListOf<RemoteAnnouncement>()
                if (newsArr != null) {
                    for (i in 0 until newsArr.length()) {
                        val obj = newsArr.optJSONObject(i) ?: continue
                        announcements.add(
                            RemoteAnnouncement(
                                id = obj.optString("id", "news_$i"),
                                title = obj.optString("title"),
                                body = obj.optString("body"),
                                imageUrl = obj.optString("imageUrl").httpsOrNull(),
                                actionUrl = obj.optString("actionUrl").httpsOrNull(),
                                timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                            )
                        )
                    }
                }
                RemoteControlSnapshot(
                    latestVersionCode = upd?.optInt("versionCode")?.takeIf { it > 0 },
                    latestVersionName = upd?.optString("versionName")?.takeIf { it.isNotBlank() },
                    updateUrl = upd?.optString("url")?.httpsOrNull(),
                    releaseNotes = upd?.optString("notes")?.takeIf { it.isNotBlank() },
                    announcements = announcements,
                    featureFlags = flags
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Control center poll skipped: ${e.message}")
            null
        }
    }

    /**
     * Attaches the Firestore live notifications listener (used by both the in-app Admin Console
     * and the upcoming Tervixa Desktop Control Center when backed by Firestore).
     */
    fun attachLiveNotificationsListener() {
        if (!FirebaseGuard.isReady()) return
        try {
            Firebase.firestore.collection("notifications")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(15)
                .addSnapshotListener { snapshot, e ->
                    if (e != null) return@addSnapshotListener
                    snapshot?.documentChanges?.forEach { dc ->
                        val doc = dc.document
                        val id = doc.getString("id") ?: doc.id
                        if (dc.type == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                            val notification = AppNotification(
                                id = id,
                                title = doc.getString("title") ?: "",
                                description = doc.getString("description") ?: "",
                                imageUrl = doc.getString("imageUrl"),
                                type = try {
                                    NotificationType.valueOf(doc.getString("type") ?: "INFO")
                                } catch (_: Exception) {
                                    NotificationType.INFO
                                },
                                timestamp = doc.getLong("timestamp") ?: 0L
                            )
                            if (notification.id.isNotEmpty()) {
                                AppNotificationManager.addNotification(notification)
                            }
                        } else if (dc.type == com.google.firebase.firestore.DocumentChange.Type.REMOVED) {
                            AppNotificationManager.removeNotification(id)
                        }
                    }
                }
        } catch (e: Exception) {
            Log.w(TAG, "Firestore notifications listener skipped: ${e.message}")
        }
    }
}
