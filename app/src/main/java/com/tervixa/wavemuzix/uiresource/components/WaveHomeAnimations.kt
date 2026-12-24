package com.tervixa.wavemuzix.uiresource.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tervixa.wavemuzix.data.SettingsManager
import kotlin.math.PI
import kotlin.math.sin

/**
 * Motion constants matching the tactile spring feel of the redesigned HomeScreen.
 */
object WaveHomeMotion {
    val PressSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )
    val HoverSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium,
    )
    const val HEADER_SWITCH_MS = 300
    const val CHIP_TRANSITION_MS = 220
    const val CARD_ENTRANCE_MS = 260
}

/**
 * Bouncy tactile press + optional long-click modifier with haptic feedback.
 * Honors `SettingsManager.reactiveDisableHeavyAnimations` for reduced-motion accessibility.
 */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.waveBouncyClick(
    pressedScale: Float = 0.96f,
    enabled: Boolean = true,
    enableHaptics: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptics = LocalHapticFeedback.current
    val disableHeavy = SettingsManager.reactiveDisableHeavyAnimations

    val scale by animateFloatAsState(
        targetValue = if (isPressed && !disableHeavy) pressedScale else 1f,
        animationSpec = WaveHomeMotion.PressSpring,
        label = "waveBouncyScale",
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .combinedClickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onLongClick = onLongClick?.let { cb ->
                {
                    if (enableHaptics) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    cb()
                }
            },
            onClick = onClick,
        )
}

/**
 * Tracks pointer hover state for desktop/tablet/chromebook cards and returns both
 * the hover boolean and the hoverable modifier.
 */
@Composable
fun rememberWaveCardHover(): Pair<Boolean, Modifier> {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    return isHovered to Modifier.hoverable(interactionSource)
}

/**
 * Subtle artwork zoom on hover (1.0f -> 1.05f).
 */
fun Modifier.waveHoverZoom(isHovered: Boolean, targetScale: Float = 1.05f): Modifier = composed {
    val disableHeavy = SettingsManager.reactiveDisableHeavyAnimations
    val scale by animateFloatAsState(
        targetValue = if (isHovered && !disableHeavy) targetScale else 1f,
        animationSpec = WaveHomeMotion.HoverSpring,
        label = "waveHoverZoom",
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Floating circular Play button that fades & scales in on hover or active state.
 */
@Composable
fun WaveHoverPlayButton(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(160)) + scaleIn(initialScale = 0.8f, animationSpec = tween(180)),
        exit = fadeOut(tween(130)) + scaleOut(targetScale = 0.85f, animationSpec = tween(140)),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(containerColor)
                .waveBouncyClick(pressedScale = 0.90f, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "Play",
                tint = contentColor,
                modifier = Modifier.size(size * 0.58f),
            )
        }
    }
}

/**
 * Smooth entrance fade + slight vertical slide for Home cards when switching filter chips.
 */
fun Modifier.waveCardEntrance(index: Int): Modifier = composed {
    val disableHeavy = SettingsManager.reactiveDisableHeavyAnimations
    if (disableHeavy) return@composed this
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val delayMs = (index.coerceAtMost(8)) * 24
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0.92f,
        animationSpec = tween(durationMillis = WaveHomeMotion.CARD_ENTRANCE_MS, delayMillis = delayMs),
        label = "waveCardAlpha",
    )
    val offsetY by animateFloatAsState(
        targetValue = if (shown) 0f else 18f,
        animationSpec = tween(durationMillis = WaveHomeMotion.CARD_ENTRANCE_MS, delayMillis = delayMs, easing = FastOutSlowInEasing),
        label = "waveCardOffsetY",
    )
    this.graphicsLayer {
        this.alpha = alpha
        this.translationY = offsetY
    }
}

/**
 * Circular tactile icon button with spring press feedback.
 */
@Composable
fun WaveRippleIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    size: Dp = 40.dp,
    iconSize: Dp = 22.dp,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !SettingsManager.reactiveDisableHeavyAnimations) 0.88f else 1f,
        animationSpec = WaveHomeMotion.PressSpring,
        label = "waveRippleIconScale",
    )
    IconButton(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

/**
 * Play/Pause animated toggle button.
 */
@Composable
fun WavePlayPauseButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor)
            .waveBouncyClick(pressedScale = 0.90f, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = if (isPlaying) "Pause" else "Play",
            tint = contentColor,
            modifier = Modifier.size(size * 0.56f),
        )
    }
}

/**
 * Rotating sweep-gradient border ring used on active loading filter chips and featured cards.
 */
@Composable
fun WaveInfiniteBorderAnimationView(
    isAnimating: Boolean,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
    borderWidth: Dp = 1.6.dp,
    colors: List<Color> = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
        MaterialTheme.colorScheme.primary,
    ),
    content: @Composable BoxScope.() -> Unit,
) {
    val disableHeavy = SettingsManager.reactiveDisableHeavyAnimations
    val infinite = rememberInfiniteTransition(label = "waveBorderSpin")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "waveBorderAngle",
    )

    Box(
        modifier = modifier
            .clip(shape)
            .drawWithContent {
                drawContent()
                if (isAnimating) {
                    val strokePx = borderWidth.toPx()
                    val halfStroke = strokePx / 2f
                    val radius = size.minDimension / 2f
                    rotate(degrees = if (disableHeavy) 0f else angle) {
                        drawRoundRect(
                            brush = Brush.sweepGradient(colors),
                            topLeft = Offset(halfStroke, halfStroke),
                            size = Size(size.width - strokePx, size.height - strokePx),
                            cornerRadius = CornerRadius(radius, radius),
                            style = Stroke(width = strokePx),
                        )
                    }
                }
            },
        content = content,
    )
}

/**
 * 6-bar Canvas live audio equalizer indicator displayed over the currently playing song's artwork.
 */
@Composable
fun WaveAudioPlayingIndicator(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barColor: Color = Color.White,
    barCount: Int = 6,
) {
    val disableHeavy = SettingsManager.reactiveDisableHeavyAnimations
    val infinite = rememberInfiniteTransition(label = "waveEqTransition")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "waveEqPhase",
    )

    Canvas(modifier = modifier.size(20.dp)) {
        val count = barCount.coerceIn(3, 8)
        val totalGap = size.width * 0.38f
        val gap = totalGap / (count - 1).coerceAtLeast(1)
        val barWidth = (size.width - totalGap) / count
        for (i in 0 until count) {
            val fraction = if (isPlaying && !disableHeavy) {
                val wave = sin(phase + i * 0.95f) * 0.5f + 0.5f
                0.24f + wave * 0.72f
            } else {
                0.28f + (i % 3) * 0.14f
            }
            val barHeight = size.height * fraction
            val left = i * (barWidth + gap)
            drawRoundRect(
                color = barColor,
                topLeft = Offset(left, size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}

/**
 * Mirrored dual-arc downloading progress indicator.
 */
@Composable
fun WaveDownloadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    strokeWidth: Dp = 2.dp,
) {
    val infinite = rememberInfiniteTransition(label = "waveDlSpin")
    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "waveDlAngle",
    )
    Canvas(modifier = modifier.size(18.dp)) {
        val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        rotate(rotation) {
            drawArc(
                color = color,
                startAngle = 0f,
                sweepAngle = 110f,
                useCenter = false,
                style = stroke,
            )
            drawArc(
                color = color.copy(alpha = 0.45f),
                startAngle = 180f,
                sweepAngle = 110f,
                useCenter = false,
                style = stroke,
            )
        }
    }
}

/**
 * 24-step smoothstep horizontal edge fade mask for the top filter chip strip
 * (reproduces WaveMuzix's smooth feathering on left/right edges when scrollable).
 */
fun Modifier.waveChipStripEdgeFades(
    showStartFade: Boolean,
    showEndFade: Boolean,
    fadeWidth: Dp = 28.dp,
): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val fadePx = fadeWidth.toPx().coerceAtMost(size.width / 2f)
        if (fadePx <= 0f) return@drawWithContent

        fun smoothstep(t: Float): Float = t * t * (3f - 2f * t)

        if (showStartFade) {
            val steps = 24
            val stops = Array(steps + 1) { idx ->
                val t = idx.toFloat() / steps
                t to Color.Black.copy(alpha = smoothstep(t))
            }
            drawRect(
                brush = Brush.horizontalGradient(
                    colorStops = stops,
                    startX = 0f,
                    endX = fadePx,
                ),
                topLeft = Offset.Zero,
                size = Size(fadePx, size.height),
                blendMode = BlendMode.DstIn,
            )
        }
        if (showEndFade) {
            val steps = 24
            val stops = Array(steps + 1) { idx ->
                val t = idx.toFloat() / steps
                t to Color.Black.copy(alpha = smoothstep(1f - t))
            }
            drawRect(
                brush = Brush.horizontalGradient(
                    colorStops = stops,
                    startX = size.width - fadePx,
                    endX = size.width,
                ),
                topLeft = Offset(size.width - fadePx, 0f),
                size = Size(fadePx, size.height),
                blendMode = BlendMode.DstIn,
            )
        }
    }
