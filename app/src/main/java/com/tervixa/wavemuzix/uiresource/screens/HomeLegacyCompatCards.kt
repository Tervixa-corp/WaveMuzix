package com.tervixa.wavemuzix.uiresource.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.tervixa.wavemuzix.data.LocalPerformanceConfig
import com.tervixa.wavemuzix.data.MusicPlayer
import com.tervixa.wavemuzix.data.PerformanceConfig
import com.tervixa.wavemuzix.model.Song
import com.tervixa.wavemuzix.uiresource.components.WaveHomeArtistCard
import com.tervixa.wavemuzix.uiresource.components.WaveHomePlaylistCard
import com.tervixa.wavemuzix.uiresource.components.WaveHomeSongCard
import com.tervixa.wavemuzix.utils.HorizontalCarouselNestedScrollConnection

@Composable
fun PlaylistCard(
    playlist: Map<String, String>,
    modifier: Modifier = Modifier,
    isLiquidGlass: Boolean = true,
    onClick: () -> Unit,
) {
    WaveHomePlaylistCard(
        title = playlist["title"].orEmpty(),
        subtitle = playlist["subtitle"] ?: playlist["artist"] ?: playlist["description"] ?: "",
        thumbnailUrl = playlist["thumbnailUrl"] ?: playlist["thumbnail"] ?: "",
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
fun ArtistCard(
    artist: Map<String, String>,
    modifier: Modifier = Modifier,
    isLiquidGlass: Boolean = true,
    onClick: () -> Unit,
) {
    WaveHomeArtistCard(
        name = artist["title"] ?: artist["name"] ?: "",
        subtitle = artist["subtitle"] ?: "Artist",
        thumbnailUrl = artist["thumbnailUrl"] ?: artist["thumbnail"] ?: "",
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
fun VideoHorizontalRow(
    songs: List<Song>,
    onSongClick: (Song) -> Unit,
    onMoreClick: ((Song) -> Unit)? = null,
    performance: PerformanceConfig = LocalPerformanceConfig.current,
) {
    val videoRowState = rememberLazyListState()
    val currentId = MusicPlayer.currentSong?.videoId
    LazyRow(
        state = videoRowState,
        modifier = Modifier
            .fillMaxWidth()
            .nestedScroll(HorizontalCarouselNestedScrollConnection),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        itemsIndexed(
            items = songs,
            key = { idx, s -> "vid_row_${s.videoId.ifBlank { s.id }}_$idx" },
        ) { _, song ->
            WaveHomeSongCard(
                song = song,
                isVideo = true,
                isActive = currentId != null && song.videoId == currentId,
                isPlaying = MusicPlayer.isPlaying,
                onClick = { onSongClick(song) },
                onMoreClick = { onMoreClick?.invoke(song) },
            )
        }
    }
}

@Composable
fun VideoCard(
    song: Song,
    modifier: Modifier = Modifier,
    isLiquidGlass: Boolean = true,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    val currentId = MusicPlayer.currentSong?.videoId
    WaveHomeSongCard(
        song = song,
        isVideo = true,
        isActive = currentId != null && song.videoId == currentId,
        isPlaying = MusicPlayer.isPlaying,
        onClick = onClick,
        onMoreClick = { onLongClick?.invoke() },
        modifier = modifier,
    )
}
