package com.tervixa.wavemuzix.uiresource.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.tervixa.wavemuzix.data.AppNotification
import com.tervixa.wavemuzix.data.AppNotificationManager
import com.tervixa.wavemuzix.data.CookieManager
import com.tervixa.wavemuzix.data.DownloadManager
import com.tervixa.wavemuzix.data.DownloadWorker
import com.tervixa.wavemuzix.data.FirebaseGuard
import com.tervixa.wavemuzix.data.MusicPlayer
import com.tervixa.wavemuzix.data.NotificationType
import com.tervixa.wavemuzix.data.SettingsManager
import com.tervixa.wavemuzix.data.database.AppDatabase
import com.tervixa.wavemuzix.model.Song
import com.tervixa.wavemuzix.repository.FavoriteRepository
import com.tervixa.wavemuzix.repository.HomeFilterChip
import com.tervixa.wavemuzix.repository.HomeShelf
import com.tervixa.wavemuzix.repository.PlaylistRepository
import com.tervixa.wavemuzix.repository.UnifiedMusicRepository
import com.tervixa.wavemuzix.uiresource.components.AddToPlaylistDialog
import com.tervixa.wavemuzix.uiresource.components.LoginPromptDialog
import com.tervixa.wavemuzix.uiresource.components.SongOptionsBottomSheet
import com.tervixa.wavemuzix.uiresource.components.UpdateDialog
import com.tervixa.wavemuzix.uiresource.components.WaveCreateSheet
import com.tervixa.wavemuzix.uiresource.components.WaveEndOfPage
import com.tervixa.wavemuzix.uiresource.components.WaveHomeAccountButton
import com.tervixa.wavemuzix.uiresource.components.WaveHomeAmbientGlow
import com.tervixa.wavemuzix.uiresource.components.WaveHomeCreateButton
import com.tervixa.wavemuzix.uiresource.components.WaveHomeFilterLazyRow
import com.tervixa.wavemuzix.uiresource.components.WaveHomeMotion
import com.tervixa.wavemuzix.uiresource.components.WaveHomeShelfSection
import com.tervixa.wavemuzix.uiresource.components.WaveHomeShimmerSkeleton
import com.tervixa.wavemuzix.uiresource.components.WaveHomeTokens
import com.tervixa.wavemuzix.uiresource.components.WaveMoodDefaults
import com.tervixa.wavemuzix.uiresource.components.WaveMoodsAndMomentsSection
import com.tervixa.wavemuzix.uiresource.components.WaveOfflineCachedBanner
import com.tervixa.wavemuzix.uiresource.components.WaveOfflineErrorState
import com.tervixa.wavemuzix.uiresource.components.WaveQuickPicksSection
import com.tervixa.wavemuzix.uiresource.components.WaveWrappedEntryCard
import com.tervixa.wavemuzix.uiresource.components.charts.WaveMuzixChartSection
import com.tervixa.wavemuzix.uiresource.components.ultraThinBarStyle
import com.tervixa.wavemuzix.utils.NetworkUtils
import com.tervixa.wavemuzix.utils.rememberSmoothFlingBehavior
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch
import java.io.File

private enum class HomeFeedUiState {
    LOADING,
    OFFLINE_ERROR,
    CONTENT,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    repository: UnifiedMusicRepository,
    onNotifyClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onPlaylistClick: (String) -> Unit,
    onArtistClick: (String) -> Unit,
    onSongClick: (Song) -> Unit,
    onLoginClick: () -> Unit,
    onManageAccountClick: () -> Unit,
    isLiquidGlass: Boolean,
    viewModel: MainViewModel? = null,
    onScrolling: (Boolean) -> Unit = {},
    onAnalyticsClick: () -> Unit = {},
    onRadioBuilderClick: () -> Unit = {},
    onOpenDownloaded: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settingsManager = remember { SettingsManager(context) }
    val cookieManager = remember { CookieManager(context) }
    val auth = remember { if (FirebaseGuard.isReady()) Firebase.auth else null }
    val isLoggedIn by remember(auth?.currentUser) { mutableStateOf(auth?.currentUser != null) }

    val db = remember { AppDatabase.getDatabase(context) }
    val favoriteRepository = remember { FavoriteRepository(db.songDao(), context) }
    val playlistRepository = remember { PlaylistRepository(db.playlistDao(), context) }

    val allPlaylists by playlistRepository.allPlaylists.collectAsState(initial = emptyList())
    val likedSongs by favoriteRepository.favorites.collectAsState(initial = emptyList())
    val downloadedSongs by db.songDao().getAllDownloads().collectAsState(initial = emptyList())
    val isOnline by remember(context) { NetworkUtils.observeNetworkAvailability(context) }
        .collectAsState(initial = NetworkUtils.isNetworkAvailable(context))
    val isDownloadedOnly = SettingsManager.reactiveIsDownloadedOnlyMode

    val vmLoadingHomeState = viewModel?.isLoadingHome?.collectAsState()
    val isLoadingHome = vmLoadingHomeState?.value ?: false
    val vmRefreshingState = viewModel?.isRefreshing?.collectAsState()
    val isRefreshing = vmRefreshingState?.value ?: false

    val shelves = viewModel?.shelves ?: remember { mutableStateListOf<HomeShelf>() }
    val quickPicks = viewModel?.quickPicks ?: remember { mutableStateListOf<Song>() }
    val continuationToken = viewModel?.continuationToken
    val isLoadingMore = viewModel?.isLoadingMore ?: false

    val selectedFilter = viewModel?.selectedHomeFilter ?: HomeFilterChip.ALL
    val isLoadingFilter = viewModel?.isLoadingFilter ?: false
    val filteredShelves = viewModel?.filteredShelves ?: remember { mutableStateListOf<HomeShelf>() }
    val filteredQuickPicks = viewModel?.filteredQuickPicks ?: remember { mutableStateListOf<Song>() }

    val activeQuickPicks = if (selectedFilter == HomeFilterChip.ALL) quickPicks else filteredQuickPicks
    val activeShelves = if (selectedFilter == HomeFilterChip.ALL) shelves else filteredShelves

    val chartCountryCode = viewModel?.chartCountryCode ?: settingsManager.contentCountry.ifBlank { "ZZ" }
    val homeCharts = viewModel?.homeCharts
    val isLoadingCharts = viewModel?.isLoadingCharts ?: false
    val moodsAndMoments = viewModel?.moodsAndMoments ?: remember {
        mutableStateListOf(*WaveMoodDefaults.defaultCategories.toTypedArray())
    }

    val userName = viewModel?.userName ?: auth?.currentUser?.displayName
    val userAvatarUrl = viewModel?.userAvatarUrl ?: auth?.currentUser?.photoUrl?.toString()
    val unreadNotificationsCount = if (AppNotificationManager.hasUnread) AppNotificationManager.notifications.size else 0

    val currentSong = MusicPlayer.currentSong
    val currentSongId = currentSong?.videoId?.ifBlank { currentSong.id }
    val isPlaying = MusicPlayer.isPlaying
    val accentPair = MusicPlayer.accentColors
    val primaryGlow = accentPair.firstOrNull() ?: MaterialTheme.colorScheme.primary
    val secondaryGlow = accentPair.getOrNull(1) ?: MaterialTheme.colorScheme.tertiary

    var selectedSongForOptions by remember { mutableStateOf<Song?>(null) }
    var showPlaylistDialogFor by remember { mutableStateOf<Song?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var showLoginPrompt by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var updateInfo by remember { mutableStateOf<Map<String, Any>?>(null) }

    val listState = rememberLazyListState()
    val pullToRefreshState = rememberPullToRefreshState()
    val homeHazeState = remember { HazeState() }

    val atTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 18
        }
    }

    LaunchedEffect(atTop) {
        onScrolling(atTop)
    }

    // Trigger initial Home + Charts fetch
    LaunchedEffect(Unit) {
        if (shelves.isEmpty() && quickPicks.isEmpty() && isOnline && !isDownloadedOnly) {
            viewModel?.refreshFeed(context, repository)
        }
        if (homeCharts == null && isOnline && !isDownloadedOnly) {
            viewModel?.loadHomeCharts(context, repository, forceRefresh = false)
        }
    }

    // Load continuation when reaching near bottom of main feed
    val shouldLoadMore by remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            selectedFilter == HomeFilterChip.ALL &&
                !continuationToken.isNullOrBlank() &&
                !isLoadingMore &&
                total > 4 &&
                lastVisible >= total - 3
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && isOnline && !isDownloadedOnly) {
            viewModel?.loadMore(context, repository)
        }
    }

    LaunchedEffect(AppNotificationManager.triggerUpdateDialog) {
        if (AppNotificationManager.triggerUpdateDialog) {
            showUpdateDialog = true
            AppNotificationManager.triggerUpdateDialog = false
        }
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val headerTotalHeight = statusBarTop + WaveHomeTokens.HeaderHeight

    val hasAnyContent = activeQuickPicks.isNotEmpty() || activeShelves.isNotEmpty() || homeCharts != null
    val feedUiState = when {
        (isLoadingHome || (isLoadingFilter && !hasAnyContent)) && !hasAnyContent -> HomeFeedUiState.LOADING
        !hasAnyContent && (!isOnline || isDownloadedOnly || (viewModel?.isHomeError == true)) -> HomeFeedUiState.OFFLINE_ERROR
        else -> HomeFeedUiState.CONTENT
    }

    val playSongWithContext: (Song, List<Song>) -> Unit = { song, queue ->
        val cookies = cookieManager.getCookies()
        if (queue.size > 1) {
            val idx = queue.indexOfFirst { it.videoId == song.videoId && it.id == song.id }.coerceAtLeast(0)
            MusicPlayer.playQueue(
                context = context,
                songs = queue,
                startIndex = idx,
                cookies = cookies,
                isFromFixedList = false,
            )
        } else {
            onSongClick(song)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // 1. Top Ambient Artwork Glow (+140.dp overflow behind sticky header)
        WaveHomeAmbientGlow(
            accentColor = primaryGlow,
            secondaryColor = secondaryGlow,
            height = headerTotalHeight + WaveHomeTokens.AmbientOverflowHeight,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        // 2. Pull-to-refresh main feed body
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                if (selectedFilter == HomeFilterChip.ALL) {
                    repository.clearHomeFilterCache()
                    viewModel?.refreshFeed(context, repository)
                    viewModel?.loadHomeCharts(context, repository, forceRefresh = true)
                } else {
                    viewModel?.selectHomeFilter(context, repository, selectedFilter, forceRefresh = true)
                }
            },
            state = pullToRefreshState,
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = homeHazeState),
        ) {
            Crossfade(
                targetState = feedUiState,
                animationSpec = tween(260),
                label = "homeFeedStateCrossfade",
            ) { state ->
                when (state) {
                    HomeFeedUiState.LOADING -> {
                        WaveHomeShimmerSkeleton(
                            modifier = Modifier.padding(top = headerTotalHeight),
                        )
                    }

                    HomeFeedUiState.OFFLINE_ERROR -> {
                        WaveOfflineErrorState(
                            isOffline = !isOnline || isDownloadedOnly,
                            onRetry = {
                                if (selectedFilter == HomeFilterChip.ALL) {
                                    viewModel?.refreshFeed(context, repository)
                                    viewModel?.loadHomeCharts(context, repository, forceRefresh = true)
                                } else {
                                    viewModel?.selectHomeFilter(context, repository, selectedFilter, forceRefresh = true)
                                }
                            },
                            onOpenDownloaded = onOpenDownloaded,
                            modifier = Modifier.padding(top = headerTotalHeight),
                        )
                    }

                    HomeFeedUiState.CONTENT -> {
                        LazyColumn(
                            state = listState,
                            flingBehavior = rememberSmoothFlingBehavior(),
                            contentPadding = PaddingValues(top = headerTotalHeight + 8.dp),
                            verticalArrangement = Arrangement.spacedBy(WaveHomeTokens.SectionSpacing),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            if (!isOnline || isDownloadedOnly) {
                                item(key = "offline_cached_banner") {
                                    WaveOfflineCachedBanner(
                                        isDownloadedOnly = isDownloadedOnly,
                                        onOpenDownloaded = onOpenDownloaded,
                                    )
                                }
                            }

                            // Section 1: Quick Picks 4-row snap grid
                            if (activeQuickPicks.isNotEmpty()) {
                                item(key = "quick_picks_${selectedFilter.id}") {
                                    WaveQuickPicksSection(
                                        title = if (selectedFilter == HomeFilterChip.ALL) {
                                            "Quick picks"
                                        } else {
                                            "${selectedFilter.label} picks"
                                        },
                                        subtitle = if (selectedFilter == HomeFilterChip.ALL) {
                                            "START RADIO FROM A SONG"
                                        } else {
                                            "FILTERED BY ${selectedFilter.label.uppercase()}"
                                        },
                                        songs = activeQuickPicks,
                                        currentSongId = currentSongId,
                                        isPlaying = isPlaying,
                                        onSongClick = playSongWithContext,
                                        onSongMoreClick = { selectedSongForOptions = it },
                                        onPlayAllClick = {
                                            MusicPlayer.playQueue(
                                                context = context,
                                                songs = activeQuickPicks.toList(),
                                                startIndex = 0,
                                                cookies = cookieManager.getCookies(),
                                                isFromFixedList = false,
                                            )
                                        },
                                    )
                                }
                            }

                            // Section 2: Dynamic HomeShelf carousels
                            itemsIndexed(
                                items = activeShelves,
                                key = { idx, shelf -> "shelf_${selectedFilter.id}_${shelf.title}_$idx" },
                            ) { _, shelf ->
                                WaveHomeShelfSection(
                                    shelf = shelf,
                                    currentSongId = currentSongId,
                                    isPlaying = isPlaying,
                                    onSongClick = playSongWithContext,
                                    onSongMoreClick = { selectedSongForOptions = it },
                                    onPlaylistClick = onPlaylistClick,
                                    onArtistClick = onArtistClick,
                                )
                            }

                            // Section 3: Pagination loader
                            if (isLoadingMore && selectedFilter == HomeFilterChip.ALL) {
                                item(key = "home_pagination_loader") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            strokeWidth = 2.4.dp,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }

                            // Section 4: Moods & Moments 4-row colored-stripe grid (shown on All feed)
                            if (selectedFilter == HomeFilterChip.ALL) {
                                item(key = "moods_and_moments") {
                                    WaveMoodsAndMomentsSection(
                                        categories = moodsAndMoments,
                                        onMoodClick = { mood ->
                                            val targetChip = mood.chipMatch ?: HomeFilterChip.RELAX
                                            viewModel?.selectHomeFilter(context, repository, targetChip)
                                            scope.launch { listState.animateScrollToItem(0) }
                                        },
                                    )
                                }

                                // Section 5: Charts with Country Selector Dropdown
                                item(key = "home_charts") {
                                    WaveMuzixChartSection(
                                        chartData = homeCharts,
                                        selectedCountryCode = chartCountryCode,
                                        isLoadingCharts = isLoadingCharts,
                                        currentSongId = currentSongId,
                                        isPlaying = isPlaying,
                                        onCountrySelected = { code ->
                                            viewModel?.selectChartCountry(context, repository, code)
                                        },
                                        onSongClick = playSongWithContext,
                                        onSongMoreClick = { selectedSongForOptions = it },
                                        onArtistClick = onArtistClick,
                                    )
                                }

                                // Section 6: WaveMuzix Recap / Analytics Entry Card
                                item(key = "wrapped_entry_card") {
                                    WaveWrappedEntryCard(onClick = onAnalyticsClick)
                                }
                            }

                            // Section 7: Branded WaveMuzix EndOfPage Footer
                            item(key = "end_of_page") {
                                WaveEndOfPage()
                            }
                        }
                    }
                }
            }
        }

        // 3. Single 56dp Sticky Header with AnimatedContent Transparent <-> Haze 2.0.1 Glass Blur
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerTotalHeight)
                .align(Alignment.TopCenter),
        ) {
            AnimatedContent(
                targetState = atTop,
                transitionSpec = {
                    fadeIn(tween(WaveHomeMotion.HEADER_SWITCH_MS)) togetherWith
                        fadeOut(tween(WaveHomeMotion.HEADER_SWITCH_MS))
                },
                label = "homeStickyHeaderBlur",
                modifier = Modifier.fillMaxSize(),
            ) { isAtTop ->
                if (isAtTop) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Transparent),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .hazeBlur(
                                input = HazeInput.Sources(homeHazeState),
                                style = ultraThinBarStyle(),
                            )
                            .background(
                                MaterialTheme.colorScheme.background.copy(
                                    alpha = if (isLiquidGlass) 0.45f else 0.78f
                                )
                            ),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = statusBarTop, start = 12.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WaveHomeAccountButton(
                    isLoggedIn = isLoggedIn,
                    userName = userName,
                    userAvatarUrl = userAvatarUrl,
                    unreadNotificationsCount = unreadNotificationsCount,
                    onManageAccountClick = onManageAccountClick,
                    onLoginClick = onLoginClick,
                    onNotifyClick = onNotifyClick,
                    onAnalyticsClick = onAnalyticsClick,
                    onRadioBuilderClick = onRadioBuilderClick,
                    onSettingsClick = onSettingsClick,
                )
                Spacer(modifier = Modifier.width(8.dp))
                WaveHomeFilterLazyRow(
                    selectedChip = selectedFilter,
                    isLoadingChip = isLoadingFilter,
                    onSelectChip = { chip ->
                        viewModel?.selectHomeFilter(context, repository, chip)
                        scope.launch { listState.animateScrollToItem(0) }
                    },
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                WaveHomeCreateButton(onClick = { showCreateSheet = true })
            }
        }
    }

    // 4. Create & Explore Modal Bottom Sheet
    if (showCreateSheet) {
        WaveCreateSheet(
            onDismiss = { showCreateSheet = false },
            onCreatePlaylist = { name ->
                scope.launch {
                    playlistRepository.createPlaylist(name)
                    Toast.makeText(context, "Created playlist \"$name\"", Toast.LENGTH_SHORT).show()
                }
            },
            onRadioBuilderClick = onRadioBuilderClick,
            onAnalyticsClick = onAnalyticsClick,
            onSettingsClick = onSettingsClick,
        )
    }

    // 5. Add to Playlist Dialog
    showPlaylistDialogFor?.let { targetSong ->
        AddToPlaylistDialog(
            song = targetSong,
            playlists = allPlaylists,
            onDismiss = { showPlaylistDialogFor = null },
            onPlaylistSelected = { playlist ->
                scope.launch {
                    playlistRepository.addSongToPlaylist(playlist.id, targetSong)
                    Toast.makeText(context, "Added to ${playlist.name}", Toast.LENGTH_SHORT).show()
                    showPlaylistDialogFor = null
                }
            },
            onCreatePlaylist = { name ->
                scope.launch {
                    val id = playlistRepository.createPlaylist(name)
                    playlistRepository.addSongToPlaylist(id, targetSong)
                    Toast.makeText(context, "Created and added to $name", Toast.LENGTH_SHORT).show()
                    showPlaylistDialogFor = null
                }
            },
        )
    }

    // 6. Login Prompt Dialog
    if (showLoginPrompt) {
        LoginPromptDialog(
            onDismiss = { showLoginPrompt = false },
            onLoginClick = onLoginClick,
            onDontShowAgain = { settingsManager.shouldShowLoginPrompt = !it },
            isLiquidGlass = isLiquidGlass,
        )
    }

    // 7. Update Dialog
    val currentUpdateInfo = updateInfo
    if (showUpdateDialog && currentUpdateInfo != null) {
        val versionNameStr = (currentUpdateInfo["versionName"] as? String).orEmpty()
        val notesStr = (currentUpdateInfo["notes"] as? String).orEmpty()
        val urlStr = (currentUpdateInfo["url"] as? String).orEmpty()
        val versionCodeAny = currentUpdateInfo["versionCode"]
        UpdateDialog(
            newVersionName = versionNameStr,
            updateNotes = notesStr,
            onDismiss = { showUpdateDialog = false },
            onUpdateClick = {
                if (urlStr.isNotBlank()) {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(urlStr))
                    context.startActivity(intent)
                }
                showUpdateDialog = false
            },
            onIgnoreClick = {
                AppNotificationManager.addNotification(
                    AppNotification(
                        id = "update_$versionCodeAny",
                        title = "New update available",
                        description = "Version $versionNameStr is ready to install",
                        type = NotificationType.UPDATE,
                    )
                )
                showUpdateDialog = false
            },
            isLiquidGlass = isLiquidGlass,
        )
    }

    // 8. Song Options Bottom Sheet (all 11 required params + isLiquidGlass + dismiss on share)
    selectedSongForOptions?.let { song ->
        val isDownloaded = downloadedSongs.any { it.videoId == song.videoId }
        val isFavorite = likedSongs.any { it.videoId == song.videoId }
        val cookies = cookieManager.getCookies()

        SongOptionsBottomSheet(
            song = song,
            isFavorite = isFavorite,
            isDownloaded = isDownloaded,
            isLiquidGlass = isLiquidGlass,
            onDismiss = { selectedSongForOptions = null },
            onFavoriteClick = {
                scope.launch { favoriteRepository.toggleFavorite(song) }
            },
            onDownloadClick = {
                scope.launch {
                    if (isDownloaded) {
                        db.songDao().deleteDownload(song.videoId)
                        downloadedSongs.find { it.videoId == song.videoId }?.filePath?.let { File(it).delete() }
                        Toast.makeText(context, "Removed download", Toast.LENGTH_SHORT).show()
                    } else {
                        val result = repository.getStreamingUrl(
                            videoId = song.videoId,
                            cookies = cookies,
                        )
                        if (result != null) {
                            DownloadManager.updateProgress(song.videoId, song.title, 0)
                            val request = OneTimeWorkRequestBuilder<DownloadWorker>()
                                .setInputData(
                                    workDataOf(
                                        "url" to result.url,
                                        "videoId" to song.videoId,
                                        "title" to song.title,
                                        "artist" to song.artist,
                                        "thumbnailUrl" to song.thumbnailUrl,
                                        "artistId" to song.artistId,
                                        "userAgent" to result.userAgent,
                                        "cookies" to cookies,
                                    )
                                )
                                .build()
                            WorkManager.getInstance(context).enqueue(request)
                            Toast.makeText(context, "Downloading...", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
            onPlayNextClick = { MusicPlayer.playNext(song) },
            onAddToQueueClick = { MusicPlayer.addToQueue(song) },
            onArtistClick = {
                onArtistClick(it)
                selectedSongForOptions = null
            },
            onAddToPlaylistClick = {
                showPlaylistDialogFor = song
                selectedSongForOptions = null
            },
            onShareClick = {
                selectedSongForOptions = null
                val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Listen to ${song.title} by ${song.artist} on WaveMuzix: https://www.youtube.com/watch?v=${song.videoId}",
                    )
                    type = "text/plain"
                }
                context.startActivity(Intent.createChooser(sendIntent, null))
            },
        )
    }
}
