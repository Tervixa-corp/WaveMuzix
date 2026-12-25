@file:OptIn(androidx.media3.common.util.UnstableApi::class, androidx.compose.animation.ExperimentalSharedTransitionApi::class, androidx.compose.animation.ExperimentalAnimationApi::class)
package com.tervixa.wavemuzix

import android.content.Intent
import android.os.Bundle
import com.tervixa.wavemuzix.service.SongRecognitionTileService
import android.os.Build
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.unit.dp
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle

import com.tervixa.wavemuzix.ui.theme.ForceDarkContent
import com.tervixa.wavemuzix.ui.theme.WaveMuzixTheme
import com.tervixa.wavemuzix.uiresource.components.BottomNavBar
import com.tervixa.wavemuzix.uiresource.components.DownloadNotificationOverlay
import com.tervixa.wavemuzix.uiresource.components.FloatingMiniLyricsPillOverlay
import com.tervixa.wavemuzix.uiresource.components.LocalBackdrop
import com.tervixa.wavemuzix.uiresource.components.LocalBottomSheetPortal
import com.tervixa.wavemuzix.uiresource.components.WaveBottomSheetPortalHost
import com.tervixa.wavemuzix.uiresource.components.WaveBottomSheetPortalState
import com.tervixa.wavemuzix.uiresource.components.LocalHazeState
import com.tervixa.wavemuzix.uiresource.components.LocalPreferHaze
import com.tervixa.wavemuzix.uiresource.components.UpdateDialog as UIUpdateDialog

import com.tervixa.wavemuzix.uiresource.screens.SplashScreen
import com.tervixa.wavemuzix.uiresource.screens.HomeScreen
import com.tervixa.wavemuzix.uiresource.screens.SearchScreen
import com.tervixa.wavemuzix.uiresource.screens.LibraryScreen
import com.tervixa.wavemuzix.uiresource.screens.AnalyticsScreen
import com.tervixa.wavemuzix.uiresource.screens.SettingsScreen
import com.tervixa.wavemuzix.uiresource.screens.NotificationsScreen
import com.tervixa.wavemuzix.uiresource.screens.PlaylistScreen
import com.tervixa.wavemuzix.uiresource.screens.ArtistScreen
import com.tervixa.wavemuzix.uiresource.screens.PlayerScreen
import com.tervixa.wavemuzix.uiresource.screens.QueueScreen
import com.tervixa.wavemuzix.uiresource.screens.RadioBuilderScreen
import com.tervixa.wavemuzix.uiresource.screens.LoginScreen
import com.tervixa.wavemuzix.uiresource.screens.AdminPortalScreen
import com.tervixa.wavemuzix.uiresource.screens.NotificationPushScreen
import com.tervixa.wavemuzix.uiresource.screens.ManageAccountScreen
import com.tervixa.wavemuzix.uiresource.screens.LegalDocsScreen
import com.tervixa.wavemuzix.uiresource.screens.LegalConsentScreen
import com.tervixa.wavemuzix.uiresource.screens.UpdatingScreen
import com.tervixa.wavemuzix.uiresource.screens.LanguageSelectionScreen
import com.tervixa.wavemuzix.uiresource.screens.ArtistSelectionScreen
import com.tervixa.wavemuzix.uiresource.screens.LoginViewModel
import com.tervixa.wavemuzix.uiresource.screens.MainViewModel

import com.tervixa.wavemuzix.data.MusicPlayer
import com.tervixa.wavemuzix.data.CookieManager
import com.tervixa.wavemuzix.data.SettingsManager
import com.tervixa.wavemuzix.data.UpdateManager
import com.tervixa.wavemuzix.data.FirebaseSyncManager
import com.tervixa.wavemuzix.data.LocalPerformanceConfig
import com.tervixa.wavemuzix.utils.PerformanceUtils
import com.tervixa.wavemuzix.repository.YouTubeRepository
import com.tervixa.wavemuzix.repository.AudioStreamRepository
import com.tervixa.wavemuzix.repository.UnifiedMusicRepository

import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.kashif_e.backdrop.backdrops.layerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.launch
import androidx.compose.animation.scaleIn
import com.tervixa.wavemuzix.uiresource.components.WaveMotion

class MainActivity : ComponentActivity() {

    private var googleSignInClient: GoogleSignInClient? = null
    private val loginViewModel: LoginViewModel by viewModels()
    private val mainViewModel: MainViewModel by viewModels()
    private val pendingRecognizeSong = mutableStateOf(false)

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                account.idToken?.let { token ->
                    loginViewModel.signInWithGoogle(this, token) {
                        mainViewModel.triggerUpdate(this)
                        android.widget.Toast.makeText(this, "Login successful! Backing up & syncing cloud library...", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: ApiException) {}
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == SongRecognitionTileService.ACTION_RECOGNIZE_SONG) {
            pendingRecognizeSong.value = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        volumeControlStream = android.media.AudioManager.STREAM_MUSIC
        if (intent?.action == SongRecognitionTileService.ACTION_RECOGNIZE_SONG) { pendingRecognizeSong.value = true }

        googleSignInClient = try {
            val webClientId = runCatching { getString(R.string.default_web_client_id) }.getOrDefault("")
            val gsoBuilder = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
            if (webClientId.isNotBlank()) {
                gsoBuilder.requestIdToken(webClientId)
            }
            GoogleSignIn.getClient(this, gsoBuilder.build())
        } catch (_: Throwable) {
            null
        }

        val permissionsToRequest = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            permissionsToRequest.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            permissionsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        val missingPermissions = permissionsToRequest.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isNotEmpty()) {
            requestPermissionLauncher.launch(missingPermissions.toTypedArray())
        }

        val repository = YouTubeRepository()
        val audioStreamRepository = AudioStreamRepository(repository)
        val unifiedRepository = UnifiedMusicRepository(repository, audioStreamRepository)

        MusicPlayer.unifiedRepository = unifiedRepository
        MusicPlayer.cookies = runCatching { CookieManager(this).getCookies() }.getOrNull()

        mainViewModel.initialize(this)

        setContent {
            val context = LocalContext.current
            val settingsManager = remember { SettingsManager(context) }
            val performanceConfig = remember { PerformanceUtils.getPerformanceConfig(context) }

            var showSplash by remember { mutableStateOf(true) }
            val scope = rememberCoroutineScope()

            val keepScreenOn = SettingsManager.reactiveKeepScreenOn
            LaunchedEffect(keepScreenOn) {
                if (keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            val hazeState = remember { HazeState() }
            val rootSheetPortal = remember { WaveBottomSheetPortalState() }

            val liquidGlassLookTint = SettingsManager.reactiveLiquidGlassIntensity
            LaunchedEffect(liquidGlassLookTint) {
                com.tervixa.wavemuzix.uiresource.components.LiquidGlassLook.tint = liquidGlassLookTint
            }

            val amoledTheme = mainViewModel.themeMode == "AMOLED"
            val darkTheme = when (mainViewModel.themeMode) {
                "Light" -> false
                "Dark", "AMOLED" -> true
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }

            WaveMuzixTheme(
                darkTheme = darkTheme,
                amoledTheme = amoledTheme,
                accentColor = mainViewModel.currentAccentColor,
                themeColorSource = mainViewModel.themeColorSource
            ) {
                val backdrop = com.tervixa.wavemuzix.uiresource.components.rememberBackdrop(MaterialTheme.colorScheme.background)
                CompositionLocalProvider(
                    LocalBackdrop provides backdrop,
                    LocalBottomSheetPortal provides rootSheetPortal,
                    LocalHazeState provides hazeState,
                    LocalPerformanceConfig provides performanceConfig
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        AnimatedContent(
                            targetState = showSplash,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(500)) togetherWith
                                        fadeOut(animationSpec = tween(400))
                            },
                            label = "SplashToMainTransition"
                        ) { isShowingSplash ->
                            if (isShowingSplash) {
                                Box(modifier = Modifier.fillMaxSize()) {

                                    SplashScreen(
                                        onFinished = { showSplash = false },
                                        onPreloadTrigger = {
                                            mainViewModel.preWarmHomeData(context, unifiedRepository)
                                        }
                                    )
                                }
                            } else if (!mainViewModel.isOnboardingComplete) {
                                val onboardingNavController = rememberNavController()
                                NavHost(
                                    navController = onboardingNavController,
                                    startDestination = "language_selection",
                                    enterTransition = { slideInHorizontally(initialOffsetX = { it / 3 }, animationSpec = tween(220, easing = FastOutSlowInEasing)) + fadeIn(tween(180)) },
                                    exitTransition = { slideOutHorizontally(targetOffsetX = { -it / 3 }, animationSpec = tween(200, easing = FastOutSlowInEasing)) + fadeOut(tween(150)) },
                                    popEnterTransition = { slideInHorizontally(initialOffsetX = { -it / 3 }, animationSpec = tween(220, easing = FastOutSlowInEasing)) + fadeIn(tween(180)) },
                                    popExitTransition = { slideOutHorizontally(targetOffsetX = { it / 3 }, animationSpec = tween(200, easing = FastOutSlowInEasing)) + fadeOut(tween(150)) }
                                ) {
                                    composable("language_selection") {
                                        LanguageSelectionScreen(
                                            settingsManager = settingsManager,
                                            onContinue = { onboardingNavController.navigate("artist_selection") }
                                        )
                                    }
                                    composable("artist_selection") {
                                        ArtistSelectionScreen(
                                            unifiedRepository = unifiedRepository,
                                            settingsManager = settingsManager,
                                            onFinish = {
                                                mainViewModel.isOnboardingComplete = true
                                                scope.launch {
                                                    if (com.tervixa.wavemuzix.data.FirebaseGuard.safeCurrentUser() != null) {
                                                        FirebaseSyncManager.syncToFirebase(context.applicationContext)
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                            } else {
                                val navController = rememberNavController()
                                val navBackStackEntry by navController.currentBackStackEntryAsState()
                                val currentRoute = navBackStackEntry?.destination?.route
                                var isScrolledToTop by remember { mutableStateOf(true) }
                                LaunchedEffect(currentRoute) {
                                    if (currentRoute != "search") {
                                        isScrolledToTop = true
                                    }
                                }

                                var updateInfoState by remember { mutableStateOf<UpdateManager.UpdateInfo?>(null) }
                                var manualUpdateCheck by remember { mutableStateOf(false) }
                                var showUpdateDialog by remember { mutableStateOf(false) }

                                LaunchedEffect(SettingsManager.reactiveAutoCheckUpdate) {
                                    if (!SettingsManager.reactiveAutoCheckUpdate) {
                                        updateInfoState = null
                                        return@LaunchedEffect
                                    }
                                    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                                    val currentVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                        packageInfo.longVersionCode.toInt()
                                    } else {
                                        packageInfo.versionCode
                                    }
                                    UpdateManager.getUpdateFlow(currentVersionCode).collect { info ->
                                        if (info != null && settingsManager.lastIgnoredVersion != info.version) {
                                            updateInfoState = info
                                        }
                                    }
                                }

                                LaunchedEffect(manualUpdateCheck) {
                                    if (!manualUpdateCheck) return@LaunchedEffect
                                    manualUpdateCheck = false
                                    settingsManager.lastIgnoredVersion = 0
                                    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                                    val currentVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                        packageInfo.longVersionCode.toInt()
                                    } else {
                                        packageInfo.versionCode
                                    }
                                    if (!com.tervixa.wavemuzix.data.FirebaseGuard.isReady()) {
                                        android.widget.Toast.makeText(context, "Firebase not available in this build", android.widget.Toast.LENGTH_SHORT).show()
                                        return@LaunchedEffect
                                    }
                                    val info = UpdateManager.checkForUpdate(currentVersionCode)
                                    if (info != null) {
                                        updateInfoState = info
                                    } else {
                                        android.widget.Toast.makeText(context, "You are up to date", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }

                                LaunchedEffect(updateInfoState) {
                                    if (updateInfoState != null) {
                                        showUpdateDialog = true
                                    }
                                }

                                val latestUpdateInfo = updateInfoState
                                if (showUpdateDialog && latestUpdateInfo != null) {
                                    UIUpdateDialog(
                                        newVersionName = latestUpdateInfo.version.toString(),
                                        updateNotes = "New features and bug fixes",
                                        onDismiss = { showUpdateDialog = false },
                                        onUpdateClick = {
                                            val parsed = android.net.Uri.parse(latestUpdateInfo.url.trim())
                                            if (parsed.scheme.equals("https", ignoreCase = true) && !parsed.host.isNullOrBlank()) {
                                                runCatching {
                                                    context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, parsed))
                                                }
                                            }
                                            showUpdateDialog = false
                                        },
                                        onIgnoreClick = {
                                            settingsManager.lastIgnoredVersion = latestUpdateInfo.version
                                            showUpdateDialog = false
                                        },
                                        isLiquidGlass = mainViewModel.isLiquidGlass
                                    )
                                }

                                Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .hazeSource(hazeState)
                                            .layerBackdrop(backdrop)
                                    ) {
                                        CompositionLocalProvider(
                                            LocalBackdrop provides null,
                                            LocalHazeState provides null,
                                            LocalPreferHaze provides true
                                        ) {
                                            val tabs = listOf("home", "library", "analytics", "search", "settings")

                                            NavHost(
                                                navController = navController,
                                                startDestination = "home",
                                                modifier = Modifier.fillMaxSize().graphicsLayer(clip = true),
                                                enterTransition = {
                                                    if (SettingsManager.reactiveDisableHeavyAnimations) {
                                                        EnterTransition.None
                                                    } else {
                                                        val initialIndex = tabs.indexOf(initialState.destination.route)
                                                        val targetIndex = tabs.indexOf(targetState.destination.route)
                                                        val isPeerSwitch = initialIndex != -1 && targetIndex != -1
                                                        val slidingRight = if (isPeerSwitch) targetIndex < initialIndex else false
                                                        if (isPeerSwitch) {
                                                            slideInHorizontally(
                                                                initialOffsetX = { fullWidth -> if (slidingRight) -(fullWidth / 12) else (fullWidth / 12) },
                                                                animationSpec = tween(240, easing = WaveMotion.EmphasizedDecel)
                                                            ) + fadeIn(animationSpec = tween(210, easing = WaveMotion.StandardSmooth)) +
                                                                scaleIn(initialScale = 0.985f, animationSpec = tween(240, easing = WaveMotion.EmphasizedDecel))
                                                        } else {
                                                            slideInHorizontally(
                                                                initialOffsetX = { fullWidth -> fullWidth / 5 },
                                                                animationSpec = tween(260, easing = WaveMotion.EmphasizedDecel)
                                                            ) + fadeIn(animationSpec = tween(200, easing = WaveMotion.StandardSmooth))
                                                        }
                                                    }
                                                },
                                                exitTransition = {
                                                    if (SettingsManager.reactiveDisableHeavyAnimations) {
                                                        ExitTransition.None
                                                    } else {
                                                        val initialIndex = tabs.indexOf(initialState.destination.route)
                                                        val targetIndex = tabs.indexOf(targetState.destination.route)
                                                        val isPeerSwitch = initialIndex != -1 && targetIndex != -1
                                                        val slidingRight = if (isPeerSwitch) targetIndex < initialIndex else false
                                                        if (isPeerSwitch) {
                                                            slideOutHorizontally(
                                                                targetOffsetX = { fullWidth -> if (slidingRight) (fullWidth / 14) else -(fullWidth / 14) },
                                                                animationSpec = tween(190, easing = WaveMotion.EmphasizedAccel)
                                                            ) + fadeOut(animationSpec = tween(150, easing = WaveMotion.EmphasizedAccel))
                                                        } else {
                                                            slideOutHorizontally(
                                                                targetOffsetX = { fullWidth -> -(fullWidth / 10) },
                                                                animationSpec = tween(220, easing = WaveMotion.EmphasizedAccel)
                                                            ) + fadeOut(animationSpec = tween(160, easing = WaveMotion.EmphasizedAccel))
                                                        }
                                                    }
                                                },
                                                popEnterTransition = {
                                                    if (SettingsManager.reactiveDisableHeavyAnimations) {
                                                        EnterTransition.None
                                                    } else {
                                                        val initialIndex = tabs.indexOf(initialState.destination.route)
                                                        val targetIndex = tabs.indexOf(targetState.destination.route)
                                                        val isPeerSwitch = initialIndex != -1 && targetIndex != -1
                                                        val slidingRight = if (isPeerSwitch) targetIndex < initialIndex else true
                                                        slideInHorizontally(
                                                            initialOffsetX = { fullWidth -> if (slidingRight) -(fullWidth / 10) else (fullWidth / 10) },
                                                            animationSpec = tween(240, easing = WaveMotion.EmphasizedDecel)
                                                        ) + fadeIn(animationSpec = tween(200, easing = WaveMotion.StandardSmooth)) +
                                                            scaleIn(initialScale = 0.985f, animationSpec = tween(240, easing = WaveMotion.EmphasizedDecel))
                                                    }
                                                },
                                                popExitTransition = {
                                                    if (SettingsManager.reactiveDisableHeavyAnimations) {
                                                        ExitTransition.None
                                                    } else {
                                                        val initialIndex = tabs.indexOf(initialState.destination.route)
                                                        val targetIndex = tabs.indexOf(targetState.destination.route)
                                                        val isPeerSwitch = initialIndex != -1 && targetIndex != -1
                                                        val slidingRight = if (isPeerSwitch) targetIndex < initialIndex else true
                                                        slideOutHorizontally(
                                                            targetOffsetX = { fullWidth -> if (slidingRight) (fullWidth / 6) else -(fullWidth / 6) },
                                                            animationSpec = tween(200, easing = WaveMotion.EmphasizedAccel)
                                                        ) + fadeOut(animationSpec = tween(150, easing = WaveMotion.EmphasizedAccel))
                                                    }
                                                }
                                            ) {
                                                composable("home") {
                                                    HomeScreen(
                                                        repository = unifiedRepository,
                                                        onNotifyClick = { if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate("notifications") },
                                                        onSettingsClick = { if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate("settings") },
                                                        onPlaylistClick = { browseId -> if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate("playlist/$browseId") },
                                                        onArtistClick = { artistId -> if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate("artist/$artistId") },
                                                        onSongClick = { song ->
                                                            MusicPlayer.playSong(context, song, cookies = CookieManager(context).getCookies(), isFromFixedList = false)
                                                        },
                                                        onLoginClick = { if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate("login") },
                                                        onManageAccountClick = { if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate("manage_account") },
                                                        isLiquidGlass = mainViewModel.isLiquidGlass,
                                                        viewModel = mainViewModel,
                                                        onScrolling = { isScrolledToTop = it },
                                                        onAnalyticsClick = { if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate("analytics") },
                                                        onRadioBuilderClick = { if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate("radio_builder") },
                                                        onOpenDownloaded = { if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate("library") }
                                                    )
                                                }
                                                composable("search") {
                                                    SearchScreen(
                                                        unifiedRepository = unifiedRepository,
                                                        cookies = CookieManager(context).getCookies(),
                                                        onPlaylistClick = { browseId -> if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate("playlist/$browseId") },
                                                        onArtistClick = { artistId -> if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate("artist/$artistId") }
                                                    )
                                                }
                                                composable("library") {
                                                    LibraryScreen(
                                                        unifiedRepository = unifiedRepository,
                                                        onPlaylistClick = { id ->
                                                            val route = if (id.startsWith("local_")) "playlist/${id.removePrefix("local_")}?isLocal=true" else "playlist/$id"
                                                            if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate(route)
                                                        },
                                                        onSearchClick = {
                                                            if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
                                                                navController.navigate("search") {
                                                                    popUpTo("home") { saveState = true }
                                                                    launchSingleTop = true
                                                                    restoreState = true
                                                                }
                                                            }
                                                        },
                                                        onLoginClick = { if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate("login") },
                                                        onManageAccountClick = { if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate("manage_account") },
                                                        onOpenRadioBuilder = { if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate("radio_builder") },
                                                        isLiquidGlass = mainViewModel.isLiquidGlass,
                                                        onScrolling = { isScrolledToTop = it }
                                                    )
                                                }
                                                composable("radio_builder") {
                                                    RadioBuilderScreen(
                                                        onBack = { navController.popBackStack() },
                                                        onRadioStarted = { navController.popBackStack() },
                                                    )
                                                }
                                                composable("analytics") {
                                                    AnalyticsScreen(
                                                        isLiquidGlass = mainViewModel.isLiquidGlass,
                                                        onArtistClick = { artistId ->
                                                            if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
                                                                navController.navigate("artist/$artistId")
                                                            }
                                                        },
                                                        onScrolling = { isScrolledToTop = it }
                                                    )
                                                }
                                                composable("settings") {
                                                    SettingsScreen(
                                                        onAccentColorChange = { newColor ->
                                                            mainViewModel.currentAccentColor = newColor
                                                            mainViewModel.triggerUpdate(context)
                                                        },
                                                        onLiquidGlassChange = { enabled ->
                                                            mainViewModel.isLiquidGlass = enabled
                                                            mainViewModel.triggerUpdate(context)
                                                        },
                                                        onUpdateTrigger = { mainViewModel.triggerUpdate(context) },
                                                        onCheckUpdateNow = { manualUpdateCheck = true },
                                                        onManageAccountClick = { if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate("manage_account") },
                                                        onNavigateToPlayer = { if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navController.navigate("player") },
                                                        isLiquidGlass = mainViewModel.isLiquidGlass,
                                                        onBack = { if (!navController.popBackStack()) navController.navigate("home") }
                                                    )
                                                }
                                                composable("notifications") {
                                                    NotificationsScreen(
                                                        onBack = { if (!navController.popBackStack()) navController.navigate("home") },
                                                        isLiquidGlass = mainViewModel.isLiquidGlass
                                                    )
                                                }
                                                composable(
                                                    route = "playlist/{browseId}?isLocal={isLocal}",
                                                    arguments = listOf(
                                                        androidx.navigation.navArgument("browseId") { type = androidx.navigation.NavType.StringType },
                                                        androidx.navigation.navArgument("isLocal") {
                                                            type = androidx.navigation.NavType.BoolType
                                                            defaultValue = false
                                                        }
                                                    )
                                                ) { backStackEntry ->
                                                    val browseId = backStackEntry.arguments?.getString("browseId") ?: ""
                                                    val isLocal = backStackEntry.arguments?.getBoolean("isLocal") ?: false
                                                    PlaylistScreen(
                                                        browseId = browseId,
                                                        isLocal = isLocal,
                                                        repository = unifiedRepository,
                                                        onBack = { if (!navController.popBackStack()) navController.navigate("home") },
                                                        onArtistClick = { artistId -> navController.navigate("artist/$artistId") },
                                                        isLiquidGlass = mainViewModel.isLiquidGlass
                                                    )
                                                }
                                                composable("artist/{artistId}") { backStackEntry ->
                                                    val artistId = backStackEntry.arguments?.getString("artistId") ?: ""
                                                    ArtistScreen(
                                                        artistId = artistId,
                                                        repository = unifiedRepository,
                                                        onBack = { if (!navController.popBackStack()) navController.navigate("home") },
                                                        onSongClick = { song ->
                                                            navController.navigate("player")
                                                            MusicPlayer.playSong(context, song, cookies = CookieManager(context).getCookies(), isFromFixedList = false)
                                                        },
                                                        onAlbumClick = { albumId -> navController.navigate("playlist/$albumId") },
                                                        isLiquidGlass = mainViewModel.isLiquidGlass
                                                    )
                                                }
                                                composable(
                                                    "player",
                                                    enterTransition = { EnterTransition.None },
                                                    exitTransition = { ExitTransition.None },
                                                    popEnterTransition = { EnterTransition.None },
                                                    popExitTransition = { ExitTransition.None }
                                                ) {
                                                    Box(modifier = Modifier.fillMaxSize())
                                                }
                                                composable(
                                                    "queue",
                                                    enterTransition = { EnterTransition.None },
                                                    exitTransition = { ExitTransition.None },
                                                    popEnterTransition = { EnterTransition.None },
                                                    popExitTransition = { ExitTransition.None }
                                                ) {
                                                    Box(modifier = Modifier.fillMaxSize())
                                                }
                                                composable("login") {
                                                    LoginScreen(
                                                        onLoginSuccess = { mainViewModel.triggerUpdate(context); navController.navigate("legal_consent") { popUpTo("login") { inclusive = true } } },
                                                        onBack = { navController.popBackStack() },
                                                        onGoogleSignInClick = {
                                                            val client = googleSignInClient
                                                            if (client != null) {
                                                                googleSignInLauncher.launch(client.signInIntent)
                                                            } else {
                                                                android.widget.Toast.makeText(context, "Google Sign-In is unavailable in this build", android.widget.Toast.LENGTH_SHORT).show()
                                                            }
                                                        },
                                                        isLiquidGlass = mainViewModel.isLiquidGlass,
                                                        viewModel = loginViewModel
                                                    )
                                                }
                                                composable("admin_portal") {
                                                    AdminPortalScreen(
                                                        onBack = { navController.navigate("home") { popUpTo("admin_portal") { inclusive = true } } },
                                                        onPushNotificationClick = { navController.navigate("notification_push") },
                                                        isLiquidGlass = mainViewModel.isLiquidGlass
                                                    )
                                                }
                                                composable("notification_push") {
                                                    NotificationPushScreen(
                                                        onBack = { navController.popBackStack() },
                                                        isLiquidGlass = mainViewModel.isLiquidGlass
                                                    )
                                                }
                                                composable("manage_account") {
                                                    ManageAccountScreen(
                                                        onBack = { navController.popBackStack() },
                                                        onAdminClick = { navController.navigate("admin_portal") },
                                                        onLegalClick = { navController.navigate("legal_docs/0") },
                                                        isLiquidGlass = mainViewModel.isLiquidGlass,
                                                        viewModel = loginViewModel
                                                    )
                                                }
                                                composable(
                                                    route = "legal_docs/{initialTab}",
                                                    arguments = listOf(androidx.navigation.navArgument("initialTab") { type = androidx.navigation.NavType.IntType; defaultValue = 0 })
                                                ) { backStackEntry ->
                                                    LegalDocsScreen(
                                                        onBack = { navController.popBackStack() },
                                                        initialTab = backStackEntry.arguments?.getInt("initialTab") ?: 0,
                                                        isLiquidGlass = mainViewModel.isLiquidGlass
                                                    )
                                                }
                                                composable("legal_consent") {
                                                    LegalConsentScreen(
                                                        onConfirm = {
                                                            val currentUser = com.tervixa.wavemuzix.data.FirebaseGuard.safeCurrentUser()
                                                            val adminEmail = com.tervixa.wavemuzix.BuildConfig.GMAIL_SENDER_EMAIL
                                                            if (adminEmail.isNotBlank() && currentUser?.email.equals(adminEmail, ignoreCase = true)) {
                                                                navController.navigate("admin_portal") { popUpTo("legal_consent") { inclusive = true } }
                                                            } else {
                                                                navController.navigate("home") { popUpTo("legal_consent") { inclusive = true } }
                                                                scope.launch {
                                                                    if (com.tervixa.wavemuzix.data.FirebaseGuard.safeCurrentUser() != null) {
                                                                        FirebaseSyncManager.syncToFirebase(context.applicationContext)
                                                                    }
                                                                }
                                                            }
                                                        },
                                                        onViewTerms = { navController.navigate("legal_docs/1") },
                                                        onViewPrivacy = { navController.navigate("legal_docs/0") },
                                                        isLiquidGlass = mainViewModel.isLiquidGlass
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    AnimatedVisibility(
                                        visible = currentRoute != "player" &&
                                                currentRoute != "queue" &&
                                                currentRoute != "notifications" &&
                                                currentRoute != "login" &&
                                                currentRoute != "manage_account" &&
                                                currentRoute != "admin_portal" &&
                                                currentRoute != "notification_push",
                                        enter = fadeIn() + slideInHorizontally(),
                                        exit = fadeOut(),
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .navigationBarsPadding()
                                            .imePadding()
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            FloatingMiniLyricsPillOverlay(
                                                visible = SettingsManager.reactiveFloatingMiniLyrics && currentRoute != "player",
                                                onOpenPlayer = { navController.navigate("player") { launchSingleTop = true } },
                                                modifier = Modifier.padding(bottom = 6.dp)
                                            )
                                            BottomNavBar(
                                                navController = navController,
                                                isLiquidGlass = mainViewModel.isLiquidGlass,
                                                isScrolledToTop = isScrolledToTop,
                                                includeMiniPlayer = true,
                                                sharedTransitionScope = null,
                                                animatedVisibilityScope = this@AnimatedVisibility,
                                                onOpenNowPlaying = { navController.navigate("player") { launchSingleTop = true } }
                                            )
                                        }
                                    }

                                    AnimatePlayerAndQueueOverlays(
                                        currentRoute = currentRoute,
                                        context = context,
                                        backdrop = backdrop,
                                        mainViewModel = mainViewModel,
                                        navController = navController
                                    )

                                    WaveBottomSheetPortalHost(
                                        portalState = rootSheetPortal,
                                        defaultBackdrop = backdrop
                                    )

                                    DownloadNotificationOverlay(
                                        onClick = { navController.navigate("notifications") { launchSingleTop = true } }
                                    )

                                    if (mainViewModel.isUpdatingSettings) {
                                        UpdatingScreen()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        volumeControlStream = android.media.AudioManager.STREAM_MUSIC
        if (intent?.action == SongRecognitionTileService.ACTION_RECOGNIZE_SONG) { pendingRecognizeSong.value = true }
    }

    override fun onPause() {
        super.onPause()
        MusicPlayer.persistExactPlaybackPosition()
    }

    override fun onStop() {
        super.onStop()
        MusicPlayer.persistExactPlaybackPosition()
    }

    override fun onKeyDown(keyCode: Int, event: android.view.KeyEvent?): Boolean {
        if (keyCode == android.view.KeyEvent.KEYCODE_VOLUME_UP || keyCode == android.view.KeyEvent.KEYCODE_VOLUME_DOWN) {
            volumeControlStream = android.media.AudioManager.STREAM_MUSIC
        if (intent?.action == SongRecognitionTileService.ACTION_RECOGNIZE_SONG) { pendingRecognizeSong.value = true }
        }
        return super.onKeyDown(keyCode, event)
    }
}

@Composable
fun AnimatePlayerAndQueueOverlays(
    currentRoute: String?,
    context: android.content.Context,
    backdrop: com.kashif_e.backdrop.backdrops.LayerBackdrop,
    mainViewModel: MainViewModel,
    navController: androidx.navigation.NavHostController
) {
    Box(modifier = Modifier.fillMaxSize()) {
        val reduceMotion = SettingsManager.reactiveDisableHeavyAnimations
        AnimatedVisibility(
            visible = currentRoute == "player",
            enter = if (reduceMotion) EnterTransition.None else slideInVertically(
                initialOffsetY = { it },
                animationSpec = WaveMotion.OverlayEnterSpring
            ) + fadeIn(animationSpec = tween(220, easing = WaveMotion.EmphasizedDecel)) +
                scaleIn(initialScale = 0.97f, animationSpec = tween(260, easing = WaveMotion.EmphasizedDecel)),
            exit = if (reduceMotion) ExitTransition.None else slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(240, easing = WaveMotion.EmphasizedAccel)
            ) + fadeOut(animationSpec = tween(180, easing = WaveMotion.EmphasizedAccel))
        ) {
            ForceDarkContent(accentColor = MaterialTheme.colorScheme.primary) {
                PlayerScreen(
                onBack = { if (!navController.popBackStack()) navController.navigate("home") },
                onQueueClick = { navController.navigate("queue") },
                onSearchClick = {
                    navController.navigate("search") {
                        popUpTo("home") { saveState = false }
                        launchSingleTop = true
                        restoreState = false
                    }
                },
                onArtistClick = { artistId -> navController.navigate("artist/$artistId") },
                isLiquidGlass = mainViewModel.isLiquidGlass,
                isAmbientEnabled = false,
                backdrop = backdrop,
                sharedTransitionScope = null,
                animatedVisibilityScope = this
                )
            }
        }

        AnimatedVisibility(
            visible = currentRoute == "queue",
            enter = if (reduceMotion) EnterTransition.None else slideInVertically(
                initialOffsetY = { it },
                animationSpec = WaveMotion.OverlayEnterSpring
            ) + fadeIn(animationSpec = tween(220, easing = WaveMotion.EmphasizedDecel)) +
                scaleIn(initialScale = 0.97f, animationSpec = tween(260, easing = WaveMotion.EmphasizedDecel)),
            exit = if (reduceMotion) ExitTransition.None else slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(240, easing = WaveMotion.EmphasizedAccel)
            ) + fadeOut(animationSpec = tween(180, easing = WaveMotion.EmphasizedAccel))
        ) {
            ForceDarkContent(accentColor = MaterialTheme.colorScheme.primary) {
                QueueScreen(
                isLiquidGlass = mainViewModel.isLiquidGlass,
                onBack = { if (!navController.popBackStack()) navController.navigate("home") },
                onArtistClick = { artistId -> navController.navigate("artist/$artistId") },
                onPlaylistClick = { song ->
                    navController.navigate("player")
                    MusicPlayer.playSong(context, song, cookies = CookieManager(context).getCookies(), isFromFixedList = false)
                },
                backdrop = backdrop,
                sharedTransitionScope = null,
                animatedVisibilityScope = this
                )
            }
        }
    }
}
