package com.tervixa.wavemuzix.uiresource.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.tervixa.wavemuzix.data.CookieManager
import com.tervixa.wavemuzix.data.DownloadManager
import com.tervixa.wavemuzix.data.MusicPlayer
import com.tervixa.wavemuzix.data.SettingsManager
import com.tervixa.wavemuzix.model.Song
import com.tervixa.wavemuzix.model.parseArtists
import kotlinx.coroutines.launch
import kotlin.math.abs

private data class SwipeVisual(
    val icon: ImageVector,
    val tint: Color,
    val bg: Color,
)

private fun swipeVisualFor(action: String, isFavorite: Boolean, isDownloaded: Boolean): SwipeVisual =
    when (action) {
        "Like" -> SwipeVisual(
            icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            tint = Color.White,
            bg = Color(0xFFFF2D55),
        )
        "Play Next" -> SwipeVisual(
            icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
            tint = Color.White,
            bg = Color(0xFF0A84FF),
        )
        "Add to Queue" -> SwipeVisual(
            icon = Icons.AutoMirrored.Rounded.QueueMusic,
            tint = Color.White,
            bg = Color(0xFF5E5CE6),
        )
        "Add to Playlist" -> SwipeVisual(
            icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
            tint = Color.White,
            bg = Color(0xFF30D158),
        )
        "Download" -> SwipeVisual(
            icon = if (isDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.DownloadForOffline,
            tint = Color.White,
            bg = Color(0xFF32ADE6),
        )
        "Start Radio" -> SwipeVisual(
            icon = Icons.Rounded.Radio,
            tint = Color.White,
            bg = Color(0xFFFF9F0A),
        )
        "Share" -> SwipeVisual(
            icon = Icons.Rounded.Share,
            tint = Color.White,
            bg = Color(0xFF64D2FF),
        )
        "View Artist" -> SwipeVisual(
            icon = Icons.Rounded.Person,
            tint = Color.White,
            bg = Color(0xFFBF5AF2),
        )
        else -> SwipeVisual(
            icon = Icons.Rounded.Block,
            tint = Color.Transparent,
            bg = Color.Transparent,
        )
    }

fun executeSongSwipeAction(
    action: String,
    context: Context,
    song: Song,
    onAddToPlaylist: ((Song) -> Unit)? = null,
    onViewArtist: ((String) -> Unit)? = null,
    onToggleFavorite: (() -> Unit)? = null,
    onDownload: (() -> Unit)? = null,
    onStartRadio: ((Song) -> Unit)? = null,
    onShare: ((Song) -> Unit)? = null,
) {
    when (action) {
        "Like" -> onToggleFavorite?.invoke() ?: MusicPlayer.toggleFavorite(context, song)
        "Play Next" -> MusicPlayer.playNext(song)
        "Add to Queue" -> MusicPlayer.addToQueue(song)
        "Add to Playlist" -> onAddToPlaylist?.invoke(song)
        "Download" -> onDownload?.invoke() ?: DownloadManager.downloadSong(
            context = context,
            song = song,
            repository = MusicPlayer.unifiedRepository,
            cookies = CookieManager(context).getCookies(),
        )
        "Start Radio" -> onStartRadio?.invoke(song) ?: MusicPlayer.playSong(
            context = context,
            song = song,
            cookies = CookieManager(context).getCookies(),
        )
        "Share" -> if (onShare != null) {
            onShare(song)
        } else {
            val sendIntent = Intent().apply {
                this.action = Intent.ACTION_SEND
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Listen to ${song.title} by ${song.artist} on WaveMuzix: https://www.youtube.com/watch?v=${song.videoId}",
                )
                type = "text/plain"
            }
            context.startActivity(Intent.createChooser(sendIntent, null))
        }
        "View Artist" -> {
            val first = song.parseArtists().firstOrNull()
            val targetId = first?.id?.takeIf { it.isNotBlank() }
                ?: song.artistId?.takeIf { it.isNotBlank() }
                ?: "search:${first?.name ?: song.artist}"
            onViewArtist?.invoke(targetId)
        }
        "None" -> Unit
    }
}

@Composable
fun SwipeableSongRow(
    song: Song,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isFavorite: Boolean = false,
    isDownloaded: Boolean = false,
    onActionTriggered: (action: String, song: Song) -> Unit,
    content: @Composable () -> Unit,
) {
    val rightAction = SettingsManager.reactiveSwipeRightAction
    val leftAction = SettingsManager.reactiveSwipeLeftAction
    val rightEnabled = enabled && rightAction != "None"
    val leftEnabled = enabled && leftAction != "None"

    if (!rightEnabled && !leftEnabled) {
        Box(modifier = modifier) { content() }
        return
    }

    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val thresholdPx = remember(density) { with(density) { 68.dp.toPx() } }
    val maxDragPx = remember(density) { with(density) { 96.dp.toPx() } }

    val offsetX = remember { Animatable(0f) }
    var crossedThreshold by remember { mutableStateOf(false) }

    val draggableState = rememberDraggableState { delta ->
        val raw = offsetX.value + delta
        val minBound = if (leftEnabled) -maxDragPx else 0f
        val maxBound = if (rightEnabled) maxDragPx else 0f
        val clamped = raw.coerceIn(minBound, maxBound)
        val nowCrossed = abs(clamped) >= thresholdPx
        if (nowCrossed && !crossedThreshold) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        crossedThreshold = nowCrossed
        scope.launch { offsetX.snapTo(clamped) }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp)),
    ) {
        val currentOffset = offsetX.value
        if (currentOffset != 0f) {
            val isRightSwipe = currentOffset > 0f
            val activeAction = if (isRightSwipe) rightAction else leftAction
            val visual = swipeVisualFor(activeAction, isFavorite, isDownloaded)
            val progress = (abs(currentOffset) / thresholdPx).coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(visual.bg.copy(alpha = 0.28f + 0.72f * progress))
                    .padding(horizontal = 20.dp),
                contentAlignment = if (isRightSwipe) Alignment.CenterStart else Alignment.CenterEnd,
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = activeAction,
                    tint = visual.tint,
                    modifier = Modifier
                        .size(22.dp)
                        .graphicsLayer {
                            val s = 0.75f + 0.35f * progress
                            scaleX = s
                            scaleY = s
                            alpha = progress
                        },
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = offsetX.value }
                .draggable(
                    state = draggableState,
                    orientation = Orientation.Horizontal,
                    enabled = rightEnabled || leftEnabled,
                    onDragStarted = { crossedThreshold = false },
                    onDragStopped = {
                        val finalOffset = offsetX.value
                        crossedThreshold = false
                        val triggeredAction = when {
                            rightEnabled && finalOffset >= thresholdPx -> rightAction
                            leftEnabled && finalOffset <= -thresholdPx -> leftAction
                            else -> null
                        }
                        scope.launch {
                            offsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                            )
                        }
                        if (triggeredAction != null) {
                            onActionTriggered(triggeredAction, song)
                        }
                    },
                ),
        ) {
            content()
        }
    }
}
