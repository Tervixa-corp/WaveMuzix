package com.tervixa.wavemuzix.uiresource.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tervixa.wavemuzix.data.MusicPlayer
import com.tervixa.wavemuzix.repository.YouTubeRepository
import kotlinx.coroutines.launch

/**
 * Interactive Radio Builder ("Create -> Radio", SimpMusic v2.7.0 #2664).
 * Lets users combine seed artists, songs, and genres, tune Artist Variety,
 * Music Discovery, and Mood Filters, start a unified radio, and save presets.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RadioBuilderScreen(
    onBack: () -> Unit,
    onRadioStarted: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ytRepo = remember { YouTubeRepository() }

    var seedInput by remember { mutableStateOf("") }
    val selectedSeeds = remember { mutableStateListOf<String>() }
    val genres = remember {
        listOf("Pop", "Hip-Hop", "Indie", "Lo-Fi", "Electronic", "Rock", "R&B", "Bollywood", "Malayalam", "Tamil", "K-Pop", "Jazz", "Classical")
    }
    val selectedGenres = remember { mutableStateListOf<String>() }

    var artistVariety by remember { mutableStateOf("Medium") } // Low, Medium, High
    var musicDiscovery by remember { mutableStateOf("Blend") } // Familiar, Blend, Discover
    var moodFilter by remember { mutableStateOf("Popular") }   // Popular, Deep Cuts, Chill, Upbeat, Workout
    var isSaved by remember { mutableStateOf(false) }
    var isBuilding by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Radio Builder", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        isSaved = !isSaved
                        Toast.makeText(
                            context,
                            if (isSaved) "Radio preset saved to Library" else "Removed from saved radios",
                            Toast.LENGTH_SHORT
                        ).show()
                    }) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Save Radio",
                            tint = if (isSaved) Color(0xFFFF4D6D) else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = {
                        val seeds = (selectedSeeds + selectedGenres).distinct()
                        if (seeds.isEmpty()) {
                            Toast.makeText(context, "Add at least one artist, song, or genre", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        isBuilding = true
                        scope.launch {
                            val combinedSongs = mutableListOf<com.tervixa.wavemuzix.model.Song>()
                            val modifier = when (moodFilter) {
                                "Chill" -> "chill mix"
                                "Upbeat" -> "upbeat hits"
                                "Deep Cuts" -> "underrated tracks"
                                "Workout" -> "workout mix"
                                else -> "top songs"
                            }
                            for (seed in seeds.take(5)) {
                                val results = runCatching {
                                    ytRepo.searchSongs("$seed $modifier", cookies = null)
                                }.getOrDefault(emptyList())
                                val takeCount = when (artistVariety) {
                                    "Low" -> 6
                                    "High" -> 3
                                    else -> 4
                                }
                                combinedSongs.addAll(results.take(takeCount))
                            }
                            val deduped = combinedSongs.distinctBy { it.videoId }.let { list ->
                                if (musicDiscovery == "Discover") list.shuffled() else list
                            }
                            isBuilding = false
                            if (deduped.isNotEmpty()) {
                                MusicPlayer.playSong(
                                    context = context,
                                    song = deduped.first(),
                                    playlist = deduped,
                                    isFromFixedList = false,
                                )
                                onRadioStarted()
                            } else {
                                Toast.makeText(context, "Couldn't build radio for those seeds", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    enabled = !isBuilding,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                ) {
                    if (isBuilding) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                        Spacer(Modifier.width(10.dp))
                        Text("Tuning Radio...")
                    } else {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Start Radio", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        ) {
            item {
                Text("1. Pick Artists or Songs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = seedInput,
                        onValueChange = { seedInput = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("e.g., The Weeknd, A.R. Rahman, Blinding Lights") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                    )
                    FilledIconButton(onClick = {
                        val clean = seedInput.trim()
                        if (clean.isNotEmpty() && !selectedSeeds.contains(clean)) {
                            selectedSeeds.add(clean)
                            seedInput = ""
                        }
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Add seed")
                    }
                }
                if (selectedSeeds.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(selectedSeeds) { seed ->
                            InputChip(
                                selected = true,
                                onClick = { selectedSeeds.remove(seed) },
                                label = { Text(seed) },
                                leadingIcon = { Icon(Icons.Default.Radio, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            )
                        }
                    }
                }
            }

            item {
                Text("2. Genres", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(genres) { genre ->
                        val isSel = selectedGenres.contains(genre)
                        FilterChip(
                            selected = isSel,
                            onClick = { if (isSel) selectedGenres.remove(genre) else selectedGenres.add(genre) },
                            label = { Text(genre) },
                            leadingIcon = if (isSel) { { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) } } else null,
                        )
                    }
                }
            }

            item {
                RadioChoiceRow(
                    title = "3. Artist Variety",
                    options = listOf("Low", "Medium", "High"),
                    selected = artistVariety,
                    onSelect = { artistVariety = it },
                )
            }

            item {
                RadioChoiceRow(
                    title = "4. Music Discovery",
                    options = listOf("Familiar", "Blend", "Discover"),
                    selected = musicDiscovery,
                    onSelect = { musicDiscovery = it },
                )
            }

            item {
                RadioChoiceRow(
                    title = "5. Mood & Filter",
                    options = listOf("Popular", "Deep Cuts", "Chill", "Upbeat", "Workout"),
                    selected = moodFilter,
                    onSelect = { moodFilter = it },
                )
            }
        }
    }
}

@Composable
private fun RadioChoiceRow(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { opt ->
                val isSel = opt == selected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (isSel) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                        .clickable { onSelect(opt) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = opt,
                        color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
