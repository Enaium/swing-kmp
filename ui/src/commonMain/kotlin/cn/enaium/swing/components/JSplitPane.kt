package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.internal.SwingGlyph
import cn.enaium.swing.internal.SwingGlyphKind
import cn.enaium.swing.swingBorder
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A Swing split pane.
 *
 * Both panes fill the available space and are separated by a real draggable
 * divider. [dividerLocation] is a fraction (0..1) of the available main axis;
 * it is emitted continuously through [onDividerLocationChange] while dragging.
 *
 * Native Metal paints the stock raised divider bevel; flat themes paint a
 * subtle center line that switches to the accent color on hover and while
 * dragging. With [oneTouchExpandable] the divider also paints two small
 * arrows that collapse the pane (and restore the previous position on a second
 * click) through the same callback.
 */
@Composable
fun JSplitPane(
    first: @Composable () -> Unit,
    second: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    orientation: SwingOrientation = SwingOrientation.Horizontal,
    dividerLocation: Float = 0.5f,
    onDividerLocationChange: (Float) -> Unit = {},
    oneTouchExpandable: Boolean = false,
    border: SwingBorder? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val density = LocalDensity.current
    val thickness = look.metrics.splitDividerThickness.coerceAtLeast(1.dp)
    val stacked = orientation == SwingOrientation.Vertical

    var dragging by remember { mutableStateOf(false) }
    val dividerInteraction = remember { MutableInteractionSource() }
    val hovered by dividerInteraction.collectIsHoveredAsState()
    val highlighted = dragging || hovered

    val fraction = dividerLocation.coerceIn(0f, 1f)
    val currentFraction by rememberUpdatedState(fraction)
    val currentOnChange by rememberUpdatedState(onDividerLocationChange)
    var restoreFraction by remember { mutableFloatStateOf(0.5f) }

    fun collapseFirst() {
        if (currentFraction > 0.01f) {
            restoreFraction = currentFraction
            onDividerLocationChange(0f)
        } else {
            onDividerLocationChange(restoreFraction)
        }
    }

    fun collapseSecond() {
        if (currentFraction < 0.99f) {
            restoreFraction = currentFraction
            onDividerLocationChange(1f)
        } else {
            onDividerLocationChange(restoreFraction)
        }
    }

    BoxWithConstraints(modifier = modifier.swingBorder(border)) {
        val mainAxis = if (stacked) maxHeight else maxWidth
        val total = if (mainAxis.value.isFinite() && mainAxis > 0.dp) mainAxis else 0.dp
        val available = (total - thickness).coerceAtLeast(0.dp)
        val availablePx = with(density) { available.toPx() }.coerceAtLeast(1f)
        val firstSize = available * fraction
        val dividerColor = if (look.flat) colors.border else colors.controlDarkShadow

        val dividerContent: @Composable () -> Unit = {
            if (oneTouchExpandable) {
                if (stacked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        SplitDividerArrow(SwingGlyphKind.ArrowUp, thickness, dividerColor, ::collapseFirst)
                        SplitDividerArrow(SwingGlyphKind.ArrowDown, thickness, dividerColor, ::collapseSecond)
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        SplitDividerArrow(SwingGlyphKind.ArrowLeft, thickness, dividerColor, ::collapseFirst)
                        SplitDividerArrow(SwingGlyphKind.ArrowRight, thickness, dividerColor, ::collapseSecond)
                    }
                }
            }
        }

        val dividerModifier = Modifier
            .then(
                if (stacked) {
                    Modifier.fillMaxWidth().height(thickness)
                } else {
                    Modifier.width(thickness).fillMaxHeight()
                },
            )
            .hoverable(dividerInteraction)
            .pointerInput(availablePx, stacked) {
                var dragStart = 0f
                detectDragGestures(
                    onDragStart = {
                        dragging = true
                        dragStart = currentFraction
                    },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val delta = if (stacked) dragAmount.y else dragAmount.x
                        dragStart = (dragStart + delta / availablePx).coerceIn(0f, 1f)
                        currentOnChange(dragStart)
                    },
                )
            }
            .background(if (look.flat) colors.panelBackground else colors.controlBackground)
            .drawBehind {
                if (look.flat) {
                    val lineColor = if (highlighted) colors.accent else colors.border
                    val lineWidth = if (highlighted) 2.dp.toPx() else 1.dp.toPx()
                    if (stacked) {
                        drawLine(
                            color = lineColor,
                            start = Offset(0f, size.height / 2f),
                            end = Offset(size.width, size.height / 2f),
                            strokeWidth = lineWidth,
                        )
                    } else {
                        drawLine(
                            color = lineColor,
                            start = Offset(size.width / 2f, 0f),
                            end = Offset(size.width / 2f, size.height),
                            strokeWidth = lineWidth,
                        )
                    }
                } else {
                    val stroke = 1.dp.toPx()
                    val highlight = colors.controlHighlight
                    val shadow = colors.controlDarkShadow
                    if (stacked) {
                        drawLine(
                            highlight,
                            Offset(0f, 0f),
                            Offset(size.width, 0f),
                            stroke,
                        )
                        drawLine(
                            shadow,
                            Offset(0f, size.height - stroke),
                            Offset(size.width, size.height - stroke),
                            stroke,
                        )
                    } else {
                        drawLine(
                            highlight,
                            Offset(0f, 0f),
                            Offset(0f, size.height),
                            stroke,
                        )
                        drawLine(
                            shadow,
                            Offset(size.width - stroke, 0f),
                            Offset(size.width - stroke, size.height),
                            stroke,
                        )
                    }
                }
            }

        if (stacked) {
            Column(Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(firstSize)
                        .clipToBounds(),
                ) {
                    first()
                }
                Box(dividerModifier, contentAlignment = Alignment.Center) {
                    dividerContent()
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clipToBounds(),
                ) {
                    second()
                }
            }
        } else {
            Row(Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .width(firstSize)
                        .fillMaxHeight()
                        .clipToBounds(),
                ) {
                    first()
                }
                Box(dividerModifier, contentAlignment = Alignment.Center) {
                    dividerContent()
                }
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clipToBounds(),
                ) {
                    second()
                }
            }
        }
    }
}

@Composable
private fun SplitDividerArrow(
    kind: SwingGlyphKind,
    size: Dp,
    color: Color,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .widthIn(min = size.coerceAtLeast(6.dp))
            .height(size.coerceAtLeast(6.dp))
            .background(if (hovered) color.copy(alpha = 0.15f) else Color.Transparent)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        SwingGlyph(
            kind = kind,
            color = color,
            size = (size - 3.dp).coerceAtLeast(4.dp),
            strokeWidth = 1.dp,
        )
    }
}
