package cn.enaium.swing.internal

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Viewport information exposed by [cn.enaium.swing.components.JScrollPane]
 * to its content. Row-based controls use it to compose only the visible slice
 * of large data models while the scroll pane still owns the scroll bars.
 */
@Stable
internal class SwingViewportInfo(
    val verticalScrollState: ScrollState,
    val viewportHeightPx: Int,
    val viewportWidthPx: Int,
) {
    /** Top edge of the viewport in window coordinates. */
    var topInWindow: Float by mutableFloatStateOf(0f)
}

internal val LocalSwingViewport = staticCompositionLocalOf<SwingViewportInfo?> { null }

/** Give width-tracking Swing views a finite width even in a horizontally scrollable viewport. */
@Composable
internal fun Modifier.fillSwingViewportWidth(minContentWidth: Dp = 0.dp, allowOverflow: Boolean = false): Modifier {
    val viewport = LocalSwingViewport.current ?: return fillMaxWidth()
    return this.layout { measurable, constraints ->
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else
            maxOf(constraints.minWidth, viewport.viewportWidthPx, minContentWidth.roundToPx())
        val maxWidth = if (allowOverflow) constraints.maxWidth else width
        val child = measurable.measure(constraints.copy(minWidth = width, maxWidth = maxWidth))
        layout(child.width, child.height) { child.placeRelative(0, 0) }
    }
}
