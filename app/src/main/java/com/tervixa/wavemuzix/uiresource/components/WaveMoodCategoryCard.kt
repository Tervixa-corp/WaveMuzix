package com.tervixa.wavemuzix.uiresource.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tervixa.wavemuzix.repository.HomeFilterChip
import com.tervixa.wavemuzix.repository.HomeMoodCategory

/**
 * Default deterministic Moods & Moments categories matching WaveMuzix's 4-row colored-stripe grid.
 */
object WaveMoodDefaults {
    val defaultCategories: List<HomeMoodCategory> = listOf(
        HomeMoodCategory("Chill", accentColorHex = 0xFF38BDF8L, chipMatch = HomeFilterChip.RELAX),
        HomeMoodCategory("Workout", accentColorHex = 0xFFEF4444L, chipMatch = HomeFilterChip.WORKOUT),
        HomeMoodCategory("Focus", accentColorHex = 0xFF8B5CF6L, chipMatch = HomeFilterChip.FOCUS),
        HomeMoodCategory("Party", accentColorHex = 0xFFEC4899L, chipMatch = HomeFilterChip.PARTY),
        HomeMoodCategory("Sleep", accentColorHex = 0xFF6366F1L, chipMatch = HomeFilterChip.SLEEP),
        HomeMoodCategory("Romance", accentColorHex = 0xFFF43F5EL, chipMatch = HomeFilterChip.ROMANCE),
        HomeMoodCategory("Commute", accentColorHex = 0xFFF59E0BL, chipMatch = HomeFilterChip.COMMUTE),
        HomeMoodCategory("Feel good", accentColorHex = 0xFF10B981L, chipMatch = HomeFilterChip.FEEL_GOOD),
        HomeMoodCategory("Energize", accentColorHex = 0xFFF97316L, chipMatch = HomeFilterChip.ENERGIZE),
        HomeMoodCategory("Sad", accentColorHex = 0xFF64748BL, chipMatch = HomeFilterChip.SAD),
        HomeMoodCategory("Rain & Ambient", accentColorHex = 0xFF06B6D4L, chipMatch = HomeFilterChip.RAIN_AMBIENT),
        HomeMoodCategory("Late Night", accentColorHex = 0xFFA855F7L, chipMatch = HomeFilterChip.RELAX),
    )
}

/**
 * 4-row horizontal snap grid of 160x50dp Moods & Moments cards with 10dp left color stripes.
 */
@Composable
fun WaveMoodsAndMomentsSection(
    categories: List<HomeMoodCategory>,
    onMoodClick: (HomeMoodCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = categories.ifEmpty { WaveMoodDefaults.defaultCategories }
    val gridState = rememberLazyGridState()
    val snapFling = rememberSnapFlingBehavior(lazyGridState = gridState)
    val rowCount = items.size.coerceIn(1, 4)
    val gridHeight = (WaveHomeTokens.MoodCardHeight * rowCount) + (10.dp * (rowCount - 1).coerceAtLeast(0))

    Column(modifier = modifier.fillMaxWidth()) {
        WaveHomeSectionHeader(title = "Moods & moments")
        Spacer(modifier = Modifier.height(8.dp))
        LazyHorizontalGrid(
            rows = GridCells.Fixed(rowCount),
            state = gridState,
            flingBehavior = snapFling,
            modifier = Modifier
                .fillMaxWidth()
                .height(gridHeight),
            contentPadding = PaddingValues(horizontal = WaveHomeTokens.HorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(
                items = items,
                key = { idx, item -> "mood_${item.title}_$idx" },
            ) { index, mood ->
                WaveMoodCategoryCard(
                    category = mood,
                    onClick = { onMoodClick(mood) },
                    modifier = Modifier.waveCardEntrance(index),
                )
            }
        }
    }
}

/**
 * WaveMuzix 160x50dp Mood category card with 10dp left accent stripe and bouncy click.
 */
@Composable
fun WaveMoodCategoryCard(
    category: HomeMoodCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val surfaceColor = if (isDark) Color(0xFF1E2028) else Color(0xFFF2F4F8)
    val stripeColor = Color(category.accentColorHex)

    Row(
        modifier = modifier
            .width(WaveHomeTokens.MoodCardWidth)
            .height(WaveHomeTokens.MoodCardHeight)
            .clip(RoundedCornerShape(8.dp))
            .background(surfaceColor)
            .waveBouncyClick(pressedScale = 0.95f, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(10.dp)
                .fillMaxHeight()
                .background(stripeColor),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = category.title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(end = 10.dp),
        )
    }
}
