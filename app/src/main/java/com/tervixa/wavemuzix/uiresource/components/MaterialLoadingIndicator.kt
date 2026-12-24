package com.tervixa.wavemuzix.uiresource.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicatorDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialShapes
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.toPath
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val GlobalRotationDurationMillis = 4666
private const val MorphIntervalMillis = 650L

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MaterialLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 150.dp,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val indicatorColor = color
    val containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f)

    val indicatorPolygons = remember {
        LoadingIndicatorDefaults.IndeterminateIndicatorPolygons.filter { it != MaterialShapes.Pentagon }
    }
    val containerPolygons = remember(indicatorPolygons) {

        indicatorPolygons.drop(3) + indicatorPolygons.take(3)
    }

    val morphProgress = remember { Animatable(0f) }
    val globalRotation = remember { Animatable(0f) }
    var currentMorphIndex by remember { mutableIntStateOf(0) }
    var morphRotationTargetAngle by remember { mutableFloatStateOf(90f) }

    LaunchedEffect(indicatorPolygons) {
        launch {

            val morphAnimationSpec = spring<Float>(
                dampingRatio = 0.6f,
                stiffness = 200f,
                visibilityThreshold = 0.1f
            )
            while (true) {
                val deferred = async {
                    val result = morphProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = morphAnimationSpec
                    )
                    if (result.endReason == AnimationEndReason.Finished) {
                        currentMorphIndex = (currentMorphIndex + 1) % indicatorPolygons.size
                        morphProgress.snapTo(0f)
                        morphRotationTargetAngle = (morphRotationTargetAngle + 90f) % 360f
                    }
                }
                delay(MorphIntervalMillis)
                deferred.await()
            }
        }

        globalRotation.animateTo(
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(GlobalRotationDurationMillis, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            )
        )
    }

    val indicatorMorphs = remember(indicatorPolygons) {
        List(indicatorPolygons.size) { i ->
            Morph(indicatorPolygons[i], indicatorPolygons[(i + 1) % indicatorPolygons.size])
        }
    }
    val containerMorphs = remember(containerPolygons) {
        List(containerPolygons.size) { i ->
            Morph(containerPolygons[i], containerPolygons[(i + 1) % containerPolygons.size])
        }
    }

    val androidPath1 = remember { android.graphics.Path() }
    val androidPath2 = remember { android.graphics.Path() }
    val matrix = remember { Matrix() }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size).aspectRatio(1f)) {
            val rawProgress = morphProgress.value
            val coercedProgress = rawProgress.coerceIn(0f, 1f)
            val rotation = rawProgress * 90 + morphRotationTargetAngle + globalRotation.value

            rotate(-rotation) {
                val morph = containerMorphs[currentMorphIndex]
                morph.toPath(coercedProgress, androidPath1)

                drawProcessedPath(androidPath1.asComposePath(), containerColor, 0.45f, matrix)
            }

            rotate(rotation) {
                val morph = indicatorMorphs[currentMorphIndex]
                morph.toPath(coercedProgress, androidPath2)

                drawProcessedPath(androidPath2.asComposePath(), indicatorColor, 0.285f, matrix)
            }
        }
    }
}

private fun DrawScope.drawProcessedPath(
    path: Path,
    color: Color,
    scaleFactor: Float,
    matrix: Matrix
) {
    matrix.reset()

    val scale = size.minDimension * scaleFactor
    matrix.scale(scale, scale)
    path.transform(matrix)

    val bounds = path.getBounds()
    path.translate(size.center - bounds.center)

    drawPath(path = path, color = color, style = Fill)
}
