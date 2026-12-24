package com.tervixa.wavemuzix.uiresource.screens.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.Normalizer
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * WaveMuzix Settings UI Design System — 1:1 visual & motion parity with grouped translucent
 * rounded cards, 0.5dp inset hairlines, live accent-insensitive search collapsing,
 * RenderThread spring press feedback, and Liquid Glass look controls.
 */
internal val SettingGroupShape = RoundedCornerShape(20.dp)
private val SettingRowPaddingHorizontal = 16.dp
private val SettingRowPaddingVertical = 12.dp
private val SettingDividerThickness = 0.5.dp
private val SettingGroupTopPadding = 24.dp
private val CombiningMarks = Regex("\\p{Mn}+")

private val SettingPressSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessMediumLow,
    visibilityThreshold = 0.001f,
)

private val SettingExpandSpec = spring<IntSize>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

private val SettingCollapseSpec = spring<IntSize>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMedium,
)

/** Current normalized Settings search query; empty when not filtering. */
val LocalSettingSearch = compositionLocalOf { "" }

/** Lowercase, NFD-normalized, combining diacritics stripped, đ -> d. */
fun searchKey(text: String): String =
    Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
        .replace(CombiningMarks, "")
        .replace('đ', 'd')

/** Returns true if a settings row with any of [texts] matches the active search query. */
@Composable
fun settingShown(vararg texts: String): Boolean {
    val query = LocalSettingSearch.current
    return query.isEmpty() || texts.any { searchKey(it).contains(query) }
}

/** One step off the page background: surfaceContainer at 50% alpha (matches search bar too). */
@Composable
internal fun settingGroupColor(): Color = MaterialTheme.colorScheme.surfaceContainer

@Composable
internal fun settingGroupBackground(): Color = settingGroupColor().copy(alpha = 0.5f)

/** Greyscale saturator for disabled setting rows (API 28–36 safe). */
private fun Modifier.settingGreyScale(): Modifier = this.drawWithContent {
    val saturationMatrix = ColorMatrix().apply { setToSaturation(0f) }
    val paint = Paint().apply { colorFilter = ColorFilter.colorMatrix(saturationMatrix) }
    drawIntoCanvas { canvas ->
        canvas.saveLayer(androidx.compose.ui.geometry.Rect(Offset.Zero, size), paint)
        drawContent()
        canvas.restore()
    }
}

/**
 * Grouped rounded card container with uppercase section header, 0.5dp top-edge hairline clipping,
 * optional footer, and zero-height collapse during live search when no child rows match.
 */
@Composable
fun WaveSettingGroup(
    title: String,
    modifier: Modifier = Modifier,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val query = LocalSettingSearch.current
    val titleMatches = query.isNotEmpty() && searchKey(title).contains(query)
    val filtering = query.isNotEmpty() && !titleMatches

    CompositionLocalProvider(LocalSettingSearch provides if (titleMatches) "" else query) {
        Layout(
            contents = listOf(
                {
                    Text(
                        text = title.toUpperCase(Locale.current),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            letterSpacing = 0.4.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(
                            start = SettingRowPaddingHorizontal,
                            end = SettingRowPaddingHorizontal,
                            bottom = 8.dp,
                        ),
                    )
                },
                {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(SettingGroupShape)
                            .background(settingGroupBackground())
                            .drawWithContent {
                                // Leave the first visible row's top hairline undrawn over translucency.
                                clipRect(top = SettingDividerThickness.toPx()) {
                                    this@drawWithContent.drawContent()
                                }
                            },
                        content = content,
                    )
                },
                {
                    if (footer != null && !filtering) {
                        Box(
                            Modifier.padding(
                                start = SettingRowPaddingHorizontal,
                                end = SettingRowPaddingHorizontal,
                                top = 8.dp,
                            ),
                        ) {
                            footer()
                        }
                    }
                },
            ),
            modifier = modifier.fillMaxWidth(),
        ) { (headers, cards, footers), constraints ->
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            val card = cards.map { it.measure(loose) }
            if (filtering && card.all { it.height == 0 }) {
                return@Layout layout(constraints.maxWidth, 0) {}
            }
            val header = headers.map { it.measure(loose) }
            val note = footers.map { it.measure(loose) }
            val top = SettingGroupTopPadding.roundToPx()
            val headerHeight = header.sumOf { it.height }
            val cardHeight = card.sumOf { it.height }
            layout(constraints.maxWidth, top + headerHeight + cardHeight + note.sumOf { it.height }) {
                header.forEach { it.placeRelative(0, top) }
                card.forEach { it.placeRelative(0, top + headerHeight) }
                note.forEach { it.placeRelative(0, top + headerHeight + cardHeight) }
            }
        }
    }
}

/**
 * Tactile settings row with 0.5dp inset hairline divider, bounded ripple, RenderThread spring
 * press scale (0.985f), subtle haptic feedback, and live search auto-filtering.
 */
@Composable
fun WaveSettingRow(
    title: String,
    subtitle: String? = null,
    smallSubtitle: Boolean = false,
    isEnable: Boolean = true,
    onClick: (() -> Unit)? = null,
    switch: Pair<Boolean, (Boolean) -> Unit>? = null,
    selected: Boolean? = null,
    otherView: (@Composable () -> Unit)? = null,
) {
    if (!settingShown(title, subtitle ?: "")) return

    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    val disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val hasAction = (onClick != null || switch != null) && isEnable

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && hasAction) 0.985f else 1f,
        animationSpec = SettingPressSpring,
        label = "settingRowPressScale",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .drawBehind {
                val y = SettingDividerThickness.toPx() / 2f
                val inset = SettingRowPaddingHorizontal.toPx()
                val rtl = layoutDirection == LayoutDirection.Rtl
                drawLine(
                    color = dividerColor,
                    start = Offset(if (rtl) 0f else inset, y),
                    end = Offset(if (rtl) size.width - inset else size.width, y),
                    strokeWidth = SettingDividerThickness.toPx(),
                )
            }
            .then(
                if (hasAction) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(bounded = true),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (onClick != null) {
                                onClick.invoke()
                            } else if (switch != null) {
                                switch.second.invoke(!switch.first)
                            }
                        },
                    )
                } else {
                    Modifier
                },
            )
            .then(
                if (!isEnable) Modifier.settingGreyScale().alpha(0.65f) else Modifier,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = SettingRowPaddingVertical,
                    horizontal = SettingRowPaddingHorizontal,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = if (isEnable) MaterialTheme.colorScheme.onSurface else disabledContentColor,
                )
                if (!subtitle.isNullOrEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = if (smallSubtitle) {
                            MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp)
                        } else {
                            MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp)
                        },
                        color = if (isEnable) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            disabledContentColor
                        },
                    )
                }
                otherView?.let {
                    Spacer(Modifier.height(16.dp))
                    it.invoke()
                }
            }

            if (selected != null) {
                Spacer(Modifier.width(10.dp))
                RadioButton(
                    selected = selected,
                    onClick = if (isEnable) onClick else null,
                    enabled = isEnable,
                )
            }

            if (switch != null) {
                Spacer(Modifier.width(10.dp))
                Switch(
                    modifier = Modifier.wrapContentWidth(),
                    checked = switch.first,
                    onCheckedChange = { newVal ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        switch.second.invoke(newVal)
                    },
                    enabled = isEnable,
                )
            }
        }
    }
}

/**
 * Smooth vertical expand/collapse wrapper for conditional sub-settings rows.
 */
@Composable
fun WaveSettingExpandable(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier.fillMaxWidth(),
        enter = fadeIn(
            animationSpec = tween(220, easing = FastOutSlowInEasing),
        ) + expandVertically(
            animationSpec = SettingExpandSpec,
            expandFrom = Alignment.Top,
            clip = true,
        ),
        exit = fadeOut(
            animationSpec = tween(160, easing = FastOutLinearInEasing),
        ) + shrinkVertically(
            animationSpec = SettingCollapseSpec,
            shrinkTowards = Alignment.Top,
            clip = true,
        ),
        content = content,
    )
}

/**
 * Modern rounded SearchTextField wearing settingGroupBackground() and SettingGroupShape.
 */
@Composable
fun WaveSettingSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "Search settings",
    modifier: Modifier = Modifier,
) {
    val containerColor = settingGroupBackground()
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = SettingGroupShape,
        textStyle = MaterialTheme.typography.labelMedium.copy(
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
        ),
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search settings",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            null
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
        ),
    )
}

/**
 * Dual-mode TopAppBar: used unblurred inside the first LazyColumn item (with WindowInsets(0))
 * and pinned frosted at the top once scrolled past the header threshold.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaveSettingTopBar(
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    title: String = "Settings",
) {
    val haptic = LocalHapticFeedback.current
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )
        },
        navigationIcon = {
            if (onBack != null) {
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (isPressed) 0.88f else 1f,
                    animationSpec = SettingPressSpring,
                    label = "topBarBackSpring",
                )
                Box(Modifier.padding(horizontal = 5.dp)) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBack()
                        },
                        interactionSource = interactionSource,
                        modifier = Modifier
                            .size(36.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            },
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBackIos,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp),
                        )
                    }
                }
            }
        },
        windowInsets = windowInsets,
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
        ),
    )
}

/**
 * WaveMuzix Liquid Glass Look slider with Clear -> Balanced -> Tinted live pill badge,
 * center snap detent (0.5f), and smooth commit callback on release.
 */
@Composable
fun WaveLiquidGlassLookSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    val haptic = LocalHapticFeedback.current
    var sliderVal by remember(value) { mutableFloatStateOf(value.coerceIn(0f, 1f)) }
    val percent = (sliderVal * 100f).roundToInt()
    val modeLabel = when {
        sliderVal < 0.30f -> "Clear"
        sliderVal > 0.70f -> "Tinted"
        else -> "Balanced"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val y = SettingDividerThickness.toPx() / 2f
                val inset = SettingRowPaddingHorizontal.toPx()
                drawLine(
                    color = dividerColor,
                    start = Offset(inset, y),
                    end = Offset(size.width, y),
                    strokeWidth = SettingDividerThickness.toPx(),
                )
            }
            .padding(horizontal = SettingRowPaddingHorizontal, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Liquid glass look",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Tune frost transparency from Clear to Tinted",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                modifier = Modifier.border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.38f),
                    shape = CircleShape,
                ),
            ) {
                AnimatedContent(
                    targetState = "$modeLabel · $percent%",
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "glassLookBadge",
                ) { badge ->
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Slider(
            value = sliderVal,
            onValueChange = { raw ->
                val snapped = if (abs(raw - 0.5f) < 0.04f) {
                    if (abs(sliderVal - 0.5f) >= 0.04f) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    0.5f
                } else {
                    raw
                }
                sliderVal = snapped
                onValueChange(snapped)
            },
            onValueChangeFinished = onValueChangeFinished,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
            ),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Clear",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Balanced",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
            Text(
                text = "Tinted",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
