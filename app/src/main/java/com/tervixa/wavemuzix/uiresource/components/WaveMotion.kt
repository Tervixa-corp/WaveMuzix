package com.tervixa.wavemuzix.uiresource.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.tervixa.wavemuzix.data.SettingsManager

object WaveMotion {
    val EmphasizedDecel = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val EmphasizedAccel = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
    val StandardSmooth = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

    val OverlayEnterSpring = spring<IntOffset>(
        dampingRatio = 0.86f,
        stiffness = 380f,
    )

    val PressSpring = spring<Float>(
        dampingRatio = 0.68f,
        stiffness = 620f,
    )

    fun <T> spatialSpring(
        dampingRatio: Float = 0.80f,
        stiffness: Float = 380f,
    ) = spring<T>(dampingRatio = dampingRatio, stiffness = stiffness)

    fun <T> effectsSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium,
    )
}

fun Modifier.modernPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.965f,
    enabled: Boolean = true,
): Modifier = composed {
    if (!enabled || SettingsManager.reactiveDisableHeavyAnimations) {
        return@composed this
    }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = WaveMotion.PressSpring,
        label = "modernPressScale",
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

fun Modifier.modernCardSurface(
    shape: Shape,
    isDark: Boolean,
    containerColor: Color,
    borderColor: Color = if (isDark) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.06f),
    lightShadowElevation: Dp = 6.dp,
    borderWidth: Dp = 0.75.dp,
): Modifier = this
    .then(
        if (!isDark && lightShadowElevation > 0.dp) {
            Modifier.shadow(
                elevation = lightShadowElevation,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.05f),
                spotColor = Color.Black.copy(alpha = 0.07f),
                clip = false,
            )
        } else {
            Modifier
        },
    )
    .clip(shape)
    .background(containerColor, shape)
    .border(borderWidth, borderColor, shape)
