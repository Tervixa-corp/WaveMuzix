package com.tervixa.wavemuzix.shared.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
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
import androidx.compose.ui.unit.dp
import com.tervixa.wavemuzix.shared.analytics.WaveWrappedEngine
import com.tervixa.wavemuzix.shared.audio.AudioOutputRoute
import com.tervixa.wavemuzix.shared.audio.WaveAutoEqCatalog
import com.tervixa.wavemuzix.shared.audio.WaveEqualizerController
import com.tervixa.wavemuzix.shared.audio.WaveTenBandPresets
import com.tervixa.wavemuzix.shared.lyrics.ExtendedAiProvider
import com.tervixa.wavemuzix.shared.lyrics.WaveLyricsController
import com.tervixa.wavemuzix.shared.model.Song
import com.tervixa.wavemuzix.shared.playback.WavePlaybackPolicyController
import com.tervixa.wavemuzix.shared.social.ScrobbleService
import com.tervixa.wavemuzix.shared.social.WaveSocialHubController
import com.tervixa.wavemuzix.shared.ui.theme.LocalWaveIsDark
import com.tervixa.wavemuzix.shared.ui.theme.WavePillShape
import com.tervixa.wavemuzix.shared.ui.theme.waveCardSurface

enum class WaveFeatureSheet {
    NONE,
    EQUALIZER_DSP,
    LISTEN_TOGETHER,
    SCROBBLING_CAST,
    LYRICS_AI,
    WRAPPED_ANALYTICS,
    PLAYBACK_POLICY,
    APP_LOGS,
    DISCOVERY_BROWSE,
    DISCOVERY_MOODS,
    DISCOVERY_PODCASTS,
    TRACK_CREDITS,
    MORE_ALBUMS,
    SHARE_CARD_BUILDER,
    RECOGNITION_HISTORY,
    ANDROID_AUTO_CONFIG
}

@Composable
fun WaveFeatureHubModal(
    activeSheet: WaveFeatureSheet,
    equalizerController: WaveEqualizerController,
    playbackPolicyController: WavePlaybackPolicyController,
    lyricsController: WaveLyricsController,
    socialHubController: WaveSocialHubController,
    history: List<Song>,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    if (activeSheet == WaveFeatureSheet.NONE) return
    val isDark = LocalWaveIsDark.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val title = when (activeSheet) {
                    WaveFeatureSheet.EQUALIZER_DSP -> "10-Band EQ, AutoEq & DSP"
                    WaveFeatureSheet.LISTEN_TOGETHER -> "Listen Together"
                    WaveFeatureSheet.SCROBBLING_CAST -> "Scrobbling, Cast & QR Sync"
                    WaveFeatureSheet.LYRICS_AI -> "Lyrics Sources & AI Translation"
                    WaveFeatureSheet.WRAPPED_ANALYTICS -> "WaveMuzix Wrapped"
                    WaveFeatureSheet.PLAYBACK_POLICY -> "Media Quality, Sleep & Downloads"
                    WaveFeatureSheet.APP_LOGS -> "In-App Diagnostic Logs"
                    WaveFeatureSheet.DISCOVERY_BROWSE -> "Browse & Charts"
                    WaveFeatureSheet.DISCOVERY_MOODS -> "Moods & Genres"
                    WaveFeatureSheet.DISCOVERY_PODCASTS -> "Podcasts & Long-Track Resume"
                    WaveFeatureSheet.TRACK_CREDITS -> "Track Credits"
                    WaveFeatureSheet.MORE_ALBUMS -> "Artist Discography"
                    WaveFeatureSheet.SHARE_CARD_BUILDER -> "Share as Image Card"
                    WaveFeatureSheet.RECOGNITION_HISTORY -> "Recognition History (200)"
                    WaveFeatureSheet.ANDROID_AUTO_CONFIG -> "Android Auto & CarPlay"
                    WaveFeatureSheet.NONE -> ""
                }
                Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Close")
                }
            }
            Spacer(Modifier.height(12.dp))

            when (activeSheet) {
                WaveFeatureSheet.EQUALIZER_DSP -> EqualizerDspPanel(equalizerController, isDark, onToast)
                WaveFeatureSheet.LISTEN_TOGETHER -> ListenTogetherPanel(socialHubController, isDark, onToast)
                WaveFeatureSheet.SCROBBLING_CAST -> ScrobblingAndCastPanel(socialHubController, isDark, onToast)
                WaveFeatureSheet.LYRICS_AI -> LyricsAndAiPanel(lyricsController, isDark)
                WaveFeatureSheet.WRAPPED_ANALYTICS -> WrappedAnalyticsPanel(history, isDark, onToast)
                WaveFeatureSheet.PLAYBACK_POLICY -> PlaybackPolicyPanel(playbackPolicyController, isDark, onToast)
                WaveFeatureSheet.APP_LOGS -> AppLogsPanel(socialHubController, isDark)
                WaveFeatureSheet.DISCOVERY_BROWSE -> WaveBrowseScreen(onPlayChartTrack = { onToast("Playing ${it.title}") })
                WaveFeatureSheet.DISCOVERY_MOODS -> WaveMoodScreen(onSelectMoodMix = { onToast("Filtered mix: $it") })
                WaveFeatureSheet.DISCOVERY_PODCASTS -> WavePodcastsScreen(onResumeEpisode = { onToast("Resuming ${it.episodeTitle}") })
                WaveFeatureSheet.TRACK_CREDITS -> WaveCreditsScreen(trackTitle = history.firstOrNull()?.title ?: "WaveMuzix Track", onCopyCredits = { onToast("Credits copied") })
                WaveFeatureSheet.MORE_ALBUMS -> WaveMoreAlbumsScreen(artistName = history.firstOrNull()?.artist ?: "Featured Artist", onOpenRelease = { onToast("Opened ${it.title}") })
                WaveFeatureSheet.SHARE_CARD_BUILDER -> WaveShareCardBuilderScreen(initialTitle = history.firstOrNull()?.title ?: "Midnight Neon Drift", initialSubtitle = history.firstOrNull()?.artist ?: "WaveMuzix", onExportCard = onToast)
                WaveFeatureSheet.RECOGNITION_HISTORY -> WaveRecognitionHistoryScreen(items = emptyList(), onRecognizeNow = { onToast("Listening for audio fingerprint...") })
                WaveFeatureSheet.ANDROID_AUTO_CONFIG -> WaveAndroidAutoConfigScreen(onToast = onToast)
                WaveFeatureSheet.NONE -> {}
            }
        }
    }
}

@Composable
private fun EqualizerDspPanel(
    controller: WaveEqualizerController,
    isDark: Boolean,
    onToast: (String) -> Unit
) {
    val eq by controller.state.collectAsState()
    var autoEqQuery by remember { mutableStateOf("") }
    val matchedHeadphones = remember(autoEqQuery) { WaveAutoEqCatalog.search(autoEqQuery).take(6) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 48.dp)) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Enable 10-Band Equalizer (${eq.activePresetName})", style = MaterialTheme.typography.titleMedium)
                Switch(checked = eq.equalizerEnabled, onCheckedChange = controller::setEqualizerEnabled)
            }
        }
        item {
            Text("Per-Output Curve", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AudioOutputRoute.entries) { route ->
                    FilterChip(
                        selected = eq.activeOutput == route,
                        onClick = { controller.selectOutputRoute(route) },
                        label = { Text(route.displayName) }
                    )
                }
            }
        }
        item {
            Text("22 Built-in Presets", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(WaveTenBandPresets.all) { preset ->
                    FilterChip(
                        selected = eq.activePresetName == preset.name,
                        onClick = { controller.applyPreset(preset) },
                        label = { Text(preset.name) }
                    )
                }
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .waveCardSurface(RoundedCornerShape(22.dp), MaterialTheme.colorScheme.surfaceContainer, isDark, 4.dp)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                WaveTenBandPresets.frequencyLabels.forEachIndexed { idx, hzLabel ->
                    val gain = eq.currentBandsDb.getOrElse(idx) { 0f }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${hzLabel}Hz", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(end = 8.dp))
                        Slider(
                            value = gain,
                            onValueChange = { controller.setBandGain(idx, it) },
                            valueRange = -12f..12f,
                            modifier = Modifier.weight(1f)
                        )
                        Text("${gain.toInt()}dB", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        item {
            Text("AutoEq Headphone Profiles", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = autoEqQuery,
                onValueChange = { autoEqQuery = it },
                placeholder = { Text("Search headphones (Sony XM5, AirPods, HD 600...)") },
                singleLine = true,
                shape = WavePillShape,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            matchedHeadphones.forEach { profile ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .waveCardSurface(RoundedCornerShape(18.dp), MaterialTheme.colorScheme.surfaceContainer, isDark, 2.dp)
                        .clickable {
                            controller.applyAutoEq(profile)
                            onToast("Applied AutoEq: ${profile.modelName}")
                        }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(profile.modelName, style = MaterialTheme.typography.bodyMedium)
                    Text(profile.source, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .waveCardSurface(RoundedCornerShape(22.dp), MaterialTheme.colorScheme.surfaceContainer, isDark, 4.dp)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Advanced DSP Effects", style = MaterialTheme.typography.titleMedium)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Headphone Crossfeed")
                    Switch(checked = eq.headphoneCrossfeed, onCheckedChange = { v -> controller.updateEffects { it.copy(headphoneCrossfeed = v) } })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Night Mode Compressor")
                    Switch(checked = eq.nightMode, onCheckedChange = { v -> controller.updateEffects { it.copy(nightMode = v) } })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Mono Audio")
                    Switch(checked = eq.monoAudio, onCheckedChange = { v -> controller.updateEffects { it.copy(monoAudio = v) } })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("8D Spatial Audio")
                    Switch(checked = eq.spatial8DEnabled, onCheckedChange = { v -> controller.updateEffects { it.copy(spatial8DEnabled = v) } })
                }
                Text("Left / Right Balance (${(eq.leftRightBalance * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = eq.leftRightBalance,
                    onValueChange = { v -> controller.updateEffects { it.copy(leftRightBalance = v) } },
                    valueRange = -1f..1f
                )
            }
        }
    }
}

@Composable
private fun ListenTogetherPanel(
    socialHub: WaveSocialHubController,
    isDark: Boolean,
    onToast: (String) -> Unit
) {
    val social by socialHub.state.collectAsState()
    var joinInput by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .waveCardSurface(RoundedCornerShape(24.dp), MaterialTheme.colorScheme.surfaceContainer, isDark, 4.dp)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (social.listenTogether.isConnected) {
                Text("Room Active: ${social.listenTogether.roomCode}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text("Listeners: ${social.listenTogether.participantCount} • Link: ${social.listenTogether.shareLink}", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = { socialHub.leaveListenTogetherRoom(); onToast("Left room") }) {
                    Text("Leave Room")
                }
            } else {
                Text("Listen in sync with friends via Room Code or Share Link.", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = {
                    val room = socialHub.createListenTogetherRoom()
                    onToast("Created room ${room.roomCode}")
                }) {
                    Text("Create Synced Room")
                }
                OutlinedTextField(
                    value = joinInput,
                    onValueChange = { joinInput = it },
                    placeholder = { Text("Enter Room Code (e.g. WM-482910)") },
                    singleLine = true,
                    shape = WavePillShape,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = {
                    socialHub.joinListenTogetherRoom(joinInput)
                    onToast("Joined room $joinInput")
                }) {
                    Text("Join Room")
                }
            }
        }
    }
}

@Composable
private fun ScrobblingAndCastPanel(
    socialHub: WaveSocialHubController,
    isDark: Boolean,
    onToast: (String) -> Unit
) {
    val social by socialHub.state.collectAsState()
    LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .waveCardSurface(RoundedCornerShape(24.dp), MaterialTheme.colorScheme.surfaceContainer, isDark, 4.dp)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Multi-Service Scrobbling", style = MaterialTheme.typography.titleMedium)
                ScrobbleService.entries.forEach { svc ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(svc.displayName)
                        Switch(
                            checked = svc in social.enabledScrobblers,
                            onCheckedChange = { socialHub.toggleScrobbler(svc, it) }
                        )
                    }
                }
                Button(onClick = {
                    val flushed = socialHub.flushOfflineScrobbles()
                    onToast("Flushed $flushed offline scrobbles")
                }) {
                    Text("Sync Offline Queue (${social.offlineScrobbleQueue.size})")
                }
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .waveCardSurface(RoundedCornerShape(24.dp), MaterialTheme.colorScheme.surfaceContainer, isDark, 4.dp)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("QR Login Sync (Android ↔ Desktop)", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = social.qrSyncSessionCode?.let { "Pairing Token: $it" } ?: "Generate a one-time QR token to sync sign-ins to Desktop.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(onClick = {
                    val code = socialHub.generateQrLoginSyncCode()
                    onToast("QR Pairing Token: $code")
                }) {
                    Text("Generate QR Sync Token")
                }
            }
        }
    }
}

@Composable
private fun LyricsAndAiPanel(controller: WaveLyricsController, isDark: Boolean) {
    val state by controller.state.collectAsState()
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 48.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Prefer Word-by-Word Lyrics")
                Switch(checked = state.preferWordByWord, onCheckedChange = controller::setPreferWordByWord)
            }
        }
        item {
            Text("Lyrics Provider Priority (Tap to Move Up)", style = MaterialTheme.typography.titleMedium)
        }
        items(state.providerOrder) { provider ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .waveCardSurface(RoundedCornerShape(18.dp), MaterialTheme.colorScheme.surfaceContainer, isDark, 2.dp)
                    .clickable { controller.moveProviderUp(provider) }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(provider.displayName, style = MaterialTheme.typography.bodyMedium)
                Text(if (provider.supportsWordByWord) "Word-Sync" else "Line-Sync", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
        item {
            Text("AI Lyrics Translation (12 Providers incl. Free Kilo)", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ExtendedAiProvider.entries) { ai ->
                    FilterChip(
                        selected = state.activeAiProvider == ai,
                        onClick = { controller.selectAiProvider(ai) },
                        label = { Text(ai.displayName) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WrappedAnalyticsPanel(history: List<Song>, isDark: Boolean, onToast: (String) -> Unit) {
    val wrapped = remember(history) { WaveWrappedEngine.computeWrapped(history) }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .waveCardSurface(RoundedCornerShape(26.dp), MaterialTheme.colorScheme.surfaceContainer, isDark, 6.dp)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Your WaveMuzix Wrapped", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text("Minutes Listened: ${wrapped.totalMinutes} • Plays: ${wrapped.totalTracksPlayed}", style = MaterialTheme.typography.titleMedium)
            Text("Top Artist: ${wrapped.topArtist}", style = MaterialTheme.typography.bodyMedium)
            Text("Top Track: ${wrapped.topSongTitle}", style = MaterialTheme.typography.bodyMedium)
            Text("Milestones: ${wrapped.milestonesUnlocked.joinToString(" • ")}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Text("28-Day Activity Heatmap", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                wrapped.dailyHeatmapCounts.take(14).forEach { count ->
                    val alpha = (0.15f + (count / 10f) * 0.85f).coerceIn(0.15f, 1f)
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = alpha), RoundedCornerShape(4.dp))
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = {
                val card = WaveWrappedEngine.buildShareCard("WRAPPED", wrapped.topSongTitle, wrapped.topArtist)
                onToast("Prepared Share Image Card: ${card.badge} — ${card.title}")
            }) {
                Text("Share Wrapped Image Card")
            }
        }
    }
}

@Composable
private fun PlaybackPolicyPanel(
    controller: WavePlaybackPolicyController,
    isDark: Boolean,
    onToast: (String) -> Unit
) {
    val policy by controller.state.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .waveCardSurface(RoundedCornerShape(24.dp), MaterialTheme.colorScheme.surfaceContainer, isDark, 4.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Pause Automatically on Mute")
            Switch(checked = policy.pauseOnMute, onCheckedChange = controller::setPauseOnMute)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Downloaded Music Only Mode")
            Switch(checked = policy.downloadedOnlyMode, onCheckedChange = controller::setDownloadedOnlyMode)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Smart Auto-Downloads")
            Switch(checked = policy.smartDownloadsEnabled, onCheckedChange = controller::setSmartDownloads)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Skip AI-Generated Artists (AiSList)")
            Switch(checked = policy.skipAiGeneratedArtists, onCheckedChange = controller::setSkipAiArtists)
        }
        Text("Sleep Timer: ${policy.sleepTimer.mode.name}", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = false, onClick = { controller.setSleepTimerMinutes(30); onToast("Sleep timer: 30 min") }, label = { Text("30 min") })
            FilterChip(selected = false, onClick = { controller.setSleepTimerSongs(3); onToast("Stop after 3 songs") }, label = { Text("3 songs") })
            FilterChip(selected = false, onClick = { controller.setSleepTimerEndOfQueue(); onToast("Stop at end of queue") }, label = { Text("End of queue") })
        }
    }
}

@Composable
private fun AppLogsPanel(socialHub: WaveSocialHubController, isDark: Boolean) {
    val logs by socialHub.logs.collectAsState()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = socialHub::clearLogs) { Text("Clear Logs") }
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .waveCardSurface(RoundedCornerShape(20.dp), MaterialTheme.colorScheme.surfaceContainer, isDark, 2.dp)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (logs.isEmpty()) {
                item { Text("No diagnostic events recorded yet.", style = MaterialTheme.typography.bodyMedium) }
            } else {
                items(logs) { line ->
                    Text(line, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
