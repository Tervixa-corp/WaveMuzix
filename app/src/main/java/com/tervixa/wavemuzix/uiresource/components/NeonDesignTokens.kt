package com.tervixa.wavemuzix.uiresource.components
import androidx.compose.foundation.basicMarquee

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tervixa.wavemuzix.model.Song

/**
 * Neon 2026 Design System — Concentric Rounded Containers & Floating Dock Primitives.
 * Combines iOS 26/27 Liquid Glass concentric geometry, Material 3 Expressive surface roles,
 * and modern Spotify / Apple Music / JioSaavn / Amazon Music discovery patterns.
 */
object NeonShapes {
    val DockOuter = RoundedCornerShape(28.dp)
    val DockInner = RoundedCornerShape(20.dp)
    val BentoCard = RoundedCornerShape(24.dp)
    val TileCard = RoundedCornerShape(16.dp)
    val QuickPill = RoundedCornerShape(14.dp)
    val Chip = CircleShape
}

/**
 * Grouped rounded bento container used across Settings, Analytics, Library, and Account screens.
 * Automatically adapts to Light Mode and Dark Mode with crisp surface contrast and hairline borders.
 */
@Composable
fun NeonRoundedSectionCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val shape = RoundedCornerShape(cornerRadius)
    val containerColor = if (isDark) {
        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.88f)
    } else {
        Color.White.copy(alpha = 0.94f)
    }
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color.Black.copy(alpha = 0.07f)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        tonalElevation = if (isDark) 2.dp else 1.dp,
        shadowElevation = if (isDark) 0.dp else 2.dp,
        border = BorderStroke(0.8.dp, borderColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content,
        )
    }
}

/**
 * Floating dock container for search bars, contextual toolbars, and filter strips.
 */
@Composable
fun NeonFloatingDock(
    modifier: Modifier = Modifier,
    isLiquidGlass: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val bgColor = if (isDark) {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isLiquidGlass) 0.78f else 0.94f)
    } else {
        Color.White.copy(alpha = if (isLiquidGlass) 0.88f else 0.96f)
    }
    val rimColor = if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.09f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(NeonShapes.DockOuter)
            .background(bgColor, NeonShapes.DockOuter)
            .border(1.dp, rimColor, NeonShapes.DockOuter)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/**
 * Spotify / Apple Music-inspired 2-column compact rounded quick-resume grid.
 * Surfaces the user's top 4–6 tracks right at the top of HomeScreen for instant 1-tap playback.
 */
@Composable
fun NeonQuickResumeGrid(
    songs: List<Song>,
    onSongClick: (Song) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = songs.take(6)
    if (items.size < 2) return
    val isDark = LocalIsDarkTheme.current
    val tileBg = if (isDark) {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
    } else {
        Color.White.copy(alpha = 0.92f)
    }
    val tileRim = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.07f)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pair.forEach { song ->
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(NeonShapes.QuickPill)
                            .background(tileBg, NeonShapes.QuickPill)
                            .border(0.75.dp, tileRim, NeonShapes.QuickPill)
                            .clickable { onSongClick(song) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WaveArtworkImage(
                            url = song.thumbnailUrl,
                            contentDescription = song.title,
                            isVideo = false,
                            shape = RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp),
                            modifier = Modifier.size(54.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = song.title,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                lineHeight = 15.sp,
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                        )
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

data class NeonGenreTile(
    val title: String,
    val query: String,
    val startColor: Color,
    val endColor: Color,
)

/**
 * Spotify / JioSaavn / Gaana-inspired vibrant rounded 2-column Browse Moods & Genres grid
 * displayed on SearchScreen when idle.
 */
@Composable
fun NeonMoodBentoGrid(
    onGenreClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tiles = listOf(
        NeonGenreTile("Trending Hits", "top trending songs 2026", Color(0xFFFF2D55), Color(0xFFFF6B35)),
        NeonGenreTile("Malayalam", "latest malayalam hit songs", Color(0xFF00B4D8), Color(0xFF0077B6)),
        NeonGenreTile("Bollywood & Hindi", "top hindi bollywood hits", Color(0xFF9B5DE5), Color(0xFFF15BB5)),
        NeonGenreTile("Chill & Lo-Fi", "chill lofi beats study", Color(0xFF2EC4B6), Color(0xFF1B4332)),
        NeonGenreTile("Workout Energy", "high energy workout music", Color(0xFFFF9F1C), Color(0xFFE71D36)),
        NeonGenreTile("Late Night Drive", "late night drive synthwave vibes", Color(0xFF3A0CA3), Color(0xFF4361EE)),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "Browse Vibes & Genres",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 2.dp),
        )
        tiles.chunked(2).forEach { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rowTiles.forEach { tile ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(78.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(tile.startColor, tile.endColor),
                                    start = Offset.Zero,
                                    end = Offset(420f, 240f),
                                )
                            )
                            .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(20.dp))
                            .clickable { onGenreClick(tile.query) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        contentAlignment = Alignment.BottomStart,
                    ) {
                        Text(
                            text = tile.title,
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact stat badge pill used in Analytics & Profile bento cards.
 */
@Composable
fun NeonStatPill(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
) {
    NeonRoundedSectionCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    maxLines = 1,
                )
                Text(
                    text = label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                )
            }
        }
    }
}


/**
 * Respects `Settings -> Interface -> Scroll Long Text` (SimpMusic v2.7.0 #196 / #2789).
 * Applies `basicMarquee()` only when enabled; otherwise lets text ellipsize cleanly.
 */
@androidx.compose.runtime.Composable
@androidx.compose.foundation.ExperimentalFoundationApi
fun androidx.compose.ui.Modifier.waveMarquee(): androidx.compose.ui.Modifier {
    return if (com.tervixa.wavemuzix.data.SettingsManager.reactiveScrollLongText) {
        this.basicMarquee()
    } else {
        this
    }
}
