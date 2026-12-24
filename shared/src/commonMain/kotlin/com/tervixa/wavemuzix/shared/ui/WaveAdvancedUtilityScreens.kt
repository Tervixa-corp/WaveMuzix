package com.tervixa.wavemuzix.shared.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tervixa.wavemuzix.shared.core.IntegrityStatus

@Immutable
data class WaveCrossfadeArtworkState(
    val isActive: Boolean = false,
    val outgoingTitle: String = "",
    val incomingTitle: String = "",
    val progress: Float = 0f
)

/**
 * Dual-cover animated crossfade surface for Now Playing (isolated in graphicsLayer
 * so 60/120Hz frames avoid layout invalidation).
 */
@Composable
fun WaveDualCoverCrossfadeArt(
    state: WaveCrossfadeArtworkState,
    outgoingColor: Color = Color(0xFF283593),
    incomingColor: Color = Color(0xFF00695C),
    modifier: Modifier = Modifier
) {
    val p = state.progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = if (state.isActive) 1f - p else 1f
                    scaleX = if (state.isActive) 1f - 0.08f * p else 1f
                    scaleY = if (state.isActive) 1f - 0.08f * p else 1f
                    translationX = if (state.isActive) -24f * p else 0f
                }
                .background(Brush.linearGradient(listOf(outgoingColor, Color(0xFF0D0D12)))),
            contentAlignment = Alignment.Center
        ) {
            Text(state.outgoingTitle.ifBlank { "WaveMuzix" }, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
        }
        if (state.isActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = p
                        scaleX = 0.92f + 0.08f * p
                        scaleY = 0.92f + 0.08f * p
                        translationX = 24f * (1f - p)
                    }
                    .background(Brush.linearGradient(listOf(incomingColor, Color(0xFF0D0D12)))),
                contentAlignment = Alignment.Center
            ) {
                Text(state.incomingTitle.ifBlank { "Next Track" }, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Smooth cubic Bezier 10-band AutoEq curve preview canvas (-12 dB .. +12 dB)
 * with dashed 0 dB reference line and optional comparison target overlay.
 */
@Composable
fun WaveAutoEqCurvePreview(
    bandGainsDb: List<Float>,
    referenceGainsDb: List<Float>? = null,
    barColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier.fillMaxWidth().height(56.dp)
) {
    Canvas(modifier = modifier) {
        val points = if (bandGainsDb.isEmpty()) List(10) { 0f } else bandGainsDb.take(10)
        val count = points.size.coerceAtLeast(2)
        val stepX = size.width / (count - 1).coerceAtLeast(1)
        val midY = size.height / 2f
        val maxAmp = size.height * 0.42f

        // Dashed 0 dB reference line
        drawLine(
            color = barColor.copy(alpha = 0.30f),
            start = Offset(0f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
        )

        fun buildBezierPath(gains: List<Float>): Path {
            val offsets = gains.mapIndexed { idx, db ->
                val norm = (db.coerceIn(-12f, 12f) / 12f)
                Offset(idx * stepX, midY - norm * maxAmp)
            }
            val path = Path()
            if (offsets.isNotEmpty()) {
                path.moveTo(offsets.first().x, offsets.first().y)
                for (i in 0 until offsets.lastIndex) {
                    val p0 = offsets[i]
                    val p1 = offsets[i + 1]
                    val ctrlX = (p0.x + p1.x) / 2f
                    path.cubicTo(ctrlX, p0.y, ctrlX, p1.y, p1.x, p1.y)
                }
            }
            return path
        }

        // Optional dashed reference curve overlay
        if (!referenceGainsDb.isNullOrEmpty()) {
            drawPath(
                path = buildBezierPath(referenceGainsDb.take(10)),
                color = barColor.copy(alpha = 0.40f),
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                )
            )
        }

        // Primary smooth cubic Bezier curve + band anchor dots
        val primaryPath = buildBezierPath(points)
        drawPath(
            path = primaryPath,
            color = barColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )
        points.forEachIndexed { idx, db ->
            val norm = (db.coerceIn(-12f, 12f) / 12f)
            drawCircle(
                color = barColor,
                radius = 3.dp.toPx(),
                center = Offset(idx * stepX, midY - norm * maxAmp)
            )
        }
    }
}

/**
 * 52-week x 7-day yearly listening heatmap calendar for WaveMuzix Wrapped.
 */
@Composable
fun WaveYearlyHeatmapCalendar(
    yearlyCounts: List<Int>,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier.fillMaxWidth().height(92.dp)
) {
    Canvas(modifier = modifier) {
        val padded = if (yearlyCounts.size >= 364) yearlyCounts.takeLast(364) else List(364 - yearlyCounts.size) { 0 } + yearlyCounts
        val weeks = 52
        val days = 7
        val gap = 2.dp.toPx()
        val cellW = ((size.width - gap * (weeks - 1)) / weeks).coerceAtLeast(2f)
        val cellH = ((size.height - gap * (days - 1)) / days).coerceAtLeast(2f)
        val radius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        val maxVal = (padded.maxOrNull() ?: 1).coerceAtLeast(1)

        for (w in 0 until weeks) {
            for (d in 0 until days) {
                val count = padded[w * days + d]
                val alpha = when {
                    count <= 0 -> 0.10f
                    else -> (0.25f + 0.75f * (count.toFloat() / maxVal)).coerceIn(0.25f, 1f)
                }
                drawRoundRect(
                    color = accentColor.copy(alpha = alpha),
                    topLeft = Offset(w * (cellW + gap), d * (cellH + gap)),
                    size = Size(cellW, cellH),
                    cornerRadius = radius
                )
            }
        }
    }
}

enum class ShareCardKind(val label: String) {
    SONG("Song"),
    ALBUM("Album"),
    PLAYLIST("Playlist"),
    ARTIST("Artist"),
    LYRICS("Lyrics")
}

enum class ShareCardTheme(val label: String) {
    GRADIENT("Artwork Gradient"),
    AMOLED("AMOLED Black"),
    DARK("Dark"),
    LIGHT("Light")
}

@Composable
fun WaveShareCardBuilderScreen(
    initialTitle: String = "Midnight Neon Drift",
    initialSubtitle: String = "Aria & The Waves",
    initialLyricExcerpt: String = "Running through the neon rain, chasing every silver wave",
    onExportCard: (String) -> Unit = {}
) {
    var kind by remember { mutableStateOf(ShareCardKind.SONG) }
    var theme by remember { mutableStateOf(ShareCardTheme.GRADIENT) }
    var isStoryAspect by remember { mutableStateOf(false) }

    val cardBg = when (theme) {
        ShareCardTheme.GRADIENT -> Brush.verticalGradient(listOf(Color(0xFF1A237E), Color(0xFF0A0A0F)))
        ShareCardTheme.AMOLED -> Brush.verticalGradient(listOf(Color(0xFF000000), Color(0xFF000000)))
        ShareCardTheme.DARK -> Brush.verticalGradient(listOf(Color(0xFF181820), Color(0xFF101016)))
        ShareCardTheme.LIGHT -> Brush.verticalGradient(listOf(Color(0xFFF6F7FB), Color(0xFFE7EAF3)))
    }
    val textColor = if (theme == ShareCardTheme.LIGHT) Color(0xFF111116) else Color.White

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Share as WaveMuzix Image Card", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ShareCardKind.entries) { item ->
                    FilterChip(selected = kind == item, onClick = { kind = item }, label = { Text(item.label) })
                }
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ShareCardTheme.entries) { t ->
                    FilterChip(selected = theme == t, onClick = { theme = t }, label = { Text(t.label) })
                }
                item {
                    FilterChip(
                        selected = isStoryAspect,
                        onClick = { isStoryAspect = !isStoryAspect },
                        label = { Text(if (isStoryAspect) "9:16 Story" else "1:1 Square") }
                    )
                }
            }
        }
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isStoryAspect) 320.dp else 224.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(cardBg)
                    .padding(22.dp)
            ) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                    Text("WAVEMUZIX • ${kind.label.uppercase()}", style = MaterialTheme.typography.labelMedium, color = textColor.copy(alpha = 0.72f))
                    when (kind) {
                        ShareCardKind.LYRICS -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "\"$initialLyricExcerpt\"",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic,
                                color = textColor
                            )
                            Text("$initialTitle — $initialSubtitle", style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.78f))
                        }
                        ShareCardKind.ARTIST -> Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(textColor.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(initialSubtitle.take(1).uppercase(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = textColor)
                            }
                            Column {
                                Text(initialSubtitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = textColor)
                                Text("Top Track: $initialTitle", style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.78f))
                            }
                        }
                        else -> Column {
                            Text(initialTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = textColor)
                            Text(initialSubtitle, style = MaterialTheme.typography.bodyMedium, color = textColor.copy(alpha = 0.8f))
                        }
                    }
                    Text("Shared via WaveMuzix v2.4.0", style = MaterialTheme.typography.labelSmall, color = textColor.copy(alpha = 0.6f))
                }
            }
        }
        item {
            Button(
                onClick = { onExportCard("Exported ${kind.label} card (${theme.label}, ${if (isStoryAspect) "9:16" else "1:1"})") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save & Share PNG Card")
            }
        }
    }
}

@Immutable
data class WaveRecognizedSongItem(
    val id: String,
    val title: String,
    val artist: String,
    val timestampLabel: String
)

@Composable
fun WaveRecognitionHistoryScreen(
    items: List<WaveRecognizedSongItem>,
    onRecognizeNow: () -> Unit = {},
    onPlayItem: (WaveRecognizedSongItem) -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(items, query) {
        if (query.isBlank()) items else items.filter {
            it.title.contains(query, ignoreCase = true) || it.artist.contains(query, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Song Recognition History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${items.size} / 200 saved locally", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(onClick = onRecognizeNow) { Text("Recognize") }
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search recognized songs") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (filtered.isEmpty()) {
            item {
                WaveAdaptiveCard(modifier = Modifier.fillMaxWidth()) {
                    Text("No recognized tracks yet. Tap Recognize or use the Quick Settings tile.", Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            items(filtered, key = { it.id }) { track ->
                WaveAdaptiveCard(modifier = Modifier.fillMaxWidth(), onClick = { onPlayItem(track) }) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            StopScrollMarqueeText(track.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text("${track.artist} • ${track.timestampLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("Play", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun WaveAndroidAutoConfigScreen(onToast: (String) -> Unit = {}) {
    val pinned = remember { mutableStateListOf("Favorites", "Downloads", "WaveMuzix Replay", "Podcasts", "Top Charts") }
    var carTheme by remember { mutableStateOf("Auto") }
    var onlineEnabled by remember { mutableStateOf(true) }
    val voiceExamples = remember {
        listOf(
            "\"Play Midnight Neon Drift on WaveMuzix\"",
            "\"Play my Favorites on WaveMuzix\"",
            "\"Shuffle Downloads on WaveMuzix\""
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Android Auto & CarPlay Configuration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        item {
            Text("Car Display Theme (Car Light Mode)", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Auto", "Dark", "Light").forEach { mode ->
                    FilterChip(selected = carTheme == mode, onClick = { carTheme = mode; onToast("Car theme set to $mode") }, label = { Text(mode) })
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Online Browsing in Car", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    Text("Disable to show Downloaded-Only library while driving.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = onlineEnabled, onCheckedChange = { onlineEnabled = it })
            }
        }
        item {
            Text("Pinned Car Tabs (${pinned.size} / 8)", style = MaterialTheme.typography.labelLarge)
        }
        itemsIndexed(pinned, key = { _, item -> item }) { idx, item ->
            WaveAdaptiveCard(modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${idx + 1}. $item", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(enabled = idx > 0, onClick = {
                            val prev = pinned[idx - 1]; pinned[idx - 1] = item; pinned[idx] = prev
                        }) { Text("↑") }
                        OutlinedButton(enabled = idx < pinned.lastIndex, onClick = {
                            val next = pinned[idx + 1]; pinned[idx + 1] = item; pinned[idx] = next
                        }) { Text("↓") }
                    }
                }
            }
        }
        item {
            Text("Voice Command Guide", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(4.dp))
            voiceExamples.forEach { cmd ->
                WaveAdaptiveCard(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                    Text(cmd, Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun WaveUnofficialBuildBanner(
    status: IntegrityStatus,
    onOpenDetails: () -> Unit
) {
    if (status == IntegrityStatus.OFFICIAL) return
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF2A1F00),
        border = BorderStroke(1.dp, Color(0xFFFFB300))
    ) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text("Unofficial WaveMuzix Build Detected", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
                Text("Signature check: ${status.name}. Download official releases from Tervixa.", style = MaterialTheme.typography.bodySmall, color = Color.White)
            }
            OutlinedButton(onClick = onOpenDetails) { Text("Details") }
        }
    }
}
