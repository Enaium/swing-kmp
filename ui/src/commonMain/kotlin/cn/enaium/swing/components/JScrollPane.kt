package cn.enaium.swing.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.SwingScrollBarPolicy
import cn.enaium.swing.internal.LocalSwingViewport
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.internal.SwingViewportInfo
import cn.enaium.swing.swingBorder
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import kotlinx.coroutines.launch

/**
 * A Swing-compatible scroll pane.
 *
 * The content is measured unbounded in the scroll directions and the scroll
 * bars drive the real scroll state, so they never cover the content. Policies
 * follow Swing's `VERTICAL_SCROLLBAR_*` and `HORIZONTAL_SCROLLBAR_*` values.
 *
 * Row-based children (JList/JTable/JTree) compose only the visible slice when
 * they are inside this component. Pass [verticalScrollState] to hoist or drive
 * scrolling programmatically.
 */
@Composable
fun JScrollPane(
    modifier: Modifier = Modifier,
    verticalScrollBarPolicy: SwingScrollBarPolicy = SwingScrollBarPolicy.AsNeeded,
    horizontalScrollBarPolicy: SwingScrollBarPolicy = SwingScrollBarPolicy.AsNeeded,
    border: SwingBorder? = SwingBorder.Line(),
    toolTipText: String? = null,
    verticalScrollState: ScrollState? = null,
    horizontalScrollState: ScrollState? = null,
    content: @Composable () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val internalVerticalState = rememberScrollState()
    val internalHorizontalState = rememberScrollState()
    val verticalState = verticalScrollState ?: internalVerticalState
    val horizontalState = horizontalScrollState ?: internalHorizontalState
    val scope = rememberCoroutineScope()
    val barThickness = if (look.flat) 12.dp else look.metrics.scrollBarWidth
    val borderModifier: Modifier = when {
        border == null -> Modifier
        look.flat && border is SwingBorder.Line && border.color == null -> {
            val thickness = border.thickness.coerceAtLeast(1.dp)
            Modifier
                .drawBehind {
                    val stroke = thickness.toPx()
                    val inset = stroke / 2f
                    drawRoundRect(
                        color = colors.border,
                        topLeft = Offset(inset, inset),
                        size = Size(
                            (size.width - stroke).coerceAtLeast(0f),
                            (size.height - stroke).coerceAtLeast(0f),
                        ),
                        cornerRadius = CornerRadius(look.metrics.fieldCornerRadius.toPx()),
                        style = Stroke(stroke),
                    )
                }
                .padding(thickness)
        }

        else -> Modifier.swingBorder(border)
    }

    SwingTooltipArea(toolTipText, modifier) {
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .then(borderModifier),
        ) {
            val barPx = with(LocalDensity.current) { barThickness.roundToPx() }
            val width = constraints.maxWidth
            val height = constraints.maxHeight
            val contentWidth = horizontalState.measuredContentSize()
            val contentHeight = verticalState.measuredContentSize()
            // Start with mandatory bars so two as-needed bars can disappear together.
            val verticalFirst = verticalScrollBarPolicy.showsBar(
                contentHeight, height - if (horizontalScrollBarPolicy == SwingScrollBarPolicy.Always) barPx else 0,
            )
            val showHorizontal = horizontalScrollBarPolicy.showsBar(contentWidth, width - if (verticalFirst) barPx else 0)
            val showVertical = verticalScrollBarPolicy.showsBar(contentHeight, height - if (showHorizontal) barPx else 0)
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth().weight(1f)) {
                    BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
                        val viewportHeightPx = if (constraints.hasBoundedHeight) constraints.maxHeight else 0
                        val viewportWidthPx = if (constraints.hasBoundedWidth) constraints.maxWidth else 0
                        val viewportWidth = if (constraints.hasBoundedWidth) maxWidth else 0.dp
                        val viewportInfo = remember(verticalState, viewportHeightPx, viewportWidthPx) {
                            SwingViewportInfo(verticalState, viewportHeightPx, viewportWidthPx)
                        }
                        CompositionLocalProvider(LocalSwingViewport provides viewportInfo) {
                            JViewport(
                                verticalScrollState = verticalState,
                                horizontalScrollState = horizontalState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .onGloballyPositioned { coordinates ->
                                        viewportInfo.topInWindow = coordinates.positionInWindow().y
                                    },
                                horizontalScrollable = horizontalScrollBarPolicy != SwingScrollBarPolicy.Never,
                            ) {
                                Box(Modifier.widthIn(min = viewportWidth), propagateMinConstraints = true) { content() }
                            }
                        }
                    }
                    if (showVertical) {
                        JScrollBar(
                            value = verticalState.value,
                            onValueChange = { target ->
                                scope.launch { verticalState.scrollTo(target) }
                            },
                            max = verticalState.maxValue,
                            orientation = SwingOrientation.Vertical,
                            extent = verticalState.viewportSize,
                            modifier = Modifier.fillMaxHeight(),
                        )
                    }
                }
                if (showHorizontal) {
                    Row(Modifier.fillMaxWidth().height(barThickness)) {
                        JScrollBar(
                            value = horizontalState.value,
                            onValueChange = { target ->
                                scope.launch { horizontalState.scrollTo(target) }
                            },
                            max = horizontalState.maxValue,
                            orientation = SwingOrientation.Horizontal,
                            extent = horizontalState.viewportSize,
                            modifier = Modifier.weight(1f),
                        )
                        if (showVertical) {
                            Spacer(
                                Modifier
                                    .width(barThickness)
                                    .fillMaxHeight()
                                    .background(colors.panelBackground),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun ScrollState.measuredContentSize(): Long =
    if (viewportSize == 0) 0L else maxValue.toLong() + viewportSize

private fun SwingScrollBarPolicy.showsBar(content: Long, available: Int): Boolean =
    this == SwingScrollBarPolicy.Always || (this == SwingScrollBarPolicy.AsNeeded && content > available.coerceAtLeast(0))
