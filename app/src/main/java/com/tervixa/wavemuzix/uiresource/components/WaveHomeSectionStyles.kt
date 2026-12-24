package com.tervixa.wavemuzix.uiresource.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * WaveMuzix HomeScreen layout & surface tokens harmonized with WaveMuzix themes
 * (AMOLED Dark, Dark, Light, Dynamic Artwork, and Liquid Glass).
 */
object WaveHomeTokens {
    val HeaderHeight: Dp = 56.dp
    val HorizontalPadding: Dp = 15.dp
    val SectionSpacing: Dp = 20.dp
    val CardCornerRadius: Dp = 10.dp
    val SquareCardSize: Dp = 160.dp
    val VideoCardWidth: Dp = 264.dp
    val VideoCardHeight: Dp = 148.dp
    val QuickPickThumbSize: Dp = 44.dp
    val QuickPickRowHeight: Dp = 56.dp
    val QuickPickColumnWidth: Dp = 310.dp
    val MoodCardWidth: Dp = 160.dp
    val MoodCardHeight: Dp = 50.dp
    val AmbientOverflowHeight: Dp = 140.dp
    val BottomClearance: Dp = 150.dp
}

object WaveSurfaceDarkColors {
    val ChipUnselectedDark = Color(0x24FFFFFF)
    val ChipUnselectedLight = Color(0x14000000)
    val ChipSelectedDark = Color.White
    val ChipSelectedLight = Color(0xFF121318)
    val ChipBorderDark = Color(0x2EFFFFFF)
    val ChipBorderLight = Color(0x1F000000)
    val CardPlaceholderDark = Color(0xFF1C1E26)
    val CardPlaceholderLight = Color(0xFFECEFF4)
}

/**
 * Section header with optional leading avatar/thumbnail, optional subtitle, title, and trailing
 * pill action button ("Play all" / "More").
 */
@Composable
fun WaveHomeSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    avatarUrl: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = WaveHomeTokens.HorizontalPadding, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!avatarUrl.isNullOrBlank()) {
                WaveArtworkImage(
                    url = avatarUrl,
                    contentDescription = title,
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    contentScale = ContentScale.Crop,
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column(verticalArrangement = Arrangement.Center) {
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Spacer(modifier = Modifier.width(8.dp))
            WaveSectionHeaderButton(
                label = actionLabel,
                onClick = onActionClick,
            )
        }
    }
}

/**
 * Compact outlined pill button used at the trailing edge of Home sections ("Play all", "More").
 */
@Composable
fun WaveSectionHeaderButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val borderColor = if (isDark) Color.White.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.18f)
    val bgColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = CircleShape)
            .waveBouncyClick(pressedScale = 0.94f, onClick = onClick)
            .padding(PaddingValues(horizontal = 12.dp, vertical = 5.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}

/**
 * Top ambient artwork glow extending behind the status bar and sticky header (+140.dp overflow).
 */
@Composable
fun WaveHomeAmbientGlow(
    accentColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 280.dp,
) {
    val isDark = LocalIsDarkTheme.current
    val topAlpha = if (isDark) 0.34f else 0.18f
    val midAlpha = if (isDark) 0.14f else 0.07f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to accentColor.copy(alpha = topAlpha),
                        0.45f to secondaryColor.copy(alpha = midAlpha),
                        1.0f to Color.Transparent,
                    )
                )
            )
    )
}
