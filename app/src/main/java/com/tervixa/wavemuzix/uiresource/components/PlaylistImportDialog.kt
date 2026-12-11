package com.tervixa.wavemuzix.uiresource.components

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tervixa.wavemuzix.repository.PlaylistImportRepository
import com.tervixa.wavemuzix.repository.PlaylistRepository
import kotlinx.coroutines.launch

/**
 * Dialog for importing public Spotify or Apple Music playlists by URL (SimpMusic d71f306 parity).
 */
@Composable
fun PlaylistImportDialog(
    playlistRepository: PlaylistRepository,
    onDismiss: () -> Unit,
    onImported: (playlistId: Long, count: Int) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val importRepo = remember { PlaylistImportRepository() }

    var urlInput by remember { mutableStateOf("") }
    var isImporting by remember { mutableStateOf(false) }
    var progressText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isImporting) onDismiss() },
        title = { Text("Import Playlist", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Paste a public Spotify or Apple Music playlist link to match and import its tracks into WaveMuzix.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("https://open.spotify.com/playlist/...") },
                    singleLine = true,
                    enabled = !isImporting,
                    shape = RoundedCornerShape(14.dp),
                )
                if (isImporting) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    if (progressText.isNotBlank()) {
                        Text(
                            text = progressText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = urlInput.isNotBlank() && !isImporting,
                onClick = {
                    isImporting = true
                    progressText = "Fetching playlist metadata..."
                    scope.launch {
                        val result = importRepo.importFromUrl(urlInput) { matched, total ->
                            progressText = "Matching tracks ($matched / $total)..."
                        }
                        if (result != null && result.matchedSongs.isNotEmpty()) {
                            val newId = playlistRepository.createPlaylist(result.playlistName)
                            result.matchedSongs.forEach { song ->
                                playlistRepository.addSongToPlaylist(newId, song)
                            }
                            Toast.makeText(
                                context,
                                "Imported ${result.matchedSongs.size} tracks from ${result.sourcePlatform}",
                                Toast.LENGTH_LONG
                            ).show()
                            isImporting = false
                            onImported(newId, result.matchedSongs.size)
                            onDismiss()
                        } else {
                            isImporting = false
                            progressText = ""
                            Toast.makeText(
                                context,
                                "Could not read playlist. Ensure the link is a public Spotify or Apple Music playlist.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            ) {
                Text(if (isImporting) "Importing..." else "Import")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isImporting) {
                Text("Cancel")
            }
        },
        shape = RoundedCornerShape(24.dp),
    )
}
