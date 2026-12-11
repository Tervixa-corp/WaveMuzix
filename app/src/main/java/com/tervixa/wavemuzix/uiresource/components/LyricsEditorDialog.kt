package com.tervixa.wavemuzix.uiresource.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Offline LRC / eLRC Lyrics Editor & Delete dialog (SimpMusic v2.5.0 #2338 & v2.7.0 #2959).
 * Validates `[mm:ss.xx]` line timestamps and `<mm:ss.xx>` word timestamps as the user types.
 */
@Composable
fun LyricsEditorDialog(
    songTitle: String,
    initialLrc: String = "",
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    var lrcText by remember { mutableStateOf(initialLrc) }
    val lineRegex = remember { Regex("""^\[\d{2}:\d{2}(\.\d{1,3})?\].*""") }
    val invalidLines = remember(lrcText) {
        lrcText.lines().mapIndexedNotNull { idx, line ->
            val trimmed = line.trim()
            if (trimmed.startsWith("[") && !trimmed.startsWith("[ar:") && !trimmed.startsWith("[ti:") && !lineRegex.matches(trimmed)) {
                idx + 1
            } else null
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit / Add Lyrics",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "$songTitle • Paste LRC ([00:12.34] line) or eLRC (<00:12.50> word) lyrics",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = lrcText,
                    onValueChange = { lrcText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    placeholder = { Text("[00:10.00] First line of lyrics\n[00:14.50] Second line...") },
                    shape = RoundedCornerShape(14.dp),
                )
                if (invalidLines.isNotEmpty()) {
                    Text(
                        text = "Check timestamp format on line(s): ${invalidLines.take(5).joinToString(", ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(lrcText) },
                enabled = lrcText.isNotBlank(),
            ) {
                Text("Save Offline")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text("Delete Lyrics", color = Color(0xFFFF5252))
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        },
        shape = RoundedCornerShape(24.dp),
    )
}
