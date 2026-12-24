package com.tervixa.wavemuzix.utils

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import kotlin.math.abs

@Composable
fun rememberSmoothFlingBehavior(): FlingBehavior {
    return ScrollableDefaults.flingBehavior()
}

val HorizontalCarouselNestedScrollConnection = object : NestedScrollConnection {
    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource,
    ): Offset {
        return if (abs(available.x) > abs(available.y) * 1.15f) {
            Offset(available.x, 0f)
        } else {
            Offset.Zero
        }
    }

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
        return Velocity(available.x, 0f)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun rememberSnapRowFlingBehavior(
    lazyListState: LazyListState,
    snapPosition: SnapPosition = SnapPosition.Start,
): FlingBehavior {
    return rememberSnapFlingBehavior(
        lazyListState = lazyListState,
        snapPosition = snapPosition,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun rememberSnapGridFlingBehavior(
    lazyGridState: LazyGridState,
    snapPosition: SnapPosition = SnapPosition.Start,
): FlingBehavior {
    return rememberSnapFlingBehavior(
        lazyGridState = lazyGridState,
        snapPosition = snapPosition,
    )
}
