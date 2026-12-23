package com.tervixa.wavemuzix.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private object LongPressOnlyIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        LongPressIndicationNode(interactionSource)

    override fun hashCode(): Int = -109482716
    override fun equals(other: Any?): Boolean = other === this

    private class LongPressIndicationNode(
        private val interactionSource: InteractionSource,
    ) : Modifier.Node(), DrawModifierNode {
        private var isLongPressed = false
        private var holdJob: Job? = null

        override fun onAttach() {
            coroutineScope.launch {
                interactionSource.interactions.collect { interaction ->
                    when (interaction) {
                        is PressInteraction.Press -> {
                            holdJob?.cancel()
                            holdJob = coroutineScope.launch {
                                delay(220L)
                                isLongPressed = true
                                invalidateDraw()
                            }
                        }
                        is PressInteraction.Release,
                        is PressInteraction.Cancel -> {
                            holdJob?.cancel()
                            if (isLongPressed) {
                                isLongPressed = false
                                invalidateDraw()
                            }
                        }
                    }
                }
            }
        }

        override fun ContentDrawScope.draw() {
            drawContent()
            if (isLongPressed) {
                drawRect(color = Color.White.copy(alpha = 0.08f))
            }
        }
    }
}

val WaveShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(20.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val DarkColorScheme = darkColorScheme(
    primary = AccentPrimary,
    secondary = AccentSecondary,
    tertiary = Pink80,
    background = Color(0xFF0E0E10),
    surface = Color(0xFF141417),
    surfaceContainer = Color(0xFF1A1A1E),
    surfaceContainerHigh = Color(0xFF222228),
    surfaceContainerHighest = Color(0xFF2B2B33),
    onPrimary = TextPrimary,
    onSecondary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = Color(0xFFA8A8B3),
    surfaceVariant = SurfaceVariant,
    outlineVariant = Color(0xFF282830),
)

private val AmoledColorScheme = darkColorScheme(
    primary = AccentPrimary,
    secondary = AccentSecondary,
    tertiary = Pink80,
    background = Color.Black,
    surface = Color.Black,
    surfaceContainer = Color(0xFF0A0A0C),
    surfaceContainerHigh = Color(0xFF141418),
    surfaceContainerHighest = Color(0xFF1E1E24),
    onPrimary = TextPrimary,
    onSecondary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = Color(0xFFA8A8B3),
    surfaceVariant = Color(0xFF121216),
    outlineVariant = Color(0xFF262630),
)

private val LightColorScheme = lightColorScheme(
    primary = AccentPrimary,
    secondary = AccentSecondary,
    tertiary = Pink40,
    background = Color(0xFFFAFAFA),
    surface = Color(0xFFF4F4F6),
    surfaceContainer = Color(0xFFEEEEF2),
    surfaceContainerHigh = Color(0xFFE6E6EC),
    surfaceContainerHighest = Color(0xFFDDDDE5),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF1B1B1B),
    onSurface = Color(0xFF1B1B1B),
    onSurfaceVariant = Color(0xFF4E4E5A),
    surfaceVariant = Color(0xFFE4E4EA),
    outlineVariant = Color(0xFFD0D0DA),
)

@Composable
fun WaveMuzixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    amoledTheme: Boolean = false,
    accentColor: Color = AccentPrimary,
    themeColorSource: String = "Default",
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val useDynamicWallpaper = themeColorSource == "Dynamic Wallpaper" && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val colorScheme = when {
        useDynamicWallpaper && amoledTheme -> dynamicDarkColorScheme(context).copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceContainer = Color(0xFF0A0A0C),
        )
        useDynamicWallpaper && darkTheme -> dynamicDarkColorScheme(context).copy(
            background = DeepBlack,
            surface = SoftBlack,
        )
        useDynamicWallpaper && !darkTheme -> dynamicLightColorScheme(context).copy(
            background = Color(0xFFFAFAFA),
        )
        amoledTheme -> {
            val isAlbumArt = themeColorSource == "Album Art"
            val p = when {
                themeColorSource == "Custom" -> accentColor
                isAlbumArt -> com.tervixa.wavemuzix.data.MusicPlayer.accentColors.firstOrNull() ?: accentColor
                else -> AccentPrimary
            }
            val onP = if (isAlbumArt && p.luminance() > 0.55f) Color.Black else AmoledColorScheme.onPrimary
            AmoledColorScheme.copy(primary = p, onPrimary = onP)
        }
        darkTheme -> {
            val isAlbumArt = themeColorSource == "Album Art"
            val p = when {
                themeColorSource == "Custom" -> accentColor
                isAlbumArt -> com.tervixa.wavemuzix.data.MusicPlayer.accentColors.firstOrNull() ?: accentColor
                else -> AccentPrimary
            }
            val onP = if (isAlbumArt && p.luminance() > 0.55f) Color.Black else DarkColorScheme.onPrimary
            DarkColorScheme.copy(primary = p, onPrimary = onP)
        }
        else -> {
            val isAlbumArt = themeColorSource == "Album Art"
            val p = when {
                themeColorSource == "Custom" -> accentColor
                isAlbumArt -> com.tervixa.wavemuzix.data.MusicPlayer.accentColors.firstOrNull() ?: accentColor
                else -> AccentPrimary
            }
            val onP = if (isAlbumArt && p.luminance() > 0.55f) Color.Black else LightColorScheme.onPrimary
            LightColorScheme.copy(primary = p, onPrimary = onP)
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = Color.Transparent.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    val poppinsFontFamily = if (com.tervixa.wavemuzix.data.SettingsManager.reactiveUseSystemFont) {
        androidx.compose.ui.text.font.FontFamily.Default
    } else {
        rememberPoppinsFontFamily()
    }
    val appTypography = buildWaveTypography(
        fontFamily = poppinsFontFamily,
        colorScheme = colorScheme,
        textScale = com.tervixa.wavemuzix.data.SettingsManager.reactiveTextSizeScale,
    )

    CompositionLocalProvider(
        LocalPoppinsFontFamily provides poppinsFontFamily,
        com.tervixa.wavemuzix.uiresource.components.LocalIsDarkTheme provides darkTheme,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = WaveShapes,
            typography = appTypography,
        ) {
            CompositionLocalProvider(
                LocalIndication provides LongPressOnlyIndication,
                content = content,
            )
        }
    }
}

/**
 * Forces dark typography/icon tokens on immersive artwork-backed screens
 * (PlayerScreen, QueueScreen, PlaylistScreen, ArtistScreen) even when the app is in Light Mode.
 */
@Composable
fun ForceDarkContent(
    accentColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable () -> Unit,
) {
    val darkScheme = DarkColorScheme.copy(primary = accentColor)
    val darkTypography = buildWaveTypography(colorScheme = darkScheme, forceDark = true)
    CompositionLocalProvider(
        com.tervixa.wavemuzix.uiresource.components.LocalIsDarkTheme provides true,
    ) {
        MaterialTheme(
            colorScheme = darkScheme,
            shapes = WaveShapes,
            typography = darkTypography,
            content = content,
        )
    }
}
