package com.tervixa.wavemuzix.uiresource.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tervixa.wavemuzix.data.SettingsManager

/**
 * Low-spec aware shimmer brush modifier for HomeScreen skeleton cards.
 */
fun Modifier.waveHomeShimmer(): Modifier = composed {
    val isDark = LocalIsDarkTheme.current
    val base = if (isDark) Color(0xFF1E2028) else Color(0xFFE7EAF0)
    val highlight = if (isDark) Color(0xFF2D313D) else Color(0xFFF5F7FA)

    if (SettingsManager.reactiveDisableHeavyAnimations) {
        return@composed this.background(base)
    }

    val transition = rememberInfiniteTransition(label = "waveHomeShimmer")
    val translate by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerTranslate",
    )

    this.background(
        Brush.linearGradient(
            colors = listOf(base, highlight, base),
            start = Offset(translate - 300f, 0f),
            end = Offset(translate, 220f),
        )
    )
}

/**
 * WaveMuzix HomeScreen shimmer skeleton:
 * - 150x20dp section headers
 * - 4-row Quick Picks list skeleton
 * - Two 160dp square carousel rows
 */
@Composable
fun WaveHomeShimmerSkeleton(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Quick Picks skeleton
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .padding(horizontal = WaveHomeTokens.HorizontalPadding)
                    .width(150.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .waveHomeShimmer(),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier.padding(horizontal = WaveHomeTokens.HorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                repeat(4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(WaveHomeTokens.QuickPickThumbSize)
                                .clip(RoundedCornerShape(8.dp))
                                .waveHomeShimmer(),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .width(170.dp)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .waveHomeShimmer(),
                            )
                            Box(
                                modifier = Modifier
                                    .width(110.dp)
                                    .height(11.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .waveHomeShimmer(),
                            )
                        }
                    }
                }
            }
        }

        // Two 160dp Carousel skeletons
        repeat(2) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = WaveHomeTokens.HorizontalPadding)
                        .width(165.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .waveHomeShimmer(),
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = WaveHomeTokens.HorizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    userScrollEnabled = false,
                ) {
                    items(4) {
                        Column(modifier = Modifier.width(WaveHomeTokens.SquareCardSize)) {
                            Box(
                                modifier = Modifier
                                    .size(WaveHomeTokens.SquareCardSize)
                                    .clip(RoundedCornerShape(WaveHomeTokens.CardCornerRadius))
                                    .waveHomeShimmer(),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .width(125.dp)
                                    .height(13.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .waveHomeShimmer(),
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Box(
                                modifier = Modifier
                                    .width(85.dp)
                                    .height(11.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .waveHomeShimmer(),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full-screen offline / network error state shown when Home has no cached items and cannot load.
 */
@Composable
fun WaveOfflineErrorState(
    isOffline: Boolean,
    onRetry: () -> Unit,
    onOpenDownloaded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp),
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = if (isOffline) "You're offline" else "Couldn't load Home",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isOffline) {
                "Check your internet connection or play your downloaded tracks offline."
            } else {
                "WaveMuzix couldn't reach the music catalog right now. Please try again."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onRetry) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Retry")
            }
            OutlinedButton(onClick = onOpenDownloaded) {
                Icon(
                    imageVector = Icons.Rounded.DownloadDone,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Downloads")
            }
        }
    }
}

/**
 * Compact inline banner displayed above cached Home shelves when offline or in Downloaded-Only mode.
 */
@Composable
fun WaveOfflineCachedBanner(
    isDownloadedOnly: Boolean,
    onOpenDownloaded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val bg = if (isDark) Color(0xFF1F232D) else Color(0xFFEDF1F7)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = WaveHomeTokens.HorizontalPadding)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                shape = RoundedCornerShape(12.dp),
            )
            .waveBouncyClick(pressedScale = 0.98f, onClick = onOpenDownloaded)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isDownloadedOnly) Icons.Rounded.DownloadDone else Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (isDownloadedOnly) {
                    "Downloaded-only mode active"
                } else {
                    "Offline • Showing cached feed"
                },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = "Downloads",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
