package com.tervixa.wavemuzix.uiresource.screens

import android.content.Context
import android.util.Log
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tervixa.wavemuzix.data.CookieManager
import com.tervixa.wavemuzix.data.FirebaseSyncManager
import com.tervixa.wavemuzix.data.MusicPlayer
import com.tervixa.wavemuzix.data.SettingsManager
import com.tervixa.wavemuzix.repository.HomeResponse
import com.tervixa.wavemuzix.repository.HomeChartResponse
import com.tervixa.wavemuzix.repository.HomeFilterChip
import com.tervixa.wavemuzix.repository.HomeMoodCategory
import com.tervixa.wavemuzix.repository.HomeShelf
import com.tervixa.wavemuzix.uiresource.components.WaveMoodDefaults
import com.google.gson.Gson
import com.tervixa.wavemuzix.repository.UnifiedMusicRepository
import com.tervixa.wavemuzix.model.Song
import com.tervixa.wavemuzix.model.sanitized
import com.google.firebase.ktx.Firebase
import com.google.firebase.database.ktx.database
import com.google.firebase.firestore.ktx.firestore
import com.bumptech.glide.Glide
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel : ViewModel() {
    private val _homeData = MutableStateFlow<HomeResponse?>(null)
    val homeData: StateFlow<HomeResponse?> = _homeData

    private val _isLoadingHome = MutableStateFlow(false)
    val isLoadingHome: StateFlow<Boolean> = _isLoadingHome

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    // Persistent UI State to prevent transition lag
    val shelves = mutableStateListOf<HomeShelf>()
    val quickPicks = mutableStateListOf<Song>()
    val trending = mutableStateListOf<Song>()
    val albums = mutableStateListOf<Map<String, String>>()
    var continuationToken by mutableStateOf<String?>(null)
    var isLoadingMore by mutableStateOf(false)

    // WaveMuzix Home filter chip, Charts, Moods & Error live state
    var selectedHomeFilter by mutableStateOf(HomeFilterChip.ALL)
    var isLoadingFilter by mutableStateOf(false)
    val filteredShelves = mutableStateListOf<HomeShelf>()
    val filteredQuickPicks = mutableStateListOf<Song>()
    var isHomeError by mutableStateOf(false)

    var chartCountryCode by mutableStateOf("ZZ")
    var homeCharts by mutableStateOf<HomeChartResponse?>(null)
    var isLoadingCharts by mutableStateOf(false)
    val moodsAndMoments = mutableStateListOf<HomeMoodCategory>().apply {
        addAll(WaveMoodDefaults.defaultCategories)
    }

    private var filterFetchJob: kotlinx.coroutines.Job? = null
    private var chartsFetchJob: kotlinx.coroutines.Job? = null

    private var userLocation: String? = null

    fun setUserLocation(context: Context, location: String?) {
        userLocation = location
        if (location != null) {
            SettingsManager(context).userLocation = location
        }
    }

    var currentAccentColor by mutableStateOf(Color(0xFFFF2D55))
    var isLiquidGlass by mutableStateOf(false)
    var isAmbientBackgroundEnabled by mutableStateOf(false)
    var themeMode by mutableStateOf("Dark")
    var themeColorSource by mutableStateOf("Custom")
    var isOnboardingComplete by mutableStateOf(false)
    var isUpdatingSettings by mutableStateOf(false)
    
    // Persistent Metadata state
    var userName by mutableStateOf<String?>(null)
    var userAvatarUrl by mutableStateOf<String?>(null)
    private var isFirebaseListenersInitialized = false
    
    private var isInitialized = false

    fun initialize(context: Context) {
        if (isInitialized) return
        isInitialized = true
        
        // STAGE 1: Immediate UI-critical settings
        com.tervixa.wavemuzix.data.NetworkClientProvider.init(context)
        runCatching { com.tervixa.wavemuzix.data.AutoBackupWorker.scheduleOrCancel(context) }
        val settingsManager = SettingsManager(context)
        currentAccentColor = Color(settingsManager.accentColor)
        isLiquidGlass = settingsManager.isLiquidGlass
        isAmbientBackgroundEnabled = settingsManager.isAmbientBackgroundEnabled
        themeMode = settingsManager.themeMode
        themeColorSource = settingsManager.themeColorSource
        com.tervixa.wavemuzix.repository.YouTubeRepository.activeCountryCode = settingsManager.contentCountry
        com.tervixa.wavemuzix.repository.YouTubeRepository.activeAudioLanguage = settingsManager.preferredAudioLanguage
        SettingsManager.reactiveDisableHeavyAnimations = settingsManager.disableHeavyAnimations
        SettingsManager.reactiveSwipeRightAction = settingsManager.songSwipeRightAction
        SettingsManager.reactiveSwipeLeftAction = settingsManager.songSwipeLeftAction
        isOnboardingComplete = settingsManager.isOnboardingComplete
        userLocation = settingsManager.userLocation

        // Never toggle launcher activity-aliases during startup (kills app on MIUI/HyperOS & Android 12+).
        

        // OFFLINE CACHE: Load previous Home data immediately to eliminate "white screen" lag
        settingsManager.homeFeedCache?.let { cachedJson ->
            viewModelScope.launch(Dispatchers.Default) {
                try {
                    val gson = Gson()
                    val cachedResponse = gson.fromJson(cachedJson, HomeResponse::class.java) ?: return@launch
                    
                    // Critical: When deserializing List<Any>, Gson turns them into Maps.
                    // We need to keep the UI safe by ensuring the persistent lists are populated correctly.
                    val safeQuickPicks = (cachedResponse.quickPicks as List<Song?>?)?.mapNotNull { it?.sanitized() } ?: emptyList()
                    val safeTrending = (cachedResponse.trending as List<Song?>?)?.mapNotNull { it?.sanitized() } ?: emptyList()
                    val fixedShelves = (cachedResponse.shelves ?: emptyList()).map { shelf ->
                        val fixedItems = (shelf.items ?: emptyList()).map { item ->
                            when (item) {
                                is Song -> item.sanitized()
                                is Map<*, *> -> {
                                    if (shelf.type == "songs" || shelf.type == "videos" || shelf.type == "trending" || item.containsKey("videoId")) {
                                        try {
                                            val songJson = gson.toJson(item)
                                            gson.fromJson(songJson, Song::class.java)?.sanitized() ?: item
                                        } catch (e: Exception) { item }
                                    } else item
                                }
                                else -> item
                            }
                        }
                        shelf.copy(items = fixedItems)
                    }

                    withContext(Dispatchers.Main) {
                        quickPicks.clear()
                        quickPicks.addAll(safeQuickPicks)
                        trending.clear()
                        trending.addAll(safeTrending)
                        albums.clear()
                        albums.addAll(cachedResponse.albums ?: emptyList())
                        shelves.clear()
                        shelves.addAll(fixedShelves)
                        continuationToken = cachedResponse.continuation
                        _homeData.value = cachedResponse.copy(shelves = fixedShelves)
                        Log.d("MainViewModel", "Loaded Home Feed from Offline Cache (Refined Deserialization)")
                    }
                } catch (e: Throwable) {
                    Log.e("MainViewModel", "Failed to parse Home cache", e)
                }
            }
        }

        viewModelScope.launch {
            // STAGE 2: Firebase Auth & Sync (Deferred slightly to prioritize first frame)
            kotlinx.coroutines.delay(800)
            
            val currentUser = com.tervixa.wavemuzix.data.FirebaseGuard.safeCurrentUser()
            userName = currentUser?.displayName
            userAvatarUrl = currentUser?.photoUrl?.toString()

            if (currentUser != null) {
                FirebaseSyncManager.syncFromFirebase(context.applicationContext)
                // Refresh local state after sync
                currentAccentColor = Color(settingsManager.accentColor)
                isLiquidGlass = settingsManager.isLiquidGlass
                isAmbientBackgroundEnabled = settingsManager.isAmbientBackgroundEnabled
                isOnboardingComplete = settingsManager.isOnboardingComplete
                userLocation = settingsManager.userLocation
                
                (if (com.tervixa.wavemuzix.data.FirebaseGuard.isReady()) currentUser?.uid?.let { uid -> Firebase.firestore.collection("users").document(uid).get() } else null)
                    ?.addOnSuccessListener { doc ->
                        userName = doc.getString("displayName") ?: currentUser?.displayName
                        userAvatarUrl = doc.getString("photoUrl") ?: currentUser?.photoUrl?.toString()
                    }
            }
            
            // STAGE 3: Heavy Listeners (Deferred further)
            kotlinx.coroutines.delay(2000)
            initFirebaseListeners(context)
        }
    }

    private fun initFirebaseListeners(context: Context) {
        if (isFirebaseListenersInitialized) return
        isFirebaseListenersInitialized = true

        val rtdbUrl = com.tervixa.wavemuzix.BuildConfig.FIREBASE_RTDB_URL
        if (com.tervixa.wavemuzix.data.FirebaseGuard.isReady() && rtdbUrl.isNotBlank()) {
            try {
                val database = Firebase.database(rtdbUrl)
                            } catch (_: Exception) {}
        }
        com.tervixa.wavemuzix.data.RemoteControlRepository.attachLiveNotificationsListener()
    }

    fun preWarmHomeData(context: Context, unifiedRepository: UnifiedMusicRepository) {
        if (_isLoadingHome.value) return

        viewModelScope.launch {
            _isLoadingHome.value = true
            try {
                // STAGE 0: Instant Playback Restoration
                // We do this immediately to ensure the MiniPlayer is ready as soon as Splash finishes.
                withContext(Dispatchers.IO) {
                    MusicPlayer.restorePlaybackState(context.applicationContext)
                }

                // Initialize settings first to ensure correct languages and accent colors are used
                val settingsManager = SettingsManager(context)
                val cookieManager = CookieManager(context)
                
                // Warm up heavy UI-related resources in background
                withContext(Dispatchers.Default) {
                    // Forces the initialization of heavy singleton components non-blockingly
                    val player = MusicPlayer
                    val streamRepo = unifiedRepository.audioStreamRepository
                    
                    // Pre-initialize internal states to avoid first-use lag
                    player.isLoading
                    
                    // Artificial delay to allow the Splash animation to breathe
                    kotlinx.coroutines.delay(300)
                }

                val response = withContext(Dispatchers.IO) {
                    unifiedRepository.fetchHome(
                        cookieManager.getCookies(),
                        settingsManager.selectedLanguages,
                        userLocation ?: settingsManager.userLocation
                    )
                }
                
                // Update persistent lists directly
                val safeResponse = response ?: return@launch
                quickPicks.clear()
                quickPicks.addAll(safeResponse.quickPicks)
                trending.clear()
                trending.addAll(safeResponse.trending)
                albums.clear()
                albums.addAll(safeResponse.albums)
                shelves.clear()
                shelves.addAll(response.shelves)
                val favArtists = settingsManager.selectedArtists.take(2)
                if (favArtists.isNotEmpty()) {
                    viewModelScope.launch(Dispatchers.IO) {
                        try {
                            val artistName = favArtists.first()
                            val artistTracks = unifiedRepository.searchSongs("$artistName top songs", cookieManager.getCookies()).take(10)
                            if (artistTracks.isNotEmpty()) {
                                val personalShelf = HomeShelf(
                                    title = "Because you follow $artistName",
                                    items = artistTracks,
                                    type = "songs"
                                )
                                withContext(Dispatchers.Main) {
                                    if (shelves.none { it.title == personalShelf.title }) {
                                        shelves.add(0, personalShelf)
                                    }
                                }
                            }
                        } catch (_: Exception) {}
                    }
                }
                continuationToken = response.continuation
                
                if (userName == null) userName = safeResponse.userName
                if (userAvatarUrl == null) userAvatarUrl = safeResponse.userAvatarUrl
                
                _homeData.value = safeResponse
                
                // Final Performance Optimization: Pre-load top thumbnails into memory cache
                preloadImages(context, safeResponse)

                // Cache the response to disk for the next startup
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        settingsManager.homeFeedCache = Gson().toJson(response)
                    } catch (e: Exception) {
                        Log.e("MainViewModel", "Failed to cache Home data", e)
                    }
                }

                // Signal that we are ready for the transition
                Log.d("MainViewModel", "Pre-warming complete: ${response.shelves.size} shelves loaded.")
            } catch (e: Exception) {
                // Handle error or silent fail for pre-warming
            } finally {
                _isLoadingHome.value = false
            }
        }
    }

    fun refreshFeed(context: Context, unifiedRepository: UnifiedMusicRepository) {
        viewModelScope.launch {
            _isRefreshing.value = true
            Log.d("MainViewModel", "Refreshing feed...")
            try {
                val settingsManager = SettingsManager(context)
                val cookieManager = CookieManager(context)
                
                val response = withContext(Dispatchers.IO) {
                    Log.d("MainViewModel", "Fetching home data from Unified Repository...")
                    unifiedRepository.fetchHome(
                        cookieManager.getCookies(),
                        settingsManager.selectedLanguages,
                        userLocation ?: settingsManager.userLocation
                    )
                }
                
                val safeResponse = response ?: return@launch
                quickPicks.clear()
                quickPicks.addAll(safeResponse.quickPicks)
                trending.clear()
                trending.addAll(response.trending)
                albums.clear()
                albums.addAll(response.albums)
                shelves.clear()
                shelves.addAll(safeResponse.shelves)
                continuationToken = safeResponse.continuation
                
                if (userName == null) userName = response.userName
                if (userAvatarUrl == null) userAvatarUrl = response.userAvatarUrl
                
                Log.d("MainViewModel", "Feed refreshed. Shelves: ${safeResponse.shelves.size}")
                _homeData.value = safeResponse

                // Refresh memory cache for new thumbnails
                preloadImages(context, safeResponse)

                // Update Offline Cache
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        SettingsManager(context).homeFeedCache = Gson().toJson(response)
                    } catch (e: Exception) { /* Silent fail for cache */ }
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Refresh failed: ${e.message}", e)
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun loadMore(context: Context, repository: UnifiedMusicRepository) {
        if (continuationToken == null || isLoadingMore || _isRefreshing.value) return
        
        viewModelScope.launch {
            isLoadingMore = true
            try {
                val settingsManager = SettingsManager(context)
                val cookieManager = CookieManager(context)
                val response = withContext(Dispatchers.IO) {
                    repository.fetchHomeContinuation(
                        (continuationToken ?: return@withContext null),
                        cookieManager.getCookies(),
                        settingsManager.selectedLanguages,
                        userLocation ?: settingsManager.userLocation
                    )
                }
                if (response != null) {
                    shelves.addAll(response.shelves)
                    continuationToken = response.continuation
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Load more failed: ${e.message}")
            } finally {
                isLoadingMore = false
            }
        }
    }

    private var updateJob: kotlinx.coroutines.Job? = null
    fun triggerUpdate(context: Context) {
        updateJob?.cancel()
        updateJob = viewModelScope.launch {
            isUpdatingSettings = true
            
            // Re-sync reactive states from SettingsManager
            val settingsManager = SettingsManager(context)
            currentAccentColor = Color(settingsManager.accentColor)
            isLiquidGlass = settingsManager.isLiquidGlass
            isAmbientBackgroundEnabled = settingsManager.isAmbientBackgroundEnabled
            themeMode = settingsManager.themeMode
        themeColorSource = settingsManager.themeColorSource
        com.tervixa.wavemuzix.repository.YouTubeRepository.activeCountryCode = settingsManager.contentCountry
        com.tervixa.wavemuzix.repository.YouTubeRepository.activeAudioLanguage = settingsManager.preferredAudioLanguage
        SettingsManager.reactiveDisableHeavyAnimations = settingsManager.disableHeavyAnimations
        SettingsManager.reactiveSwipeRightAction = settingsManager.songSwipeRightAction
        SettingsManager.reactiveSwipeLeftAction = settingsManager.songSwipeLeftAction

            // Icon switching is triggered explicitly from Settings -> App Icon.

            kotlinx.coroutines.delay(1000)
            isUpdatingSettings = false
        }
    }

    private fun preloadImages(context: Context, response: HomeResponse) {
        viewModelScope.launch(Dispatchers.IO) {
            val songsToPreload = mutableListOf<Song>()
            songsToPreload.addAll(response.quickPicks)
            songsToPreload.addAll(response.trending)
            response.shelves.forEach { shelf ->
                songsToPreload.addAll(shelf.items.filterIsInstance<Song>())
            }

            // Target the top 20 images to ensure the first few scrolls are "butter-smooth"
            songsToPreload.distinctBy { it.videoId }.take(20).forEach { song ->
                if (song.thumbnailUrl.isNotBlank()) {
                    try {
                        Glide.with(context.applicationContext)
                            .load(song.thumbnailUrl)
                            .preload()
                    } catch (e: Exception) {
                        // Fail silently if Glide initialization isn't ready
                    }
                }
            }
        }
    }
    
    /**
     * Switches the active HomeScreen mood/category filter chip with LRU cache hit + animated loading state.
     */
    fun selectHomeFilter(
        context: Context,
        repository: UnifiedMusicRepository,
        chip: HomeFilterChip,
        forceRefresh: Boolean = false,
    ) {
        if (chip == HomeFilterChip.ALL) {
            filterFetchJob?.cancel()
            selectedHomeFilter = HomeFilterChip.ALL
            isLoadingFilter = false
            filteredShelves.clear()
            filteredQuickPicks.clear()
            return
        }

        selectedHomeFilter = chip
        val settingsManager = SettingsManager(context)
        val location = userLocation ?: settingsManager.userLocation

        if (!forceRefresh) {
            val cached = repository.getCachedHomeFilter(chip, location)
            if (cached != null) {
                filteredQuickPicks.clear()
                filteredQuickPicks.addAll(cached.quickPicks)
                filteredShelves.clear()
                filteredShelves.addAll(cached.shelves)
                isLoadingFilter = false
                return
            }
        }

        filterFetchJob?.cancel()
        filterFetchJob = viewModelScope.launch {
            isLoadingFilter = true
            try {
                val cookies = CookieManager(context).getCookies()
                val response = withContext(Dispatchers.IO) {
                    repository.fetchHomeFiltered(
                        chip = chip,
                        cookies = cookies,
                        selectedLanguages = settingsManager.selectedLanguages,
                        location = location,
                        forceRefresh = forceRefresh,
                    )
                }
                if (selectedHomeFilter == chip) {
                    filteredQuickPicks.clear()
                    filteredQuickPicks.addAll(response.quickPicks)
                    filteredShelves.clear()
                    filteredShelves.addAll(response.shelves)
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Filter fetch failed for ${chip.id}: ${e.message}")
            } finally {
                if (selectedHomeFilter == chip) {
                    isLoadingFilter = false
                }
            }
        }
    }

    /**
     * Loads or switches the country-scoped Charts section on HomeScreen.
     */
    fun selectChartCountry(
        context: Context,
        repository: UnifiedMusicRepository,
        countryCode: String,
    ) {
        if (countryCode.equals(chartCountryCode, ignoreCase = true) && homeCharts != null) return
        chartCountryCode = countryCode
        loadHomeCharts(context, repository, forceRefresh = true)
    }

    fun loadHomeCharts(
        context: Context,
        repository: UnifiedMusicRepository,
        forceRefresh: Boolean = false,
    ) {
        if (!forceRefresh && homeCharts != null) return
        chartsFetchJob?.cancel()
        chartsFetchJob = viewModelScope.launch {
            isLoadingCharts = true
            try {
                val cookies = CookieManager(context).getCookies()
                val result = withContext(Dispatchers.IO) {
                    repository.fetchHomeCharts(chartCountryCode, cookies)
                }
                homeCharts = result
            } catch (e: Exception) {
                Log.e("MainViewModel", "Charts fetch failed: ${e.message}")
            } finally {
                isLoadingCharts = false
            }
        }
    }

    override fun onCleared() {
        filterFetchJob?.cancel()
        chartsFetchJob?.cancel()
        super.onCleared()
        // Ensure any heavy sync or data fetch is cancelled
        FirebaseSyncManager.resetSyncStatus()
    }
}
