package com.tervixa.wavemuzix.shared.ui.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tervixa.wavemuzix.shared.model.Song
import com.tervixa.wavemuzix.shared.ui.theme.LocalWaveIsDark
import com.tervixa.wavemuzix.shared.ui.theme.WavePillShape
import com.tervixa.wavemuzix.shared.ui.theme.modernPressScale
import com.tervixa.wavemuzix.shared.ui.theme.waveCardSurface

enum class WaveDestination(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Home", Icons.Rounded.Home),
    SEARCH("search", "Search", Icons.Rounded.Search),
    LIBRARY("library", "Library", Icons.Rounded.LibraryMusic),
    SETTINGS("settings", "Settings", Icons.Rounded.Settings)
}

/**
 * Adaptive multiplatform navigation shell:
 * - Compact (< 600.dp: Android/iOS phones): Floating pill BottomNavBar + MiniPlayerPill
 * - Medium/Expanded (>= 600.dp: tablets, foldables, macOS, Windows, Linux): Floating WaveNavigationRail + docked bottom MiniPlayerPill
 */
@Composable
fun AdaptiveNavigationScaffold(
    currentDestination: WaveDestination,
    onSelectDestination: (WaveDestination) -> Unit,
    activeSong: Song?,
    isPlaying: Boolean,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onOpenPlayer: () -> Unit,
    content: @Composable (isExpandedWidth: Boolean) -> Unit
) {
    val isDark = LocalWaveIsDark.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val isExpandedPlayerWidth = maxWidth >= 840.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                WaveNavigationRail(
                    currentDestination = currentDestination,
                    onSelectDestination = onSelectDestination,
                    isDark = isDark
                )
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    content(isExpandedPlayerWidth)
                    if (activeSong != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 24.dp, vertical = 16.dp)
                                .fillMaxWidth(0.72f)
                        ) {
                            MiniPlayerPill(
                                song = activeSong,
                                isPlaying = isPlaying,
                                isDark = isDark,
                                onTogglePlayPause = onTogglePlayPause,
                                onSkipNext = onSkipNext,
                                onOpenPlayer = onOpenPlayer
                            )
                        }
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                content(false)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (activeSong != null) {
                        MiniPlayerPill(
                            song = activeSong,
                            isPlaying = isPlaying,
                            isDark = isDark,
                            onTogglePlayPause = onTogglePlayPause,
                            onSkipNext = onSkipNext,
                            onOpenPlayer = onOpenPlayer
                        )
                    }
                    FloatingPillBottomBar(
                        currentDestination = currentDestination,
                        onSelectDestination = onSelectDestination,
                        isDark = isDark
                    )
                }
            }
        }
    }
}

@Composable
private fun WaveNavigationRail(
    currentDestination: WaveDestination,
    onSelectDestination: (WaveDestination) -> Unit,
    isDark: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(start = 16.dp, top = 20.dp, bottom = 20.dp, end = 8.dp)
            .width(84.dp)
            .waveCardSurface(
                shape = RoundedCornerShape(28.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                isDark = isDark,
                lightElevation = 8.dp
            )
            .padding(vertical = 18.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        WaveDestination.entries.forEach { dest ->
            val selected = dest == currentDestination
            val interactionSource = remember { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .modernPressScale(interactionSource)
                    .waveCardSurface(
                        shape = RoundedCornerShape(20.dp),
                        containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.surfaceContainer,
                        isDark = isDark,
                        lightElevation = 0.dp
                    )
                    .clickable(interactionSource = interactionSource, indication = null) {
                        onSelectDestination(dest)
                    }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = dest.icon,
                    contentDescription = dest.label,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = dest.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun FloatingPillBottomBar(
    currentDestination: WaveDestination,
    onSelectDestination: (WaveDestination) -> Unit,
    isDark: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .waveCardSurface(
                shape = WavePillShape,
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                isDark = isDark,
                lightElevation = 10.dp
            )
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        WaveDestination.entries.forEach { dest ->
            val selected = dest == currentDestination
            val interactionSource = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .modernPressScale(interactionSource)
                    .waveCardSurface(
                        shape = CircleShape,
                        containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.surfaceContainer,
                        isDark = isDark,
                        lightElevation = 0.dp
                    )
                    .clickable(interactionSource = interactionSource, indication = null) {
                        onSelectDestination(dest)
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = dest.icon,
                    contentDescription = dest.label,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                if (selected) {
                    Text(
                        text = dest.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun MiniPlayerPill(
    song: Song,
    isPlaying: Boolean,
    isDark: Boolean,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onOpenPlayer: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .modernPressScale(interactionSource, pressedScale = 0.985f)
            .waveCardSurface(
                shape = WavePillShape,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                isDark = isDark,
                lightElevation = 8.dp
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onOpenPlayer)
            .padding(start = 18.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.artist,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onTogglePlayPause) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = onSkipNext) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next track",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
