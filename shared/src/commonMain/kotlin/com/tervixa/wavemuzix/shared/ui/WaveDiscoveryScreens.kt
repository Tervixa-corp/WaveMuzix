package com.tervixa.wavemuzix.shared.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

val LocalStopTitleScroll = staticCompositionLocalOf { false }
val LocalIsAmoled = staticCompositionLocalOf { false }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StopScrollMarqueeText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    maxLines: Int = 1
) {
    val stopScroll = LocalStopTitleScroll.current
    val resolvedStyle = if (fontWeight != null) style.copy(fontWeight = fontWeight) else style
    if (stopScroll) {
        Text(
            text = text,
            modifier = modifier,
            style = resolvedStyle,
            color = color,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    } else {
        Text(
            text = text,
            modifier = modifier.basicMarquee(iterations = Int.MAX_VALUE),
            style = resolvedStyle,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Clip
        )
    }
}

@Composable
fun WaveAdaptiveCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val isAmoled = LocalIsAmoled.current
    val container = if (isAmoled) Color(0xFF0A0A0A) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val border = if (isAmoled) BorderStroke(1.dp, Color(0xFF1F1F1F)) else null
    Surface(
        modifier = modifier.then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(16.dp),
        color = container,
        border = border
    ) {
        content()
    }
}

@Immutable
data class WaveChartTrack(
    val rank: Int,
    val delta: String,
    val title: String,
    val artist: String,
    val region: String
)

@Immutable
data class WavePodcastEpisode(
    val id: String,
    val showTitle: String,
    val episodeTitle: String,
    val durationMs: Long,
    val positionMs: Long
) {
    val progress: Float get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    val isResumable: Boolean get() = durationMs >= 600_000L && positionMs > 15_000L && (durationMs - positionMs) > 15_000L
    val remainingMinutes: Long get() = ((durationMs - positionMs).coerceAtLeast(0L)) / 60_000L
}

enum class WaveCreditRole(val label: String) {
    COMPOSER("Composers"),
    PRODUCER("Producers"),
    ENGINEER("Engineers"),
    PERFORMER("Performers"),
    LABEL("Record Labels")
}

@Immutable
data class WaveCreditEntry(
    val role: WaveCreditRole,
    val name: String,
    val detail: String
)

enum class WaveDiscographyFilter(val label: String) {
    ALL("All"),
    ALBUM("Albums"),
    SINGLE("Singles"),
    EP("EPs")
}

@Immutable
data class WaveDiscographyRelease(
    val id: String,
    val title: String,
    val year: Int,
    val type: WaveDiscographyFilter,
    val trackCount: Int
)

@Composable
fun WaveBrowseScreen(
    onOpenMoods: () -> Unit = {},
    onOpenPodcasts: () -> Unit = {},
    onPlayChartTrack: (WaveChartTrack) -> Unit = {}
) {
    val regions = remember { listOf("Global", "India", "United States", "United Kingdom", "Japan", "South Korea") }
    var selectedRegion by remember { mutableStateOf("Global") }
    val charts = remember(selectedRegion) {
        listOf(
            WaveChartTrack(1, "▲ 2", "Midnight Neon Drift", "Aria & The Waves", selectedRegion),
            WaveChartTrack(2, "•", "Monsoon Echoes", "Kiran Rao Collective", selectedRegion),
            WaveChartTrack(3, "▲ 4", "Velvet Horizon", "Lumen Synth", selectedRegion),
            WaveChartTrack(4, "▼ 1", "Starlight Cassette", "Nora Lin", selectedRegion),
            WaveChartTrack(5, "▲ 1", "Pulse of Kochi", "Malabar Groove", selectedRegion)
        )
    }
    val featuredShelves = remember {
        listOf("WaveMuzix Daily Mix", "Hi-Res Audiophile Picks", "Late Night Lo-Fi", "Indie Spotlight", "Spatial 8D Showcase")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = true, onClick = {}, label = { Text("Charts") })
                FilterChip(selected = false, onClick = onOpenPodcasts, label = { Text("Podcasts") })
                FilterChip(selected = false, onClick = onOpenMoods, label = { Text("Moods & Genres") })
            }
        }
        item {
            Text("Featured on WaveMuzix", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(featuredShelves) { shelf ->
                    WaveAdaptiveCard(modifier = Modifier.width(176.dp).heightIn(min = 92.dp)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
                            Text("CURATED", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(6.dp))
                            StopScrollMarqueeText(shelf, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        item {
            Text("Top Charts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(regions) { region ->
                    FilterChip(
                        selected = selectedRegion == region,
                        onClick = { selectedRegion = region },
                        label = { Text(region) }
                    )
                }
            }
        }
        items(charts, key = { "${it.region}-${it.rank}" }) { track ->
            WaveAdaptiveCard(
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                onClick = { onPlayChartTrack(track) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("#${track.rank}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Column(Modifier.weight(1f)) {
                        StopScrollMarqueeText(track.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text(track.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(track.delta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WaveMoodScreen(onSelectMoodMix: (String) -> Unit = {}) {
    val moods = remember { listOf("Chill", "Focus", "Workout", "Late Night", "Commute", "Feel Good", "Sleep", "Party") }
    val genres = remember { listOf("Electronic", "Indie", "Hip-Hop", "Classical", "Jazz", "Carnatic Fusion", "K-Pop", "Synthwave", "Acoustic") }
    var selectedPill by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Moods & Moments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (selectedPill != null) {
                    FilterChip(selected = true, onClick = { selectedPill = null }, label = { Text("Clear: $selectedPill ×") })
                }
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                moods.forEach { mood ->
                    FilterChip(
                        selected = selectedPill == mood,
                        onClick = {
                            selectedPill = if (selectedPill == mood) null else mood
                            onSelectMoodMix(mood)
                        },
                        label = { Text(mood) }
                    )
                }
            }
        }
        item {
            Text("Genres", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                genres.forEach { genre ->
                    FilterChip(
                        selected = selectedPill == genre,
                        onClick = {
                            selectedPill = if (selectedPill == genre) null else genre
                            onSelectMoodMix(genre)
                        },
                        label = { Text(genre) }
                    )
                }
            }
        }
        item {
            val activeLabel = selectedPill ?: "All Moods & Genres"
            WaveAdaptiveCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Filtered WaveMuzix Radio", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text("$activeLabel — Endless Mix", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Curated stations filtered by AiSList and your blocked artists list.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun WavePodcastsScreen(onResumeEpisode: (WavePodcastEpisode) -> Unit = {}) {
    val episodes = remember {
        listOf(
            WavePodcastEpisode("ep1", "Sound Craft Weekly", "Mastering Headphone EQ & Harman Targets", 3_120_000L, 1_740_000L),
            WavePodcastEpisode("ep2", "Kotlin Multiplatform Deep Dive", "Shipping Compose 1.8 on iOS & Desktop", 2_640_000L, 900_000L),
            WavePodcastEpisode("ep3", "Acoustic Architecture", "Spatial Audio & Binaural Mixing", 1_980_000L, 0L)
        )
    }
    val resumable = remember(episodes) { episodes.filter { it.isResumable } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Continue Listening (≥ 10 min Auto-Resume)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        items(resumable, key = { it.id }) { ep ->
            WaveAdaptiveCard(modifier = Modifier.fillMaxWidth(), onClick = { onResumeEpisode(ep) }) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(ep.showTitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    StopScrollMarqueeText(ep.episodeTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(progress = { ep.progress }, modifier = Modifier.fillMaxWidth())
                    Text("${ep.remainingMinutes}m left", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Spacer(Modifier.height(4.dp))
            Text("Latest Episodes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        items(episodes, key = { "all-${it.id}" }) { ep ->
            WaveAdaptiveCard(modifier = Modifier.fillMaxWidth(), onClick = { onResumeEpisode(ep) }) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        StopScrollMarqueeText(ep.episodeTitle, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Text("${ep.showTitle} • ${ep.durationMs / 60_000L} min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("Play", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun WaveCreditsScreen(
    trackTitle: String,
    credits: List<WaveCreditEntry> = defaultSampleCredits(),
    onCopyCredits: (String) -> Unit = {}
) {
    val grouped = remember(credits) { credits.groupBy { it.role } }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("TRACK CREDITS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    StopScrollMarqueeText(trackTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Button(onClick = {
                    val text = credits.joinToString("\n") { "${it.role.label}: ${it.name} (${it.detail})" }
                    onCopyCredits(text)
                }) {
                    Text("Copy")
                }
            }
        }
        if (grouped.isEmpty()) {
            item {
                Text("No credit metadata available for this track.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            WaveCreditRole.entries.forEach { role ->
                val list = grouped[role].orEmpty()
                if (list.isNotEmpty()) {
                    item(key = role.name) {
                        Text(role.label.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    }
                    items(list, key = { "${it.role}-${it.name}" }) { entry ->
                        WaveAdaptiveCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text(entry.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                Text(entry.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun defaultSampleCredits(): List<WaveCreditEntry> = listOf(
    WaveCreditEntry(WaveCreditRole.PERFORMER, "WaveMuzix Session Ensemble", "Main Artist"),
    WaveCreditEntry(WaveCreditRole.COMPOSER, "A. Menon", "Composition & Arrangement"),
    WaveCreditEntry(WaveCreditRole.PRODUCER, "Tervixa Sound Lab", "Executive Producer"),
    WaveCreditEntry(WaveCreditRole.ENGINEER, "R. Nair", "Mastering & Spatial Mix"),
    WaveCreditEntry(WaveCreditRole.LABEL, "WaveMuzix Independent", "2026 Release")
)

@Composable
fun WaveMoreAlbumsScreen(
    artistName: String = "Featured Artist",
    onOpenRelease: (WaveDiscographyRelease) -> Unit = {}
) {
    var filter by remember { mutableStateOf(WaveDiscographyFilter.ALL) }
    val releases = remember {
        listOf(
            WaveDiscographyRelease("r1", "Neon Tides", 2026, WaveDiscographyFilter.ALBUM, 12),
            WaveDiscographyRelease("r2", "Midnight Frequencies", 2025, WaveDiscographyFilter.ALBUM, 10),
            WaveDiscographyRelease("r3", "Monsoon Pulse", 2026, WaveDiscographyFilter.SINGLE, 1),
            WaveDiscographyRelease("r4", "Acoustic Sessions", 2024, WaveDiscographyFilter.EP, 5),
            WaveDiscographyRelease("r5", "Horizon Drift", 2025, WaveDiscographyFilter.SINGLE, 2),
            WaveDiscographyRelease("r6", "Velvet Echoes", 2023, WaveDiscographyFilter.EP, 4)
        )
    }
    val visible = remember(filter, releases) {
        if (filter == WaveDiscographyFilter.ALL) releases else releases.filter { it.type == filter }
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StopScrollMarqueeText("$artistName — Discography", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(WaveDiscographyFilter.entries) { option ->
                FilterChip(
                    selected = filter == option,
                    onClick = { filter = option },
                    label = { Text(option.label) }
                )
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 152.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(visible, key = { it.id }) { item ->
                WaveAdaptiveCard(modifier = Modifier.fillMaxWidth().heightIn(min = 104.dp), onClick = { onOpenRelease(item) }) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(item.type.label.take(1), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(8.dp))
                        StopScrollMarqueeText(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${item.year} • ${item.trackCount} tracks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}


@Composable
fun WaveAlbumScreen(
    release: WaveDiscographyRelease = WaveDiscographyRelease(
        id = "r1",
        title = "Neon Tides",
        year = 2026,
        type = WaveDiscographyFilter.ALBUM,
        trackCount = 12
    ),
    artistName: String = "Featured Artist",
    onPlayAll: () -> Unit = {},
    onOpenCredits: (String) -> Unit = {},
    onOpenMoreAlbums: () -> Unit = {}
) {
    val tracks = remember(release) {
        (1..release.trackCount.coerceAtMost(20)).map { idx ->
            WaveChartTrack(idx, "•", "${release.title} — Track $idx", artistName, "${release.year}")
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            WaveAdaptiveCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(release.type.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    StopScrollMarqueeText(release.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("$artistName • ${release.year} • ${release.trackCount} tracks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onPlayAll, shape = CircleShape) { Text("Play") }
                        FilterChip(selected = false, onClick = { onOpenCredits(release.title) }, label = { Text("Credits") })
                        FilterChip(selected = false, onClick = onOpenMoreAlbums, label = { Text("More Albums") })
                    }
                }
            }
        }
        items(tracks, key = { "${release.id}-${it.rank}" }) { track ->
            WaveAdaptiveCard(modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp), onClick = onPlayAll) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("${track.rank}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Column(Modifier.weight(1f)) {
                        StopScrollMarqueeText(track.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Text(track.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun WaveMixForYouScreen(
    onPlayMixTrack: (WaveChartTrack) -> Unit = {},
    onOpenMoods: () -> Unit = {}
) {
    val mixes = remember {
        listOf(
            WaveChartTrack(1, "Daily Mix 1", "Midnight Neon Drift", "Aria & The Waves", "Chill Synth"),
            WaveChartTrack(2, "Daily Mix 2", "Monsoon Echoes", "Kiran Rao Collective", "Indie"),
            WaveChartTrack(3, "Discovery", "Velvet Horizon", "Lumen Synth", "Focus"),
            WaveChartTrack(4, "Replay", "Pulse of Kochi", "Malabar Groove", "Energy")
        )
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Mix For You", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                FilterChip(selected = false, onClick = onOpenMoods, label = { Text("Tune Mood") })
            }
        }
        items(mixes, key = { it.rank }) { track ->
            WaveAdaptiveCard(modifier = Modifier.fillMaxWidth(), onClick = { onPlayMixTrack(track) }) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${track.rank}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(track.delta.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        StopScrollMarqueeText(track.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text("${track.artist} • ${track.region}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
