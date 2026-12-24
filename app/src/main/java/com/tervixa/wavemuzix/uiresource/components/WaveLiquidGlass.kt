package com.tervixa.wavemuzix.uiresource.components

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.MutatorMutex
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastFirstOrNull
import androidx.compose.ui.util.lerp
import com.kashif_e.backdrop.backdrops.LayerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.kashif_e.backdrop.drawBackdrop
import com.kashif_e.backdrop.effects.blur
import com.kashif_e.backdrop.effects.colorControls
import com.kashif_e.backdrop.effects.lens
import com.kashif_e.backdrop.effects.vibrancy
import com.kashif_e.backdrop.highlight.Highlight
import com.kashif_e.backdrop.shadow.InnerShadow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

object LiquidGlassLook {
    const val DEFAULT = 0.5f

    var tint by mutableFloatStateOf(DEFAULT)

    internal val clearing: Float
        get() = ((DEFAULT - tint) / DEFAULT).coerceIn(0f, 1f)

    internal val frosting: Float
        get() = ((tint - DEFAULT) / (1f - DEFAULT)).coerceIn(0f, 1f)

    val blurFactor: Float
        get() = lerp(1f, 0.25f, clearing) * lerp(1f, 4f, frosting)
}

private const val TINTED_LIGHT_ALPHA = 0.85f
private const val TINTED_DARK_ALPHA = 0.3f
private val TintedDarkVeil = Color(0xFF666666)

internal fun DrawScope.drawGlassVeil(
    isDark: Boolean,
    base: Float,
    color: Color = if (isDark) Color.Black else Color.White,
) {
    val clear = base * lerp(1f, 0.3f, LiquidGlassLook.clearing)
    val frost = LiquidGlassLook.frosting
    if (!isDark && color == Color.White) {
        drawRect(color.copy(alpha = lerp(clear, maxOf(base, TINTED_LIGHT_ALPHA), frost)))
        return
    }
    drawRect(color.copy(alpha = clear * (1f - frost)))
    if (frost > 0f) {
        drawRect(
            if (isDark) {
                TintedDarkVeil.copy(alpha = TINTED_DARK_ALPHA * frost)
            } else {
                Color.White.copy(alpha = TINTED_LIGHT_ALPHA * frost)
            },
        )
    }
}

@Composable
fun rememberBackdrop(backgroundColor: Color): LayerBackdrop =
    rememberLayerBackdrop {
        drawRect(backgroundColor)
        drawContent()
    }

class GlassInteraction(
    private val animationScope: CoroutineScope,
) {
    private val pressSpec = spring<Float>(dampingRatio = 0.5f, stiffness = 300f, visibilityThreshold = 0.001f)
    private val pressAnimation = Animatable(0f, 0.001f)

    val pressProgress: Float get() = pressAnimation.value

    var touchPosition by mutableStateOf(Offset.Zero)
        private set

    suspend fun detectPress(pointer: PointerInputScope) =
        with(pointer) {
            inspectDragGestures(
                onDragStart = { down ->
                    touchPosition = down.position
                    animationScope.launch { pressAnimation.animateTo(1f, pressSpec) }
                },
                onDragEnd = { animationScope.launch { pressAnimation.animateTo(0f, pressSpec) } },
                onDragCancel = { animationScope.launch { pressAnimation.animateTo(0f, pressSpec) } },
            ) { change, _ ->
                touchPosition = change.position
            }
        }
}

@Composable
fun rememberGlassInteraction(): GlassInteraction {
    val scope = rememberCoroutineScope()
    return remember(scope) { GlassInteraction(scope) }
}

@Composable
fun Modifier.drawInteractiveGlass(
    isDark: Boolean,
    backdrop: LayerBackdrop,
    layer: GraphicsLayer?,
    luminance: () -> Float,
    shape: Shape,
    interaction: GlassInteraction?,
    pressedScale: Float = 1.12f,
    highlight: Highlight = Highlight.Default,
    blurScale: Float = 1f,
    extraBlurDp: Dp = 0.dp,
    brightnessOffset: Float = 0f,
    refractionHeightFactor: Float = 4f,
    refractionAmountFactor: Float = 2f,
    minScrim: Float = 0.12f,
    maxScrim: Float = 0.5f,
    lensHeight: Dp? = null,
    lensAmount: Dp? = null,
    innerShadow: InnerShadow? = null,
    accentColor: Color = Color.Transparent,
    outlineAlpha: Float = 0.34f,
    showBorder: Boolean = true,
    borderWidth: Dp = 1.15.dp,
): Modifier {
    return this
        .drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                val l = (luminance() * 2f - 1f).let { sign(it) * it * it }
                val press = interaction?.pressProgress ?: 0f
                vibrancy()
                colorControls(
                    brightness = 0.05f + brightnessOffset,
                    contrast = 1f,
                    saturation = 1.5f,
                )
                val lumBlurPx = if (l > 0f) {
                    lerp(8f.dp.toPx(), 16f.dp.toPx(), l)
                } else {
                    lerp(8f.dp.toPx(), 2f.dp.toPx(), -l)
                }
                blur(
                    radius = lumBlurPx * blurScale * LiquidGlassLook.blurFactor +
                        extraBlurDp.toPx() +
                        2f.dp.toPx() * press,
                )
                lens(
                    refractionHeight = lensHeight?.toPx()
                        ?: (size.minDimension / refractionHeightFactor + 2f.dp.toPx() * press),
                    refractionAmount = lensAmount?.toPx()
                        ?: (size.minDimension / refractionAmountFactor),
                    depthEffect = false,
                    chromaticAberration = false,
                )
            },
            highlight = { if (showBorder) highlight else null },
            innerShadow = { innerShadow },
            onDrawBackdrop = { drawBackdrop ->
                if (layer != null) {
                    layer.record { drawBackdrop() }
                    drawLayer(layer)
                } else {
                    drawBackdrop()
                }
            },
            onDrawSurface = {
                val base = lerp(minScrim, maxScrim, ((luminance() - 0.3f) / 0.5f).coerceIn(0f, 1f))
                drawGlassVeil(isDark, base)

                val press = interaction?.pressProgress ?: 0f
                if (press > 0f) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.18f * press),
                                Color.Transparent,
                            ),
                            center = interaction?.touchPosition ?: center,
                            radius = (size.minDimension * 1.2f).coerceAtLeast(1f),
                        ),
                        blendMode = BlendMode.Plus,
                    )
                }
            },
            layerBlock = if (interaction != null) {
                {
                    val scale = lerp(1f, pressedScale, interaction.pressProgress)
                    scaleX = scale
                    scaleY = scale
                }
            } else {
                null
            },
        )
        .then(
            if (interaction != null) {
                Modifier.pointerInput(interaction) { interaction.detectPress(this) }
            } else {
                Modifier
            },
        )
}

@Composable
fun Modifier.stableLiquidGlass(
    layer: GraphicsLayer,
    luminance: Float,
    shape: Shape,
    interaction: GlassInteraction?,
    pressedScale: Float = 1.04f,
    minScrim: Float = 0.12f,
    maxScrim: Float = 0.5f,
    blurScale: Float = 1f,
    extraBlurDp: Dp = 0.dp,
    brightnessOffset: Float = 0f,
    accentColor: Color = Color.Transparent,
    outlineAlpha: Float = 0.34f,
    showBorder: Boolean = true,
    borderWidth: Dp = 1.15.dp,
): Modifier {
    val backdrop = LocalBackdrop.current ?: return this
    val isDarkTheme = LocalIsDarkTheme.current
    val currentLuminance by rememberUpdatedState(luminance)

    return this.drawInteractiveGlass(
        isDark = isDarkTheme,
        backdrop = backdrop,
        layer = layer,
        luminance = { currentLuminance },
        shape = shape,
        interaction = interaction,
        pressedScale = pressedScale,
        blurScale = blurScale,
        extraBlurDp = extraBlurDp,
        brightnessOffset = brightnessOffset,
        minScrim = minScrim,
        maxScrim = maxScrim,
        accentColor = accentColor,
        outlineAlpha = outlineAlpha,
        showBorder = showBorder,
        borderWidth = borderWidth,
    )
}

class DampedDragAnimation(
    private val animationScope: CoroutineScope,
    val initialValue: Float,
    val valueRange: ClosedRange<Float>,
    val visibilityThreshold: Float = 0.001f,
    val initialScale: Float = 1f,
    val pressedScale: Float = 76f / 56f,
    val onDragStarted: DampedDragAnimation.(position: Offset) -> Unit = {},
    val onDragStopped: DampedDragAnimation.() -> Unit = {},
    val onDrag: DampedDragAnimation.(size: IntSize, dragAmount: Offset) -> Unit = { _, _ -> },
) {
    private val valueAnimationSpec = spring<Float>(1f, 1000f, visibilityThreshold)
    private val velocityAnimationSpec = spring<Float>(0.5f, 300f, visibilityThreshold * 10f)
    private val pressProgressAnimationSpec = spring<Float>(1f, 1000f, 0.001f)
    private val scaleXAnimationSpec = spring<Float>(0.6f, 250f, 0.001f)
    private val scaleYAnimationSpec = spring<Float>(0.7f, 250f, 0.001f)

    private val valueAnimation = Animatable(initialValue, visibilityThreshold)
    private val velocityAnimation = Animatable(0f, 5f)
    private val pressProgressAnimation = Animatable(0f, 0.001f)
    private val scaleXAnimation = Animatable(initialScale, 0.001f)
    private val scaleYAnimation = Animatable(initialScale, 0.001f)

    private val mutatorMutex = MutatorMutex()
    private val velocityTracker = VelocityTracker()

    val value: Float get() = valueAnimation.value
    val targetValue: Float get() = valueAnimation.targetValue
    val pressProgress: Float get() = pressProgressAnimation.value
    val scaleX: Float get() = scaleXAnimation.value
    val scaleY: Float get() = scaleYAnimation.value
    val velocity: Float get() = velocityAnimation.value

    val modifier: Modifier =
        Modifier.pointerInput(Unit) {
            inspectDragGestures(
                onDragStart = { down ->
                    onDragStarted(down.position)
                    press()
                },
                onDragEnd = {
                    onDragStopped()
                    release()
                },
                onDragCancel = {
                    onDragStopped()
                    release()
                },
            ) { _, dragAmount ->
                onDrag(size, dragAmount)
            }
        }

    fun press() {
        velocityTracker.resetTracking()
        animationScope.launch {
            launch { pressProgressAnimation.animateTo(1f, pressProgressAnimationSpec) }
            launch { scaleXAnimation.animateTo(pressedScale, scaleXAnimationSpec) }
            launch { scaleYAnimation.animateTo(pressedScale, scaleYAnimationSpec) }
        }
    }

    fun release() {
        animationScope.launch {
            withFrameNanos {}
            if (value != targetValue) {
                val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.001f)
                val threshold = span * 0.025f
                snapshotFlow { valueAnimation.value }
                    .filter { abs(it - valueAnimation.targetValue) < threshold }
                    .first()
            }
            launch { pressProgressAnimation.animateTo(0f, pressProgressAnimationSpec) }
            launch { scaleXAnimation.animateTo(initialScale, scaleXAnimationSpec) }
            launch { scaleYAnimation.animateTo(initialScale, scaleYAnimationSpec) }
        }
    }

    fun updateValue(value: Float) {
        val target = value.coerceIn(valueRange.start, valueRange.endInclusive)
        animationScope.launch {
            valueAnimation.animateTo(target, valueAnimationSpec) { updateVelocity() }
        }
    }

    fun animateToValue(value: Float) {
        animationScope.launch {
            mutatorMutex.mutate {
                press()
                val target = value.coerceIn(valueRange.start, valueRange.endInclusive)
                launch { valueAnimation.animateTo(target, valueAnimationSpec) }
                if (velocity != 0f) {
                    launch { velocityAnimation.animateTo(0f, velocityAnimationSpec) }
                }
                release()
            }
        }
    }

    private fun updateVelocity() {
        velocityTracker.addPosition(SystemClock.uptimeMillis(), Offset(value, 0f))
        val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.001f)
        val targetVelocity = velocityTracker.calculateVelocity().x / span
        animationScope.launch { velocityAnimation.animateTo(targetVelocity, velocityAnimationSpec) }
    }
}

internal suspend fun PointerInputScope.inspectDragGestures(
    onDragStart: (down: PointerInputChange) -> Unit = {},
    onDragEnd: (change: PointerInputChange) -> Unit = {},
    onDragCancel: () -> Unit = {},
    onDrag: (change: PointerInputChange, dragAmount: Offset) -> Unit,
) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        val down = awaitFirstDown(requireUnconsumed = false)
        onDragStart(down)
        onDrag(down, Offset.Zero)
        val upEvent = drag(
            pointerId = down.id,
            onDrag = { onDrag(it, it.positionChange()) },
        )
        if (upEvent == null) {
            onDragCancel()
        } else {
            onDragEnd(upEvent)
        }
    }
}

private suspend fun AwaitPointerEventScope.drag(
    pointerId: PointerId,
    onDrag: (PointerInputChange) -> Unit,
): PointerInputChange? {
    val isPointerUp = currentEvent.changes.fastFirstOrNull { it.id == pointerId }?.pressed != true
    if (isPointerUp) return null
    var pointer = pointerId
    while (true) {
        val change = awaitDragOrUp(pointer) ?: return null
        if (change.isConsumed) return null
        if (change.changedToUpIgnoreConsumed()) return change
        onDrag(change)
        pointer = change.id
    }
}

private suspend fun AwaitPointerEventScope.awaitDragOrUp(
    pointerId: PointerId,
): PointerInputChange? {
    var pointer = pointerId
    while (true) {
        val event = awaitPointerEvent()
        val dragEvent = event.changes.fastFirstOrNull { it.id == pointer } ?: return null
        if (dragEvent.changedToUpIgnoreConsumed()) {
            val otherDown = event.changes.fastFirstOrNull { it.pressed }
            if (otherDown == null) {
                return dragEvent
            } else {
                pointer = otherDown.id
            }
        } else {
            val hasDragged = dragEvent.previousPosition != dragEvent.position
            if (hasDragged) {
                return dragEvent
            }
        }
    }
}
