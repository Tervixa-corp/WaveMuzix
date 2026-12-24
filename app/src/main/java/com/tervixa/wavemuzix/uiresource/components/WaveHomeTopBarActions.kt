package com.tervixa.wavemuzix.uiresource.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

/**
 * Leading circular account / brand avatar button on the HomeScreen sticky header.
 * Opens a clean WaveMuzix dropdown menu wired to WaveMuzix's real screens:
 * Account / Sign In, Notifications, Listening Recap (Analytics), Radio Builder, and Settings.
 */
@Composable
fun WaveHomeAccountButton(
    isLoggedIn: Boolean,
    userName: String?,
    userAvatarUrl: String?,
    unreadNotificationsCount: Int,
    onManageAccountClick: () -> Unit,
    onLoginClick: () -> Unit,
    onNotifyClick: () -> Unit,
    onAnalyticsClick: () -> Unit,
    onRadioBuilderClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val isDark = LocalIsDarkTheme.current
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Late night vibes"
        }
    }

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (isDark) Color(0xFF1F222A) else Color(0xFFE9ECF2))
                .border(
                    width = 1.dp,
                    color = if (isDark) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.12f),
                    shape = CircleShape,
                )
                .waveBouncyClick(pressedScale = 0.90f, onClick = { expanded = true }),
            contentAlignment = Alignment.Center,
        ) {
            if (!userAvatarUrl.isNullOrBlank()) {
                WaveUserAvatar(
                    url = userAvatarUrl,
                    name = userName ?: "WaveMuzix Account",
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Image(
                    painter = rememberWaveHolderPainter(isDark = isDark),
                    contentDescription = "WaveMuzix",
                    modifier = Modifier.size(22.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        }

        if (unreadNotificationsCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = userName?.takeIf { it.isNotBlank() } ?: "WaveMuzix Listener",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            if (isLoggedIn) {
                DropdownMenuItem(
                    text = { Text("Manage Account") },
                    leadingIcon = { Icon(Icons.Rounded.ManageAccounts, contentDescription = null) },
                    onClick = {
                        expanded = false
                        onManageAccountClick()
                    },
                )
            } else {
                DropdownMenuItem(
                    text = { Text("Sign in to WaveMuzix") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null) },
                    onClick = {
                        expanded = false
                        onLoginClick()
                    },
                )
            }
            DropdownMenuItem(
                text = {
                    Text(
                        if (unreadNotificationsCount > 0) {
                            "Notifications ($unreadNotificationsCount)"
                        } else {
                            "Notifications"
                        }
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Notifications, contentDescription = null) },
                onClick = {
                    expanded = false
                    onNotifyClick()
                },
            )
            DropdownMenuItem(
                text = { Text("Listening Recap") },
                leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                onClick = {
                    expanded = false
                    onAnalyticsClick()
                },
            )
            DropdownMenuItem(
                text = { Text("Radio Builder") },
                leadingIcon = { Icon(Icons.Rounded.Radio, contentDescription = null) },
                onClick = {
                    expanded = false
                    onRadioBuilderClick()
                },
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            DropdownMenuItem(
                text = { Text("Settings") },
                leadingIcon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                onClick = {
                    expanded = false
                    onSettingsClick()
                },
            )
        }
    }
}

/**
 * Trailing 38dp circular Create (+) / Quick Actions pill button on the HomeScreen sticky header.
 */
@Composable
fun WaveHomeCreateButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f))
            .border(
                width = 0.8.dp,
                color = if (isDark) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.12f),
                shape = CircleShape,
            )
            .waveBouncyClick(pressedScale = 0.90f, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = "Create or Quick Actions",
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(20.dp),
        )
    }
}

/**
 * Modal sheet opened from the header Create pill: Create Playlist, Radio Builder, Analytics, Settings.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaveCreateSheet(
    onDismiss: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onRadioBuilderClick: () -> Unit,
    onAnalyticsClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "Create & Explore",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 6.dp),
            )
            WaveCreateSheetRow(
                icon = Icons.Rounded.PlaylistAdd,
                title = "New Playlist",
                subtitle = "Create a local WaveMuzix playlist",
                onClick = { showCreatePlaylistDialog = true },
            )
            WaveCreateSheetRow(
                icon = Icons.Rounded.Radio,
                title = "Radio Builder",
                subtitle = "Mix artists and moods into a custom radio",
                onClick = {
                    onDismiss()
                    onRadioBuilderClick()
                },
            )
            WaveCreateSheetRow(
                icon = Icons.Rounded.AutoAwesome,
                title = "WaveMuzix Recap",
                subtitle = "View your listening stats & top tracks",
                onClick = {
                    onDismiss()
                    onAnalyticsClick()
                },
            )
            WaveCreateSheetRow(
                icon = Icons.Rounded.Settings,
                title = "Settings",
                subtitle = "Audio engine, themes & Liquid Glass",
                onClick = {
                    onDismiss()
                    onSettingsClick()
                },
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showCreatePlaylistDialog) {
        var playlistName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            title = { Text("New Playlist") },
            text = {
                OutlinedTextField(
                    value = playlistName,
                    onValueChange = { playlistName = it },
                    label = { Text("Playlist name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = playlistName.isNotBlank(),
                    onClick = {
                        val trimmed = playlistName.trim()
                        showCreatePlaylistDialog = false
                        onDismiss()
                        if (trimmed.isNotEmpty()) onCreatePlaylist(trimmed)
                    },
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun WaveCreateSheetRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .waveBouncyClick(pressedScale = 0.98f, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
