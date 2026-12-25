package com.tervixa.wavemuzix.uiresource.screens.library

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.tervixa.wavemuzix.data.SettingsManager
import com.tervixa.wavemuzix.model.Song as SongModel
import com.tervixa.wavemuzix.uiresource.components.LocalIsDarkTheme
import com.tervixa.wavemuzix.uiresource.components.SwipeableSongRow
import com.tervixa.wavemuzix.uiresource.components.WaveArtworkImage
import com.tervixa.wavemuzix.uiresource.components.WaveUserAvatar
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

enum class LibraryFeedTab(val label: String) {
    RECENT("Recent"),
    SAVED("Saved"),
    VIDEOS("Videos")
}

enum class LibrarySortMode(val label: String) {
    RECENT("Recent"),
    TITLE_AZ("Title A–Z"),
    ARTIST_AZ("Artist A–Z")
}

object WaveLibraryTokens {
    val HeroRadius: Dp = 12.dp
    val TileRadius: Dp = 10.dp
    val ControlRadius: Dp = 8.dp
    val IndicatorRadius: Dp = 6.dp
    val ThumbRadius: Dp = 6.dp
    val MiniThumbRadius: Dp = 5.dp
    val BorderWidth: Dp = 0.75.dp
    val ExpandedHeaderHeight: Dp = 56.dp
    val CollapsedHeaderHeight: Dp = 48.dp
    val FloatingChromeClearance: Dp = 164.dp

    @Composable
    fun canvasColor(): Color = if (LocalIsDarkTheme.current) Color(0xFF09090B) else Color(0xFFFAFAFC)

    @Composable
    fun tileSurface(): Color = if (LocalIsDarkTheme.current) Color(0xFF121215) else Color(0xFFFFFFFF)

    @Composable
    fun tilePressed(): Color = if (LocalIsDarkTheme.current) Color(0xFF1A1A1F) else Color(0xFFF1F1F5)

    @Composable
    fun elevatedSurface(): Color = if (LocalIsDarkTheme.current) Color(0xFF1C1C21) else Color(0xFFF0F0F5)

    @Composable
    fun hairlineSubtle(empty: Boolean = false): Color = if (LocalIsDarkTheme.current) {
        Color.White.copy(alpha = if (empty) 0.05f else 0.08f)
    } else {
        Color.Black.copy(alpha = if (empty) 0.05f else 0.08f)
    }

    @Composable
    fun hairlineActive(): Color = if (LocalIsDarkTheme.current) {
        Color.White.copy(alpha = 0.14f)
    } else {
        Color.Black.copy(alpha = 0.14f)
    }

    @Composable
    fun textPrimary(): Color = if (LocalIsDarkTheme.current) Color(0xFFF4F4F5) else Color(0xFF141418)

    @Composable
    fun textSecondary(): Color = if (LocalIsDarkTheme.current) Color(0xFFA1A1AA) else Color(0xFF52525B)

    @Composable
    fun textTertiary(): Color = if (LocalIsDarkTheme.current) Color(0xFF63636B) else Color(0xFF8E8E98)
}

@Composable
fun Modifier.waveSpringPress(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.97f
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val disableAnim = SettingsManager.reactiveDisableHeavyAnimations
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !disableAnim) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = if (isPressed) Spring.DampingRatioNoBouncy else Spring.DampingRatioLowBouncy,
            stiffness = if (isPressed) Spring.StiffnessHigh else Spring.StiffnessMedium
        ),
        label = "wave_lib_press_scale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun Modifier.waveTopEdgeHighlight(isDark: Boolean): Modifier = this.drawWithContent {
    drawContent()
    if (isDark) {
        drawLine(
            color = Color.White.copy(alpha = 0.08f),
            start = Offset(12.dp.toPx(), 0.5.dp.toPx()),
            end = Offset(size.width - 12.dp.toPx(), 0.5.dp.toPx()),
            strokeWidth = 0.75.dp.toPx()
        )
    }
}

@Composable
fun WaveLibraryCollapsingHeader(
    listState: LazyListState,
    userName: String?,
    userAvatarUrl: String?,
    isLoggedIn: Boolean,
    isFilterVisible: Boolean,
    isSyncing: Boolean,
    onToggleFilter: () -> Unit,
    onSyncClick: () -> Unit,
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val density = LocalDensity.current
    val collapseRangePx = with(density) { 44.dp.toPx() }

    val collapseFraction by remember(listState, collapseRangePx) {
        derivedStateOf {
            when {
                listState.firstVisibleItemIndex > 0 -> 1f
                else -> (listState.firstVisibleItemScrollOffset / collapseRangePx).coerceIn(0f, 1f)
            }
        }
    }

    val headerHeight = lerp(
        WaveLibraryTokens.ExpandedHeaderHeight,
        WaveLibraryTokens.CollapsedHeaderHeight,
        collapseFraction
    )
    val titleScale = 1f - (0.20f * collapseFraction)
    val backdropAlpha = if (isDark) 0.90f * collapseFraction else 0.94f * collapseFraction
    val dividerAlpha = ((collapseFraction - 0.35f) / 0.65f).coerceIn(0f, 1f)
    val canvas = WaveLibraryTokens.canvasColor()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(canvas.copy(alpha = backdropAlpha.coerceAtLeast(0.01f)))
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = titleScale
                        scaleY = titleScale
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    },
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Library",
                    color = WaveLibraryTokens.textPrimary(),
                    fontSize = 25.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.5).sp,
                    maxLines = 1
                )
                if (!userName.isNullOrBlank() && collapseFraction < 0.45f) {
                    Text(
                        text = userName,
                        color = WaveLibraryTokens.textTertiary(),
                        fontSize = 11.5.sp,
                        lineHeight = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.graphicsLayer {
                            alpha = (1f - collapseFraction * 2.2f).coerceIn(0f, 1f)
                        }
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WaveHeaderIconButton(
                    icon = if (isFilterVisible) Icons.Rounded.Close else Icons.Rounded.FilterList,
                    contentDescription = "Filter library",
                    isActive = isFilterVisible,
                    onClick = onToggleFilter
                )
                if (isLoggedIn) {
                    WaveHeaderIconButton(
                        icon = Icons.Rounded.Sync,
                        contentDescription = "Sync library",
                        isActive = isSyncing,
                        onClick = onSyncClick
                    )
                }
                WaveHeaderIconButton(
                    icon = Icons.Rounded.Search,
                    contentDescription = "Global search",
                    isActive = false,
                    onClick = onSearchClick
                )
                WaveHeaderAccountButton(
                    isLoggedIn = isLoggedIn,
                    userName = userName,
                    userAvatarUrl = userAvatarUrl,
                    onClick = onProfileClick
                )
            }
        }

        HorizontalDivider(
            thickness = 0.75.dp,
            color = WaveLibraryTokens.hairlineActive().copy(alpha = WaveLibraryTokens.hairlineActive().alpha * dividerAlpha)
        )
    }
}

@Composable
private fun WaveHeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val primary = MaterialTheme.colorScheme.primary
    val bg by animateColorAsState(
        targetValue = if (isActive) primary.copy(alpha = 0.14f) else WaveLibraryTokens.tileSurface(),
        animationSpec = tween(160),
        label = "header_btn_bg"
    )
    val border by animateColorAsState(
        targetValue = if (isActive) primary.copy(alpha = 0.36f) else WaveLibraryTokens.hairlineSubtle(),
        animationSpec = tween(160),
        label = "header_btn_border"
    )
    val tint by animateColorAsState(
        targetValue = if (isActive) primary else WaveLibraryTokens.textPrimary(),
        animationSpec = tween(160),
        label = "header_btn_tint"
    )

    Box(
        modifier = Modifier
            .size(36.dp)
            .waveSpringPress(interactionSource, 0.93f)
            .clip(RoundedCornerShape(WaveLibraryTokens.ControlRadius))
            .background(bg)
            .border(WaveLibraryTokens.BorderWidth, border, RoundedCornerShape(WaveLibraryTokens.ControlRadius))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun WaveHeaderAccountButton(
    isLoggedIn: Boolean,
    userName: String?,
    userAvatarUrl: String?,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(WaveLibraryTokens.ControlRadius)
    Box(
        modifier = Modifier
            .size(36.dp)
            .waveSpringPress(interactionSource, 0.93f)
            .clip(shape)
            .background(WaveLibraryTokens.tileSurface())
            .border(WaveLibraryTokens.BorderWidth, WaveLibraryTokens.hairlineSubtle(), shape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isLoggedIn) {
            WaveUserAvatar(
                url = userAvatarUrl,
                name = userName,
                modifier = Modifier.size(24.dp).clip(CircleShape)
            )
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Login,
                contentDescription = "Sign in",
                tint = WaveLibraryTokens.textPrimary(),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun WaveLibraryInlineFilterBar(
    visible: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(
            animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
        ) + fadeIn(tween(150)),
        exit = shrinkVertically(
            animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMedium)
        ) + fadeOut(tween(120)),
        modifier = modifier
    ) {
        val shape = RoundedCornerShape(WaveLibraryTokens.ControlRadius)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .height(40.dp)
                .clip(shape)
                .background(WaveLibraryTokens.tileSurface())
                .border(WaveLibraryTokens.BorderWidth, WaveLibraryTokens.hairlineActive(), shape)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = WaveLibraryTokens.textTertiary(),
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Filter tracks, artists, videos...",
                        color = WaveLibraryTokens.textTertiary(),
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    textStyle = TextStyle(
                        color = WaveLibraryTokens.textPrimary(),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onQueryChange("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear filter",
                        tint = WaveLibraryTokens.textSecondary(),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WaveLibraryUtilityRail(
    onReplayMixClick: () -> Unit,
    onRadioBuilderClick: () -> Unit,
    onImportUrlClick: () -> Unit,
    onNewPlaylistClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item(key = "util_replay") {
            WaveUtilityButton(
                label = "Replay Mix",
                icon = Icons.Rounded.AutoAwesome,
                emphasized = true,
                onClick = onReplayMixClick
            )
        }
        item(key = "util_radio") {
            WaveUtilityButton(
                label = "Radio Builder",
                icon = Icons.Rounded.Radio,
                emphasized = false,
                onClick = onRadioBuilderClick
            )
        }
        item(key = "util_import") {
            WaveUtilityButton(
                label = "Import URL",
                icon = Icons.Rounded.Link,
                emphasized = false,
                onClick = onImportUrlClick
            )
        }
        item(key = "util_new_playlist") {
            WaveUtilityButton(
                label = "New Playlist",
                icon = Icons.Rounded.Add,
                emphasized = false,
                onClick = onNewPlaylistClick
            )
        }
    }
}

@Composable
private fun WaveUtilityButton(
    label: String,
    icon: ImageVector,
    emphasized: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val primary = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(WaveLibraryTokens.ControlRadius)
    val bgColor = if (emphasized) primary.copy(alpha = 0.13f) else WaveLibraryTokens.tileSurface()
    val borderColor = if (emphasized) primary.copy(alpha = 0.34f) else WaveLibraryTokens.hairlineSubtle()
    val iconTint = if (emphasized) primary else WaveLibraryTokens.textSecondary()
    val labelColor = if (emphasized) WaveLibraryTokens.textPrimary() else WaveLibraryTokens.textSecondary()

    Row(
        modifier = Modifier
            .height(36.dp)
            .waveSpringPress(interactionSource, 0.96f)
            .clip(shape)
            .background(bgColor)
            .border(WaveLibraryTokens.BorderWidth, borderColor, shape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            color = labelColor,
            fontSize = 13.sp,
            fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Medium,
            letterSpacing = (-0.1).sp,
            maxLines = 1
        )
    }
}

@Composable
fun WaveLibraryHeroFavoritesCard(
    thumbs: List<String>,
    trackCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val interactionSource = remember { MutableInteractionSource() }
    val primary = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(WaveLibraryTokens.HeroRadius)
    val heroBrush = remember(isDark, primary) {
        if (isDark) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF1A1418),
                    Color(0xFF121215)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    primary.copy(alpha = 0.08f),
                    Color(0xFFFFFFFF)
                )
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(94.dp)
            .waveSpringPress(interactionSource, 0.975f)
            .clip(shape)
            .background(heroBrush)
            .waveTopEdgeHighlight(isDark)
            .border(
                WaveLibraryTokens.BorderWidth,
                if (trackCount > 0) WaveLibraryTokens.hairlineActive() else WaveLibraryTokens.hairlineSubtle(true),
                shape
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "COLLECTION",
                        color = WaveLibraryTokens.textTertiary(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.9.sp
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Favorites",
                        color = WaveLibraryTokens.textPrimary(),
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.25).sp,
                        maxLines = 1
                    )
                    Text(
                        text = if (trackCount == 1) "1 liked track" else "$trackCount liked tracks",
                        color = if (trackCount > 0) WaveLibraryTokens.textSecondary() else WaveLibraryTokens.textTertiary(),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1
                    )
                }
            }

            if (thumbs.isNotEmpty()) {
                WaveArchitecturalArtworkStrip(
                    thumbs = thumbs.take(3),
                    tileSize = 52.dp,
                    overlap = 18.dp,
                    cornerRadius = WaveLibraryTokens.ThumbRadius,
                    isCircular = false
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Tap ♥ to save",
                        color = WaveLibraryTokens.textTertiary(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = WaveLibraryTokens.textTertiary(),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WaveLibraryCollectionGrid(
    followedThumbs: List<String>,
    followedCount: Int,
    mostPlayedThumbs: List<String>,
    mostPlayedCount: Int,
    downloadedThumbs: List<String>,
    downloadedCount: Int,
    playlistCount: Int,
    onSelectCategory: (String) -> Unit,
    onQuickCreatePlaylist: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WaveArchitecturalCollectionTile(
                title = "Followed",
                countLabel = if (followedCount == 1) "1 artist" else "$followedCount artists",
                isEmpty = followedCount == 0,
                icon = Icons.Rounded.Person,
                iconTint = WaveLibraryTokens.textSecondary(),
                thumbs = followedThumbs,
                isCircularThumbs = true,
                onClick = { onSelectCategory("Followed") },
                modifier = Modifier.weight(1f)
            )
            WaveArchitecturalCollectionTile(
                title = "Most Played",
                countLabel = if (mostPlayedCount == 1) "1 track" else "$mostPlayedCount tracks",
                isEmpty = mostPlayedCount == 0,
                icon = Icons.AutoMirrored.Rounded.TrendingUp,
                iconTint = Color(0xFF818CF8),
                thumbs = mostPlayedThumbs,
                isCircularThumbs = false,
                onClick = { onSelectCategory("Most Played") },
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WaveArchitecturalCollectionTile(
                title = "Downloaded",
                countLabel = if (downloadedCount == 0) "0 offline" else if (downloadedCount == 1) "1 offline" else "$downloadedCount offline",
                isEmpty = downloadedCount == 0,
                icon = Icons.Rounded.DownloadDone,
                iconTint = Color(0xFF34D399),
                thumbs = downloadedThumbs,
                isCircularThumbs = false,
                onClick = { onSelectCategory("Downloaded") },
                modifier = Modifier.weight(1f)
            )
            WaveArchitecturalCollectionTile(
                title = "Playlists",
                countLabel = if (playlistCount == 1) "1 playlist" else "$playlistCount playlists",
                isEmpty = playlistCount == 0,
                icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                iconTint = WaveLibraryTokens.textSecondary(),
                thumbs = emptyList(),
                isCircularThumbs = false,
                trailingEmptyIcon = Icons.Rounded.Add,
                onTrailingEmptyClick = onQuickCreatePlaylist,
                onClick = { onSelectCategory("Playlists") },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun WaveArchitecturalCollectionTile(
    title: String,
    countLabel: String,
    isEmpty: Boolean,
    icon: ImageVector,
    iconTint: Color,
    thumbs: List<String>,
    isCircularThumbs: Boolean,
    trailingEmptyIcon: ImageVector? = null,
    onTrailingEmptyClick: (() -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(WaveLibraryTokens.TileRadius)

    Box(
        modifier = modifier
            .height(86.dp)
            .waveSpringPress(interactionSource, 0.965f)
            .clip(shape)
            .background(WaveLibraryTokens.tileSurface())
            .waveTopEdgeHighlight(isDark)
            .border(
                WaveLibraryTokens.BorderWidth,
                WaveLibraryTokens.hairlineSubtle(empty = isEmpty),
                shape
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isEmpty) WaveLibraryTokens.textTertiary() else iconTint,
                    modifier = Modifier.size(18.dp)
                )

                if (thumbs.isNotEmpty()) {
                    WaveArchitecturalArtworkStrip(
                        thumbs = thumbs.take(2),
                        tileSize = 30.dp,
                        overlap = 10.dp,
                        cornerRadius = WaveLibraryTokens.MiniThumbRadius,
                        isCircular = isCircularThumbs
                    )
                } else if (trailingEmptyIcon != null && onTrailingEmptyClick != null) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(WaveLibraryTokens.elevatedSurface())
                            .clickable(onClick = onTrailingEmptyClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = trailingEmptyIcon,
                            contentDescription = "Create $title",
                            tint = WaveLibraryTokens.textSecondary(),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = WaveLibraryTokens.textTertiary().copy(alpha = 0.55f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title,
                    color = WaveLibraryTokens.textPrimary(),
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.1).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = countLabel,
                    color = if (isEmpty) WaveLibraryTokens.textTertiary() else WaveLibraryTokens.textSecondary(),
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun WaveArchitecturalArtworkStrip(
    thumbs: List<String>,
    tileSize: Dp,
    overlap: Dp,
    cornerRadius: Dp,
    isCircular: Boolean
) {
    val count = thumbs.size
    if (count == 0) return
    val step = tileSize - overlap
    val totalWidth = tileSize + step * (count - 1)
    val ringColor = WaveLibraryTokens.tileSurface()
    val clipShape = if (isCircular) CircleShape else RoundedCornerShape(cornerRadius)

    Box(
        modifier = Modifier
            .width(totalWidth)
            .height(tileSize),
        contentAlignment = Alignment.CenterStart
    ) {
        thumbs.forEachIndexed { index, url ->
            val depthIndex = count - 1 - index
            val scale = (1f - depthIndex * 0.06f).coerceAtLeast(0.84f)
            val xOffset = step * index
            Box(
                modifier = Modifier
                    .offset(x = xOffset)
                    .size(tileSize)
                    .zIndex((index + 1).toFloat())
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(clipShape)
                    .background(ringColor)
                    .border(1.dp, ringColor, clipShape)
            ) {
                WaveArtworkImage(
                    url = url,
                    contentDescription = null,
                    shape = clipShape,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun WaveLibrarySegmentedHeader(
    selectedTab: LibraryFeedTab,
    onSelectTab: (LibraryFeedTab) -> Unit,
    sectionTitle: String,
    itemCount: Int,
    sortMode: LibrarySortMode,
    onSortChange: (LibrarySortMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val tabs = LibraryFeedTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
    var sortMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(WaveLibraryTokens.canvasColor())
            .padding(horizontal = 16.dp)
            .padding(top = 14.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val trackShape = RoundedCornerShape(WaveLibraryTokens.ControlRadius)
        val indicatorShape = RoundedCornerShape(WaveLibraryTokens.IndicatorRadius)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .clip(trackShape)
                .background(WaveLibraryTokens.tileSurface())
                .border(WaveLibraryTokens.BorderWidth, WaveLibraryTokens.hairlineSubtle(), trackShape)
                .padding(2.dp)
        ) {
            val segmentWidth = maxWidth / tabs.size
            val indicatorOffset by animateDpAsState(
                targetValue = segmentWidth * selectedIndex,
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "segment_indicator_x"
            )
            val density = LocalDensity.current

            Box(
                modifier = Modifier
                    .offset { IntOffset(with(density) { indicatorOffset.toPx() }.roundToInt(), 0) }
                    .width(segmentWidth)
                    .fillMaxHeight()
                    .clip(indicatorShape)
                    .background(WaveLibraryTokens.elevatedSurface())
                    .border(WaveLibraryTokens.BorderWidth, WaveLibraryTokens.hairlineActive(), indicatorShape)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) WaveLibraryTokens.textPrimary() else WaveLibraryTokens.textSecondary(),
                        animationSpec = tween(150),
                        label = "segment_text_color"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(indicatorShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (!isSelected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTab(tab)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            color = textColor,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = sectionTitle,
                    color = WaveLibraryTokens.textPrimary(),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.15).sp
                )
                Text(
                    text = "$itemCount",
                    color = WaveLibraryTokens.textTertiary(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }

            Box {
                val sortShape = RoundedCornerShape(6.dp)
                Row(
                    modifier = Modifier
                        .clip(sortShape)
                        .clickable { sortMenuExpanded = true }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                        contentDescription = "Sort",
                        tint = WaveLibraryTokens.textSecondary(),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = sortMode.label,
                        color = WaveLibraryTokens.textSecondary(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = { sortMenuExpanded = false },
                    containerColor = WaveLibraryTokens.elevatedSurface(),
                    shape = RoundedCornerShape(WaveLibraryTokens.TileRadius)
                ) {
                    LibrarySortMode.entries.forEach { mode ->
                        val active = mode == sortMode
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = mode.label,
                                    color = if (active) MaterialTheme.colorScheme.primary else WaveLibraryTokens.textPrimary(),
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = 13.5.sp
                                )
                            },
                            onClick = {
                                sortMenuExpanded = false
                                onSortChange(mode)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WaveLibraryTrackRow(
    song: SongModel,
    index: Int,
    isPlaying: Boolean,
    isFavorite: Boolean,
    isDownloaded: Boolean,
    showDivider: Boolean,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    onSwipeAction: (String, SongModel) -> Unit,
    modifier: Modifier = Modifier
) {
    val disableAnim = SettingsManager.reactiveDisableHeavyAnimations
    val entrance = remember(song.videoId) { Animatable(if (disableAnim) 1f else 0f) }
    LaunchedEffect(song.videoId, disableAnim) {
        if (!disableAnim && entrance.value < 1f) {
            delay((index.coerceAtMost(7)) * 28L)
            entrance.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val scrollLong = SettingsManager.reactiveScrollLongText
    val primary = MaterialTheme.colorScheme.primary
    val thumbShape = RoundedCornerShape(WaveLibraryTokens.ThumbRadius)

    SwipeableSongRow(
        song = song,
        isFavorite = isFavorite,
        isDownloaded = isDownloaded,
        onActionTriggered = onSwipeAction,
        modifier = modifier.graphicsLayer {
            val p = entrance.value
            alpha = p.coerceIn(0f, 1f)
            translationY = (1f - p) * 14.dp.toPx()
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(WaveLibraryTokens.canvasColor())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .waveSpringPress(interactionSource, 0.985f)
                    .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
                    .padding(start = 16.dp, end = 6.dp),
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
                    WaveArtworkImage(
                        url = song.thumbnailUrl,
                        videoId = song.videoId,
                        isVideo = song.isVideo,
                        contentDescription = song.title,
                        shape = thumbShape,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (isPlaying) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF09090B).copy(alpha = 0.52f)),
                            contentAlignment = Alignment.Center
                        ) {
                            WaveMiniEqualizerBars(color = primary)
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = song.title,
                        color = if (isPlaying) primary else WaveLibraryTokens.textPrimary(),
                        fontSize = 14.5.sp,
                        lineHeight = 19.sp,
                        fontWeight = if (isPlaying) FontWeight.SemiBold else FontWeight.Medium,
                        letterSpacing = (-0.1).sp,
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isDownloaded) {
                            Icon(
                                imageVector = Icons.Rounded.DownloadDone,
                                contentDescription = "Downloaded",
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = song.artist,
                            color = WaveLibraryTokens.textSecondary(),
                            fontSize = 12.5.sp,
                            lineHeight = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(WaveLibraryTokens.ControlRadius))
                        .clickable(onClick = onMoreClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Track options",
                        tint = WaveLibraryTokens.textTertiary(),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (showDivider) {
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = WaveLibraryTokens.hairlineSubtle(empty = true),
                    modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun WaveMiniEqualizerBars(color: Color) {
    val transition = rememberInfiniteTransition(label = "eq_bars")
    val bar1 by transition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq_1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq_2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq_3"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.height(14.dp)
    ) {
        listOf(bar1, bar2, bar3).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .fillMaxHeight(fraction)
                    .clip(RoundedCornerShape(1.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun WaveLibraryEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val badgeShape = RoundedCornerShape(WaveLibraryTokens.TileRadius)
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(badgeShape)
                .background(WaveLibraryTokens.tileSurface())
                .border(WaveLibraryTokens.BorderWidth, WaveLibraryTokens.hairlineSubtle(), badgeShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = WaveLibraryTokens.textTertiary(),
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = title,
            color = WaveLibraryTokens.textPrimary(),
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = subtitle,
            color = WaveLibraryTokens.textSecondary(),
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Spacer(Modifier.height(4.dp))
            val btnShape = RoundedCornerShape(WaveLibraryTokens.ControlRadius)
            Surface(
                onClick = onActionClick,
                shape = btnShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                border = BorderStroke(WaveLibraryTokens.BorderWidth, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Text(
                    text = actionLabel,
                    color = WaveLibraryTokens.textPrimary(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun WaveLibraryDefaultArtworkIcon(modifier: Modifier = Modifier) {
    Icon(
        imageVector = Icons.Rounded.MusicNote,
        contentDescription = null,
        tint = WaveLibraryTokens.textTertiary(),
        modifier = modifier.size(18.dp)
    )
}
