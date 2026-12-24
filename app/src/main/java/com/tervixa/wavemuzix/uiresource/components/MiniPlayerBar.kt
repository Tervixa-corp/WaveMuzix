package com.tervixa.wavemuzix.uiresource.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.tervixa.wavemuzix.data.LocalPerformanceConfig
import com.tervixa.wavemuzix.data.MusicPlayer
import com.tervixa.wavemuzix.data.SettingsManager
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val MiniPlayerShape = RoundedCornerShape(22.dp)
private val MiniPlayerArtworkShape = RoundedCornerShape(4.dp)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MiniPlayerBar(
    isLiquidGlass: Boolean,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false,
    screenTint: Color = Color.Transparent,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    onClick: () -> Unit,
) {
    val currentSong = MusicPlayer.currentSong ?: return
    val isPlaying = MusicPlayer.isPlaying
    val isLoading = MusicPlayer.isLoading
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val performance = LocalPerformanceConfig.current

    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    var isDismissing by remember { mutableStateOf(false) }

    val duration = MusicPlayer.duration
    val currentPosition = MusicPlayer.currentPosition
    val progress = if (duration > 0L) (currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "miniPlayerProgress",
    )

    val graphicsLayer = rememberGraphicsLayer()
    val glassInteraction = rememberGlassInteraction()
    val backdrop = LocalBackdrop.current
    val useGlassSurface = isLiquidGlass && performance.isLiquidGlassEnabled && backdrop != null
    val luminance by rememberGlassLuminance(graphicsLayer, enabled = useGlassSurface)
    val isFlat = !useGlassSurface
    val isDarkTheme = LocalIsDarkTheme.current

    val dynamicContentColor by animateColorAsState(
        targetValue = if (useGlassSurface) {
            if (isDarkTheme) Color.White else Color.Black
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(500),
        label = "miniPlayerContentColor",
    )

    val controlSize = if (isFlat) 40.dp else 48.dp
    val controlGap = if (isFlat) 8.dp else 15.dp

    LaunchedEffect(currentSong.videoId) {
        if (isDismissing) {
            isDismissing = false
            offsetY.snapTo(0f)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .offset { IntOffset(0, offsetY.value.roundToInt()) }
            .graphicsLayer {
                val dragRatio = (offsetY.value / 180f).coerceIn(0f, 1f)
                alpha = lerp(1f, 0.35f, dragRatio)
                val s = lerp(1f, 0.92f, dragRatio)
                scaleX = s
                scaleY = s
            }
            .then(
                if (useGlassSurface && backdrop != null) {
                    Modifier.drawInteractiveGlass(
                        isDark = isDarkTheme,
                        backdrop = backdrop,
                        layer = graphicsLayer,
                        luminance = { luminance },
                        shape = MiniPlayerShape,
                        interaction = glassInteraction,
                        pressedScale = 1.04f,
                        blurScale = 1f,
                        minScrim = 0.12f,
                        maxScrim = 0.5f,
                    )
                } else {
                    Modifier
                        .clip(MiniPlayerShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh, MiniPlayerShape)
                },
            )
            .clip(MiniPlayerShape)
            .clickable {
                if (!isDismissing) onClick()
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { change, dragAmount ->
                        val nextY = offsetY.value + 2f * dragAmount
                        if (nextY > 0f) {
                            coroutineScope.launch {
                                change.consume()
                                offsetY.animateTo(nextY)
                            }
                        } else if (nextY < -45f && !isDismissing) {
                            change.consume()
                            onClick()
                        }
                    },
                    onDragCancel = {
                        coroutineScope.launch { offsetY.animateTo(0f) }
                    },
                    onDragEnd = {
                        coroutineScope.launch {
                            if (offsetY.value > 70f) {
                                isDismissing = true
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                MusicPlayer.stopPlayback()
                            }
                            offsetY.animateTo(0f)
                            isDismissing = false
                        }
                    },
                )
            },
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(modifier = Modifier.width(8.dp))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { change, dragAmount ->
                                coroutineScope.launch {
                                    change.consume()
                                    offsetX.animateTo(offsetX.value + dragAmount * 2f)
                                }
                            },
                            onDragCancel = {
                                coroutineScope.launch {
                                    if (offsetX.value > 200f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        MusicPlayer.playPreviousInQueue(context)
                                    } else if (offsetX.value < -120f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        MusicPlayer.playNextInQueue(context)
                                    }
                                    offsetX.animateTo(0f)
                                }
                            },
                            onDragEnd = {
                                coroutineScope.launch {
                                    if (offsetX.value > 200f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        MusicPlayer.playPreviousInQueue(context)
                                    } else if (offsetX.value < -120f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        MusicPlayer.playNextInQueue(context)
                                    }
                                    offsetX.animateTo(0f)
                                }
                            },
                        )
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {

                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isFlat) {
                        CircularProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            strokeWidth = 3.dp,
                            strokeCap = StrokeCap.Round,
                        )
                    }
                    val artModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                        with(sharedTransitionScope) {
                            Modifier.sharedElement(
                                sharedContentState = rememberSharedContentState(key = "artwork"),
                                animatedVisibilityScope = animatedVisibilityScope,
                            )
                        }
                    } else {
                        Modifier
                    }
                    Crossfade(
                        targetState = currentSong.thumbnailUrl,
                        animationSpec = tween(550),
                        label = "miniPlayerArtworkCrossfade",
                    ) { thumbUrl ->
                        Box(
                            modifier = artModifier
                                .size(if (isFlat) 26.dp else 40.dp)
                                .clip(if (isFlat) CircleShape else MiniPlayerArtworkShape),
                        ) {
                            WaveArtworkImage(
                                url = thumbUrl,
                                contentDescription = currentSong.title,
                                isVideo = false,
                                shape = if (isFlat) CircleShape else MiniPlayerArtworkShape,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                AnimatedContent(
                    targetState = currentSong,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.CenterStart,
                    transitionSpec = {
                        (slideInHorizontally { width -> width } + fadeIn())
                            .togetherWith(slideOutHorizontally { width -> +width } + fadeOut())
                            .using(SizeTransform(clip = false))
                    },
                    label = "miniPlayerSongInfo",
                ) { targetSong ->
                    val marqueeEnabled = SettingsManager.reactiveScrollLongText
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = targetSong.title,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = if (isFlat) 13.sp else 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = dynamicContentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = if (marqueeEnabled) {
                                Modifier
                                    .basicMarquee(
                                        iterations = Int.MAX_VALUE,
                                        animationMode = androidx.compose.foundation.MarqueeAnimationMode.Immediately,
                                    )
                                    .focusable()
                            } else {
                                Modifier
                            },
                        )
                        Text(
                            text = targetSong.displayArtists.ifBlank { targetSong.artist },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = if (isFlat) 10.sp else 11.sp,
                                fontWeight = FontWeight.Normal,
                            ),
                            color = if (isFlat) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                dynamicContentColor.copy(alpha = 0.85f)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = if (marqueeEnabled) {
                                Modifier
                                    .basicMarquee(
                                        iterations = Int.MAX_VALUE,
                                        animationMode = androidx.compose.foundation.MarqueeAnimationMode.Immediately,
                                    )
                                    .focusable()
                            } else {
                                Modifier
                            },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(controlGap))

            Box(
                modifier = Modifier
                    .size(controlSize)
                    .then(
                        if (isFlat) {
                            Modifier.background(
                                MaterialTheme.colorScheme.surfaceContainerHighest,
                                CircleShape,
                            )
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                WaveHeartButton(
                    isFavorite = MusicPlayer.isFavorite,
                    onToggle = { MusicPlayer.toggleFavorite(context, currentSong) },
                    iconSize = 22.dp,
                    buttonSize = controlSize,
                    activeColor = MaterialTheme.colorScheme.primary,
                    inactiveColor = dynamicContentColor,
                )
            }

            Spacer(modifier = Modifier.width(controlGap))

            val playIconColor = if (isFlat) MaterialTheme.colorScheme.onPrimary else dynamicContentColor
            Box(
                modifier = Modifier
                    .size(controlSize)
                    .then(
                        if (isFlat) {
                            Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        } else {
                            Modifier.clip(CircleShape)
                        },
                    )
                    .clickable { MusicPlayer.togglePlayPause(context) },
                contentAlignment = Alignment.Center,
            ) {
                Crossfade(
                    targetState = isLoading,
                    animationSpec = tween(250),
                    label = "miniPlayerPlayPause",
                ) { loading ->
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = playIconColor,
                            strokeWidth = 3.dp,
                            strokeCap = StrokeCap.Round,
                        )
                    } else {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = playIconColor,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(controlGap))
        }

        if (!isFlat) {
            Box(
                modifier = Modifier
                    .wrapContentSize(Alignment.Center)
                    .padding(horizontal = 16.dp)
                    .align(Alignment.BottomCenter),
            ) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.Transparent, RoundedCornerShape(4.dp)),
                    color = dynamicContentColor,
                    trackColor = Color.Transparent,
                    strokeCap = StrokeCap.Round,
                    drawStopIndicator = {},
                )
            }
        }
    }
}
