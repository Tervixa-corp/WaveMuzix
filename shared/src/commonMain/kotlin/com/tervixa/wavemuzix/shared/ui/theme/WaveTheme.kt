package com.tervixa.wavemuzix.shared.ui.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tervixa.wavemuzix.shared.data.AppThemeMode
import com.tervixa.wavemuzix.shared.platform.ApplyPlatformSystemBars
import com.tervixa.wavemuzix.shared.platform.MotionProfile
import com.tervixa.wavemuzix.shared.platform.currentMotionProfile
import com.tervixa.wavemuzix.shared.platform.platformDynamicColorScheme

val LocalWaveIsDark = compositionLocalOf { true }
val LocalWaveReduceMotion = compositionLocalOf { false }

object WaveColors {
    // Dark tonal hierarchy (shadow-free, zero neon glows)
    val DarkBackground = Color(0xFF0E0E11)
    val DarkSurface = Color(0xFF141418)
    val DarkSurfaceContainer = Color(0xFF1A1A20)
    val DarkSurfaceContainerHigh = Color(0xFF22222A)
    val DarkOnSurface = Color(0xFFF3F3F7)
    val DarkOnSurfaceVariant = Color(0xFFA0A0AE)
    val DarkPrimary = Color(0xFF8B9DFF)
    val DarkOnPrimary = Color(0xFF11183A)
    val DarkOutline = Color(0xFFFFFFFF).copy(alpha = 0.08f)

    // Light tonal hierarchy (soft ambient elevation)
    val LightBackground = Color(0xFFFAF9FD)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceContainer = Color(0xFFF3F2F8)
    val LightSurfaceContainerHigh = Color(0xFFEAE8F2)
    val LightOnSurface = Color(0xFF14141A)
    val LightOnSurfaceVariant = Color(0xFF5D5D6C)
    val LightPrimary = Color(0xFF4C5FE0)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightOutline = Color(0xFF000000).copy(alpha = 0.07f)
}

val WaveDarkColorScheme = darkColorScheme(
    primary = WaveColors.DarkPrimary,
    onPrimary = WaveColors.DarkOnPrimary,
    background = WaveColors.DarkBackground,
    onBackground = WaveColors.DarkOnSurface,
    surface = WaveColors.DarkSurface,
    onSurface = WaveColors.DarkOnSurface,
    surfaceVariant = WaveColors.DarkSurfaceContainer,
    onSurfaceVariant = WaveColors.DarkOnSurfaceVariant,
    surfaceContainer = WaveColors.DarkSurfaceContainer,
    surfaceContainerHigh = WaveColors.DarkSurfaceContainerHigh,
    outline = WaveColors.DarkOutline
)

val WaveAmoledColorScheme = WaveDarkColorScheme.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    surfaceContainer = Color(0xFF101014),
    surfaceContainerHigh = Color(0xFF141418)
)

val WaveLightColorScheme = lightColorScheme(
    primary = WaveColors.LightPrimary,
    onPrimary = WaveColors.LightOnPrimary,
    background = WaveColors.LightBackground,
    onBackground = WaveColors.LightOnSurface,
    surface = WaveColors.LightSurface,
    onSurface = WaveColors.LightOnSurface,
    surfaceVariant = WaveColors.LightSurfaceContainer,
    onSurfaceVariant = WaveColors.LightOnSurfaceVariant,
    surfaceContainer = WaveColors.LightSurfaceContainer,
    surfaceContainerHigh = WaveColors.LightSurfaceContainerHigh,
    outline = WaveColors.LightOutline
)

val WaveShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

val WavePillShape: Shape = CircleShape

val WaveTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

object WaveMotion {
    val EmphasizedDecel = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val EmphasizedAccel = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
    val StandardSmooth = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

    val OverlayEnterSpring = spring<IntOffset>(
        dampingRatio = 0.86f,
        stiffness = 380f
    )

    val PressSpring = spring<Float>(
        dampingRatio = 0.68f,
        stiffness = 620f
    )

    fun overlayEnter(
        reduceMotion: Boolean,
        profile: MotionProfile = currentMotionProfile()
    ): EnterTransition = when {
        reduceMotion -> EnterTransition.None
        profile == MotionProfile.DESKTOP_FAST -> fadeIn(tween(110, easing = EmphasizedDecel))
        else -> slideInVertically(
            initialOffsetY = { it },
            animationSpec = OverlayEnterSpring
        ) + fadeIn(tween(220, easing = EmphasizedDecel)) +
            scaleIn(initialScale = 0.97f, animationSpec = tween(260, easing = EmphasizedDecel))
    }

    fun overlayExit(
        reduceMotion: Boolean,
        profile: MotionProfile = currentMotionProfile()
    ): ExitTransition = when {
        reduceMotion -> ExitTransition.None
        profile == MotionProfile.DESKTOP_FAST -> fadeOut(tween(90, easing = EmphasizedAccel))
        else -> slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(240, easing = EmphasizedAccel)
        ) + fadeOut(tween(180, easing = EmphasizedAccel))
    }
}

/**
 * Skiko / HWUI hairline parity helper:
 * Uses crisp 0.75.dp on >= 2x displays (Android, iOS, macOS Retina) and snaps to 1.dp on
 * 1x/1.25x/1.5x Windows/Linux monitors so hairlines never drop or shimmer.
 */
@Composable
fun waveHairlineWidth(): Dp {
    val density = LocalDensity.current.density
    return if (density >= 2.0f) 0.75.dp else 1.dp
}

/**
 * Enforces WaveMuzix v2.0.0 Skiko + HWUI surface parity:
 * Light Mode: soft ambient shadow (no neon) -> clip -> background -> hairline border.
 * Dark Mode: 0.dp shadow (skipped completely) -> clip -> tonal surface -> subtle white hairline.
 */
fun Modifier.waveCardSurface(
    shape: Shape = RoundedCornerShape(24.dp),
    containerColor: Color,
    isDark: Boolean,
    lightElevation: Dp = 6.dp
): Modifier = composed {
    val hairline = waveHairlineWidth()
    val borderColor = if (isDark) WaveColors.DarkOutline else WaveColors.LightOutline
    val shadowModifier = if (!isDark && lightElevation > 0.dp) {
        Modifier.shadow(
            elevation = lightElevation,
            shape = shape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = 0.06f),
            spotColor = Color.Black.copy(alpha = 0.08f)
        )
    } else {
        Modifier
    }
    this
        .then(shadowModifier)
        .clip(shape)
        .background(containerColor, shape)
        .border(hairline, borderColor, shape)
}

fun Modifier.modernPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.965f,
    enabled: Boolean = true
): Modifier = composed {
    if (!enabled || LocalWaveReduceMotion.current) return@composed this
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = WaveMotion.PressSpring,
        label = "modernPressScale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun WaveMuzixTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    useDynamicColor: Boolean = true,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK, AppThemeMode.AMOLED -> true
    }

    val dynamicScheme = if (useDynamicColor) platformDynamicColorScheme(isDark) else null
    val colorScheme = when {
        themeMode == AppThemeMode.AMOLED -> WaveAmoledColorScheme
        dynamicScheme != null -> dynamicScheme
        isDark -> WaveDarkColorScheme
        else -> WaveLightColorScheme
    }

    ApplyPlatformSystemBars(isDarkTheme = isDark)

    CompositionLocalProvider(
        LocalWaveIsDark provides isDark,
        LocalWaveReduceMotion provides reduceMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = WaveTypography,
            shapes = WaveShapes,
            content = content
        )
    }
}
