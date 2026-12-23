package com.tervixa.wavemuzix.uiresource.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import com.tervixa.wavemuzix.data.SettingsManager
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tervixa.wavemuzix.data.MusicPlayer
import com.tervixa.wavemuzix.uiresource.components.WaveArtworkImage
import kotlin.math.abs
import kotlin.math.sin
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border

/**
 * SoundCloud-inspired Now Playing style:
 * Full-bleed artwork card, interactive scrolling waveform seekbar,
 * timestamped comment markers overlaid on the waveform, and quick-reaction chips.
 */
@Composable
fun SoundCloudPlayerScreen(
    onBack: () -> Unit,
    onQueueClick: () -> Unit,
) {
    val context = LocalContext.current
    val currentSong = MusicPlayer.currentSong
    val isPlaying = MusicPlayer.isPlaying
    val currentPos = MusicPlayer.currentPosition
    val duration = MusicPlayer.duration.coerceAtLeast(1L)
    val progress = (currentPos.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    var reactionFeed by remember(currentSong?.videoId) {
        mutableStateOf(
            listOf(
                0.18f to "🔥 Clean intro!",
                0.46f to "❤️ Best drop right here",
                0.74f to "🎵 Repeat mode all day",
            )
        )
    }

    val waveformBars = remember(currentSong?.videoId) {
        val seed = (currentSong?.videoId?.hashCode() ?: 42)
        List(72) { i ->
            val v = abs(sin((i + seed) * 0.43) * 0.65 + sin(i * 1.17) * 0.35).toFloat()
            v.coerceIn(0.18f, 1f)
        }
    }

    val activeComment = reactionFeed.minByOrNull { abs(it.first - progress) }
        ?.takeIf { abs(it.first - progress) < 0.09f }
        ?.second

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // Full-bleed artwork card
        WaveArtworkImage(
            url = currentSong?.thumbnailUrl.orEmpty(),
            contentDescription = currentSong?.title,
            modifier = Modifier
                .fillMaxSize()
                .then(if ((SettingsManager.reactiveBlurPlayerBackground && !com.tervixa.wavemuzix.uiresource.components.LocalPerformanceConfig.current.isLowSpec)) Modifier.blur(42.dp) else Modifier),
            contentScale = ContentScale.Crop,
        )

        // Atmospheric top & bottom scrims
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.68f),
                        0.42f to Color.Black.copy(alpha = 0.18f),
                        0.72f to Color.Black.copy(alpha = 0.72f),
                        1f to Color.Black.copy(alpha = 0.96f),
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar with SoundCloud-style title badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)),
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Close", tint = Color.White)
                }
                Column(
                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.Start,
                ) {
                    Text(
                        text = currentSong?.title ?: "Not Playing",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.68f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = currentSong?.displayArtists ?: "",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.56f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }
                IconButton(
                    onClick = onQueueClick,
                    modifier = Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)),
                ) {
                    Icon(Icons.Default.QueueMusic, contentDescription = "Queue", tint = Color.White)
                }
            }

            // Center Play/Pause + Skip controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { MusicPlayer.playPreviousInQueue(context) },
                    modifier = Modifier.size(52.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)),
                ) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.width(24.dp))
                IconButton(
                    onClick = { MusicPlayer.togglePlayPause(context) },
                    modifier = Modifier.size(72.dp).clip(CircleShape).background(Color(0xFFFF5500)),
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp),
                    )
                }
                Spacer(Modifier.width(24.dp))
                IconButton(
                    onClick = { MusicPlayer.playNextInQueue(context, isAuto = false) },
                    modifier = Modifier.size(52.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)),
                ) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(30.dp))
                }
            }

            // Bottom Waveform Seekbar + Timestamped Comment Overlay + Quick Reactions
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (activeComment != null) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.70f),
                        shape = CircleShape,
                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.14f)),
                    ) {
                        Text(
                            text = activeComment,
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }

                // Interactive waveform seekbar
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .pointerInput(duration) {
                            detectTapGestures { offset ->
                                val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                MusicPlayer.seekTo((frac * duration).toLong())
                            }
                        }
                ) {
                    val barCount = waveformBars.size
                    val gap = 3.dp.toPx()
                    val barWidth = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(2f)
                    val baselineY = size.height * 0.68f

                    waveformBars.forEachIndexed { idx, amp ->
                        val frac = idx.toFloat() / barCount.toFloat()
                        val x = idx * (barWidth + gap)
                        val upperH = amp * baselineY
                        val lowerH = amp * (size.height - baselineY) * 0.7f
                        val played = frac <= progress
                        val barColor = if (played) Color(0xFFFF5500) else Color.White.copy(alpha = 0.55f)
                        val reflectionColor = if (played) Color(0xFFFF5500).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.22f)

                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(x, baselineY - upperH),
                            size = Size(barWidth, upperH),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                        )
                        drawRoundRect(
                            color = reflectionColor,
                            topLeft = Offset(x, baselineY + 2f),
                            size = Size(barWidth, lowerH),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                        )
                    }

                    // Draw timestamped comment pins
                    reactionFeed.forEach { (pinFrac, _) ->
                        drawCircle(
                            color = Color.White,
                            radius = 4.dp.toPx(),
                            center = Offset(pinFrac * size.width, baselineY),
                        )
                    }
                }

                // Quick reaction chips bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf("🔥", "❤️", "🎵", "👏", "🤯").forEach { emoji ->
                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = CircleShape,
                            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier.clickable {
                                reactionFeed = reactionFeed + (progress to "$emoji Reacted at ${formatTimeMs(currentPos)}")
                                Toast.makeText(context, "Dropped $emoji on waveform", Toast.LENGTH_SHORT).show()
                            },
                        ) {
                            Text(
                                text = emoji,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%d:%02d".format(min, sec)
}
