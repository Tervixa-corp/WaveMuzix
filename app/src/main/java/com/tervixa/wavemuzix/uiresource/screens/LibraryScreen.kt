package com.tervixa.wavemuzix.uiresource.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.tervixa.wavemuzix.data.CookieManager
import com.tervixa.wavemuzix.data.DataBackupManager
import com.tervixa.wavemuzix.data.DownloadManager
import com.tervixa.wavemuzix.data.DownloadWorker
import com.tervixa.wavemuzix.data.FirebaseGuard
import com.tervixa.wavemuzix.data.FirebaseSyncManager
import com.tervixa.wavemuzix.data.MusicPlayer
import com.tervixa.wavemuzix.data.ReplayMixGenerator
import com.tervixa.wavemuzix.data.SettingsManager
import com.tervixa.wavemuzix.data.database.AppDatabase
import com.tervixa.wavemuzix.data.database.DownloadedSongEntity
import com.tervixa.wavemuzix.data.database.FavoriteSongEntity
import com.tervixa.wavemuzix.data.database.MostPlayedSongEntity
import com.tervixa.wavemuzix.data.database.PlaylistEntity
import com.tervixa.wavemuzix.model.Song as SongModel
import com.tervixa.wavemuzix.repository.ArtistRepository
import com.tervixa.wavemuzix.repository.FavoriteRepository
import com.tervixa.wavemuzix.repository.FollowedArtist
import com.tervixa.wavemuzix.repository.PlaylistRepository
import com.tervixa.wavemuzix.repository.UnifiedMusicRepository
import com.tervixa.wavemuzix.uiresource.components.AddToPlaylistDialog
import com.tervixa.wavemuzix.uiresource.components.LocalIsDarkTheme
import com.tervixa.wavemuzix.uiresource.components.PlaylistImportDialog
import com.tervixa.wavemuzix.uiresource.components.SongOptionsBottomSheet
import com.tervixa.wavemuzix.uiresource.components.StandardLoader
import com.tervixa.wavemuzix.uiresource.components.TutorialOverlay
import com.tervixa.wavemuzix.uiresource.components.WaveArtworkImage
import com.tervixa.wavemuzix.uiresource.components.WaveGlassBottomSheet
import com.tervixa.wavemuzix.uiresource.components.executeSongSwipeAction
import com.tervixa.wavemuzix.uiresource.components.isScrollingUp
import com.tervixa.wavemuzix.uiresource.screens.library.LibraryFeedTab
import com.tervixa.wavemuzix.uiresource.screens.library.LibrarySortMode
import com.tervixa.wavemuzix.uiresource.screens.library.WaveLibraryCollapsingHeader
import com.tervixa.wavemuzix.uiresource.screens.library.WaveLibraryCollectionGrid
import com.tervixa.wavemuzix.uiresource.screens.library.WaveLibraryEmptyState
import com.tervixa.wavemuzix.uiresource.screens.library.WaveLibraryHeroFavoritesCard
import com.tervixa.wavemuzix.uiresource.screens.library.WaveLibraryInlineFilterBar
import com.tervixa.wavemuzix.uiresource.screens.library.WaveLibrarySegmentedHeader
import com.tervixa.wavemuzix.uiresource.screens.library.WaveLibraryTokens
import com.tervixa.wavemuzix.uiresource.screens.library.WaveLibraryTrackRow
import com.tervixa.wavemuzix.uiresource.screens.library.WaveLibraryUtilityRail
import com.tervixa.wavemuzix.uiresource.screens.library.waveSpringPress
import com.tervixa.wavemuzix.utils.rememberSmoothFlingBehavior
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(
    unifiedRepository: UnifiedMusicRepository,
    onPlaylistClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onLoginClick: () -> Unit,
    onManageAccountClick: () -> Unit,
    onOpenRadioBuilder: () -> Unit = {},
    isLiquidGlass: Boolean,
    onScrolling: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settingsManager = remember { SettingsManager(context) }
    val cookieManager = remember { CookieManager(context) }

    val auth = remember { if (FirebaseGuard.isReady()) Firebase.auth else null }
    val db = remember { AppDatabase.getDatabase(context.applicationContext) }
    val playlistRepository = remember { PlaylistRepository(db.playlistDao(), context) }
    val songDao = remember { db.songDao() }
    val favoriteRepository = remember { FavoriteRepository(songDao, context) }
    val artistRepository = remember { ArtistRepository(songDao, context) }

    val playlists by playlistRepository.allPlaylists.collectAsState(initial = emptyList())
    val followedArtists by artistRepository.followedArtists.collectAsState(initial = emptyList())
    val mostPlayedSongs by songDao.getMostPlayedSongs().collectAsState(initial = emptyList())
    val downloadedSongs by songDao.getAllDownloads().collectAsState(initial = emptyList())
    val likedSongs by songDao.getAllFavorites().collectAsState(initial = emptyList())

    var showLibraryTutorial by remember { mutableStateOf(!settingsManager.hasSeenLibraryTutorial) }
    var showImportPlaylistDialog by remember { mutableStateOf(false) }
    var isSyncing by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    var showPlaylistDialogFor by remember { mutableStateOf<SongModel?>(null) }
    var optionsSheetSong by remember { mutableStateOf<SongModel?>(null) }
    var openedCategoryScreen by remember { mutableStateOf<String?>(null) }

    var activeTab by remember { mutableStateOf(LibraryFeedTab.RECENT) }
    var sortMode by remember { mutableStateOf(LibrarySortMode.RECENT) }
    var isFilterVisible by remember { mutableStateOf(false) }
    var inlineFilterQuery by remember { mutableStateOf("") }

    var isLoggedIn by remember { mutableStateOf(auth?.currentUser != null) }
    var userName by remember { mutableStateOf<String?>(null) }
    var userAvatarUrl by remember { mutableStateOf<String?>(null) }

    val musicVideos = remember { mutableStateListOf<SongModel>() }
    var isVideoLoading by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val isScrollingUp by listState.isScrollingUp()
    val atTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 16 }
    }

    LaunchedEffect(isScrollingUp, atTop) {
        onScrolling(isScrollingUp || atTop)
    }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            isLoggedIn = firebaseAuth.currentUser != null
        }
        auth?.addAuthStateListener(listener)
        onDispose {
            auth?.removeAuthStateListener(listener)
        }
    }

    LaunchedEffect(isLoggedIn) {
        val currentUser = auth?.currentUser
        if (currentUser != null) {
            userName = currentUser.displayName ?: currentUser.email?.substringBefore("@")
            userAvatarUrl = currentUser.photoUrl?.toString()
            if (FirebaseGuard.isReady()) {
                Firebase.firestore.collection("users").document(currentUser.uid).get()
                    .addOnSuccessListener { doc ->
                        val fsName = doc.getString("name")
                        val fsAvatar = doc.getString("avatarUrl")
                        if (!fsName.isNullOrBlank()) userName = fsName
                        if (!fsAvatar.isNullOrBlank()) userAvatarUrl = fsAvatar
                    }
            }
            if (FirebaseSyncManager.needsSync(currentUser.uid)) {
                isSyncing = true
                try {
                    FirebaseSyncManager.syncFromFirebase(context)
                    DataBackupManager.restoreAll(context)
                    FirebaseSyncManager.markSynced(currentUser.uid)
                } catch (_: Exception) {
                } finally {
                    isSyncing = false
                }
            }
        } else {
            userName = null
            userAvatarUrl = null
        }
    }

    LaunchedEffect(activeTab) {
        if (activeTab == LibraryFeedTab.VIDEOS && musicVideos.isEmpty() && !isVideoLoading) {
            isVideoLoading = true
            try {
                val cookies = cookieManager.getCookies()
                val fetched = withContext(Dispatchers.IO) {
                    val primary = unifiedRepository.fetchTopMusicVideos(cookies)
                    if (primary.isNotEmpty()) primary
                    else unifiedRepository.searchSongs("trending music videos", cookies, filterOnlyVideos = true)
                }
                musicVideos.clear()
                musicVideos.addAll(fetched)
            } catch (_: Exception) {
            } finally {
                isVideoLoading = false
            }
        }
    }

    val favoriteIds = remember(likedSongs) { likedSongs.map { it.videoId }.toSet() }
    val downloadedIds = remember(downloadedSongs) { downloadedSongs.map { it.videoId }.toSet() }

    val recentlyAddedSongs = remember(likedSongs, downloadedSongs, mostPlayedSongs) {
        val combined = buildList {
            likedSongs.forEach {
                add(SongModel(it.videoId, it.title, it.artist, it.thumbnailUrl, it.videoId, it.artistId))
            }
            downloadedSongs.forEach {
                add(SongModel(it.videoId, it.title, it.artist, it.thumbnailUrl, it.videoId, it.artistId, it.thumbnailPath, it.lyrics))
            }
            mostPlayedSongs.forEach {
                add(SongModel(it.videoId, it.title, it.artist, it.thumbnailUrl, it.videoId, it.artistId))
            }
        }
        combined.distinctBy { it.videoId }
    }

    val savedSongs = remember(likedSongs, downloadedSongs) {
        val combined = buildList {
            likedSongs.forEach {
                add(SongModel(it.videoId, it.title, it.artist, it.thumbnailUrl, it.videoId, it.artistId))
            }
            downloadedSongs.forEach {
                add(SongModel(it.videoId, it.title, it.artist, it.thumbnailUrl, it.videoId, it.artistId, it.thumbnailPath, it.lyrics))
            }
        }
        combined.distinctBy { it.videoId }
    }

    val activeFeedSongs = remember(activeTab, recentlyAddedSongs, savedSongs, musicVideos.toList(), inlineFilterQuery, sortMode) {
        val base = when (activeTab) {
            LibraryFeedTab.RECENT -> recentlyAddedSongs
            LibraryFeedTab.SAVED -> savedSongs
            LibraryFeedTab.VIDEOS -> musicVideos.toList()
        }
        val filtered = if (inlineFilterQuery.isBlank()) {
            base
        } else {
            val q = inlineFilterQuery.trim()
            base.filter {
                it.title.contains(q, ignoreCase = true) || it.artist.contains(q, ignoreCase = true)
            }
        }
        when (sortMode) {
            LibrarySortMode.RECENT -> filtered
            LibrarySortMode.TITLE_AZ -> filtered.sortedBy { it.title.lowercase() }
            LibrarySortMode.ARTIST_AZ -> filtered.sortedBy { it.artist.lowercase() }
        }
    }

    fun triggerDownload(songModel: SongModel) {
        scope.launch {
            val cookies = cookieManager.getCookies()
            val streamResult = withContext(Dispatchers.IO) {
                runCatching { unifiedRepository.getStreamingUrl(songModel.videoId, cookies) }.getOrNull()
            }
            val streamUrl = streamResult?.url
            if (!streamUrl.isNullOrBlank()) {
                DownloadManager.updateProgress(songModel.videoId, songModel.title, 0)
                val inputData = Data.Builder()
                    .putString("url", streamUrl)
                    .putString("videoId", songModel.videoId)
                    .putString("title", songModel.title)
                    .putString("artist", songModel.artist)
                    .putString("thumbnailUrl", songModel.thumbnailUrl)
                    .putString("artistId", songModel.artistId)
                    .putString("cookies", cookies)
                    .build()
                WorkManager.getInstance(context).enqueue(
                    OneTimeWorkRequestBuilder<DownloadWorker>().setInputData(inputData).build()
                )
                Toast.makeText(context, "Downloading ${songModel.title}", Toast.LENGTH_SHORT).show()
            } else {
                MusicPlayer.enqueueAutoDownloadForSong(context, songModel)
            }
        }
    }

    fun shareSong(songModel: SongModel) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, "Listen to ${songModel.title} by ${songModel.artist} on WaveMuzix: https://www.youtube.com/watch?v=${songModel.videoId}")
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, null))
    }

    fun playArtistQuick(artistName: String) {
        scope.launch {
            val songs = withContext(Dispatchers.IO) {
                runCatching { unifiedRepository.fetchArtistSongs(artistName, null, cookieManager.getCookies()) }
                    .getOrDefault(emptyList())
            }
            if (songs.isNotEmpty()) {
                MusicPlayer.playSong(context, songs.first(), songs, cookieManager.getCookies(), isFromFixedList = true)
            } else {
                onSearchClick()
            }
        }
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomClearance = WaveLibraryTokens.FloatingChromeClearance + navBarBottom
    val currentPlayingId = MusicPlayer.currentSong?.videoId

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WaveLibraryTokens.canvasColor())
    ) {
        LazyColumn(
            state = listState,
            flingBehavior = rememberSmoothFlingBehavior(),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = statusBarTop + WaveLibraryTokens.ExpandedHeaderHeight + 4.dp,
                bottom = bottomClearance
            )
        ) {
            item(key = "inline_filter") {
                WaveLibraryInlineFilterBar(
                    visible = isFilterVisible,
                    query = inlineFilterQuery,
                    onQueryChange = { inlineFilterQuery = it }
                )
            }

            item(key = "utility_rail") {
                Spacer(Modifier.height(4.dp))
                WaveLibraryUtilityRail(
                    onReplayMixClick = {
                        scope.launch {
                            val mix = withContext(Dispatchers.IO) {
                                ReplayMixGenerator.getDailyReplayMix(songDao)
                            }
                            if (mix.isNotEmpty()) {
                                MusicPlayer.playSong(
                                    context = context,
                                    song = mix.first(),
                                    playlist = mix,
                                    cookies = cookieManager.getCookies(),
                                    isFromFixedList = false
                                )
                            } else {
                                Toast.makeText(
                                    context,
                                    "Play a few songs first to unlock Replay Mix",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    onRadioBuilderClick = onOpenRadioBuilder,
                    onImportUrlClick = { showImportPlaylistDialog = true },
                    onNewPlaylistClick = { showCreatePlaylistDialog = true }
                )
                Spacer(Modifier.height(14.dp))
            }

            item(key = "hero_favorites") {
                WaveLibraryHeroFavoritesCard(
                    thumbs = likedSongs.take(3).map { it.thumbnailUrl },
                    trackCount = likedSongs.size,
                    onClick = { openedCategoryScreen = "Favorite" }
                )
                Spacer(Modifier.height(8.dp))
            }

            item(key = "collection_grid") {
                WaveLibraryCollectionGrid(
                    followedThumbs = followedArtists.take(2).map { it.thumbnailUrl },
                    followedCount = followedArtists.size,
                    mostPlayedThumbs = mostPlayedSongs.take(2).map { it.thumbnailUrl },
                    mostPlayedCount = mostPlayedSongs.size,
                    downloadedThumbs = downloadedSongs.take(2).map { it.thumbnailPath ?: it.thumbnailUrl },
                    downloadedCount = downloadedSongs.size,
                    playlistCount = playlists.size,
                    onSelectCategory = { openedCategoryScreen = it },
                    onQuickCreatePlaylist = { showCreatePlaylistDialog = true }
                )
            }

            stickyHeader(key = "feed_segmented_header") {
                val sectionTitle = when (activeTab) {
                    LibraryFeedTab.RECENT -> "Recently Added"
                    LibraryFeedTab.SAVED -> "Saved Tracks"
                    LibraryFeedTab.VIDEOS -> "Music Videos"
                }
                WaveLibrarySegmentedHeader(
                    selectedTab = activeTab,
                    onSelectTab = { activeTab = it },
                    sectionTitle = sectionTitle,
                    itemCount = activeFeedSongs.size,
                    sortMode = sortMode,
                    onSortChange = { sortMode = it }
                )
            }

            if (activeTab == LibraryFeedTab.VIDEOS && isVideoLoading) {
                item(key = "videos_loader") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        StandardLoader()
                    }
                }
            } else if (activeFeedSongs.isEmpty()) {
                item(key = "feed_empty") {
                    val (emptyIcon, emptyTitle, emptySubtitle) = when {
                        inlineFilterQuery.isNotBlank() -> Triple(
                            Icons.Rounded.Search,
                            "No matches",
                            "No tracks matched \"$inlineFilterQuery\" in ${activeTab.label}."
                        )
                        activeTab == LibraryFeedTab.VIDEOS -> Triple(
                            Icons.Rounded.VideoLibrary,
                            "No videos loaded",
                            "Check your connection or try searching for a music video."
                        )
                        activeTab == LibraryFeedTab.SAVED -> Triple(
                            Icons.Rounded.FavoriteBorder,
                            "Nothing saved yet",
                            "Like or download tracks to keep them ready here."
                        )
                        else -> Triple(
                            Icons.Rounded.MusicNote,
                            "Your library is quiet",
                            "Play, like, or download tracks to build your recent feed."
                        )
                    }
                    WaveLibraryEmptyState(
                        icon = emptyIcon,
                        title = emptyTitle,
                        subtitle = emptySubtitle,
                        actionLabel = if (inlineFilterQuery.isNotBlank()) "Clear filter" else null,
                        onActionClick = if (inlineFilterQuery.isNotBlank()) ({ inlineFilterQuery = "" }) else null
                    )
                }
            } else {
                itemsIndexed(
                    items = activeFeedSongs,
                    key = { _, song -> "${activeTab.name}_${song.videoId}" }
                ) { index, song ->
                    val isFav = song.videoId in favoriteIds
                    val isDl = song.videoId in downloadedIds
                    WaveLibraryTrackRow(
                        song = song,
                        index = index,
                        isPlaying = currentPlayingId == song.videoId,
                        isFavorite = isFav,
                        isDownloaded = isDl,
                        showDivider = index < activeFeedSongs.lastIndex,
                        onClick = {
                            if (activeTab == LibraryFeedTab.VIDEOS) {
                                MusicPlayer.playSong(context, song, cookies = cookieManager.getCookies())
                            } else {
                                MusicPlayer.playSong(
                                    context = context,
                                    song = song,
                                    playlist = activeFeedSongs,
                                    cookies = cookieManager.getCookies(),
                                    isFromFixedList = true
                                )
                            }
                        },
                        onMoreClick = { optionsSheetSong = song },
                        onSwipeAction = { action, swipedSong ->
                            executeSongSwipeAction(
                                action = action,
                                context = context,
                                song = swipedSong,
                                onAddToPlaylist = { showPlaylistDialogFor = it },
                                onViewArtist = { artistName -> playArtistQuick(artistName) },
                                onToggleFavorite = {
                                    scope.launch { favoriteRepository.toggleFavorite(swipedSong) }
                                },
                                onDownload = { triggerDownload(swipedSong) },
                                onStartRadio = { onOpenRadioBuilder() },
                                onShare = { s -> shareSong(s) }
                            )
                        },
                        modifier = Modifier.animateItem(
                            fadeInSpec = tween(220),
                            fadeOutSpec = tween(120),
                            placementSpec = spring(
                                stiffness = Spring.StiffnessLow,
                                dampingRatio = Spring.DampingRatioLowBouncy
                            )
                        )
                    )
                }
            }
        }

        WaveLibraryCollapsingHeader(
            listState = listState,
            userName = userName,
            userAvatarUrl = userAvatarUrl,
            isLoggedIn = isLoggedIn,
            isFilterVisible = isFilterVisible,
            isSyncing = isSyncing,
            onToggleFilter = {
                isFilterVisible = !isFilterVisible
                if (!isFilterVisible) inlineFilterQuery = ""
            },
            onSyncClick = {
                if (!isSyncing) {
                    scope.launch {
                        isSyncing = true
                        try {
                            FirebaseSyncManager.syncFromFirebase(context)
                            Toast.makeText(context, "Library Synced", Toast.LENGTH_SHORT).show()
                        } catch (_: Exception) {
                            Toast.makeText(context, "Sync failed", Toast.LENGTH_SHORT).show()
                        } finally {
                            isSyncing = false
                        }
                    }
                }
            },
            onSearchClick = onSearchClick,
            onProfileClick = { if (isLoggedIn) onManageAccountClick() else onLoginClick() },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        optionsSheetSong?.let { songModel ->
            val isFav = songModel.videoId in favoriteIds
            val isDl = songModel.videoId in downloadedIds
            SongOptionsBottomSheet(
                song = songModel,
                isFavorite = isFav,
                isDownloaded = isDl,
                onDismiss = { optionsSheetSong = null },
                onFavoriteClick = {
                    scope.launch { favoriteRepository.toggleFavorite(songModel) }
                },
                onDownloadClick = {
                    if (isDl) {
                        scope.launch {
                            val entity = downloadedSongs.firstOrNull { it.videoId == songModel.videoId }
                            songDao.deleteDownload(songModel.videoId)
                            entity?.filePath?.let { File(it).delete() }
                            entity?.thumbnailPath?.let { File(it).delete() }
                            Toast.makeText(context, "Removed from downloads", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        triggerDownload(songModel)
                    }
                },
                onPlayNextClick = { MusicPlayer.playNext(songModel) },
                onAddToQueueClick = { MusicPlayer.addToQueue(songModel) },
                onArtistClick = { artistName ->
                    optionsSheetSong = null
                    playArtistQuick(artistName)
                },
                onAddToPlaylistClick = {
                    optionsSheetSong = null
                    showPlaylistDialogFor = songModel
                },
                onShareClick = { shareSong(songModel) },
                isLiquidGlass = isLiquidGlass
            )
        }

        showPlaylistDialogFor?.let { songForPlaylist ->
            AddToPlaylistDialog(
                song = songForPlaylist,
                playlists = playlists,
                onDismiss = { showPlaylistDialogFor = null },
                onPlaylistSelected = { playlist ->
                    scope.launch {
                        playlistRepository.addSongToPlaylist(playlist.id, songForPlaylist)
                        Toast.makeText(context, "Added to ${playlist.name}", Toast.LENGTH_SHORT).show()
                    }
                    showPlaylistDialogFor = null
                },
                onCreatePlaylist = { name ->
                    scope.launch {
                        val id = playlistRepository.createPlaylist(name)
                        playlistRepository.addSongToPlaylist(id, songForPlaylist)
                        Toast.makeText(context, "Added to $name", Toast.LENGTH_SHORT).show()
                    }
                    showPlaylistDialogFor = null
                }
            )
        }

        if (showCreatePlaylistDialog) {
            AlertDialog(
                onDismissRequest = {
                    showCreatePlaylistDialog = false
                    newPlaylistName = ""
                },
                shape = RoundedCornerShape(WaveLibraryTokens.HeroRadius),
                containerColor = WaveLibraryTokens.elevatedSurface(),
                title = {
                    Text(
                        text = "New Playlist",
                        color = WaveLibraryTokens.textPrimary(),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    )
                },
                text = {
                    OutlinedTextField(
                        value = newPlaylistName,
                        onValueChange = { newPlaylistName = it },
                        placeholder = { Text("Playlist name") },
                        singleLine = true,
                        shape = RoundedCornerShape(WaveLibraryTokens.ControlRadius),
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val trimmed = newPlaylistName.trim()
                            if (trimmed.isNotEmpty()) {
                                scope.launch {
                                    playlistRepository.createPlaylist(trimmed)
                                    Toast.makeText(context, "Created \"$trimmed\"", Toast.LENGTH_SHORT).show()
                                }
                                showCreatePlaylistDialog = false
                                newPlaylistName = ""
                            }
                        },
                        shape = RoundedCornerShape(WaveLibraryTokens.ControlRadius)
                    ) {
                        Text("Create")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showCreatePlaylistDialog = false
                            newPlaylistName = ""
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showImportPlaylistDialog) {
            PlaylistImportDialog(
                playlistRepository = playlistRepository,
                onDismiss = { showImportPlaylistDialog = false },
                onImported = { playlistId, count ->
                    showImportPlaylistDialog = false
                    Toast.makeText(context, "Imported $count tracks", Toast.LENGTH_SHORT).show()
                    onPlaylistClick("local_$playlistId")
                }
            )
        }

        BackHandler(enabled = openedCategoryScreen != null) {
            openedCategoryScreen = null
        }

        AnimatedVisibility(
            visible = openedCategoryScreen != null,
            enter = slideInHorizontally(
                initialOffsetX = { it / 4 },
                animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
            ) + fadeIn(tween(180)),
            exit = slideOutHorizontally(
                targetOffsetX = { it / 4 },
                animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMedium)
            ) + fadeOut(tween(140))
        ) {
            openedCategoryScreen?.let { category ->
                LibraryCategoryDetailScreen(
                    category = category,
                    likedSongs = likedSongs,
                    followedArtists = followedArtists,
                    mostPlayedSongs = mostPlayedSongs,
                    downloadedSongs = downloadedSongs,
                    playlists = playlists,
                    favoriteIds = favoriteIds,
                    downloadedIds = downloadedIds,
                    unifiedRepository = unifiedRepository,
                    favoriteRepository = favoriteRepository,
                    songDao = songDao,
                    cookieManager = cookieManager,
                    isLiquidGlass = isLiquidGlass,
                    onBack = { openedCategoryScreen = null },
                    onPlaylistClick = onPlaylistClick,
                    onCreatePlaylistClick = { showCreatePlaylistDialog = true },
                    onAddToPlaylistClick = { showPlaylistDialogFor = it },
                    onTriggerDownload = { triggerDownload(it) },
                    onShareSong = { shareSong(it) },
                    onPlayArtist = { playArtistQuick(it) }
                )
            }
        }

        if (isSyncing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(WaveLibraryTokens.HeroRadius),
                    color = WaveLibraryTokens.elevatedSurface(),
                    border = BorderStroke(WaveLibraryTokens.BorderWidth, WaveLibraryTokens.hairlineActive())
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StandardLoader()
                        Text(
                            text = "Syncing Library",
                            color = WaveLibraryTokens.textPrimary(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        if (showLibraryTutorial) {
            TutorialOverlay(
                title = "Your Library",
                description = "Quickly jump into Favorites, Downloads, Playlists, or swipe any track to queue or like.",
                onDismiss = {
                    settingsManager.hasSeenLibraryTutorial = true
                    showLibraryTutorial = false
                }
            )
        }
    }
}

@Composable
private fun LibraryCategoryDetailScreen(
    category: String,
    likedSongs: List<FavoriteSongEntity>,
    followedArtists: List<FollowedArtist>,
    mostPlayedSongs: List<MostPlayedSongEntity>,
    downloadedSongs: List<DownloadedSongEntity>,
    playlists: List<PlaylistEntity>,
    favoriteIds: Set<String>,
    downloadedIds: Set<String>,
    unifiedRepository: UnifiedMusicRepository,
    favoriteRepository: FavoriteRepository,
    songDao: com.tervixa.wavemuzix.data.database.SongDao,
    cookieManager: CookieManager,
    isLiquidGlass: Boolean,
    onBack: () -> Unit,
    onPlaylistClick: (String) -> Unit,
    onCreatePlaylistClick: () -> Unit,
    onAddToPlaylistClick: (SongModel) -> Unit,
    onTriggerDownload: (SongModel) -> Unit,
    onShareSong: (SongModel) -> Unit,
    onPlayArtist: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val detailListState = rememberLazyListState()
    var filterQuery by remember { mutableStateOf("") }
    var detailOptionsSong by remember { mutableStateOf<SongModel?>(null) }
    var downloadActionEntity by remember { mutableStateOf<DownloadedSongEntity?>(null) }

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomClearance = WaveLibraryTokens.FloatingChromeClearance + navBarBottom

    val categoryPlayableSongs = remember(category, likedSongs, mostPlayedSongs, downloadedSongs) {
        when (category) {
            "Favorite" -> likedSongs.map {
                SongModel(it.videoId, it.title, it.artist, it.thumbnailUrl, it.videoId, it.artistId)
            }
            "Most Played" -> mostPlayedSongs.map {
                SongModel(it.videoId, it.title, it.artist, it.thumbnailUrl, it.videoId, it.artistId)
            }
            "Downloaded" -> downloadedSongs.map {
                SongModel(it.videoId, it.title, it.artist, it.thumbnailUrl, it.videoId, it.artistId, it.thumbnailPath, it.lyrics)
            }
            else -> emptyList()
        }
    }

    val titleLabel = if (category == "Favorite") "Favorites" else category

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WaveLibraryTokens.canvasColor())
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val backShape = RoundedCornerShape(WaveLibraryTokens.ControlRadius)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(backShape)
                        .background(WaveLibraryTokens.tileSurface())
                        .border(WaveLibraryTokens.BorderWidth, WaveLibraryTokens.hairlineSubtle(), backShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = WaveLibraryTokens.textPrimary(),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = titleLabel,
                    color = WaveLibraryTokens.textPrimary(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (category == "Playlists") {
                    Surface(
                        onClick = onCreatePlaylistClick,
                        shape = RoundedCornerShape(WaveLibraryTokens.ControlRadius),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        border = BorderStroke(
                            WaveLibraryTokens.BorderWidth,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.34f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                            Text("New", color = WaveLibraryTokens.textPrimary(), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else if (category == "Downloaded" && downloadedSongs.isNotEmpty()) {
                    Surface(
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                DownloadManager.exportAllSongsToStorage(context, downloadedSongs)
                            }
                        },
                        shape = RoundedCornerShape(WaveLibraryTokens.ControlRadius),
                        color = WaveLibraryTokens.tileSurface(),
                        border = BorderStroke(WaveLibraryTokens.BorderWidth, WaveLibraryTokens.hairlineSubtle())
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.FileDownload, null, tint = WaveLibraryTokens.textSecondary(), modifier = Modifier.size(15.dp))
                            Text("Export All", color = WaveLibraryTokens.textPrimary(), fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = WaveLibraryTokens.hairlineSubtle())

            if (categoryPlayableSongs.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            MusicPlayer.shuffleEnabled = false
                            if (category == "Downloaded") {
                                val first = downloadedSongs.firstOrNull() ?: return@Button
                                MusicPlayer.playOffline(
                                    context = context,
                                    filePath = first.filePath,
                                    song = categoryPlayableSongs.first(),
                                    mimeType = first.mimeType,
                                    playlist = categoryPlayableSongs,
                                    isFromFixedList = true
                                )
                            } else {
                                MusicPlayer.playSong(
                                    context = context,
                                    song = categoryPlayableSongs.first(),
                                    playlist = categoryPlayableSongs,
                                    cookies = cookieManager.getCookies(),
                                    isFromFixedList = true
                                )
                            }
                        },
                        shape = RoundedCornerShape(WaveLibraryTokens.ControlRadius),
                        contentPadding = PaddingValues(vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Play All", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Surface(
                        onClick = {
                            MusicPlayer.shuffleEnabled = true
                            val shuffled = categoryPlayableSongs.shuffled()
                            val firstSong = shuffled.firstOrNull() ?: return@Surface
                            if (category == "Downloaded") {
                                val entity = downloadedSongs.firstOrNull { it.videoId == firstSong.videoId } ?: return@Surface
                                MusicPlayer.playOffline(
                                    context = context,
                                    filePath = entity.filePath,
                                    song = firstSong,
                                    mimeType = entity.mimeType,
                                    playlist = shuffled,
                                    isFromFixedList = true
                                )
                            } else {
                                MusicPlayer.playSong(
                                    context = context,
                                    song = firstSong,
                                    playlist = shuffled,
                                    cookies = cookieManager.getCookies(),
                                    isFromFixedList = true
                                )
                            }
                        },
                        shape = RoundedCornerShape(WaveLibraryTokens.ControlRadius),
                        color = WaveLibraryTokens.tileSurface(),
                        border = BorderStroke(WaveLibraryTokens.BorderWidth, WaveLibraryTokens.hairlineSubtle()),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Shuffle, null, tint = WaveLibraryTokens.textPrimary(), modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Shuffle", color = WaveLibraryTokens.textPrimary(), fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            val searchShape = RoundedCornerShape(WaveLibraryTokens.ControlRadius)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .height(38.dp)
                    .clip(searchShape)
                    .background(WaveLibraryTokens.tileSurface())
                    .border(WaveLibraryTokens.BorderWidth, WaveLibraryTokens.hairlineSubtle(), searchShape)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, null, tint = WaveLibraryTokens.textTertiary(), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (filterQuery.isEmpty()) {
                        Text(
                            text = "Filter $titleLabel...",
                            color = WaveLibraryTokens.textTertiary(),
                            fontSize = 13.sp
                        )
                    }
                    BasicTextField(
                        value = filterQuery,
                        onValueChange = { filterQuery = it },
                        singleLine = true,
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        textStyle = TextStyle(color = WaveLibraryTokens.textPrimary(), fontSize = 13.sp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (filterQuery.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear",
                        tint = WaveLibraryTokens.textSecondary(),
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { filterQuery = "" }
                    )
                }
            }

            val currentPlayingId = MusicPlayer.currentSong?.videoId

            LazyColumn(
                state = detailListState,
                flingBehavior = rememberSmoothFlingBehavior(),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 4.dp, bottom = bottomClearance)
            ) {
                when (category) {
                    "Favorite" -> {
                        val filtered = likedSongs.filter {
                            filterQuery.isBlank() || it.title.contains(filterQuery, true) || it.artist.contains(filterQuery, true)
                        }
                        if (filtered.isEmpty()) {
                            item {
                                WaveLibraryEmptyState(
                                    icon = Icons.Rounded.FavoriteBorder,
                                    title = "No favorite tracks",
                                    subtitle = "Tap the heart icon while listening to save tracks here."
                                )
                            }
                        } else {
                            itemsIndexed(filtered, key = { _, it -> it.videoId }) { index, entity ->
                                val model = SongModel(entity.videoId, entity.title, entity.artist, entity.thumbnailUrl, entity.videoId, entity.artistId)
                                WaveLibraryTrackRow(
                                    song = model,
                                    index = index,
                                    isPlaying = currentPlayingId == model.videoId,
                                    isFavorite = true,
                                    isDownloaded = model.videoId in downloadedIds,
                                    showDivider = index < filtered.lastIndex,
                                    onClick = {
                                        MusicPlayer.playSong(context, model, categoryPlayableSongs, cookieManager.getCookies(), isFromFixedList = true)
                                    },
                                    onMoreClick = { detailOptionsSong = model },
                                    onSwipeAction = { action, s ->
                                        executeSongSwipeAction(
                                            action = action,
                                            context = context,
                                            song = s,
                                            onAddToPlaylist = onAddToPlaylistClick,
                                            onViewArtist = { artistName -> onPlayArtist(artistName) },
                                            onToggleFavorite = { scope.launch { favoriteRepository.toggleFavorite(s) } },
                                            onDownload = { onTriggerDownload(s) },
                                            onStartRadio = {},
                                            onShare = onShareSong
                                        )
                                    }
                                )
                            }
                        }
                    }

                    "Most Played" -> {
                        val filtered = mostPlayedSongs.filter {
                            filterQuery.isBlank() || it.title.contains(filterQuery, true) || it.artist.contains(filterQuery, true)
                        }
                        if (filtered.isEmpty()) {
                            item {
                                WaveLibraryEmptyState(
                                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                                    title = "No play history yet",
                                    subtitle = "Your top tracks will appear here as you listen."
                                )
                            }
                        } else {
                            itemsIndexed(filtered, key = { _, it -> it.videoId }) { index, entity ->
                                val model = SongModel(entity.videoId, entity.title, entity.artist, entity.thumbnailUrl, entity.videoId, entity.artistId)
                                WaveLibraryTrackRow(
                                    song = model,
                                    index = index,
                                    isPlaying = currentPlayingId == model.videoId,
                                    isFavorite = model.videoId in favoriteIds,
                                    isDownloaded = model.videoId in downloadedIds,
                                    showDivider = index < filtered.lastIndex,
                                    onClick = {
                                        MusicPlayer.playSong(context, model, categoryPlayableSongs, cookieManager.getCookies(), isFromFixedList = true)
                                    },
                                    onMoreClick = { detailOptionsSong = model },
                                    onSwipeAction = { action, s ->
                                        executeSongSwipeAction(
                                            action = action,
                                            context = context,
                                            song = s,
                                            onAddToPlaylist = onAddToPlaylistClick,
                                            onViewArtist = { artistName -> onPlayArtist(artistName) },
                                            onToggleFavorite = { scope.launch { favoriteRepository.toggleFavorite(s) } },
                                            onDownload = { onTriggerDownload(s) },
                                            onStartRadio = {},
                                            onShare = onShareSong
                                        )
                                    }
                                )
                            }
                        }
                    }

                    "Followed" -> {
                        val filtered = followedArtists.filter {
                            filterQuery.isBlank() || it.name.contains(filterQuery, true)
                        }
                        if (filtered.isEmpty()) {
                            item {
                                WaveLibraryEmptyState(
                                    icon = Icons.Rounded.Person,
                                    title = "No followed artists",
                                    subtitle = "Follow artists to quickly play their discography."
                                )
                            }
                        } else {
                            itemsIndexed(filtered, key = { _, it -> it.artistId }) { index, artist ->
                                LibraryListItem(
                                    title = artist.name,
                                    subtitle = "Followed Artist",
                                    leadingIcon = Icons.Rounded.Person,
                                    isLiquidGlass = isLiquidGlass,
                                    imageUrl = artist.thumbnailUrl,
                                    isCircleImage = true,
                                    modifier = Modifier.clickable { onPlayArtist(artist.name) }
                                )
                                if (index < filtered.lastIndex) {
                                    HorizontalDivider(
                                        thickness = 0.5.dp,
                                        color = WaveLibraryTokens.hairlineSubtle(empty = true),
                                        modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                                    )
                                }
                            }
                        }
                    }

                    "Downloaded" -> {
                        val filtered = downloadedSongs.filter {
                            filterQuery.isBlank() || it.title.contains(filterQuery, true) || it.artist.contains(filterQuery, true)
                        }
                        if (filtered.isEmpty()) {
                            item {
                                WaveLibraryEmptyState(
                                    icon = Icons.Rounded.DownloadDone,
                                    title = "No offline tracks",
                                    subtitle = "Download songs to listen anywhere without a connection."
                                )
                            }
                        } else {
                            itemsIndexed(filtered, key = { _, it -> it.videoId }) { index, entity ->
                                val model = SongModel(entity.videoId, entity.title, entity.artist, entity.thumbnailUrl, entity.videoId, entity.artistId, entity.thumbnailPath, entity.lyrics)
                                WaveLibraryTrackRow(
                                    song = model,
                                    index = index,
                                    isPlaying = currentPlayingId == model.videoId,
                                    isFavorite = model.videoId in favoriteIds,
                                    isDownloaded = true,
                                    showDivider = index < filtered.lastIndex,
                                    onClick = {
                                        MusicPlayer.playOffline(
                                            context = context,
                                            filePath = entity.filePath,
                                            song = model,
                                            mimeType = entity.mimeType,
                                            playlist = categoryPlayableSongs,
                                            isFromFixedList = true
                                        )
                                    },
                                    onMoreClick = { downloadActionEntity = entity },
                                    onSwipeAction = { action, s ->
                                        executeSongSwipeAction(
                                            action = action,
                                            context = context,
                                            song = s,
                                            onAddToPlaylist = onAddToPlaylistClick,
                                            onViewArtist = { artistName -> onPlayArtist(artistName) },
                                            onToggleFavorite = { scope.launch { favoriteRepository.toggleFavorite(s) } },
                                            onDownload = {},
                                            onStartRadio = {},
                                            onShare = onShareSong
                                        )
                                    }
                                )
                            }
                        }
                    }

                    "Playlists" -> {
                        val filtered = playlists.filter {
                            filterQuery.isBlank() || it.name.contains(filterQuery, true)
                        }
                        if (filtered.isEmpty()) {
                            item {
                                WaveLibraryEmptyState(
                                    icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                                    title = "No playlists yet",
                                    subtitle = "Create a playlist or import one from Spotify or Apple Music.",
                                    actionLabel = "Create Playlist",
                                    onActionClick = onCreatePlaylistClick
                                )
                            }
                        } else {
                            itemsIndexed(filtered, key = { _, it -> it.id }) { index, playlist ->
                                LibraryListItem(
                                    title = playlist.name,
                                    subtitle = "Local Playlist",
                                    leadingIcon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                                    isLiquidGlass = isLiquidGlass,
                                    modifier = Modifier.clickable { onPlaylistClick("local_${playlist.id}") }
                                )
                                if (index < filtered.lastIndex) {
                                    HorizontalDivider(
                                        thickness = 0.5.dp,
                                        color = WaveLibraryTokens.hairlineSubtle(empty = true),
                                        modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        detailOptionsSong?.let { songModel ->
            val isFav = songModel.videoId in favoriteIds
            val isDl = songModel.videoId in downloadedIds
            SongOptionsBottomSheet(
                song = songModel,
                isFavorite = isFav,
                isDownloaded = isDl,
                onDismiss = { detailOptionsSong = null },
                onFavoriteClick = { scope.launch { favoriteRepository.toggleFavorite(songModel) } },
                onDownloadClick = {
                    if (isDl) {
                        scope.launch {
                            val entity = downloadedSongs.firstOrNull { it.videoId == songModel.videoId }
                            songDao.deleteDownload(songModel.videoId)
                            entity?.filePath?.let { File(it).delete() }
                            entity?.thumbnailPath?.let { File(it).delete() }
                        }
                    } else {
                        onTriggerDownload(songModel)
                    }
                },
                onPlayNextClick = { MusicPlayer.playNext(songModel) },
                onAddToQueueClick = { MusicPlayer.addToQueue(songModel) },
                onArtistClick = { artist ->
                    detailOptionsSong = null
                    onPlayArtist(artist)
                },
                onAddToPlaylistClick = {
                    detailOptionsSong = null
                    onAddToPlaylistClick(songModel)
                },
                onShareClick = { onShareSong(songModel) },
                isLiquidGlass = isLiquidGlass
            )
        }

        downloadActionEntity?.let { entity ->
            val model = SongModel(entity.videoId, entity.title, entity.artist, entity.thumbnailUrl, entity.videoId, entity.artistId, entity.thumbnailPath, entity.lyrics)
            DownloadActionDialog(
                song = model,
                filePath = entity.filePath,
                mimeType = entity.mimeType,
                isLiquidGlass = isLiquidGlass,
                onDismiss = { downloadActionEntity = null },
                onDelete = {
                    scope.launch {
                        songDao.deleteDownload(entity.videoId)
                        File(entity.filePath).delete()
                        entity.thumbnailPath?.let { File(it).delete() }
                    }
                    downloadActionEntity = null
                },
                onFavoriteToggle = {
                    scope.launch { favoriteRepository.toggleFavorite(model) }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadActionDialog(
    song: SongModel,
    filePath: String,
    mimeType: String? = null,
    isLiquidGlass: Boolean,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val favoriteRepository = remember { FavoriteRepository(AppDatabase.getDatabase(context).songDao(), context) }
    var isFav by remember { mutableStateOf(false) }

    LaunchedEffect(song.videoId) {
        isFav = favoriteRepository.isFavorite(song.videoId)
    }

    val sheetShape = RoundedCornerShape(WaveLibraryTokens.HeroRadius)
    val thumbShape = RoundedCornerShape(WaveLibraryTokens.ThumbRadius)

    WaveGlassBottomSheet(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            shape = sheetShape,
            color = WaveLibraryTokens.elevatedSurface(),
            border = BorderStroke(WaveLibraryTokens.BorderWidth, WaveLibraryTokens.hairlineActive())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WaveArtworkImage(
                        url = song.thumbnailUrl,
                        videoId = song.videoId,
                        contentDescription = song.title,
                        shape = thumbShape,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(thumbShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            color = WaveLibraryTokens.textPrimary(),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = song.artist,
                            color = WaveLibraryTokens.textSecondary(),
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                HorizontalDivider(thickness = 0.5.dp, color = WaveLibraryTokens.hairlineSubtle())
                Spacer(Modifier.height(4.dp))

                ActionItem(
                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                    text = "Add to Queue",
                    onClick = {
                        MusicPlayer.addToQueue(song)
                        Toast.makeText(context, "Added to queue", Toast.LENGTH_SHORT).show()
                        onDismiss()
                    }
                )
                ActionItem(
                    icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                    text = "Play Next",
                    onClick = {
                        MusicPlayer.playNext(song)
                        Toast.makeText(context, "Playing next", Toast.LENGTH_SHORT).show()
                        onDismiss()
                    }
                )
                ActionItem(
                    icon = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    text = if (isFav) "Remove from Favorites" else "Add to Favorites",
                    iconColor = if (isFav) MaterialTheme.colorScheme.primary else WaveLibraryTokens.textPrimary(),
                    onClick = {
                        onFavoriteToggle()
                        isFav = !isFav
                        onDismiss()
                    }
                )
                ActionItem(
                    icon = Icons.Rounded.Share,
                    text = "Share Audio File",
                    onClick = {
                        val file = File(filePath)
                        if (file.exists()) {
                            runCatching {
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = mimeType ?: "audio/*"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share via"))
                            }
                        }
                        onDismiss()
                    }
                )
                ActionItem(
                    icon = Icons.Rounded.FileDownload,
                    text = "Export to Storage",
                    onClick = {
                        scope.launch {
                            DownloadManager.exportSongToStorage(context, song, filePath, mimeType)
                        }
                        onDismiss()
                    }
                )
                ActionItem(
                    icon = Icons.Rounded.DeleteOutline,
                    text = "Delete Download",
                    iconColor = Color(0xFFFF453A),
                    onClick = onDelete
                )
            }
        }
    }
}

@Composable
private fun ActionItem(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit,
    iconColor: Color = WaveLibraryTokens.textPrimary()
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(WaveLibraryTokens.ControlRadius))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        Text(
            text = text,
            color = if (iconColor == Color(0xFFFF453A)) iconColor else WaveLibraryTokens.textPrimary(),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun LibraryListItem(
    title: String,
    subtitle: String,
    leadingIcon: ImageVector,
    isLiquidGlass: Boolean,
    modifier: Modifier = Modifier,
    imageUrl: String? = null,
    isCircleImage: Boolean = false,
    onMoreClick: (() -> Unit)? = null
) {
    val scrollLong = SettingsManager.reactiveScrollLongText
    val thumbShape = if (isCircleImage) CircleShape else RoundedCornerShape(WaveLibraryTokens.ThumbRadius)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(thumbShape)
                .background(WaveLibraryTokens.tileSurface())
                .border(0.5.dp, WaveLibraryTokens.hairlineSubtle(), thumbShape),
            contentAlignment = Alignment.Center
        ) {
            if (!imageUrl.isNullOrBlank()) {
                WaveArtworkImage(
                    url = imageUrl,
                    contentDescription = title,
                    shape = thumbShape,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = WaveLibraryTokens.textSecondary(),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                color = WaveLibraryTokens.textPrimary(),
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = if (scrollLong) {
                    Modifier.basicMarquee(
                        iterations = Int.MAX_VALUE,
                        animationMode = MarqueeAnimationMode.Immediately,
                        initialDelayMillis = 1200
                    )
                } else {
                    Modifier
                }
            )
            Text(
                text = subtitle,
                color = WaveLibraryTokens.textSecondary(),
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (onMoreClick != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(WaveLibraryTokens.ControlRadius))
                    .clickable(onClick = onMoreClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "More options",
                    tint = WaveLibraryTokens.textTertiary(),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
