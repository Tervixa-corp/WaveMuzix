package com.tervixa.wavemuzix.uiresource.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tervixa.wavemuzix.R

/**
 * Official WaveMuzix vector logo placeholder painter — never uses generic icons or third-party assets.
 * Switches cleanly between dark and light official minimal foreground vectors.
 */
@Composable
fun rememberWaveHolderPainter(isDark: Boolean = LocalIsDarkTheme.current): Painter {
    val resId = if (isDark) {
        R.drawable.ic_wave_fg_minimal_dark
    } else {
        R.drawable.ic_wave_fg_minimal_light
    }
    return painterResource(id = resId)
}

/**
 * Branded WaveMuzix fallback tile displayed whenever artwork is missing or failed to load.
 */
@Composable
fun WaveLogoPlaceholderBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(10.dp),
    iconFraction: Float = 0.56f,
) {
    val isDark = LocalIsDarkTheme.current
    val bgBrush = if (isDark) {
        Brush.linearGradient(
            listOf(Color(0xFF1F222A), Color(0xFF14161C))
        )
    } else {
        Brush.linearGradient(
            listOf(Color(0xFFF1F3F7), Color(0xFFE4E7EE))
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgBrush),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = rememberWaveHolderPainter(isDark = isDark),
            contentDescription = "WaveMuzix",
            modifier = Modifier.fillMaxSize(iconFraction),
            contentScale = ContentScale.Fit,
        )
    }
}

/**
 * 2x2 Playlist Collage thumbnail backed by Glide Compose (`WaveArtworkImage`) with official
 * WaveMuzix logo fallback when fewer than 4 artworks are available.
 */
@Composable
fun WavePlaylistCollageThumbnail(
    artworkUrls: List<String>,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 160.dp,
    shape: Shape = RoundedCornerShape(10.dp),
) {
    val cleanUrls = artworkUrls.filter { it.isNotBlank() }.distinct()
    when {
        cleanUrls.isEmpty() -> {
            WaveLogoPlaceholderBox(
                modifier = modifier.size(size),
                shape = shape,
            )
        }
        cleanUrls.size < 4 -> {
            WaveArtworkImage(
                url = cleanUrls.first(),
                contentDescription = contentDescription,
                modifier = modifier.size(size),
                shape = shape,
                contentScale = ContentScale.Crop,
            )
        }
        else -> {
            Column(
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    WaveArtworkImage(
                        url = cleanUrls[0],
                        contentDescription = contentDescription,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentScale = ContentScale.Crop,
                    )
                    WaveArtworkImage(
                        url = cleanUrls[1],
                        contentDescription = contentDescription,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentScale = ContentScale.Crop,
                    )
                }
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    WaveArtworkImage(
                        url = cleanUrls[2],
                        contentDescription = contentDescription,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentScale = ContentScale.Crop,
                    )
                    WaveArtworkImage(
                        url = cleanUrls[3],
                        contentDescription = contentDescription,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
        }
    }
}

/**
 * 5-image mosaic collage for Featured / Daily Mix cards (1 hero tile on left + 2x2 grid on right),
 * gracefully falling back to 2x2 collage or official WaveMuzix logo placeholder.
 */
@Composable
fun WaveFiveImagesComponent(
    artworkUrls: List<String>,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
) {
    val cleanUrls = artworkUrls.filter { it.isNotBlank() }.distinct()
    if (cleanUrls.size < 5) {
        WavePlaylistCollageThumbnail(
            artworkUrls = cleanUrls,
            contentDescription = contentDescription,
            modifier = modifier,
            shape = shape,
        )
        return
    }
    Row(
        modifier = modifier
            .aspectRatio(1.5f)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        WaveArtworkImage(
            url = cleanUrls[0],
            contentDescription = contentDescription,
            modifier = Modifier.weight(1.1f).fillMaxHeight(),
            contentScale = ContentScale.Crop,
        )
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                WaveArtworkImage(
                    url = cleanUrls[1],
                    contentDescription = contentDescription,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentScale = ContentScale.Crop,
                )
                WaveArtworkImage(
                    url = cleanUrls[2],
                    contentDescription = contentDescription,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentScale = ContentScale.Crop,
                )
            }
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                WaveArtworkImage(
                    url = cleanUrls[3],
                    contentDescription = contentDescription,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentScale = ContentScale.Crop,
                )
                WaveArtworkImage(
                    url = cleanUrls[4],
                    contentDescription = contentDescription,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentScale = ContentScale.Crop,
                )
            }
        }
    }
}
