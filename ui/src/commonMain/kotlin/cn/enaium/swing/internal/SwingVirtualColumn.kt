package cn.enaium.swing.internal

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import kotlin.math.roundToInt
import kotlin.math.roundToLong

// Compose layout results have a 24-bit dimension limit. Leave room for headers and
// neighbouring controls. Only exceptionally large models use scaled scrollbar pixels.
private const val MaxScrollExtentPx = 1 shl 22

/**
 * Renders a fixed-row-height column with composition virtualization when it is
 * inside a [SwingViewportInfo] (i.e. a JScrollPane). Off-screen rows are
 * represented only by the container height, not composed.
 *
 * Without a scroll-pane viewport the full column is composed as before, which
 * keeps standalone usage correct.
 */
@Composable
internal fun SwingVirtualColumn(
    itemCount: Int,
    rowHeight: Dp,
    modifier: Modifier = Modifier,
    overscan: Int = 2,
    content: @Composable (index: Int) -> Unit,
) {
    if (itemCount <= 0) return
    val density = LocalDensity.current
    val rowHeightPx = with(density) { rowHeight.roundToPx().coerceAtLeast(1) }
    val viewport = LocalSwingViewport.current

    if (itemCount <= 32) {
        Column(modifier.fillSwingViewportWidth()) {
            for (index in 0 until itemCount) {
                key(index) { content(index) }
            }
        }
        return
    }
    if (viewport == null) {
        BoxWithConstraints(modifier.fillMaxWidth()) {
            val visibleRows = if (constraints.hasBoundedHeight) {
                constraints.maxHeight / rowHeightPx + 1
            } else {
                itemCount
            }
            val count = visibleRows.coerceIn(1, itemCount)
            Column(Modifier.fillMaxWidth()) {
                for (index in 0 until count) {
                    key(index) { content(index) }
                }
            }
        }
        return
    }

    val scrollState = viewport.verticalScrollState
    val viewportHeight = viewport.viewportHeightPx
    val modelHeight = rowHeightPx.toLong() * itemCount
    val scrollExtent = modelHeight.coerceAtMost(MaxScrollExtentPx.toLong()).toInt()
    val physicalTravel = (scrollExtent - viewportHeight).coerceAtLeast(0)
    val extraHeight = modelHeight - scrollExtent
    var contentTop by remember { mutableIntStateOf(0) }

    fun scaledExtraOffset(scroll: Int): Long = if (extraHeight == 0L || physicalTravel == 0) 0L else
        (extraHeight * (scroll.toDouble() / physicalTravel)).roundToLong()

    val firstVisible by remember(viewport, rowHeightPx, itemCount, overscan) {
        derivedStateOf {
            val scroll = (scrollState.value - contentTop).coerceIn(0, physicalTravel)
            val first = (scroll + scaledExtraOffset(scroll)) / rowHeightPx
            (first - overscan).coerceIn(0L, (itemCount - 1).toLong()).toInt()
        }
    }
    val first = firstVisible
    val visibleCount = (viewportHeight.toLong() + rowHeightPx - 1) / rowHeightPx + 1 + overscan * 2L
    val end = (first + visibleCount).coerceAtMost(itemCount.toLong()).toInt()

    Layout(
        modifier = modifier.fillSwingViewportWidth().onGloballyPositioned { coordinates ->
            contentTop = (coordinates.positionInWindow().y - viewport.topInWindow).roundToInt() + scrollState.value
        },
        content = {
            Column(Modifier.fillMaxWidth()) {
                for (index in first until end) {
                    key(index) { content(index) }
                }
            }
        },
    ) { measurables, constraints ->
        // Report the scroll extent to the parent without ever packing it into
        // the fixed-height Constraints passed down to the visible rows.
        val window = measurables.single().measure(constraints.copy(minHeight = 0))
        layout(window.width, scrollExtent.coerceIn(constraints.minHeight, constraints.maxHeight)) {
            val extra = if (extraHeight == 0L) 0L else {
                scaledExtraOffset((scrollState.value - contentTop).coerceIn(0, physicalTravel))
            }
            window.placeRelative(0, (first.toLong() * rowHeightPx - extra).toInt())
        }
    }
}
