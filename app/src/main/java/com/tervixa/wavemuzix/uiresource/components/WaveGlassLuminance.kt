package com.tervixa.wavemuzix.uiresource.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlin.math.abs

private const val SAMPLE_SIZE = 5
private const val SAMPLE_INTERVAL_MS = 2_500L
private const val LUMINANCE_CHANGE_THRESHOLD = 0.02f

@Composable
fun rememberGlassLuminance(
    source: GraphicsLayer,
    enabled: Boolean = true,
): State<Float> {
    val isDark = LocalIsDarkTheme.current
    val initialLuminance = if (isDark) 0.35f else 0.72f
    val luminance = remember { Animatable(initialLuminance) }
    val sampleLayer = rememberGraphicsLayer()
    val lifecycleOwner = LocalLifecycleOwner.current
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current

    LaunchedEffect(source, enabled, lifecycleOwner) {
        if (!enabled) return@LaunchedEffect
        val pixels = IntArray(SAMPLE_SIZE * SAMPLE_SIZE)
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                try {
                    val srcW = source.size.width
                    val srcH = source.size.height
                    if (srcW > 0 && srcH > 0) {
                        sampleLayer.record(density = density, layoutDirection = layoutDirection, size = IntSize(SAMPLE_SIZE, SAMPLE_SIZE)) {
                            scale(
                                scaleX = SAMPLE_SIZE.toFloat() / srcW.toFloat(),
                                scaleY = SAMPLE_SIZE.toFloat() / srcH.toFloat(),
                                pivot = androidx.compose.ui.geometry.Offset.Zero,
                            ) {
                                drawLayer(source)
                            }
                        }
                        val bitmap = sampleLayer.toImageBitmap()
                        bitmap.readPixels(
                            buffer = pixels,
                            startX = 0,
                            startY = 0,
                            width = SAMPLE_SIZE,
                            height = SAMPLE_SIZE,
                        )
                        var sum = 0.0
                        for (argb in pixels) {
                            val c = Color(argb)
                            sum += 0.2126 * c.red + 0.7152 * c.green + 0.0722 * c.blue
                        }
                        val target = (sum / pixels.size).toFloat().coerceIn(0.3f, 0.8f)
                        if (abs(target - luminance.targetValue) >= LUMINANCE_CHANGE_THRESHOLD) {
                            luminance.animateTo(target, animationSpec = tween(500))
                        }
                    }
                } catch (_: Throwable) {

                }
                delay(SAMPLE_INTERVAL_MS)
            }
        }
    }

    return luminance.asState()
}
