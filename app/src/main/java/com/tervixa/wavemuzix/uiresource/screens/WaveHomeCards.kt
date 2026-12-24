package com.tervixa.wavemuzix.uiresource.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tervixa.wavemuzix.model.Song
import com.tervixa.wavemuzix.uiresource.components.WaveArtworkImage
import com.tervixa.wavemuzix.uiresource.components.WaveIcons
import com.tervixa.wavemuzix.utils.HorizontalCarouselNestedScrollConnection
import com.tervixa.wavemuzix.utils.rememberSnapRowFlingBehavior

@Composable
fun PlaylistCard(
    playlist: Map<String, String>,
    modifier: Modifier = Modifier,
    isLiquidGlass: Boolean = true,
    onClick: () -> Unit
) {
    val thumbSize = 160.dp
    Column(
        modifier = modifier
            .width(thumbSize + 12.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        Box {
            WaveArtworkImage(
                url = playlist["thumbnail"],
                contentDescription = playlist["title"],
                isVideo = false,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(thumbSize)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = playlist["title"] ?: "",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (com.tervixa.wavemuzix.data.SettingsManager.reactiveScrollLongText) Modifier.basicMarquee(
                    iterations = Int.MAX_VALUE,
                    animationMode = MarqueeAnimationMode.Immediately,
                    initialDelayMillis = 1200,
                ) else Modifier)
                .focusable()
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = playlist["author"]?.takeIf { it.isNotBlank() }
                ?: if (playlist["type"] == "album") "Album" else "Playlist",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (com.tervixa.wavemuzix.data.SettingsManager.reactiveScrollLongText) Modifier.basicMarquee(
                    iterations = Int.MAX_VALUE,
                    animationMode = MarqueeAnimationMode.Immediately,
                    initialDelayMillis = 1200,
                ) else Modifier)
                .focusable()
        )
    }
}

@Composable
fun ArtistCard(
    artist: Map<String, String>,
    modifier: Modifier = Modifier,
    isLiquidGlass: Boolean = true,
    onClick: () -> Unit
) {
    val artistSize = 160.dp
    Column(
        modifier = modifier
            .width(artistSize + 12.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        WaveArtworkImage(
            url = artist["thumbnail"],
            contentDescription = artist["title"],
            isVideo = false,
            shape = CircleShape,
            modifier = Modifier.size(artistSize)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = artist["title"] ?: "",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (com.tervixa.wavemuzix.data.SettingsManager.reactiveScrollLongText) Modifier.basicMarquee(
                    iterations = Int.MAX_VALUE,
                    animationMode = MarqueeAnimationMode.Immediately,
                    initialDelayMillis = 1200,
                ) else Modifier)
                .focusable()
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Artist",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
fun VideoHorizontalRow(
    songs: List<Song>,
    onSongClick: (Song) -> Unit,
    onMoreClick: ((Song) -> Unit)? = null,
    isLiquidGlass: Boolean = true,
    performance: com.tervixa.wavemuzix.data.PerformanceConfig = com.tervixa.wavemuzix.data.LocalPerformanceConfig.current
) {
    val videoRowState = rememberLazyListState()
    LazyRow(
        state = videoRowState,
        modifier = Modifier
            .fillMaxWidth()
            .nestedScroll(HorizontalCarouselNestedScrollConnection),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        flingBehavior = rememberSnapRowFlingBehavior(videoRowState)
    ) {
        itemsIndexed(
            items = songs,
            key = { index, song -> "${song.videoId}_$index" }
        ) { _, song ->
            VideoCard(
                song = song,
                isLiquidGlass = isLiquidGlass,
                onClick = { onSongClick(song) },
                onLongClick = onMoreClick?.let { { it(song) } }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VideoCard(
    song: Song,
    modifier: Modifier = Modifier,
    isLiquidGlass: Boolean = true,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val videoWidth = 284.5.dp
    val videoHeight = 160.dp
    Column(
        modifier = modifier
            .width(videoWidth)
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(6.dp)
    ) {
        Box {
            WaveArtworkImage(
                url = song.thumbnailUrl,
                contentDescription = song.title,
                isVideo = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .width(videoWidth)
                    .height(videoHeight)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .background(
                        Color.Black.copy(alpha = 0.72f),
                        RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = WaveIcons.Video,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    if (!song.durationText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = song.durationText,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = song.title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (com.tervixa.wavemuzix.data.SettingsManager.reactiveScrollLongText) Modifier.basicMarquee(
                    iterations = Int.MAX_VALUE,
                    animationMode = MarqueeAnimationMode.Immediately,
                    initialDelayMillis = 1200,
                ) else Modifier)
                .focusable()
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "${song.displayArtists} • Video",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (com.tervixa.wavemuzix.data.SettingsManager.reactiveScrollLongText) Modifier.basicMarquee(
                    iterations = Int.MAX_VALUE,
                    animationMode = MarqueeAnimationMode.Immediately,
                    initialDelayMillis = 1200,
                ) else Modifier)
                .focusable()
        )
    }
}
