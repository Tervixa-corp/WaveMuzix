package com.tervixa.wavemuzix.uiresource.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tervixa.wavemuzix.repository.HomeFilterChip

/**
 * WaveMuzix top HomeScreen filter chip strip with:
 * - Animated selected/unselected color transitions
 * - Sweep-gradient loading border (`WaveInfiniteBorderAnimationView`) while fetching a chip
 * - Expandable active mood chip showing an animated close button to return to "All"
 * - 24-step smoothstep horizontal edge fades (`waveChipStripEdgeFades`)
 */
@Composable
fun WaveHomeFilterLazyRow(
    selectedChip: HomeFilterChip,
    isLoadingChip: Boolean,
    onSelectChip: (HomeFilterChip) -> Unit,
    modifier: Modifier = Modifier,
    chips: List<HomeFilterChip> = HomeFilterChip.entries,
) {
    val listState = rememberLazyListState()
    val showStartFade by remember {
        derivedStateOf { listState.canScrollBackward }
    }
    val showEndFade by remember {
        derivedStateOf { listState.canScrollForward }
    }

    // Scroll smoothly to keep the active chip visible when selected from Moods & Moments
    LaunchedEffect(selectedChip) {
        val index = chips.indexOf(selectedChip)
        if (index >= 0) {
            listState.animateScrollToItem(index = (index - 1).coerceAtLeast(0))
        }
    }

    LazyRow(
        state = listState,
        modifier = modifier.waveChipStripEdgeFades(
            showStartFade = showStartFade,
            showEndFade = showEndFade,
            fadeWidth = 22.dp,
        ),
        contentPadding = PaddingValues(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(items = chips, key = { it.id }) { chip ->
            val isSelected = chip == selectedChip
            val showLoadingRing = isSelected && isLoadingChip && chip != HomeFilterChip.ALL
            if (chip == HomeFilterChip.ALL) {
                WaveHomeChip(
                    label = chip.label,
                    selected = isSelected,
                    isLoading = isSelected && isLoadingChip,
                    onClick = { onSelectChip(HomeFilterChip.ALL) },
                )
            } else {
                WaveExpandableHomeChip(
                    label = chip.label,
                    selected = isSelected,
                    isLoading = showLoadingRing,
                    onClick = {
                        if (isSelected) {
                            onSelectChip(HomeFilterChip.ALL)
                        } else {
                            onSelectChip(chip)
                        }
                    },
                )
            }
        }
    }
}

/**
 * Standard Home filter chip pill with animated background/text transition and optional loading ring.
 */
@Composable
fun WaveHomeChip(
    label: String,
    selected: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val shape = RoundedCornerShape(10.dp)

    val containerColor by animateColorAsState(
        targetValue = when {
            selected && isDark -> WaveSurfaceDarkColors.ChipSelectedDark
            selected && !isDark -> WaveSurfaceDarkColors.ChipSelectedLight
            isDark -> WaveSurfaceDarkColors.ChipUnselectedDark
            else -> WaveSurfaceDarkColors.ChipUnselectedLight
        },
        animationSpec = tween(WaveHomeMotion.CHIP_TRANSITION_MS),
        label = "chipContainerColor",
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            selected && isDark -> Color(0xFF101116)
            selected && !isDark -> Color.White
            isDark -> Color.White
            else -> Color(0xFF14161D)
        },
        animationSpec = tween(WaveHomeMotion.CHIP_TRANSITION_MS),
        label = "chipContentColor",
    )
    val borderColor = when {
        selected -> Color.Transparent
        isDark -> WaveSurfaceDarkColors.ChipBorderDark
        else -> WaveSurfaceDarkColors.ChipBorderLight
    }

    WaveInfiniteBorderAnimationView(
        isAnimating = isLoading,
        shape = shape,
        borderWidth = 1.6.dp,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .height(34.dp)
                .clip(shape)
                .background(containerColor)
                .border(width = 0.8.dp, color = borderColor, shape = shape)
                .waveBouncyClick(pressedScale = 0.93f, onClick = onClick)
                .padding(horizontal = 13.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Mood filter chip that expands smoothly when active to reveal a dismiss (`×`) icon,
 * matching WaveMuzix's chip switching interaction.
 */
@Composable
fun WaveExpandableHomeChip(
    label: String,
    selected: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val shape = RoundedCornerShape(10.dp)

    val containerColor by animateColorAsState(
        targetValue = when {
            selected && isDark -> WaveSurfaceDarkColors.ChipSelectedDark
            selected && !isDark -> WaveSurfaceDarkColors.ChipSelectedLight
            isDark -> WaveSurfaceDarkColors.ChipUnselectedDark
            else -> WaveSurfaceDarkColors.ChipUnselectedLight
        },
        animationSpec = tween(WaveHomeMotion.CHIP_TRANSITION_MS),
        label = "expChipContainerColor",
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            selected && isDark -> Color(0xFF101116)
            selected && !isDark -> Color.White
            isDark -> Color.White
            else -> Color(0xFF14161D)
        },
        animationSpec = tween(WaveHomeMotion.CHIP_TRANSITION_MS),
        label = "expChipContentColor",
    )
    val borderColor = when {
        selected -> Color.Transparent
        isDark -> WaveSurfaceDarkColors.ChipBorderDark
        else -> WaveSurfaceDarkColors.ChipBorderLight
    }

    WaveInfiniteBorderAnimationView(
        isAnimating = isLoading,
        shape = shape,
        borderWidth = 1.6.dp,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .height(34.dp)
                .clip(shape)
                .background(containerColor)
                .border(width = 0.8.dp, color = borderColor, shape = shape)
                .waveBouncyClick(pressedScale = 0.93f, onClick = onClick)
                .padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            AnimatedVisibility(
                visible = selected,
                enter = fadeIn(tween(180)) + expandHorizontally(tween(200)),
                exit = fadeOut(tween(140)) + shrinkHorizontally(tween(180)),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(5.dp))
                    AnimatedContent(
                        targetState = isLoading,
                        transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(150)) },
                        label = "chipEndIcon",
                    ) { loading ->
                        if (loading) {
                            WaveDownloadingIndicator(
                                color = contentColor,
                                strokeWidth = 1.6.dp,
                                modifier = Modifier.size(13.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear filter",
                                tint = contentColor.copy(alpha = 0.8f),
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
