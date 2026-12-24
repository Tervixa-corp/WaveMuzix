package com.tervixa.wavemuzix.uiresource.components.charts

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
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ArrowDropUp
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tervixa.wavemuzix.model.Song
import com.tervixa.wavemuzix.repository.HomeChartArtist
import com.tervixa.wavemuzix.repository.HomeChartResponse
import com.tervixa.wavemuzix.repository.HomeChartTrack
import com.tervixa.wavemuzix.repository.WaveChartCountries
import com.tervixa.wavemuzix.uiresource.components.LocalIsDarkTheme
import com.tervixa.wavemuzix.uiresource.components.WaveActivePlayingOverlay
import com.tervixa.wavemuzix.uiresource.components.WaveArtworkImage
import com.tervixa.wavemuzix.uiresource.components.WaveHomeTokens
import com.tervixa.wavemuzix.uiresource.components.WaveLogoPlaceholderBox
import com.tervixa.wavemuzix.uiresource.components.waveBouncyClick

/**
 * WaveMuzix Charts section:
 * - "Charts" header + country selector pill (`RoundedCornerShape(40)`)
 * - Top Songs (3-row horizontal snap grid with rank + rank delta)
 * - Top Music Videos (16:9 horizontal carousel)
 * - Top Artists (3-row ranked horizontal grid)
 */
@Composable
fun WaveMuzixChartSection(
    chartData: HomeChartResponse?,
    selectedCountryCode: String,
    isLoadingCharts: Boolean,
    currentSongId: String?,
    isPlaying: Boolean,
    onCountrySelected: (String) -> Unit,
    onSongClick: (Song, List<Song>) -> Unit,
    onSongMoreClick: (Song) -> Unit,
    onArtistClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tracks = chartData?.topTracks.orEmpty()
    val videos = chartData?.topVideos.orEmpty()
    val artists = chartData?.topArtists.orEmpty()
    if (!isLoadingCharts && tracks.isEmpty() && videos.isEmpty() && artists.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WaveHomeTokens.HorizontalPadding, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Charts",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )
            WaveChartCountryDropdown(
                selectedCode = selectedCountryCode,
                onSelectCountry = onCountrySelected,
            )
        }

        if (tracks.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Top songs",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = WaveHomeTokens.HorizontalPadding),
            )
            Spacer(modifier = Modifier.height(8.dp))
            val trackGridState = rememberLazyGridState()
            val rowCount = tracks.size.coerceIn(1, 3)
            val trackSongs = tracks.map { it.song }
            LazyHorizontalGrid(
                rows = GridCells.Fixed(rowCount),
                state = trackGridState,
                flingBehavior = rememberSnapFlingBehavior(lazyGridState = trackGridState),
                modifier = Modifier
                    .fillMaxWidth()
                    .height((60.dp * rowCount) + (6.dp * (rowCount - 1).coerceAtLeast(0))),
                contentPadding = PaddingValues(horizontal = WaveHomeTokens.HorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(
                    items = tracks,
                    key = { "chart_track_${it.rank}_${it.song.videoId.ifBlank { it.song.id }}" },
                ) { item ->
                    val isActive = currentSongId != null &&
                        (item.song.videoId == currentSongId || item.song.id == currentSongId)
                    WaveTrackChartItem(
                        item = item,
                        isActive = isActive,
                        isPlaying = isPlaying,
                        onClick = { onSongClick(item.song, trackSongs) },
                        onMoreClick = { onSongMoreClick(item.song) },
                        modifier = Modifier.width(305.dp),
                    )
                }
            }
        }

        if (videos.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Top music videos",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = WaveHomeTokens.HorizontalPadding),
            )
            Spacer(modifier = Modifier.height(8.dp))
            val videoSongs = videos.map { it.song }
            LazyRow(
                contentPadding = PaddingValues(horizontal = WaveHomeTokens.HorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(
                    items = videos,
                    key = { "chart_vid_${it.rank}_${it.song.videoId.ifBlank { it.song.id }}" },
                ) { item ->
                    val isActive = currentSongId != null &&
                        (item.song.videoId == currentSongId || item.song.id == currentSongId)
                    WaveVideoChartItem(
                        item = item,
                        isActive = isActive,
                        isPlaying = isPlaying,
                        onClick = { onSongClick(item.song, videoSongs) },
                        onMoreClick = { onSongMoreClick(item.song) },
                    )
                }
            }
        }

        if (artists.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Top artists",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = WaveHomeTokens.HorizontalPadding),
            )
            Spacer(modifier = Modifier.height(8.dp))
            val artistGridState = rememberLazyGridState()
            val artistRows = artists.size.coerceIn(1, 3)
            LazyHorizontalGrid(
                rows = GridCells.Fixed(artistRows),
                state = artistGridState,
                flingBehavior = rememberSnapFlingBehavior(lazyGridState = artistGridState),
                modifier = Modifier
                    .fillMaxWidth()
                    .height((58.dp * artistRows) + (6.dp * (artistRows - 1).coerceAtLeast(0))),
                contentPadding = PaddingValues(horizontal = WaveHomeTokens.HorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(
                    items = artists,
                    key = { "chart_artist_${it.rank}_${it.browseId.ifBlank { it.name }}" },
                ) { artist ->
                    WaveArtistChartItem(
                        artist = artist,
                        onClick = {
                            if (artist.browseId.isNotBlank()) onArtistClick(artist.browseId)
                            else onArtistClick("search:${artist.name}")
                        },
                        modifier = Modifier.width(260.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun WaveChartCountryDropdown(
    selectedCode: String,
    onSelectCountry: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val isDark = LocalIsDarkTheme.current
    val shape = RoundedCornerShape(40)
    val bgColor = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.06f)
    val borderColor = if (isDark) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.14f)

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .clip(shape)
                .background(bgColor)
                .border(1.dp, borderColor, shape)
                .waveBouncyClick(pressedScale = 0.94f, onClick = { expanded = true })
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Public,
                contentDescription = "Region",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = WaveChartCountries.labelFor(selectedCode),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Select country",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            WaveChartCountries.options.forEach { option ->
                val isSelected = option.code.equals(selectedCode, ignoreCase = true)
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.label,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelectCountry(option.code)
                    },
                )
            }
        }
    }
}

@Composable
fun WaveTrackChartItem(
    item: HomeChartTrack,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(10.dp))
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
                .size(46.dp)
                .clip(RoundedCornerShape(8.dp)),
        ) {
            WaveArtworkImage(
                url = item.song.thumbnailUrl,
                videoId = item.song.videoId,
                contentDescription = item.song.title,
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(8.dp),
                contentScale = ContentScale.Crop,
            )
            if (isActive) {
                WaveActivePlayingOverlay(isPlaying = isPlaying, modifier = Modifier.fillMaxSize())
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(
            modifier = Modifier.width(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "${item.rank}",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (item.rankDelta != 0) {
                Icon(
                    imageVector = if (item.rankDelta > 0) Icons.Rounded.ArrowDropUp else Icons.Rounded.ArrowDropDown,
                    contentDescription = null,
                    tint = if (item.rankDelta > 0) Color(0xFF22C55E) else Color(0xFFEF4444),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.song.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                ),
                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = item.song.displayArtists.ifBlank { item.song.artist },
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onMoreClick, modifier = Modifier.size(34.dp)) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "Options",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun WaveVideoChartItem(
    item: HomeChartTrack,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(240.dp)
            .waveBouncyClick(
                pressedScale = 0.96f,
                onLongClick = onMoreClick,
                onClick = onClick,
            ),
    ) {
        Box(
            modifier = Modifier
                .width(240.dp)
                .height(135.dp)
                .clip(RoundedCornerShape(10.dp)),
        ) {
            WaveArtworkImage(
                url = item.song.thumbnailUrl,
                videoId = item.song.videoId,
                isVideo = true,
                contentDescription = item.song.title,
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(10.dp),
                contentScale = ContentScale.Crop,
            )
            if (isActive) {
                WaveActivePlayingOverlay(isPlaying = isPlaying, modifier = Modifier.fillMaxSize())
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "#${item.rank}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = item.song.title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = item.viewsText ?: item.song.displayArtists.ifBlank { item.song.artist },
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun WaveArtistChartItem(
    artist: HomeChartArtist,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(10.dp))
            .waveBouncyClick(pressedScale = 0.97f, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (artist.thumbnailUrl.isNotBlank()) {
            WaveArtworkImage(
                url = artist.thumbnailUrl,
                contentDescription = artist.name,
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                contentScale = ContentScale.Crop,
            )
        } else {
            WaveLogoPlaceholderBox(modifier = Modifier.size(44.dp), shape = CircleShape)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "${artist.rank}",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.width(24.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = artist.name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!artist.subscribersText.isNullOrBlank()) {
                Text(
                    text = artist.subscribersText,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
