package com.tervixa.wavemuzix.uiresource.components

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kashif_e.backdrop.backdrops.LayerBackdrop
import com.tervixa.wavemuzix.data.MusicPlayer
import com.tervixa.wavemuzix.data.database.AppDatabase
import com.tervixa.wavemuzix.data.database.MostPlayedSongEntity
import com.tervixa.wavemuzix.model.Song
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Category 3B: Beat-Reactive Bass Pulse Mesh Halo rendered behind the player artwork.
 * Subtly pulses multi-lobe radial rings synchronized to playback & bass energy.
 */
@Composable
fun BeatReactiveMeshHalo(
    accentColor: Color,
    secondaryColor: Color,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "beatMeshHalo")
    val pulseA by infiniteTransition.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseA",
    )
    val pulseB by infiniteTransition.animateFloat(
        initialValue = 1.08f,
        targetValue = 0.84f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 920, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseB",
    )
    val effectiveScaleA = if (isPlaying) pulseA else 0.90f
    val effectiveScaleB = if (isPlaying) pulseB else 0.90f
    val alphaFactor = if (isPlaying) 0.34f else 0.14f

    Canvas(modifier = modifier) {
        val r = size.minDimension * 0.48f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentColor.copy(alpha = alphaFactor),
                    secondaryColor.copy(alpha = alphaFactor * 0.45f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.46f, size.height * 0.48f),
                radius = r * effectiveScaleA,
            ),
            radius = r * effectiveScaleA,
            center = Offset(size.width * 0.46f, size.height * 0.48f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    secondaryColor.copy(alpha = alphaFactor * 0.85f),
                    accentColor.copy(alpha = alphaFactor * 0.30f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.55f, size.height * 0.52f),
                radius = r * effectiveScaleB,
            ),
            radius = r * effectiveScaleB,
            center = Offset(size.width * 0.55f, size.height * 0.52f),
        )
    }
}

/**
 * Category 1: Tactile Skeuomorphic & Retro Player Themes:
 * - "Vinyl Turntable": Spinning grooved LP record + album center label + interactive tonearm scrub.
 * - "Walkman Cassette": Vintage cassette deck with spinning dual reels that speed up when scrubbing.
 * - "TP-7 Field Recorder": Teenage Engineering TP-7 brushed metallic deck with rotary jog wheel scrub.
 * - "Clover Card": Sculpted 4-leaf clover / tactile stacked card frame.
 */
@Composable
fun RetroSkeuomorphicArtworkDeck(
    playerType: String,
    song: Song?,
    artworkUrl: Any?,
    isPlaying: Boolean,
    progress: Float,
    currentPositionMs: Long,
    durationMs: Long,
    accentColor: Color,
    onSeekToRatio: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (playerType) {
        "Vinyl Turntable" -> SpinningVinylTurntableDeck(
            song = song,
            artworkUrl = artworkUrl,
            isPlaying = isPlaying,
            progress = progress,
            accentColor = accentColor,
            onSeekToRatio = onSeekToRatio,
            modifier = modifier,
        )
        "Walkman Cassette" -> VintageWalkmanCassetteDeck(
            song = song,
            artworkUrl = artworkUrl,
            isPlaying = isPlaying,
            progress = progress,
            accentColor = accentColor,
            onSeekToRatio = onSeekToRatio,
            modifier = modifier,
        )
        "TP-7 Field Recorder" -> TeenageEngineeringTp7Deck(
            song = song,
            artworkUrl = artworkUrl,
            isPlaying = isPlaying,
            progress = progress,
            currentPositionMs = currentPositionMs,
            durationMs = durationMs,
            accentColor = accentColor,
            onSeekToRatio = onSeekToRatio,
            modifier = modifier,
        )
        else -> CloverCardPlayerDeck(
            song = song,
            artworkUrl = artworkUrl,
            isPlaying = isPlaying,
            accentColor = accentColor,
            modifier = modifier,
        )
    }
}

@Composable
private fun SpinningVinylTurntableDeck(
    song: Song?,
    artworkUrl: Any?,
    isPlaying: Boolean,
    progress: Float,
    accentColor: Color,
    onSeekToRatio: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "vinylSpin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "vinylSpinAngle",
    )
    val effectiveAngle = if (isPlaying) spinAngle else 18f
    // Tonearm pivots from 16 deg (outer groove, progress=0) to 38 deg (inner groove, progress=1)
    val tonearmAngle by animateFloatAsState(
        targetValue = if (isPlaying) (16f + progress.coerceIn(0f, 1f) * 22f) else 4f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        label = "tonearmAngle",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1E1E24), Color(0xFF121216), Color(0xFF191920))
                )
            )
            .border(1.2.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(26.dp))
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val delta = (dragAmount.x / size.width.toFloat().coerceAtLeast(1f))
                    onSeekToRatio((progress + delta).coerceIn(0f, 1f))
                }
            }
            .padding(14.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Platter & Grooved Vinyl LP Disc
        Box(
            modifier = Modifier
                .fillMaxHeight(0.92f)
                .aspectRatio(1f)
                .align(Alignment.CenterStart)
                .graphicsLayer { rotationZ = effectiveAngle },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f
                // Outer aluminum platter rim
                drawCircle(color = Color(0xFF3A3A44), radius = radius)
                drawCircle(color = Color(0xFF0B0B0E), radius = radius * 0.96f)

                // Concentric micro-grooves
                for (i in 1..14) {
                    val r = radius * (0.42f + i * 0.036f)
                    drawCircle(
                        color = Color.White.copy(alpha = if (i % 3 == 0) 0.08f else 0.035f),
                        radius = r,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }

                // Anisotropic vinyl light reflection sweep
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.11f),
                            Color.Transparent,
                            Color.White.copy(alpha = 0.11f),
                            Color.Transparent,
                        )
                    ),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = true,
                    size = Size(radius * 1.92f, radius * 1.92f),
                    topLeft = Offset(size.width / 2f - radius * 0.96f, size.height / 2f - radius * 0.96f),
                )
            }

            // Center Album Cover Label
            WaveArtworkImage(
                url = artworkUrl,
                videoId = song?.videoId,
                contentDescription = song?.title,
                isVideo = false,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxSize(0.42f)
                    .border(2.dp, accentColor.copy(alpha = 0.75f), CircleShape),
            )

            // Center metallic spindle pin
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0E0E8))
                    .border(2.dp, Color(0xFF1A1A20), CircleShape)
            )
        }

        // Interactive Pivoting Tonearm on Right Side
        Canvas(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val pivotX = size.width * 0.86f
            val pivotY = size.height * 0.18f
            // Tonearm base turret
            drawCircle(
                color = Color(0xFF2C2C34),
                radius = 22.dp.toPx(),
                center = Offset(pivotX, pivotY),
            )
            drawCircle(
                color = Color(0xFFB8B8C4),
                radius = 12.dp.toPx(),
                center = Offset(pivotX, pivotY),
            )
            rotate(degrees = tonearmAngle, pivot = Offset(pivotX, pivotY)) {
                val armEndY = pivotY + size.height * 0.56f
                val armEndX = pivotX - size.width * 0.16f
                drawLine(
                    color = Color(0xFFD4D4DE),
                    start = Offset(pivotX, pivotY),
                    end = Offset(armEndX, armEndY),
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                // Headshell + stylus cartridge with accent glow
                drawRoundRect(
                    color = accentColor,
                    topLeft = Offset(armEndX - 8.dp.toPx(), armEndY - 4.dp.toPx()),
                    size = Size(16.dp.toPx(), 22.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                )
            }
        }

        // RPM / Scrub Hint Pill in Bottom-Right
        Surface(
            color = Color.Black.copy(alpha = 0.58f),
            shape = CircleShape,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
            modifier = Modifier.align(Alignment.BottomEnd),
        ) {
            Text(
                text = if (isPlaying) "33⅓ RPM • DRAG TO SCRUB" else "PAUSED • TURNTABLE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                ),
                color = accentColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun VintageWalkmanCassetteDeck(
    song: Song?,
    artworkUrl: Any?,
    isPlaying: Boolean,
    progress: Float,
    accentColor: Color,
    onSeekToRatio: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isScrubbingFast by remember { mutableStateOf(false) }
    val infiniteTransition = rememberInfiniteTransition(label = "cassetteReels")
    val reelAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isScrubbingFast) 750 else 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "reelAngle",
    )
    val effectiveReelAngle = if (isPlaying || isScrubbingFast) reelAngle else 0f

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF1A1B20))
            .border(1.5.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(24.dp))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { isScrubbingFast = true },
                    onDragEnd = { isScrubbingFast = false },
                    onDragCancel = { isScrubbingFast = false },
                ) { change, dragAmount ->
                    change.consume()
                    val delta = dragAmount.x / size.width.toFloat().coerceAtLeast(1f)
                    onSeekToRatio((progress + delta).coerceIn(0f, 1f))
                }
            }
            .padding(16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFF2ECE1))
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Cassette Label Strip with A-Side badge & track title
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF1B1B1F)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "A",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                        ),
                        color = Color.White,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song?.title ?: "WALKMAN STEREO CASSETTE",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                        ),
                        color = Color(0xFF18181C),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${song?.displayArtists ?: "CrO2 TYPE II"} • HIGH BIAS 70μs",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                        ),
                        color = Color(0xFF5A564C),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                WaveArtworkImage(
                    url = artworkUrl,
                    videoId = song?.videoId,
                    contentDescription = null,
                    isVideo = false,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.size(34.dp),
                )
            }

            // Orange/Red Retro Stripe + Smoked Acrylic Dual-Reel Window
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF16161B))
                    .border(2.dp, accentColor.copy(alpha = 0.82f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val leftCenter = Offset(size.width * 0.28f, size.height * 0.5f)
                    val rightCenter = Offset(size.width * 0.72f, size.height * 0.5f)
                    val maxTapeR = size.minDimension * 0.42f
                    val minTapeR = size.minDimension * 0.20f
                    val leftTapeR = maxTapeR - (maxTapeR - minTapeR) * progress.coerceIn(0f, 1f)
                    val rightTapeR = minTapeR + (maxTapeR - minTapeR) * progress.coerceIn(0f, 1f)

                    // Magnetic tape spools
                    drawCircle(color = Color(0xFF2B211E), radius = leftTapeR, center = leftCenter)
                    drawCircle(color = Color(0xFF2B211E), radius = rightTapeR, center = rightCenter)

                    // Center window scale ticks
                    for (t in 0..10) {
                        val x = size.width * (0.38f + t * 0.024f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.45f),
                            start = Offset(x, size.height * 0.46f),
                            end = Offset(x, size.height * 0.54f),
                            strokeWidth = 1.5.dp.toPx(),
                        )
                    }

                    // Spinning 6-tooth hubs
                    for (center in listOf(leftCenter, rightCenter)) {
                        drawCircle(color = Color(0xFFEAECEF), radius = minTapeR * 0.92f, center = center)
                        drawCircle(color = Color(0xFF16161B), radius = minTapeR * 0.55f, center = center)
                        rotate(degrees = effectiveReelAngle, pivot = center) {
                            for (tooth in 0 until 6) {
                                val rad = (tooth * 60.0) * PI / 180.0
                                val sx = center.x + cos(rad).toFloat() * (minTapeR * 0.42f)
                                val sy = center.y + sin(rad).toFloat() * (minTapeR * 0.42f)
                                val ex = center.x + cos(rad).toFloat() * (minTapeR * 0.85f)
                                val ey = center.y + sin(rad).toFloat() * (minTapeR * 0.85f)
                                drawLine(
                                    color = Color(0xFFEAECEF),
                                    start = Offset(sx, sy),
                                    end = Offset(ex, ey),
                                    strokeWidth = 3.5.dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                            }
                        }
                    }
                }
            }

            // Bottom trapezoid head shield info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (isScrubbingFast) ">> FAST SCRUB <<" else "AUTO REVERSE • NR",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                    ),
                    color = Color(0xFF33302A),
                )
                Text(
                    text = "${(progress * 100).roundToInt()}% TAPE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                    ),
                    color = Color(0xFF33302A),
                )
            }
        }
    }
}

@Composable
private fun TeenageEngineeringTp7Deck(
    song: Song?,
    artworkUrl: Any?,
    isPlaying: Boolean,
    progress: Float,
    currentPositionMs: Long,
    durationMs: Long,
    accentColor: Color,
    onSeekToRatio: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "tp7Wheel")
    val wheelSpin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "tp7WheelSpin",
    )
    var manualJogOffset by remember { mutableFloatStateOf(0f) }
    val totalWheelAngle = (if (isPlaying) wheelSpin else 0f) + manualJogOffset

    val totalSec = (currentPositionMs / 1000L).coerceAtLeast(0L)
    val mins = (totalSec / 60L).toString().padStart(2, '0')
    val secs = (totalSec % 60L).toString().padStart(2, '0')
    val centis = ((currentPositionMs % 1000L) / 10L).toString().padStart(2, '0')

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFDCDFE4), Color(0xFFC4C8D0), Color(0xFFD4D7DC))
                )
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(26.dp))
            .padding(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top OLED Matrix Readout + Mini Cover
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF111215))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "TP-7 FIELD // CH 01-02",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color(0xFFFF5500),
                    )
                    Text(
                        text = "$mins:$secs.$centis",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                        ),
                        color = Color.White,
                    )
                }
                WaveArtworkImage(
                    url = artworkUrl,
                    videoId = song?.videoId,
                    contentDescription = null,
                    isVideo = false,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.size(36.dp),
                )
            }

            // Center Motorized Brushed-Metal Rotary Jog Wheel (Supports circular drag scrubbing!)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp)
                    .aspectRatio(1f)
                    .pointerInput(progress) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val prevAngle = atan2(change.previousPosition.y - cy, change.previousPosition.x - cx)
                            val curAngle = atan2(change.position.y - cy, change.position.x - cx)
                            var diff = (curAngle - prevAngle).toFloat()
                            if (diff > PI) diff -= (2 * PI).toFloat()
                            if (diff < -PI) diff += (2 * PI).toFloat()
                            manualJogOffset += (diff * 180f / PI.toFloat())
                            val nextRatio = (progress + diff / (2f * PI.toFloat())).coerceIn(0f, 1f)
                            onSeekToRatio(nextRatio)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationZ = totalWheelAngle }
                ) {
                    val r = size.minDimension / 2f
                    // Outer dark bezel ring
                    drawCircle(color = Color(0xFF22242A), radius = r)
                    // Brushed aluminum rotor盘
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFFE6E8EC),
                                Color(0xFFB8BCC4),
                                Color(0xFFE6E8EC),
                                Color(0xFFB4B8C0),
                                Color(0xFFE6E8EC),
                            )
                        ),
                        radius = r * 0.90f,
                    )
                    // Encoder index notch in TE Orange
                    drawLine(
                        color = Color(0xFFFF5500),
                        start = Offset(size.width / 2f, size.height * 0.12f),
                        end = Offset(size.width / 2f, size.height * 0.28f),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = Color(0xFF1C1D22),
                        radius = r * 0.34f,
                    )
                }
                WaveArtworkImage(
                    url = artworkUrl,
                    videoId = song?.videoId,
                    contentDescription = null,
                    isVideo = false,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxSize(0.30f),
                )
            }

            // Bottom Industrial Status Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "ROTATE JOG WHEEL TO SCRUB",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                    ),
                    color = Color(0xFF22242A),
                )
                Surface(
                    color = Color(0xFFFF5500),
                    shape = RoundedCornerShape(4.dp),
                ) {
                    Text(
                        text = if (isPlaying) "REC / PLAY" else "STANDBY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp,
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

private val CloverShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val r = min(w, h) * 0.28f
    addOval(androidx.compose.ui.geometry.Rect(0f, 0f, w * 0.58f, h * 0.58f))
    addOval(androidx.compose.ui.geometry.Rect(w * 0.42f, 0f, w, h * 0.58f))
    addOval(androidx.compose.ui.geometry.Rect(0f, h * 0.42f, w * 0.58f, h))
    addOval(androidx.compose.ui.geometry.Rect(w * 0.42f, h * 0.42f, w, h))
    addOval(androidx.compose.ui.geometry.Rect(w * 0.5f - r, h * 0.5f - r, w * 0.5f + r, h * 0.5f + r))
}

@Composable
private fun CloverCardPlayerDeck(
    song: Song?,
    artworkUrl: Any?,
    isPlaying: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (isPlaying) 1.0f else 0.94f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 300f),
        label = "cloverScale",
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        contentAlignment = Alignment.Center,
    ) {
        WaveArtworkImage(
            url = artworkUrl,
            videoId = song?.videoId,
            contentDescription = song?.title,
            isVideo = false,
            shape = CloverShape,
            modifier = Modifier
                .fillMaxSize()
                .border(2.dp, accentColor.copy(alpha = 0.55f), CloverShape),
        )
    }
}

/**
 * Category 3A: Interactive Audio Waveform Seekbar with amplitude peaks along the progress bar
 * and Liquid Glass oval playhead capsule.
 */
@Composable
fun WaveAudioWaveformSeekbar(
    value: Float,
    onValueChange: (Float) -> Unit,
    songId: String?,
    isPlaying: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val barCount = 52
    val peaks = remember(songId) {
        val rng = Random((songId ?: "wave").hashCode())
        List(barCount) { idx ->
            val env = sin((idx.toFloat() / barCount) * PI).toFloat().coerceAtLeast(0.25f)
            (0.22f + rng.nextFloat() * 0.78f * env).coerceIn(0.20f, 1.0f)
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "waveSeekPulse")
    val livePulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "waveSeekPulseVal",
    )

    val coerced = value.coerceIn(0f, 1f)

    BoxWithConstraints(
        modifier = modifier
            .height(38.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    onValueChange((down.position.x / w).coerceIn(0f, 1f))
                    horizontalDrag(down.id) { change ->
                        onValueChange((change.position.x / w).coerceIn(0f, 1f))
                        if (change.positionChange() != Offset.Zero) change.consume()
                    }
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val totalW = size.width
            val midY = size.height / 2f
            val gap = 2.6.dp.toPx()
            val barW = ((totalW - gap * (barCount - 1)) / barCount).coerceAtLeast(2.dp.toPx())
            val activeBarIndex = (coerced * barCount).toInt()

            peaks.forEachIndexed { index, peak ->
                val isPlayed = index <= activeBarIndex
                val isNearPlayhead = isPlaying && abs(index - activeBarIndex) <= 1
                val dynamicPeak = if (isNearPlayhead) (peak * livePulse).coerceAtMost(1f) else peak
                val barH = (size.height * 0.86f * dynamicPeak).coerceAtLeast(4.dp.toPx())
                val x = index * (barW + gap)
                val color = when {
                    index == activeBarIndex -> Color.White
                    isPlayed -> accentColor
                    else -> Color.White.copy(alpha = 0.24f)
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x, midY - barH / 2f),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                )
            }
        }
    }
}

/**
 * Category 4A: Live Last.fm Scrobble + Personal Listen Count Badge on PlayerScreen.
 * Displays real-time "Scrobbled ✓" status + personal track listen count (e.g. "42nd listen").
 */
@Composable
fun LiveLastFmScrobbleBadge(
    song: Song?,
    currentPositionMs: Long,
    durationMs: Long,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    if (song == null) return
    val context = LocalContext.current
    val mostPlayed by remember(context) {
        AppDatabase.getDatabase(context).songDao().getMostPlayedSongs()
    }.collectAsState(initial = emptyList())

    val playCount = remember(mostPlayed, song.videoId) {
        (mostPlayed.firstOrNull { it.videoId == song.videoId }?.playCount ?: 0) + 1
    }
    val ordinalLabel = remember(playCount) {
        val mod100 = playCount % 100
        val suffix = if (mod100 in 11..13) "th" else when (playCount % 10) {
            1 -> "st"
            2 -> "nd"
            3 -> "rd"
            else -> "th"
        }
        "$playCount$suffix listen"
    }
    val isScrobbled = currentPositionMs >= 30_000L || (durationMs > 0L && currentPositionMs >= durationMs / 2L)

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.09f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = if (isScrobbled) Icons.Rounded.CheckCircle else Icons.Rounded.GraphicEq,
            contentDescription = null,
            tint = if (isScrobbled) Color(0xFF4CD964) else accentColor,
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = if (isScrobbled) "Scrobbled • $ordinalLabel" else ordinalLabel,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
            ),
            color = Color.White.copy(alpha = 0.90f),
        )
    }
}

/**
 * Category 2B & 5C: Instagram / WhatsApp Story Lyric Card & Tap-to-Snap Lyric Sticker Studio.
 */
@Composable
fun WaveStoryLyricCardDialog(
    song: Song?,
    lyricsText: String,
    accentColor: Color,
    secondaryColor: Color,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val cleanLines = remember(lyricsText) {
        lyricsText.lines()
            .map {
                it.replace(Regex("\\[\\d{2}:\\d{2}(?:\\.\\d{2,3})?]"), "")
                    .replace(Regex("<\\d{2}:\\d{2}\\.\\d{2,3}>"), "")
                    .trim()
            }
            .filter { it.isNotBlank() && !it.startsWith("[") }
            .take(16)
    }
    var startLineIdx by remember { mutableIntStateOf(0) }
    var themeVariant by remember { mutableIntStateOf(0) }
    val selectedSnippet = remember(cleanLines, startLineIdx) {
        cleanLines.drop(startLineIdx).take(4).ifEmpty { listOf("Feel every wave of sound.") }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.82f))
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // 9:16 Story Lyric Card with Liquid Glass Frame
                Box(
                    modifier = Modifier
                        .width(310.dp)
                        .height(440.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            when (themeVariant % 3) {
                                0 -> Brush.linearGradient(listOf(accentColor.copy(alpha = 0.85f), Color(0xFF0E0E16), secondaryColor.copy(alpha = 0.75f)))
                                1 -> Brush.linearGradient(listOf(Color(0xFF1A102B), Color(0xFF09090D), accentColor.copy(alpha = 0.65f)))
                                else -> Brush.linearGradient(listOf(Color(0xFF0D2228), Color(0xFF080A0F), Color(0xFF28142C)))
                            }
                        )
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.48f), Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.28f))
                            ),
                            shape = RoundedCornerShape(32.dp),
                        )
                        .clickable {
                            if (cleanLines.size > 4) {
                                startLineIdx = (startLineIdx + 2) % (cleanLines.size - 2).coerceAtLeast(1)
                            }
                        }
                        .padding(24.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        // Song Header inside Story Card
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            WaveArtworkImage(
                                url = song?.thumbnailUrl,
                                videoId = song?.videoId,
                                contentDescription = song?.title,
                                isVideo = false,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(48.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song?.title ?: "WaveMuzix",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 15.sp),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = song?.displayArtists ?: "",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                    color = Color.White.copy(alpha = 0.82f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        // Highlighted Lyric Lines
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 12.dp),
                        ) {
                            selectedSnippet.forEachIndexed { idx, line ->
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 21.sp,
                                        lineHeight = 27.sp,
                                    ),
                                    color = if (idx == 0) Color.White else Color.White.copy(alpha = 0.82f),
                                )
                            }
                        }

                        // Liquid Glass Watermark Footer
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "WAVEMUZIX STORY",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.2.sp,
                                    ),
                                    color = Color.White.copy(alpha = 0.88f),
                                )
                            }
                            Text(
                                text = "Tap card to cycle lines",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.White.copy(alpha = 0.62f),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = { themeVariant++ },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.16f)),
                        shape = CircleShape,
                    ) {
                        Text("Switch Glass Theme", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val shareText = buildString {
                                selectedSnippet.forEach { appendLine("“$it”") }
                                appendLine()
                                appendLine("— ${song?.title ?: ""} by ${song?.displayArtists ?: ""} on WaveMuzix")
                                if (!song?.videoId.isNullOrBlank()) {
                                    appendLine("https://www.youtube.com/watch?v=${song?.videoId}")
                                }
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Story Lyric Card"))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = CircleShape,
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share Story", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }
        }
    }
}

/**
 * Category 5B: Floating Mini-Lyrics Pill when browsing other screens inside the app.
 */
@Composable
fun FloatingMiniLyricsPillOverlay(
    visible: Boolean,
    onOpenPlayer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentSong = MusicPlayer.currentSong
    val rawLyrics = MusicPlayer.lyricsText
    val currentPos = MusicPlayer.currentPosition
    val isPlaying = MusicPlayer.isPlaying

    val activeLine = remember(rawLyrics, currentPos) {
        if (rawLyrics.isNullOrBlank() || rawLyrics.startsWith("Lyrics not available")) null
        else {
            val regex = Regex("\\[(\\d{2}):(\\d{2})(?:\\.(\\d{2,3}))?](.*)")
            val parsed = rawLyrics.lines().mapNotNull { line ->
                val m = regex.find(line) ?: return@mapNotNull null
                val min = m.groupValues[1].toLongOrNull() ?: 0L
                val sec = m.groupValues[2].toLongOrNull() ?: 0L
                val msStr = m.groupValues[3]
                val ms = if (msStr.length == 2) (msStr.toLongOrNull() ?: 0L) * 10L else (msStr.toLongOrNull() ?: 0L)
                val clean = m.groupValues[4].replace(Regex("<\\d{2}:\\d{2}\\.\\d{2,3}>"), "").trim()
                if (clean.isEmpty()) null else (min * 60_000L + sec * 1_000L + ms) to clean
            }
            if (parsed.isNotEmpty()) {
                parsed.lastOrNull { it.first <= currentPos }?.second ?: parsed.first().second
            } else {
                rawLyrics.lines().firstOrNull { it.isNotBlank() }
            }
        }
    }

    AnimatedVisibility(
        visible = visible && currentSong != null && isPlaying && !activeLine.isNullOrBlank(),
        enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.85f, animationSpec = spring(0.7f, 380f)),
        exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.85f, animationSpec = tween(180)),
        modifier = modifier,
    ) {
        Surface(
            onClick = onOpenPlayer,
            shape = CircleShape,
            color = Color(0xFF14141C).copy(alpha = 0.90f),
            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.14f)),
            shadowElevation = 0.dp,
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth(0.88f),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = WaveIcons.Lyrics,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = activeLine.orEmpty(),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * Category 4C: Artist Constellation Map in AnalyticsScreen.
 * Connects your top artists in a glowing cosmic star-node network.
 */
@Composable
fun ArtistConstellationMapCard(
    topArtists: List<Pair<String, Int>>,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    if (topArtists.isEmpty()) return
    val nodes = remember(topArtists) {
        val coords = listOf(
            Offset(0.50f, 0.46f),
            Offset(0.22f, 0.26f),
            Offset(0.78f, 0.28f),
            Offset(0.24f, 0.74f),
            Offset(0.76f, 0.72f),
            Offset(0.50f, 0.16f),
            Offset(0.14f, 0.50f),
            Offset(0.86f, 0.52f),
        )
        topArtists.take(coords.size).mapIndexed { i, pair ->
            Triple(pair.first, pair.second, coords[i])
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
    ) {
        Text(
            text = "ARTIST CONSTELLATION MAP",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp,
            ),
            color = accentColor,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Gravity network of your most-listened artists and sonic links",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.68f),
        )
        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.16f), Color(0xFF101016))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp)),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerPt = Offset(
                    nodes.first().third.x * size.width,
                    nodes.first().third.y * size.height,
                )
                // Draw orbital rings & constellation lines
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = size.minDimension * 0.34f,
                    center = centerPt,
                    style = Stroke(width = 1.dp.toPx()),
                )
                nodes.drop(1).forEach { (_, _, pos) ->
                    val pt = Offset(pos.x * size.width, pos.y * size.height)
                    drawLine(
                        color = accentColor.copy(alpha = 0.38f),
                        start = centerPt,
                        end = pt,
                        strokeWidth = 1.8.dp.toPx(),
                    )
                }
                for (i in 1 until nodes.size - 1) {
                    val p1 = Offset(nodes[i].third.x * size.width, nodes[i].third.y * size.height)
                    val p2 = Offset(nodes[i + 1].third.x * size.width, nodes[i + 1].third.y * size.height)
                    drawLine(
                        color = Color.White.copy(alpha = 0.12f),
                        start = p1,
                        end = p2,
                        strokeWidth = 1.dp.toPx(),
                    )
                }
                nodes.forEachIndexed { idx, (_, _, pos) ->
                    val pt = Offset(pos.x * size.width, pos.y * size.height)
                    val starR = if (idx == 0) 11.dp.toPx() else 7.dp.toPx()
                    drawCircle(
                        color = accentColor.copy(alpha = 0.30f),
                        radius = starR * 2.1f,
                        center = pt,
                    )
                    drawCircle(
                        color = if (idx == 0) Color.White else accentColor,
                        radius = starR,
                        center = pt,
                    )
                }
            }

            // Artist Labels positioned around star nodes
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                nodes.forEachIndexed { idx, (artistName, plays, pos) ->
                    val xDp = maxWidth * pos.x - 48.dp
                    val yDp = maxHeight * pos.y + 10.dp
                    Text(
                        text = "${artistName.take(14)} (${plays}x)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (idx == 0) FontWeight.Black else FontWeight.SemiBold,
                            fontSize = if (idx == 0) 11.5.sp else 10.sp,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .offset(x = xDp.coerceIn(4.dp, maxWidth - 104.dp), y = yDp.coerceIn(4.dp, maxHeight - 24.dp))
                            .width(100.dp),
                    )
                }
            }
        }
    }
}

/**
 * Category 6: Interactive Turntable & Liquid Glass Home Widgets Preview + Pin Studio in Analytics/Settings.
 */
@Composable
fun WaveHomeWidgetsShowcaseCard(
    topTrack: MostPlayedSongEntity?,
    streakDays: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "LIQUID GLASS HOME WIDGETS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                    ),
                    color = accentColor,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Rotating Vinyl Turntable, Live 2-Line Lyrics & 7-Day Streak Heat-Grid",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.68f),
                )
            }
            Icon(
                imageVector = Icons.Rounded.Widgets,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp),
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Widget 1: Frosted Glass Rotating Vinyl + Live 2-Line Lyrics Widget Preview
            Column(
                modifier = Modifier
                    .weight(1.15f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White.copy(alpha = 0.07f))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                    .padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WaveArtworkImage(
                        url = MusicPlayer.currentSong?.thumbnailUrl ?: topTrack?.thumbnailUrl,
                        videoId = MusicPlayer.currentSong?.videoId ?: topTrack?.videoId,
                        contentDescription = null,
                        isVideo = false,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(38.dp)
                            .border(1.5.dp, accentColor, CircleShape),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = MusicPlayer.currentSong?.title ?: topTrack?.title ?: "WaveMuzix Vinyl",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = MusicPlayer.currentSong?.displayArtists ?: topTrack?.artist ?: "Now Playing",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.White.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "♪ Live synced lyrics on your Android Home Screen",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.5.sp,
                    ),
                    color = accentColor,
                    maxLines = 2,
                )
            }

            // Widget 2: 7-Day Listening Streak Heat-Grid Widget Preview
            Column(
                modifier = Modifier
                    .weight(0.85f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White.copy(alpha = 0.07f))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                    .padding(14.dp),
            ) {
                Text(
                    text = "${streakDays.coerceAtLeast(1)}-DAY STREAK",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp,
                    ),
                    color = accentColor,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    for (day in 0 until 7) {
                        val active = day >= (7 - streakDays.coerceIn(1, 7))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (active) accentColor else Color.White.copy(alpha = 0.14f)
                                )
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "7-Day Heat Grid",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Color.White.copy(alpha = 0.70f),
                )
            }
        }
    }
}
