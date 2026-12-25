package com.tervixa.wavemuzix.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.tervixa.wavemuzix.uiresource.components.glassContainer
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first

object UpdateManager {
    private const val CONFIG_COLLECTION = "app_config"
    private const val UPDATE_DOCUMENT = "update_info"
    private const val PROJECT_ID = "wavemuzix-8225f"
    private const val API_KEY = "AIzaSyDjtlbbandO7dqNcgEf3ubNfrQcsQDH8Wg"

    fun getUpdateFlow(currentVersion: Int): Flow<UpdateInfo?> = callbackFlow {
        if (!FirebaseGuard.isReady()) {
            android.util.Log.w("UpdateManager", "Firebase not ready; using REST fallback")
            trySend(fetchUpdateRest(currentVersion))
            awaitClose {}
            return@callbackFlow
        }
        val registration = Firebase.firestore.collection(CONFIG_COLLECTION).document(UPDATE_DOCUMENT)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val latestVersion = when (val v = snapshot.get("latest_version")) {
                        is Long -> v.toInt()
                        is Number -> v.toInt()
                        is String -> v.toIntOrNull() ?: 0
                        else -> 0
                    }
                    val updateUrl = snapshot.getString("update_url") ?: "https://wavemuzix.tervixa.in/"

                    android.util.Log.d("UpdateManager", "Firestore version: $latestVersion, Current: $currentVersion")
                    if (latestVersion > currentVersion) {
                        trySend(UpdateInfo(latestVersion, updateUrl))
                    } else {
                        trySend(null)
                    }
                } else {
                    android.util.Log.d("UpdateManager", "Snapshot does not exist or is null")
                    trySend(null)
                }
            }
        awaitClose { registration.remove() }
    }

    suspend fun checkForUpdate(currentVersion: Int): UpdateInfo? {
        return try {
            getUpdateFlow(currentVersion).first()
        } catch (e: Throwable) {
            android.util.Log.w("UpdateManager", "checkForUpdate failed: ${e.message}")
            null
        }
    }

    private fun fetchUpdateRest(currentVersion: Int): UpdateInfo? {
        return try {
            val url = "https://firestore.googleapis.com/v1/projects/$PROJECT_ID/databases/(default)/documents/$CONFIG_COLLECTION/$UPDATE_DOCUMENT?key=$API_KEY"
            val request = okhttp3.Request.Builder().url(url).build()
            okhttp3.OkHttpClient().newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string() ?: return null
                val json = org.json.JSONObject(body)
                val fields = json.optJSONObject("fields") ?: return null
                val latestVersion = fields.optJSONObject("latest_version")?.optString("integerValue")?.toIntOrNull() ?: 0
                val updateUrl = fields.optJSONObject("update_url")?.optString("stringValue") ?: "https://wavemuzix.tervixa.in/"
                if (latestVersion > currentVersion) UpdateInfo(latestVersion, updateUrl) else null
            }
        } catch (e: Throwable) {
            android.util.Log.w("UpdateManager", "REST fetch failed: ${e.message}")
            null
        }
    }

    data class UpdateInfo(
        val version: Int,
        val url: String
    )
}

@Composable
fun UpdateDialog(updateInfo: UpdateManager.UpdateInfo, isLiquidGlass: Boolean, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var dontShowAgain by remember { mutableStateOf(false) }
    val settingsManager = remember { SettingsManager(context) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.then(
            if (isLiquidGlass) {

                Modifier.glassContainer(shape = RoundedCornerShape(28.dp))
            } else Modifier
        ),
        title = { Text("Update Available", color = androidx.compose.ui.graphics.Color.White) },
        text = {
            Column {
                Text("A new version of WaveMuzix is available. Would you like to update now?", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Checkbox(
                        checked = dontShowAgain,
                        onCheckedChange = { dontShowAgain = it },
                        colors = CheckboxDefaults.colors(
                            uncheckedColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.4f)
                        )
                    )
                    Text("Don't show again", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f))
                }
            }
        },
        containerColor = if (isLiquidGlass) androidx.compose.ui.graphics.Color.Transparent else com.tervixa.wavemuzix.ui.theme.SoftBlack,
        confirmButton = {
            TextButton(onClick = {
                val parsed = Uri.parse(updateInfo.url.trim())
                if (parsed.scheme.equals("https", ignoreCase = true) && !parsed.host.isNullOrBlank()) {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, parsed)) }
                }
                onDismiss()
            }) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = {
                if (dontShowAgain) {
                    settingsManager.lastIgnoredVersion = updateInfo.version
                }
                onDismiss()
            }) {
                Text("Cancel", color = androidx.compose.ui.graphics.Color.White)
            }
        }
    )
}
