package com.tervixa.wavemuzix.uiresource.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.lerp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.kashif_e.backdrop.backdrops.LayerBackdrop
import com.kashif_e.backdrop.drawBackdrop
import com.kashif_e.backdrop.effects.blur
import com.kashif_e.backdrop.effects.colorControls
import com.kashif_e.backdrop.effects.lens
import com.kashif_e.backdrop.effects.vibrancy
import com.kashif_e.backdrop.highlight.Highlight
import com.kashif_e.backdrop.shadow.InnerShadow
import com.kashif_e.backdrop.shadow.Shadow
import com.tervixa.wavemuzix.data.LocalPerformanceConfig
import com.tervixa.wavemuzix.data.MusicPlayer
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlin.math.roundToInt
import kotlin.math.sign

private val CapsuleShape = RoundedCornerShape(percent = 50)
private val TabWidth = 96.dp
internal val BarHeight = 64.dp
private val BlobHeight = 56.dp
private val BarInset = 6.dp
private val BarEdgePadding = 16.dp
private val SearchGap = 12.dp
private val SearchSize = 56.dp
internal val CollapsedBarSize = 48.dp
private val MiniPlayerBarHeight = 56.dp
private const val BAR_MORPH_MS = 300

private data class WaveNavTab(
    val route: String,
    val title: String,
    val icon: ImageVector,
)

private val CapsuleNavTabs = listOf(
    WaveNavTab(route = "home", title = "Home", icon = WaveIcons.Home),
    WaveNavTab(route = "library", title = "Library", icon = WaveIcons.Library),
    WaveNavTab(route = "analytics", title = "Analytics", icon = WaveIcons.Analytics),
)

private val SearchNavTab = WaveNavTab(
    route = "search",
    title = "Search",
    icon = WaveIcons.Search,
)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun BottomNavBar(
    navController: NavController,
    isLiquidGlass: Boolean,
    isScrolledToTop: Boolean = true,
    includeMiniPlayer: Boolean = false,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    onOpenNowPlaying: () -> Unit = {},
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"
    val performance = LocalPerformanceConfig.current
    val backdrop = LocalBackdrop.current
    val useLiquidGlass = isLiquidGlass && performance.isLiquidGlassEnabled && backdrop != null

    val navGraphicsLayer = rememberGraphicsLayer()
    val navLuminance = rememberGlassLuminance(navGraphicsLayer, enabled = useLiquidGlass)
    val searchFabInteraction = rememberGlassInteraction()
    val isDarkTheme = LocalIsDarkTheme.current

    fun safeNavigate(targetRoute: String) {
        if (targetRoute == "home") {
            if (currentRoute == "home") return
            val popped = navController.popBackStack("home", inclusive = false)
            if (!popped) {
                navController.navigate("home") {
                    popUpTo(navController.graph.findStartDestination().id) {
                        inclusive = false
                        saveState = false
                    }
                    launchSingleTop = true
                    restoreState = false
                }
            }
            return
        }

        if (currentRoute == targetRoute) return
        val poppedExisting = navController.popBackStack(targetRoute, inclusive = false)
        if (!poppedExisting) {
            navController.navigate(targetRoute) {
                popUpTo(navController.graph.findStartDestination().id) {
                    inclusive = false
                    saveState = false
                }
                launchSingleTop = true
                restoreState = false
            }
        }
    }

    val isInSearchDestination = currentRoute == "search"
    var isExpanded by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(isInSearchDestination) {
        isExpanded = !isInSearchDestination
    }

    LaunchedEffect(isScrolledToTop, isInSearchDestination) {
        if (!isInSearchDestination) {
            isExpanded = isScrolledToTop
        }
    }

    val isShowMiniPlayer = includeMiniPlayer && MusicPlayer.currentSong != null

    val effectiveTabRoute = when {
        currentRoute == "library" -> "library"
        currentRoute == "analytics" -> "analytics"
        currentRoute == "search" -> "search"
        else -> "home"
    }

    val activeTab = when (effectiveTabRoute) {
        "library" -> CapsuleNavTabs[1]
        "analytics" -> CapsuleNavTabs[2]
        "search" -> SearchNavTab
        else -> CapsuleNavTabs[0]
    }

    val collapsedCircle: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(enabled = !isExpanded) { isExpanded = true },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = activeTab.icon,
                contentDescription = activeTab.title,
                tint = if (useLiquidGlass) LocalContentColor.current else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
        }
    }

    val expandProgress by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = tween(durationMillis = BAR_MORPH_MS, easing = FastOutSlowInEasing),
        label = "barMorphProgress",
    )

    val miniPlayerVisibilityProgress by animateFloatAsState(
        targetValue = if (isShowMiniPlayer) 1f else 0f,
        animationSpec = tween(durationMillis = BAR_MORPH_MS, easing = FastOutSlowInEasing),
        label = "miniPlayerVisibility",
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
    ) {
        val capsuleBudget = maxWidth - BarEdgePadding * 2 - SearchGap - SearchSize
        val capsuleWidth = if (useLiquidGlass) {
            liquidGlassTabBarWidth(CapsuleNavTabs.size, capsuleBudget)
        } else {
            flatTabBarWidth(CapsuleNavTabs.size, capsuleBudget)
        }
        val miniPlayerPadding = if (useLiquidGlass) 12.dp else 16.dp
        val miniPlayerGap = if (useLiquidGlass) 12.dp else 8.dp

        val toolbarComposable: @Composable () -> Unit = {
            Layout(
                content = {
                    if (useLiquidGlass && backdrop != null) {
                        LiquidGlassTabBar(
                            tabs = CapsuleNavTabs,
                            selectedTab = CapsuleNavTabs.indexOfFirst { it.route == effectiveTabRoute },
                            backdrop = backdrop,
                            layer = navGraphicsLayer,
                            luminance = navLuminance,
                            availableWidth = capsuleBudget,
                            onTabSelected = { index -> safeNavigate(CapsuleNavTabs[index].route) },
                            collapsedContent = collapsedCircle,
                        )
                        Box(
                            modifier = Modifier
                                .size(SearchSize)
                                .drawInteractiveGlass(
                                    isDark = isDarkTheme,
                                    backdrop = backdrop,
                                    layer = null,
                                    luminance = { navLuminance.value },
                                    shape = CircleShape,
                                    interaction = searchFabInteraction,
                                    pressedScale = 1.12f,
                                )
                                .clip(CircleShape)
                                .clickable { safeNavigate("search") },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = WaveIcons.Search,
                                contentDescription = "Search",
                                tint = if (currentRoute == "search") {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    LocalContentColor.current
                                },
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    } else {
                        FlatTabBar(
                            tabs = CapsuleNavTabs,
                            selectedRoute = effectiveTabRoute,
                            availableWidth = capsuleBudget,
                            onTabSelected = { tab -> safeNavigate(tab.route) },
                            collapsedContent = collapsedCircle,
                        )
                        FlatSearchButton(
                            selected = currentRoute == "search",
                            onClick = { safeNavigate("search") },
                        )
                    }
                },
            ) { measurables, constraints ->
                val folded = CollapsedBarSize.roundToPx()
                val capsule = capsuleWidth.roundToPx()
                val gap = SearchGap.roundToPx()
                val search = SearchSize.roundToPx()
                val expanded = capsule + gap + search
                val width = if (constraints.hasFixedWidth) {
                    constraints.maxWidth
                } else {
                    expanded.coerceIn(constraints.minWidth, constraints.maxWidth)
                }
                val height = if (constraints.hasFixedHeight) {
                    constraints.maxHeight
                } else {
                    BarHeight.roundToPx().coerceIn(constraints.minHeight, constraints.maxHeight)
                }
                val progress = ((width - folded).toFloat() / (expanded - folded).coerceAtLeast(1)).coerceIn(0f, 1f)
                val bar = measurables[0].measure(Constraints.fixed(lerp(folded, capsule, progress), height))
                val fab = measurables[1].measure(Constraints.fixed(search, search))
                val fabAlpha = ((progress - 0.5f) / 0.5f).coerceIn(0f, 1f)
                layout(width, height) {
                    bar.placeRelativeWithLayer(0, 0) {
                        clip = false
                    }
                    if (fabAlpha > 0f) {
                        fab.placeRelativeWithLayer(bar.width + gap, (height - search) / 2) {
                            alpha = fabAlpha
                            scaleX = lerp(0.8f, 1f, fabAlpha)
                            scaleY = scaleX
                        }
                    }
                }
            }
        }

        if (!includeMiniPlayer) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                val density = LocalDensity.current
                val foldedPx = with(density) { CollapsedBarSize.roundToPx() }
                val expandedWidthPx = with(density) { (capsuleWidth + SearchGap + SearchSize).roundToPx() }
                val currentWidthDp = with(density) { lerp(foldedPx, expandedWidthPx, expandProgress).toDp() }
                val currentHeightDp = with(density) {
                    lerp(CollapsedBarSize.roundToPx(), BarHeight.roundToPx(), expandProgress).toDp()
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = BarEdgePadding),
                    contentAlignment = if (expandProgress < 0.99f) Alignment.CenterStart else Alignment.Center,
                ) {
                    Box(modifier = Modifier.size(currentWidthDp, currentHeightDp)) {
                        toolbarComposable()
                    }
                }
            }
        } else {
            Layout(
                content = {
                    toolbarComposable()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = miniPlayerPadding)
                            .height(MiniPlayerBarHeight),
                    ) {
                        MiniPlayerBar(
                            isLiquidGlass = isLiquidGlass,
                            isCompact = expandProgress < 0.5f,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            onClick = onOpenNowPlaying,
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { measurables, constraints ->
                val maxW = constraints.maxWidth
                val edgePadPx = BarEdgePadding.roundToPx()
                val foldedSizePx = CollapsedBarSize.roundToPx()
                val barHeightPx = BarHeight.roundToPx()
                val miniHeightPx = MiniPlayerBarHeight.roundToPx()
                val gapPx = miniPlayerGap.roundToPx()
                val padPx = miniPlayerPadding.roundToPx()

                val expandedToolbarW = (capsuleWidth + SearchGap + SearchSize).roundToPx()
                    .coerceAtMost(maxW - edgePadPx * 2)
                val toolbarW = lerp(foldedSizePx, expandedToolbarW, expandProgress)
                val toolbarH = lerp(foldedSizePx, barHeightPx, expandProgress)

                val toolbarPlaceable = measurables[0].measure(Constraints.fixed(toolbarW, toolbarH))

                val collapsedMiniStartX = edgePadPx + foldedSizePx + gapPx - padPx
                val collapsedMiniW = (maxW - collapsedMiniStartX).coerceAtLeast(0)
                val currentMiniW = lerp(collapsedMiniW, maxW, expandProgress)
                val miniPlaceable = measurables[1].measure(Constraints.fixed(currentMiniW, miniHeightPx))

                val expandedTotalH = if (miniPlayerVisibilityProgress > 0.01f) {
                    barHeightPx + lerp(0, miniHeightPx + gapPx, miniPlayerVisibilityProgress)
                } else {
                    barHeightPx
                }
                val collapsedTotalH = maxOf(
                    foldedSizePx,
                    if (miniPlayerVisibilityProgress > 0.01f) miniHeightPx else foldedSizePx,
                )
                val totalH = lerp(collapsedTotalH, expandedTotalH, expandProgress)

                val expandedToolbarX = (maxW - expandedToolbarW) / 2
                val toolbarX = lerp(edgePadPx, expandedToolbarX, expandProgress)
                val toolbarY = totalH - toolbarH

                val miniX = lerp(collapsedMiniStartX, 0, expandProgress)
                val collapsedMiniY = (totalH - miniHeightPx) / 2
                val expandedMiniY = toolbarY - gapPx - miniHeightPx
                val baseMiniY = lerp(collapsedMiniY, expandedMiniY, expandProgress)
                val hiddenDropOffset = ((1f - miniPlayerVisibilityProgress) * (miniHeightPx + gapPx)).roundToInt()
                val miniY = baseMiniY + hiddenDropOffset

                layout(maxW, totalH.coerceAtLeast(foldedSizePx)) {
                    if (miniPlayerVisibilityProgress > 0.01f) {
                        miniPlaceable.placeRelativeWithLayer(miniX, miniY) {
                            alpha = miniPlayerVisibilityProgress
                            val shrink = lerp(0.88f, 1f, miniPlayerVisibilityProgress)
                            scaleX = shrink
                            scaleY = shrink
                            transformOrigin = TransformOrigin(0.5f, 1f)
                            clip = false
                        }
                    }
                    toolbarPlaceable.placeRelativeWithLayer(toolbarX, toolbarY) {
                        clip = false
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassTabBar(
    tabs: List<WaveNavTab>,
    selectedTab: Int,
    backdrop: LayerBackdrop,
    layer: GraphicsLayer,
    luminance: State<Float>,
    modifier: Modifier = Modifier,
    availableWidth: Dp = Dp.Unspecified,
    onTabSelected: (Int) -> Unit,
    collapsedContent: (@Composable () -> Unit)? = null,
) {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val tabsCount = tabs.size
    val tabWidth = tabWidthFor(tabsCount, availableWidth)
    val fullWidth = tabWidth * tabsCount + BarInset * 2
    val tabWidthPx = with(density) { tabWidth.toPx() }
    val currentTabWidthPx by rememberUpdatedState(tabWidthPx)
    val isLtr = layoutDirection == LayoutDirection.Ltr
    val animationScope = rememberCoroutineScope()
    val barInteraction = rememberGlassInteraction()
    val isDark = LocalIsDarkTheme.current

    var currentIndex by remember { mutableIntStateOf(selectedTab.coerceAtLeast(0)) }
    val draggedFlag = remember { booleanArrayOf(false) }

    val dampedDrag = remember(animationScope, tabsCount) {
        DampedDragAnimation(
            animationScope = animationScope,
            initialValue = selectedTab.coerceAtLeast(0).toFloat(),
            valueRange = 0f..(tabsCount - 1).toFloat(),
            visibilityThreshold = 0.001f,
            initialScale = 1f,
            pressedScale = 76f / 56f,
            onDragStarted = { draggedFlag[0] = false },
            onDragStopped = {
                if (draggedFlag[0]) {
                    val target = targetValue.roundToInt().coerceIn(0, tabsCount - 1)
                    currentIndex = target
                    animateToValue(target.toFloat())
                }
            },
            onDrag = { _, dragAmount ->
                if (dragAmount.x != 0f) draggedFlag[0] = true
                updateValue(
                    (targetValue + dragAmount.x / currentTabWidthPx * if (isLtr) 1f else -1f)
                        .coerceIn(0f, (tabsCount - 1).toFloat()),
                )
            },
        )
    }

    LaunchedEffect(selectedTab) {
        if (selectedTab >= 0 && currentIndex != selectedTab) {
            currentIndex = selectedTab
        }
    }

    LaunchedEffect(dampedDrag) {
        snapshotFlow { currentIndex }
            .drop(1)
            .collectLatest { index ->
                dampedDrag.animateToValue(index.toFloat())
                if (draggedFlag[0]) onTabSelected(index)
            }
    }

    val indicatorVisibleAlpha by animateFloatAsState(
        targetValue = if (selectedTab >= 0 || draggedFlag[0]) 1f else 0f,
        animationSpec = tween(250),
        label = "blobVisibilityAlpha",
    )

    Box(
        modifier = modifier
            .height(BarHeight)
            .width(fullWidth),
        contentAlignment = Alignment.CenterStart,
    ) {

        Box(
            Modifier
                .matchParentSize()
                .drawInteractiveGlass(
                    isDark = isDark,
                    backdrop = backdrop,
                    layer = layer,
                    luminance = { luminance.value },
                    shape = CapsuleShape,
                    interaction = barInteraction,
                    pressedScale = 1.12f,
                ),
        )

        Box(Modifier.matchParentSize().unfoldingTabs(fullWidth, CapsuleShape)) {
            Box(
                Modifier
                    .wrapContentSize(Alignment.CenterStart, unbounded = true)
                    .size(fullWidth, BarHeight),
                contentAlignment = Alignment.CenterStart,
            ) {

                Box(
                    Modifier
                        .graphicsLayer {
                            alpha = indicatorVisibleAlpha
                            translationX =
                                (if (isLtr) dampedDrag.value else (tabsCount - 1) - dampedDrag.value) * tabWidthPx +
                                    BarInset.toPx()
                        }
                        .drawBackdrop(
                            backdrop = backdrop,
                            shape = { CapsuleShape },
                            effects = {
                                val l = (luminance.value * 2f - 1f).let { sign(it) * it * it }
                                val progress = dampedDrag.pressProgress
                                vibrancy()
                                colorControls(
                                    brightness = 0.05f,
                                    contrast = 1f,
                                    saturation = 1.5f,
                                )
                                blur(
                                    radius = (
                                        (if (l > 0f) lerp(8f.dp.toPx(), 16f.dp.toPx(), l) else lerp(8f.dp.toPx(), 2f.dp.toPx(), -l)) +
                                            20f.dp.toPx()
                                    ) * LiquidGlassLook.blurFactor,
                                )
                                lens(
                                    refractionHeight = 10f.dp.toPx() * progress,
                                    refractionAmount = 14f.dp.toPx() * progress,
                                    depthEffect = false,
                                    chromaticAberration = true,
                                )
                            },
                            highlight = { Highlight.Default.copy(alpha = 0.6f) },
                            shadow = { Shadow(radius = 4f.dp, alpha = 0.4f) },
                            innerShadow = {
                                val progress = dampedDrag.pressProgress
                                InnerShadow(radius = 8f.dp * progress, alpha = progress)
                            },
                            layerBlock = {
                                scaleX = dampedDrag.scaleX
                                scaleY = dampedDrag.scaleY
                                val velocity = dampedDrag.velocity / 10f
                                scaleX /= 1f - (velocity * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                                scaleY *= 1f - (velocity * 0.25f).fastCoerceIn(-0.2f, 0.2f)
                            },
                            onDrawSurface = {
                                val lumNorm = ((luminance.value - 0.3f) / 0.5f).coerceIn(0f, 1f)
                                val darken = if (isDark) {
                                    lerp(0.22f, 0.55f, lumNorm)
                                } else {
                                    lerp(0.06f, 0.14f, lumNorm)
                                }
                                drawGlassVeil(isDark, darken, Color.Black)
                            },
                        )
                        .width(tabWidth)
                        .height(BlobHeight),
                )

                Row(
                    Modifier
                        .matchParentSize()
                        .padding(horizontal = BarInset)
                        .then(dampedDrag.modifier),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.forEachIndexed { position, tab ->
                        LiquidGlassTab(
                            tab = tab,
                            selected = selectedTab == position,
                            width = tabWidth,
                        ) {
                            draggedFlag[0] = false
                            currentIndex = position
                            onTabSelected(position)
                        }
                    }
                }
            }
        }

        if (collapsedContent != null) {
            Box(Modifier.matchParentSize().foldedCircle(fullWidth), contentAlignment = Alignment.Center) {
                collapsedContent()
            }
        }
    }
}

private fun tabWidthFor(
    tabsCount: Int,
    availableWidth: Dp,
): Dp =
    if (availableWidth.isSpecified && availableWidth > 0.dp) {
        ((availableWidth - BarInset * 2) / tabsCount).coerceAtMost(TabWidth)
    } else {
        TabWidth
    }

internal fun liquidGlassTabBarWidth(
    tabsCount: Int,
    availableWidth: Dp,
): Dp = tabWidthFor(tabsCount, availableWidth) * tabsCount + BarInset * 2

@Composable
private fun LiquidGlassTab(
    tab: WaveNavTab,
    selected: Boolean,
    width: Dp,
    onClick: () -> Unit,
) {
    val color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
    Column(
        Modifier
            .width(width)
            .fillMaxHeight()
            .clip(CapsuleShape)
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ),
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CompositionLocalProvider(LocalContentColor provides color) {
            Icon(
                imageVector = tab.icon,
                contentDescription = tab.title,
                tint = color,
                modifier = Modifier.size(24.dp),
            )
            Text(
                text = tab.title,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                ),
                color = color,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun FlatTabBar(
    tabs: List<WaveNavTab>,
    selectedRoute: String,
    availableWidth: Dp,
    onTabSelected: (WaveNavTab) -> Unit,
    modifier: Modifier = Modifier,
    collapsedContent: (@Composable () -> Unit)? = null,
) {
    val capsuleColor = MaterialTheme.colorScheme.surfaceContainer
    val indicatorColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val tabWidth = flatTabWidth(tabs.size, availableWidth)
    val fullWidth = tabWidth * tabs.size + BarInset * 2
    val selectedPosition = tabs.indexOfFirst { it.route == selectedRoute }
    var visualTabIndex by remember { mutableIntStateOf(selectedPosition.coerceAtLeast(0)) }
    LaunchedEffect(selectedPosition) {
        if (selectedPosition >= 0) visualTabIndex = selectedPosition
    }
    var dragPosition by remember { mutableStateOf<Float?>(null) }
    val indicatorOffset by animateDpAsState(
        targetValue = tabWidth * (dragPosition ?: visualTabIndex.toFloat()),
        animationSpec = if (dragPosition != null) snap() else spring(visibilityThreshold = Dp.VisibilityThreshold),
        label = "flatBarIndicator",
    )
    val activePosition = dragPosition?.roundToInt() ?: visualTabIndex
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr

    val flatBarShape = RoundedCornerShape(BarHeight / 2)
    Box(
        modifier = modifier
            .height(BarHeight)
            .width(fullWidth)
            .clip(flatBarShape)
            .background(capsuleColor),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.matchParentSize().unfoldingTabs(fullWidth, clipShape = null)) {
            Box(
                modifier = Modifier
                    .wrapContentSize(Alignment.CenterStart, unbounded = true)
                    .size(fullWidth, BarHeight)
                    .padding(horizontal = BarInset)
                    .pointerInput(tabs, tabWidth, isLtr) {
                        fun positionAt(x: Float): Float {
                            val fromStart = if (isLtr) x else size.width - x
                            return (fromStart / tabWidth.toPx() - 0.5f).coerceIn(0f, tabs.lastIndex.toFloat())
                        }
                        detectHorizontalDragGestures(
                            onDragStart = { dragPosition = positionAt(it.x) },
                            onDragEnd = {
                                val target = dragPosition?.roundToInt()?.let(tabs::get)
                                dragPosition = null
                                if (target != null) {
                                    visualTabIndex = tabs.indexOf(target).coerceAtLeast(0)
                                    onTabSelected(target)
                                }
                            },
                            onDragCancel = { dragPosition = null },
                        ) { change, _ ->
                            change.consume()
                            dragPosition = positionAt(change.position.x)
                        }
                    },
                contentAlignment = Alignment.CenterStart,
            ) {
                if (selectedPosition >= 0 || dragPosition != null) {
                    Box(
                        modifier = Modifier
                            .offset(x = indicatorOffset)
                            .width(tabWidth)
                            .height(BlobHeight)
                            .clip(RoundedCornerShape(BlobHeight / 2))
                            .background(indicatorColor),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.forEachIndexed { position, tab ->
                        val selected = activePosition == position && (selectedPosition >= 0 || dragPosition != null)
                        val color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Column(
                            modifier = Modifier
                                .width(tabWidth)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(BlobHeight / 2))
                                .clickable {
                                    visualTabIndex = position
                                    onTabSelected(tab)
                                },
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                tint = color,
                                modifier = Modifier.size(24.dp),
                            )
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Normal,
                                ),
                                color = color,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        if (collapsedContent != null) {
            Box(Modifier.matchParentSize().foldedCircle(fullWidth), contentAlignment = Alignment.Center) {
                collapsedContent()
            }
        }
    }
}

@Composable
private fun FlatSearchButton(
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.surfaceContainerHighest
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val tint = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(
        modifier = Modifier
            .size(SearchSize)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = WaveIcons.Search,
            contentDescription = "Search",
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
    }
}

private fun flatTabWidth(
    tabsCount: Int,
    availableWidth: Dp,
): Dp =
    if (availableWidth.isSpecified && availableWidth > 0.dp) {
        ((availableWidth - BarInset * 2) / tabsCount).coerceAtMost(TabWidth)
    } else {
        TabWidth
    }

internal fun flatTabBarWidth(
    tabsCount: Int,
    availableWidth: Dp,
): Dp = flatTabWidth(tabsCount, availableWidth) * tabsCount + BarInset * 2

internal fun Modifier.unfoldingTabs(
    fullWidth: Dp,
    clipShape: Shape?,
): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val folded = CollapsedBarSize.roundToPx()
    val expanded = fullWidth.roundToPx()
    val progress = ((constraints.maxWidth - folded).toFloat() / (expanded - folded).coerceAtLeast(1)).coerceIn(0f, 1f)
    val tabsAlpha = ((progress - 0.3f) / 0.7f).coerceIn(0f, 1f)
    layout(placeable.width, placeable.height) {
        if (tabsAlpha > 0f) {
            placeable.placeRelativeWithLayer(0, 0) {
                alpha = tabsAlpha
                if (clipShape != null && progress < 1f) {
                    clip = true
                    shape = clipShape
                }
            }
        }
    }
}

internal fun Modifier.foldedCircle(
    fullWidth: Dp,
): Modifier = layout { measurable, constraints ->
    val folded = CollapsedBarSize.roundToPx()
    val expanded = fullWidth.roundToPx()
    val progress = ((constraints.maxWidth - folded).toFloat() / (expanded - folded).coerceAtLeast(1)).coerceIn(0f, 1f)
    val circleAlpha = (1f - progress / 0.4f).coerceIn(0f, 1f)
    val placeable = measurable.measure(Constraints.fixed(folded, folded))
    layout(constraints.maxWidth, constraints.maxHeight) {
        if (circleAlpha > 0f) {
            placeable.placeRelativeWithLayer(0, (constraints.maxHeight - folded) / 2) {
                alpha = circleAlpha
            }
        }
    }
}
