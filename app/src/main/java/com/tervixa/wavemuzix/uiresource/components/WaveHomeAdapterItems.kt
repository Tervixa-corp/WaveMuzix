package com.tervixa.wavemuzix.uiresource.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tervixa.wavemuzix.model.Song
import com.tervixa.wavemuzix.repository.HomeShelf

/**
 * 4-row horizontal snap grid for "Quick picks" (WaveMuzix QuickPicks layout:
 * 44dp artwork, 56dp row height, active playing equalizer overlay, long-click + overflow menu).
 */
@Composable
fun WaveQuickPicksSection(
    title: String,
    subtitle: String?,
    songs: List<Song>,
    currentSongId: String?,
    isPlaying: Boolean,
    onSongClick: (Song, List<Song>) -> Unit,
    onSongMoreClick: (Song) -> Unit,
    onPlayAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (songs.isEmpty()) return
    val gridState = rememberLazyGridState()
    val snapFling = rememberSnapFlingBehavior(lazyGridState = gridState)
    val rowCount = songs.size.coerceIn(1, 4)
    val gridHeight = (WaveHomeTokens.QuickPickRowHeight * rowCount) + (6.dp * (rowCount - 1).coerceAtLeast(0))

    Column(modifier = modifier.fillMaxWidth()) {
        WaveHomeSectionHeader(
            title = title,
            subtitle = subtitle,
            actionLabel = "Play all",
            onActionClick = onPlayAllClick,
        )
        Spacer(modifier = Modifier.height(6.dp))
        LazyHorizontalGrid(
            rows = GridCells.Fixed(rowCount),
            state = gridState,
            flingBehavior = snapFling,
            modifier = Modifier
                .fillMaxWidth()
                .height(gridHeight),
            contentPadding = PaddingValues(horizontal = WaveHomeTokens.HorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            itemsIndexed(
                items = songs,
                key = { idx, song -> "qp_${song.videoId.ifBlank { song.id }}_$idx" },
            ) { index, song ->
                val isActive = currentSongId != null &&
                    (song.videoId == currentSongId || song.id == currentSongId)
                WaveQuickPicksRowItem(
                    song = song,
                    isActive = isActive,
                    isPlaying = isPlaying,
                    onClick = { onSongClick(song, songs) },
                    onMoreClick = { onSongMoreClick(song) },
                    modifier = Modifier
                        .width(WaveHomeTokens.QuickPickColumnWidth)
                        .waveCardEntrance(index),
                )
            }
        }
    }
}

@Composable
fun WaveQuickPicksRowItem(
    song: Song,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val activeBg = if (isActive) {
        MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.16f else 0.10f)
    } else {
        Color.Transparent
    }

    Row(
        modifier = modifier
            .height(WaveHomeTokens.QuickPickRowHeight)
            .clip(RoundedCornerShape(10.dp))
            .background(activeBg)
            .waveBouncyClick(
                pressedScale = 0.97f,
                onLongClick = onMoreClick,
                onClick = onClick,
            )
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(WaveHomeTokens.QuickPickThumbSize)
                .clip(RoundedCornerShape(8.dp)),
        ) {
            WaveArtworkImage(
                url = song.thumbnailUrl,
                videoId = song.videoId,
                isVideo = song.isVideo,
                contentDescription = song.title,
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(8.dp),
                contentScale = ContentScale.Crop,
            )
            if (isActive) {
                WaveActivePlayingOverlay(
                    isPlaying = isPlaying,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 14.sp,
                ),
                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = song.displayArtists.ifBlank { song.artist },
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(
            onClick = onMoreClick,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "Song options",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Dynamic horizontal HomeShelf carousel rendering Songs, 16:9 Videos, Albums, Playlists, and Artists
 * in WaveMuzix's exact 160dp square / 16:9 video / circular artist card geometry.
 */
@Composable
fun WaveHomeShelfSection(
    shelf: HomeShelf,
    currentSongId: String?,
    isPlaying: Boolean,
    onSongClick: (Song, List<Song>) -> Unit,
    onSongMoreClick: (Song) -> Unit,
    onPlaylistClick: (String) -> Unit,
    onArtistClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (shelf.items.isEmpty()) return
    val rowState = rememberLazyListState()
    val snapFling = rememberSnapFlingBehavior(lazyListState = rowState)
    val shelfSongs = shelf.items.filterIsInstance<Song>()
    val isVideoShelf = shelf.type.equals("videos", ignoreCase = true) ||
        shelf.title.contains("video", ignoreCase = true)

    Column(modifier = modifier.fillMaxWidth()) {
        WaveHomeSectionHeader(
            title = shelf.title,
            actionLabel = if (shelfSongs.size >= 2) "Play all" else null,
            onActionClick = if (shelfSongs.size >= 2) {
                { onSongClick(shelfSongs.first(), shelfSongs) }
            } else null,
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            state = rowState,
            flingBehavior = snapFling,
            contentPadding = PaddingValues(horizontal = WaveHomeTokens.HorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            itemsIndexed(
                items = shelf.items,
                key = { idx, item ->
                    when (item) {
                        is Song -> "${shelf.title}_song_${item.videoId.ifBlank { item.id }}_$idx"
                        is Map<*, *> -> "${shelf.title}_map_${item["browseId"] ?: item["id"] ?: item["title"]}_$idx"
                        else -> "${shelf.title}_item_$idx"
                    }
                },
            ) { index, item ->
                when (item) {
                    is Song -> {
                        val isActive = currentSongId != null &&
                            (item.videoId == currentSongId || item.id == currentSongId)
                        WaveHomeSongCard(
                            song = item,
                            isVideo = isVideoShelf || item.isVideo,
                            isActive = isActive,
                            isPlaying = isPlaying,
                            onClick = { onSongClick(item, shelfSongs.ifEmpty { listOf(item) }) },
                            onMoreClick = { onSongMoreClick(item) },
                            modifier = Modifier.waveCardEntrance(index),
                        )
                    }
                    is Map<*, *> -> {
                        val title = item["title"]?.toString().orEmpty()
                        val subtitle = item["subtitle"]?.toString()
                            ?: item["artist"]?.toString()
                            ?: item["description"]?.toString()
                            ?: ""
                        val thumb = item["thumbnailUrl"]?.toString()
                            ?: item["thumbnail"]?.toString()
                            ?: ""
                        val browseId = item["browseId"]?.toString()
                            ?: item["id"]?.toString()
                            ?: ""
                        val itemType = item["type"]?.toString().orEmpty()
                        val isArtist = itemType.equals("artist", ignoreCase = true) ||
                            browseId.startsWith("UC") ||
                            shelf.type.equals("artists", ignoreCase = true)

                        if (isArtist) {
                            WaveHomeArtistCard(
                                name = title,
                                subtitle = subtitle.ifBlank { "Artist" },
                                thumbnailUrl = thumb,
                                onClick = {
                                    if (browseId.isNotBlank()) onArtistClick(browseId)
                                    else if (title.isNotBlank()) onArtistClick("search:$title")
                                },
                                modifier = Modifier.waveCardEntrance(index),
                            )
                        } else {
                            WaveHomePlaylistCard(
                                title = title,
                                subtitle = subtitle,
                                thumbnailUrl = thumb,
                                onClick = { if (browseId.isNotBlank()) onPlaylistClick(browseId) },
                                modifier = Modifier.waveCardEntrance(index),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 160dp square Song card or 16:9 Music Video card with hover zoom, floating play button,
 * bouncy press, long-click + `⋮` overflow menu, and live playing equalizer.
 */
@Composable
fun WaveHomeSongCard(
    song: Song,
    isVideo: Boolean,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (isHovered, hoverModifier) = rememberWaveCardHover()
    val cardWidth = if (isVideo) WaveHomeTokens.VideoCardWidth else WaveHomeTokens.SquareCardSize
    val artHeight = if (isVideo) WaveHomeTokens.VideoCardHeight else WaveHomeTokens.SquareCardSize
    val shape = RoundedCornerShape(WaveHomeTokens.CardCornerRadius)

    Column(
        modifier = modifier
            .width(cardWidth)
            .then(hoverModifier)
            .waveBouncyClick(
                pressedScale = 0.96f,
                onLongClick = onMoreClick,
                onClick = onClick,
            ),
    ) {
        Box(
            modifier = Modifier
                .width(cardWidth)
                .height(artHeight)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            WaveArtworkImage(
                url = song.thumbnailUrl,
                videoId = song.videoId,
                isVideo = isVideo,
                contentDescription = song.title,
                modifier = Modifier
                    .fillMaxSize()
                    .waveHoverZoom(isHovered),
                shape = shape,
                contentScale = ContentScale.Crop,
            )

            if (isActive) {
                WaveActivePlayingOverlay(
                    isPlaying = isPlaying,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Overflow menu trigger pinned top-end on video cards for quick access
            if (isVideo) {
                IconButton(
                    onClick = onMoreClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f)),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Options",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            WaveHoverPlayButton(
                visible = isHovered && !isActive,
                onClick = onClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                    ),
                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = song.displayArtists.ifBlank { song.artist },
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!isVideo) {
                IconButton(
                    onClick = onMoreClick,
                    modifier = Modifier.size(28.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Song options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

/**
 * 160dp Album / Playlist square card with hover zoom & floating play indicator.
 */
@Composable
fun WaveHomePlaylistCard(
    title: String,
    subtitle: String,
    thumbnailUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (isHovered, hoverModifier) = rememberWaveCardHover()
    val shape = RoundedCornerShape(WaveHomeTokens.CardCornerRadius)

    Column(
        modifier = modifier
            .width(WaveHomeTokens.SquareCardSize)
            .then(hoverModifier)
            .waveBouncyClick(pressedScale = 0.96f, onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(WaveHomeTokens.SquareCardSize)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            if (thumbnailUrl.isNotBlank()) {
                WaveArtworkImage(
                    url = thumbnailUrl,
                    contentDescription = title,
                    modifier = Modifier
                        .fillMaxSize()
                        .waveHoverZoom(isHovered),
                    shape = shape,
                    contentScale = ContentScale.Crop,
                )
            } else {
                WaveLogoPlaceholderBox(
                    modifier = Modifier.fillMaxSize(),
                    shape = shape,
                )
            }

            WaveHoverPlayButton(
                visible = isHovered,
                onClick = onClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 18.sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Circular 148dp Artist card matching WaveMuzix's Artist HomeItem.
 */
@Composable
fun WaveHomeArtistCard(
    name: String,
    subtitle: String,
    thumbnailUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (isHovered, hoverModifier) = rememberWaveCardHover()
    val isDark = LocalIsDarkTheme.current

    Column(
        modifier = modifier
            .width(148.dp)
            .then(hoverModifier)
            .waveBouncyClick(pressedScale = 0.95f, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(144.dp)
                .clip(CircleShape)
                .border(
                    width = 1.dp,
                    color = if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f),
                    shape = CircleShape,
                ),
        ) {
            if (thumbnailUrl.isNotBlank()) {
                WaveArtworkImage(
                    url = thumbnailUrl,
                    contentDescription = name,
                    modifier = Modifier
                        .fillMaxSize()
                        .waveHoverZoom(isHovered),
                    shape = CircleShape,
                    contentScale = ContentScale.Crop,
                )
            } else {
                WaveLogoPlaceholderBox(
                    modifier = Modifier.fillMaxSize(),
                    shape = CircleShape,
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}
