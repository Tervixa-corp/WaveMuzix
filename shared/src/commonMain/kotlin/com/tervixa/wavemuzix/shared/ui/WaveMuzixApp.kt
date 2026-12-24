package com.tervixa.wavemuzix.shared.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tervixa.wavemuzix.shared.audio.WaveEqualizerController
import com.tervixa.wavemuzix.shared.data.AppThemeMode
import com.tervixa.wavemuzix.shared.data.PlayerVisualStyle
import com.tervixa.wavemuzix.shared.data.TextSizeScale
import com.tervixa.wavemuzix.shared.lyrics.WaveLyricsController
import com.tervixa.wavemuzix.shared.playback.WavePlaybackPolicyController
import com.tervixa.wavemuzix.shared.social.WaveSocialHubController
import com.tervixa.wavemuzix.shared.data.AudioFxPresets
import com.tervixa.wavemuzix.shared.data.AudioQualityPreset
import com.tervixa.wavemuzix.shared.data.SharedMusicPlayer
import com.tervixa.wavemuzix.shared.data.WaveLocalStore
import com.tervixa.wavemuzix.shared.data.WaveSettingsRepository
import com.tervixa.wavemuzix.shared.data.WaveSettingsState
import com.tervixa.wavemuzix.shared.model.AudioFxPreset
import com.tervixa.wavemuzix.shared.model.Song
import com.tervixa.wavemuzix.shared.platform.PlatformBackHandler
import com.tervixa.wavemuzix.shared.platform.createPlatformActions
import com.tervixa.wavemuzix.shared.platform.currentPlatformCapabilities
import com.tervixa.wavemuzix.shared.ui.navigation.AdaptiveNavigationScaffold
import com.tervixa.wavemuzix.shared.ui.navigation.WaveDestination
import com.tervixa.wavemuzix.shared.ui.theme.LocalWaveIsDark
import com.tervixa.wavemuzix.shared.ui.theme.WaveMotion
import com.tervixa.wavemuzix.shared.ui.theme.WaveMuzixTheme
import com.tervixa.wavemuzix.shared.ui.theme.WavePillShape
import com.tervixa.wavemuzix.shared.ui.theme.modernPressScale
import com.tervixa.wavemuzix.shared.ui.theme.waveCardSurface

/**
 * Shared Compose Multiplatform root application running natively across
 * Android, iOS, macOS, Windows, and Linux.
 */
@Composable
fun WaveMuzixApp(
    settingsRepository: WaveSettingsRepository = remember { WaveSettingsRepository() },
    localStore: WaveLocalStore = remember { WaveLocalStore() },
    musicPlayer: SharedMusicPlayer = remember(localStore) { SharedMusicPlayer(localStore = localStore) }
) {
    val settings by settingsRepository.state.collectAsState()
    val library by localStore.snapshot.collectAsState()
    val playback by musicPlayer.playbackState.collectAsState()
    val queueState by musicPlayer.queueState.collectAsState()
    val capabilities = remember { currentPlatformCapabilities() }
    val actions = remember { createPlatformActions() }

    var currentDestination by remember { mutableStateOf(WaveDestination.HOME) }
    var isPlayerOpen by remember { mutableStateOf(false) }
    var isAudioFxOpen by remember { mutableStateOf(false) }
    var activeFeatureSheet by remember { mutableStateOf(WaveFeatureSheet.NONE) }
    val equalizerController = remember { WaveEqualizerController() }
    val playbackPolicyController = remember { WavePlaybackPolicyController() }
    val lyricsController = remember { WaveLyricsController() }
    val socialHubController = remember { WaveSocialHubController() }
    var searchQuery by remember { mutableStateOf("") }

    val activeSong = playback.currentSong ?: queueState.activeSong

    PlatformBackHandler(enabled = activeFeatureSheet != WaveFeatureSheet.NONE || isAudioFxOpen || isPlayerOpen) {
        when {
            activeFeatureSheet != WaveFeatureSheet.NONE -> activeFeatureSheet = WaveFeatureSheet.NONE
            isAudioFxOpen -> isAudioFxOpen = false
            isPlayerOpen -> isPlayerOpen = false
        }
    }

    WaveMuzixTheme(
        themeMode = settings.themeMode,
        useDynamicColor = settings.useDynamicColor,
        reduceMotion = settings.disableHeavyAnimations
    ) {
        val isDark = LocalWaveIsDark.current

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .onPreviewKeyEvent { event ->
                    if (!capabilities.supportsDesktopShortcuts || event.type != KeyEventType.KeyDown) {
                        return@onPreviewKeyEvent false
                    }
                    val mod = event.isCtrlPressed || event.isMetaPressed
                    when {
                        event.key == Key.Spacebar -> {
                            musicPlayer.togglePlayPause(); true
                        }
                        event.key == Key.DirectionRight && mod -> {
                            musicPlayer.skipNext(); true
                        }
                        event.key == Key.DirectionLeft && mod -> {
                            musicPlayer.skipPrevious(); true
                        }
                        event.key == Key.Escape && (isPlayerOpen || isAudioFxOpen) -> {
                            if (isAudioFxOpen) isAudioFxOpen = false else isPlayerOpen = false
                            true
                        }
                        mod && event.key == Key.One -> { currentDestination = WaveDestination.HOME; true }
                        mod && event.key == Key.Two -> { currentDestination = WaveDestination.SEARCH; true }
                        mod && event.key == Key.Three -> { currentDestination = WaveDestination.LIBRARY; true }
                        mod && event.key == Key.Four -> { currentDestination = WaveDestination.SETTINGS; true }
                        else -> false
                    }
                }
        ) {
            AdaptiveNavigationScaffold(
                currentDestination = currentDestination,
                onSelectDestination = { currentDestination = it },
                activeSong = activeSong,
                isPlaying = playback.isPlaying,
                onTogglePlayPause = { musicPlayer.togglePlayPause() },
                onSkipNext = { musicPlayer.skipNext() },
                onOpenPlayer = { isPlayerOpen = true }
            ) { isExpandedWidth ->
                when (currentDestination) {
                    WaveDestination.HOME -> SharedHomeScreen(
                        tracks = queueState.queue,
                        favorites = library.favorites,
                        activeSong = activeSong,
                        platformLabel = "${capabilities.target.name} • v${capabilities.appVersionName}",
                        onPlaySong = { song -> musicPlayer.playSong(song) },
                        onToggleFavorite = { song ->
                            val added = localStore.toggleFavorite(song)
                            actions.showToast(if (added) "Added to Favorites" else "Removed from Favorites")
                        }
                    )

                    WaveDestination.SEARCH -> SharedSearchScreen(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        allTracks = (queueState.queue + library.favorites + library.history).distinctBy { it.videoId },
                        onPlaySong = { song -> musicPlayer.playSong(song) }
                    )

                    WaveDestination.LIBRARY -> SharedLibraryScreen(
                        favorites = library.favorites,
                        playlists = library.playlists.map { it.title to it.songIds.size },
                        history = library.history,
                        onPlaySong = { song -> musicPlayer.playSong(song) },
                        onExportBackup = {
                            val payload = localStore.exportBackupJson()
                            actions.shareText("WaveMuzix Library Backup", payload)
                            actions.showToast("Library backup prepared (${payload.length} chars)")
                        }
                    )

                    WaveDestination.SETTINGS -> SharedSettingsScreen(
                        settings = settings,
                        capabilitiesLabel = "${capabilities.target.name} (Build ${capabilities.appVersionCode})",
                        onThemeModeChange = settingsRepository::updateThemeMode,
                        onDynamicColorChange = settingsRepository::setDynamicColor,
                        onGlassEffectsChange = settingsRepository::setGlassEffects,
                        onReduceMotionChange = settingsRepository::setDisableHeavyAnimations,
                        onWaveformSeekbarChange = settingsRepository::setUseWaveformSeekbar,
                        onAudioQualityChange = settingsRepository::setAudioQuality,
                        onCrossfadeToggle = { enabled -> settingsRepository.setCrossfade(enabled) },
                        onOpenAudioFx = { activeFeatureSheet = WaveFeatureSheet.EQUALIZER_DSP },
                        onOpenFeatureSheet = { activeFeatureSheet = it },
                        onTextSizeChange = settingsRepository::setTextSizeScale,
                        onScrollTitlesChange = settingsRepository::setScrollLongTitles,
                        onPlayerStyleChange = settingsRepository::setPlayerVisualStyle
                    )
                }

                // Expanded / Compact Full-Screen Player Overlay
                AnimatedVisibility(
                    visible = isPlayerOpen && activeSong != null,
                    enter = WaveMotion.overlayEnter(settings.disableHeavyAnimations),
                    exit = WaveMotion.overlayExit(settings.disableHeavyAnimations)
                ) {
                    if (activeSong != null) {
                        SharedPlayerOverlay(
                            song = activeSong,
                            queue = queueState.queue,
                            isExpandedTwoPane = isExpandedWidth,
                            isPlaying = playback.isPlaying,
                            positionMs = playback.positionMs,
                            durationMs = playback.durationMs.coerceAtLeast(activeSong.durationMs.coerceAtLeast(1L)),
                            isFavorite = library.favorites.any { it.videoId == activeSong.videoId },
                            shuffleEnabled = queueState.shuffleEnabled,
                            activeFxPreset = queueState.activeFxPreset,
                            isDark = isDark,
                            onDismiss = { isPlayerOpen = false },
                            onTogglePlayPause = { musicPlayer.togglePlayPause() },
                            onSkipNext = { musicPlayer.skipNext() },
                            onSkipPrevious = { musicPlayer.skipPrevious() },
                            onSeekTo = { musicPlayer.seekTo(it) },
                            onToggleFavorite = { localStore.toggleFavorite(activeSong) },
                            onToggleShuffle = { musicPlayer.toggleShuffle() },
                            onCycleRepeat = { musicPlayer.cycleRepeatMode() },
                            onOpenAudioFx = { isAudioFxOpen = true },
                            onSelectQueueSong = { musicPlayer.playSong(it) },
                            onShare = {
                                actions.shareText(
                                    activeSong.title,
                                    "Listening to ${activeSong.title} by ${activeSong.artist} on WaveMuzix v2.0.0"
                                )
                            }
                        )
                    }
                }

                // Feature Hub Modal (10-Band EQ/AutoEq, Listen Together, Scrobbling/Cast/QR, Lyrics/AI, Wrapped, Playback Policy, App Logs)
                AnimatedVisibility(
                    visible = activeFeatureSheet != WaveFeatureSheet.NONE,
                    enter = WaveMotion.overlayEnter(settings.disableHeavyAnimations),
                    exit = WaveMotion.overlayExit(settings.disableHeavyAnimations)
                ) {
                    WaveFeatureHubModal(
                        activeSheet = activeFeatureSheet,
                        equalizerController = equalizerController,
                        playbackPolicyController = playbackPolicyController,
                        lyricsController = lyricsController,
                        socialHubController = socialHubController,
                        history = library.history,
                        onToast = actions::showToast,
                        onDismiss = { activeFeatureSheet = WaveFeatureSheet.NONE }
                    )
                }

                // Shared AudioFX Preset Overlay
                AnimatedVisibility(
                    visible = isAudioFxOpen,
                    enter = WaveMotion.overlayEnter(settings.disableHeavyAnimations),
                    exit = WaveMotion.overlayExit(settings.disableHeavyAnimations)
                ) {
                    SharedAudioFxSheet(
                        activePreset = queueState.activeFxPreset,
                        isDark = isDark,
                        onSelectPreset = { preset ->
                            musicPlayer.applyFxPreset(preset)
                            actions.showToast("Applied ${preset.name} EQ")
                        },
                        onDismiss = { isAudioFxOpen = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun SharedHomeScreen(
    tracks: List<Song>,
    favorites: List<Song>,
    activeSong: Song?,
    platformLabel: String,
    onPlaySong: (Song) -> Unit,
    onToggleFavorite: (Song) -> Unit
) {
    val isDark = LocalWaveIsDark.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "WaveMuzix",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Native Compose Multiplatform • $platformLabel",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (favorites.isNotEmpty()) {
            item {
                Text(
                    text = "Quick Resume",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(favorites, key = { it.videoId }) { song ->
                        val interaction = remember { MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .width(220.dp)
                                .modernPressScale(interaction)
                                .waveCardSurface(
                                    shape = WavePillShape,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    isDark = isDark,
                                    lightElevation = 5.dp
                                )
                                .clickable(interactionSource = interaction, indication = null) { onPlaySong(song) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .waveCardSurface(
                                        shape = CircleShape,
                                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                        isDark = isDark,
                                        lightElevation = 0.dp
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = song.artist,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Up Next & Essentials",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(tracks, key = { it.videoId }) { song ->
            val isFav = favorites.any { it.videoId == song.videoId }
            val isActive = activeSong?.videoId == song.videoId
            val interaction = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .modernPressScale(interaction)
                    .waveCardSurface(
                        shape = RoundedCornerShape(22.dp),
                        containerColor = if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        else MaterialTheme.colorScheme.surfaceContainer,
                        isDark = isDark,
                        lightElevation = 4.dp
                    )
                    .clickable(interactionSource = interaction, indication = null) { onPlaySong(song) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${song.artist} • ${song.album}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = { onToggleFavorite(song) }) {
                    Icon(
                        imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SharedSearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    allTracks: List<Song>,
    onPlaySong: (Song) -> Unit
) {
    val isDark = LocalWaveIsDark.current
    val filtered = remember(query, allTracks) {
        if (query.isBlank()) allTracks
        else allTracks.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.artist.contains(query, ignoreCase = true) ||
                it.album.contains(query, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Search",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Songs, artists, albums...") },
                singleLine = true,
                shape = WavePillShape,
                modifier = Modifier.fillMaxWidth()
            )
        }
        items(filtered, key = { it.videoId }) { song ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .waveCardSurface(
                        shape = RoundedCornerShape(20.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        isDark = isDark,
                        lightElevation = 4.dp
                    )
                    .clickable { onPlaySong(song) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(song.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(song.artist, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun SharedLibraryScreen(
    favorites: List<Song>,
    playlists: List<Pair<String, Int>>,
    history: List<Song>,
    onPlaySong: (Song) -> Unit,
    onExportBackup: () -> Unit
) {
    val isDark = LocalWaveIsDark.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Library", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                FilterChip(
                    selected = false,
                    onClick = onExportBackup,
                    label = { Text("Export JSON") }
                )
            }
        }
        item {
            Text("Playlists (${playlists.size})", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }
        items(playlists) { (title, count) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .waveCardSurface(
                        shape = RoundedCornerShape(22.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        isDark = isDark,
                        lightElevation = 4.dp
                    )
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text("$count tracks", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Text("Favorites (${favorites.size}) • Recent (${history.size})", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }
        items(favorites, key = { it.videoId }) { song ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .waveCardSurface(
                        shape = RoundedCornerShape(20.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        isDark = isDark,
                        lightElevation = 4.dp
                    )
                    .clickable { onPlaySong(song) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(song.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(song.artist, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun SharedSettingsScreen(
    settings: WaveSettingsState,
    capabilitiesLabel: String,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onGlassEffectsChange: (Boolean) -> Unit,
    onReduceMotionChange: (Boolean) -> Unit,
    onWaveformSeekbarChange: (Boolean) -> Unit,
    onAudioQualityChange: (AudioQualityPreset) -> Unit,
    onCrossfadeToggle: (Boolean) -> Unit,
    onOpenAudioFx: () -> Unit,
    onOpenFeatureSheet: (WaveFeatureSheet) -> Unit = {},
    onTextSizeChange: (TextSizeScale) -> Unit = {},
    onScrollTitlesChange: (Boolean) -> Unit = {},
    onPlayerStyleChange: (PlayerVisualStyle) -> Unit = {}
) {
    var settingsQuery by remember { mutableStateOf("") }
    val isDark = LocalWaveIsDark.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Settings", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            Text(
                text = "WaveMuzix v2.4.0 • $capabilitiesLabel",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = settingsQuery,
                onValueChange = { settingsQuery = it },
                placeholder = { Text("Search settings, EQ, Cast, Wrapped...") },
                singleLine = true,
                shape = WavePillShape,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .waveCardSurface(RoundedCornerShape(24.dp), MaterialTheme.colorScheme.surfaceContainer, isDark, 4.dp)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("WaveMuzix Studio & Feature Hub", style = MaterialTheme.typography.titleMedium)
                val hubs = listOf(
                    "10-Band EQ, AutoEq (8,850) & DSP" to WaveFeatureSheet.EQUALIZER_DSP,
                    "Listen Together Synced Rooms" to WaveFeatureSheet.LISTEN_TOGETHER,
                    "Scrobbling (Last.fm / ListenBrainz / Libre.fm) & QR Sync" to WaveFeatureSheet.SCROBBLING_CAST,
                    "Lyrics Providers (8) & AI Translation (Kilo)" to WaveFeatureSheet.LYRICS_AI,
                    "Listening Wrapped & Activity Heatmap" to WaveFeatureSheet.WRAPPED_ANALYTICS,
                    "Media Quality, Sleep Timer, Smart Downloads & AiSList" to WaveFeatureSheet.PLAYBACK_POLICY,
                    "In-App Diagnostic Log Viewer" to WaveFeatureSheet.APP_LOGS,
                    "Browse, Charts, Moods & Genres" to WaveFeatureSheet.DISCOVERY_BROWSE,
                    "Moods & Genres Explorer" to WaveFeatureSheet.DISCOVERY_MOODS,
                    "Podcasts & Long-Track Auto-Resume" to WaveFeatureSheet.DISCOVERY_PODCASTS,
                    "Track Credits & Artist Discography" to WaveFeatureSheet.TRACK_CREDITS,
                    "More Albums (Albums / Singles / EPs)" to WaveFeatureSheet.MORE_ALBUMS,
                    "Share as Image Card (Song/Album/Artist)" to WaveFeatureSheet.SHARE_CARD_BUILDER,
                    "Song Recognition History (200 Tracks)" to WaveFeatureSheet.RECOGNITION_HISTORY,
                    "Android Auto & CarPlay Config" to WaveFeatureSheet.ANDROID_AUTO_CONFIG
                ).filter { settingsQuery.isBlank() || it.first.contains(settingsQuery, ignoreCase = true) }
                hubs.forEach { (label, sheet) ->
                    FilterChip(selected = false, onClick = { onOpenFeatureSheet(sheet) }, label = { Text(label) })
                }
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .waveCardSurface(
                        shape = RoundedCornerShape(24.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        isDark = isDark,
                        lightElevation = 4.dp
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Appearance", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                SettingToggleRow("Dynamic Color", settings.useDynamicColor, onDynamicColorChange)
                SettingToggleRow("Glass Surfaces", settings.enableGlassEffects, onGlassEffectsChange)
                SettingToggleRow("Reduce Motion", settings.disableHeavyAnimations, onReduceMotionChange)
                SettingToggleRow("Waveform Seekbar", settings.useWaveformSeekbar, onWaveformSeekbarChange)
                SettingToggleRow("Scroll Long Titles", settings.scrollLongTitles, onScrollTitlesChange)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextSizeScale.entries.forEach { scale ->
                        FilterChip(selected = settings.textSizeScale == scale, onClick = { onTextSizeChange(scale) }, label = { Text(scale.label) })
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PlayerVisualStyle.entries) { style ->
                        FilterChip(selected = settings.playerVisualStyle == style, onClick = { onPlayerStyleChange(style) }, label = { Text(style.label) })
                    }
                }
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .waveCardSurface(
                        shape = RoundedCornerShape(24.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        isDark = isDark,
                        lightElevation = 4.dp
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Audio & Playback", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AudioQualityPreset.entries) { preset ->
                        FilterChip(
                            selected = settings.audioQuality == preset,
                            onClick = { onAudioQualityChange(preset) },
                            label = { Text(preset.label) }
                        )
                    }
                }
                SettingToggleRow("Equal-Power Crossfade (${settings.crossfadeDurationSec}s)", settings.crossfadeEnabled, onCrossfadeToggle)
                FilterChip(
                    selected = false,
                    onClick = onOpenAudioFx,
                    leadingIcon = { Icon(Icons.Rounded.Equalizer, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    label = { Text("Open Equalizer & 8D Spatial FX") }
                )
            }
        }
    }
}

@Composable
private fun SettingToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SharedPlayerOverlay(
    song: Song,
    queue: List<Song>,
    isExpandedTwoPane: Boolean,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    isFavorite: Boolean,
    shuffleEnabled: Boolean,
    activeFxPreset: AudioFxPreset,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenAudioFx: () -> Unit,
    onSelectQueueSong: (Song) -> Unit,
    onShare: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Close Player")
                }
                Text("Now Playing • ${activeFxPreset.name}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row {
                    IconButton(onClick = onOpenAudioFx) {
                        Icon(Icons.Rounded.Equalizer, contentDescription = "Audio FX")
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            if (isExpandedTwoPane) {
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(28.dp)
                ) {
                    PlayerControlsPane(
                        modifier = Modifier.weight(1f),
                        song = song,
                        isPlaying = isPlaying,
                        positionMs = positionMs,
                        durationMs = durationMs,
                        isFavorite = isFavorite,
                        shuffleEnabled = shuffleEnabled,
                        isDark = isDark,
                        onTogglePlayPause = onTogglePlayPause,
                        onSkipNext = onSkipNext,
                        onSkipPrevious = onSkipPrevious,
                        onSeekTo = onSeekTo,
                        onToggleFavorite = onToggleFavorite,
                        onToggleShuffle = onToggleShuffle,
                        onCycleRepeat = onCycleRepeat
                    )
                    Column(
                        modifier = Modifier
                            .weight(0.85f)
                            .fillMaxHeight()
                            .waveCardSurface(
                                shape = RoundedCornerShape(28.dp),
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                isDark = isDark,
                                lightElevation = 6.dp
                            )
                            .padding(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.QueueMusic, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Up Next", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Spacer(Modifier.height(12.dp))
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(queue, key = { it.videoId }) { qSong ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .waveCardSurface(
                                            shape = RoundedCornerShape(18.dp),
                                            containerColor = if (qSong.videoId == song.videoId)
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            isDark = isDark,
                                            lightElevation = 0.dp
                                        )
                                        .clickable { onSelectQueueSong(qSong) }
                                        .padding(14.dp)
                                ) {
                                    Column {
                                        Text(qSong.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                        Text(qSong.artist, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                PlayerControlsPane(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    song = song,
                    isPlaying = isPlaying,
                    positionMs = positionMs,
                    durationMs = durationMs,
                    isFavorite = isFavorite,
                    shuffleEnabled = shuffleEnabled,
                    isDark = isDark,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipNext = onSkipNext,
                    onSkipPrevious = onSkipPrevious,
                    onSeekTo = onSeekTo,
                    onToggleFavorite = onToggleFavorite,
                    onToggleShuffle = onToggleShuffle,
                    onCycleRepeat = onCycleRepeat
                )
            }
        }
    }
}

@Composable
private fun PlayerControlsPane(
    modifier: Modifier,
    song: Song,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    isFavorite: Boolean,
    shuffleEnabled: Boolean,
    isDark: Boolean,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(240.dp)
                .waveCardSurface(
                    shape = RoundedCornerShape(28.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    isDark = isDark,
                    lightElevation = 10.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = song.title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(72.dp)
            )
        }
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(song.title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.artist, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        val fraction = (positionMs.toFloat() / durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
        Slider(
            value = fraction,
            onValueChange = { onSeekTo((it * durationMs).toLong()) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleShuffle) {
                Icon(
                    Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (shuffleEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onSkipPrevious) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(34.dp))
            }
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .waveCardSurface(
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.primary,
                        isDark = isDark,
                        lightElevation = 6.dp
                    )
                    .clickable(onClick = onTogglePlayPause),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }
            IconButton(onClick = onSkipNext) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", modifier = Modifier.size(34.dp))
            }
            IconButton(onClick = onCycleRepeat) {
                Icon(Icons.Rounded.Repeat, contentDescription = "Repeat", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SharedAudioFxSheet(
    activePreset: AudioFxPreset,
    isDark: Boolean,
    onSelectPreset: (AudioFxPreset) -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("AudioFX & 8D Spatial", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Close AudioFX")
                }
            }
            AudioFxPresets.all.forEach { preset ->
                val selected = preset.id == activePreset.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .waveCardSurface(
                            shape = RoundedCornerShape(22.dp),
                            containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceContainer,
                            isDark = isDark,
                            lightElevation = 4.dp
                        )
                        .clickable { onSelectPreset(preset) }
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(preset.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            text = "Bands: ${preset.bandsDb.joinToString(" / ") { "${it}dB" }}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (preset.spatial8DEnabled) {
                        Text("8D", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
