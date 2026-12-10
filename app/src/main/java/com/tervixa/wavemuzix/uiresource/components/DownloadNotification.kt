package com.tervixa.wavemuzix.uiresource.components

import androidx.compose.animation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tervixa.wavemuzix.data.DownloadManager
import com.tervixa.wavemuzix.data.DownloadProgress
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Apple iOS-style Center-Opening Liquid Glass Notification Banner:
 * - Uses the exact same Liquid Glass blur & reduced refraction height as `MiniPlayerBar` and `BottomNavBar`.
 * - Caches `displayedNotification` during dismissal so both the center-opening enter animation AND
 *   the smooth spring collapse exit animation play completely.
 */
@Composable
fun DownloadNotificationOverlay(onClick: () -> Unit) {
    val latestNotification by DownloadManager.latestNotification
    var displayedNotification by remember { mutableStateOf<DownloadProgress?>(null) }
    if (latestNotification != null) {
        displayedNotification = latestNotification
    }

    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val backdrop = LocalBackdrop.current
    val isDark = LocalIsDarkTheme.current
    val useLiquidGlass = rememberIsLiquidGlassEnabled(true) && backdrop != null
    val glassLayer = rememberGraphicsLayer()
    val glassLuminance = rememberGlassLuminance(glassLayer, enabled = useLiquidGlass)
    val glassInteraction = rememberGlassInteraction()

    AnimatedVisibility(
        visible = latestNotification != null,
        enter = scaleIn(
            initialScale = 0.48f,
            transformOrigin = TransformOrigin(0.5f, 0f),
            animationSpec = spring(dampingRatio = 0.66f, stiffness = 380f),
        ) + fadeIn(tween(180)) + slideInVertically(
            initialOffsetY = { -it },
            animationSpec = spring(dampingRatio = 0.68f, stiffness = 380f),
        ),
        exit = scaleOut(
            targetScale = 0.45f,
            transformOrigin = TransformOrigin(0.5f, 0f),
            animationSpec = spring(dampingRatio = 0.74f, stiffness = 380f),
        ) + slideOutVertically(
            targetOffsetY = { -it },
            animationSpec = tween(250, easing = FastOutSlowInEasing),
        ) + fadeOut(tween(210)),
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .offset { IntOffset(offsetX.value.roundToInt(), 0) },
    ) {
        val notification = displayedNotification ?: return@AnimatedVisibility

        LaunchedEffect(notification.videoId) {
            offsetX.snapTo(0f)
        }

        LaunchedEffect(notification.isFinished, latestNotification) {
            if (notification.isFinished && latestNotification != null) {
                delay(3200)
                DownloadManager.clearLatestNotification()
            }
        }

        val pillShape = RoundedCornerShape(26.dp)
        val glassModifier = if (useLiquidGlass && backdrop != null) {
            Modifier.drawInteractiveGlass(
                isDark = isDark,
                backdrop = backdrop,
                layer = glassLayer,
                luminance = { glassLuminance.value },
                shape = pillShape,
                interaction = glassInteraction,
                pressedScale = 1.04f,
                blurScale = 1.15f,
                minScrim = 0.12f,
                maxScrim = 0.34f,
                outlineAlpha = 0.24f,
                showBorder = true,
                borderWidth = 1.15.dp,
            )
        } else {
            Modifier
                .clip(pillShape)
                .background(QueueSolidGrey, pillShape)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.18f),
                            Color.White.copy(alpha = 0.05f),
                            Color.White.copy(alpha = 0.12f),
                        ),
                        start = Offset.Zero,
                        end = Offset(600f, 200f),
                    ),
                    shape = pillShape,
                )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(glassModifier)
                .pointerInput(notification.videoId) {
                    detectDragGestures(
                        onDragEnd = {
                            scope.launch {
                                if (abs(offsetX.value) > size.width / 3.5f) {
                                    offsetX.animateTo(
                                        targetValue = if (offsetX.value > 0) size.width.toFloat() else -size.width.toFloat(),
                                        animationSpec = tween(220),
                                    )
                                    DownloadManager.ignoreNotification(notification.videoId)
                                } else {
                                    offsetX.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = 400f))
                                }
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo(offsetX.value + dragAmount.x)
                            }
                        },
                    )
                }
                .clickable {
                    onClick()
                    DownloadManager.clearLatestNotification()
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (notification.isFinished) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
                            } else {
                                Color.White.copy(alpha = 0.10f)
                            }
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (notification.isFinished) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Finished",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Downloading,
                            contentDescription = "Downloading",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = notification.title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (notification.isFinished) "Download Complete" else "Downloading: ${notification.progress}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                        color = if (notification.isFinished) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.78f),
                    )

                    if (!notification.isFinished) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (notification.progress.coerceIn(0, 100) / 100f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.5.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = Color.White.copy(alpha = 0.14f),
                        )
                    }
                }
            }
        }
    }
}
