package cn.enaium.swing.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.unit.dp
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.theme.darken
import cn.enaium.swing.theme.lighten
import kotlin.math.roundToInt

/**
 * A Swing-compatible scroll bar.
 *
 * The thumb reflects `value / (value + extent)` of the track and supports
 * dragging, track paging by [blockIncrement], and keyboard arrows/Page keys
 * when focused. Native Metal paints a beveled thumb; flat themes paint a
 * slim rounded thumb.
 */
@Composable
fun JScrollBar(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    max: Int = 100,
    orientation: SwingOrientation = SwingOrientation.Vertical,
    extent: Int = 0,
    enabled: Boolean = true,
    unitIncrement: Int = 1,
    blockIncrement: Int = 10,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val flat = look.flat
    val effectiveMax = max.coerceAtLeast(0)
    val effectiveExtent = extent.coerceAtLeast(0)
    val unit = unitIncrement.coerceAtLeast(1)
    val block = blockIncrement.coerceAtLeast(1)
    val thickness = if (flat) 12.dp else look.metrics.scrollBarWidth
    val vertical = orientation == SwingOrientation.Vertical
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    var focused by remember { mutableStateOf(false) }

    val sizeModifier = if (vertical) {
        Modifier
            .width(thickness)
            .fillMaxHeight()
            .defaultMinSize(minHeight = 48.dp)
    } else {
        Modifier
            .height(thickness)
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp)
    }

    SwingTooltipArea(toolTipText, modifier) {
        Canvas(
            modifier = sizeModifier
                .onFocusChanged { focused = it.isFocused }
                .focusable(enabled)
                .hoverable(interactionSource, enabled)
                .onKeyEvent { event ->
                    if (!enabled || event.type != KeyEventType.KeyDown) {
                        false
                    } else {
                        val step = when (event.key) {
                            Key.DirectionUp -> if (vertical) -unit else 0
                            Key.DirectionDown -> if (vertical) unit else 0
                            Key.DirectionLeft -> if (!vertical) -unit else 0
                            Key.DirectionRight -> if (!vertical) unit else 0
                            Key.PageUp -> -block
                            Key.PageDown -> block
                            else -> 0
                        }
                        if (step == 0) {
                            false
                        } else {
                            onValueChange((value + step).coerceIn(0, effectiveMax))
                            true
                        }
                    }
                }
                .then(
                    if (enabled) {
                        Modifier.pointerInput(vertical, effectiveMax, effectiveExtent, unit, block) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val trackLength = if (vertical) {
                                    size.height.toFloat()
                                } else {
                                    size.width.toFloat()
                                }
                                if (trackLength <= 0f) return@awaitEachGesture
                                val arrowPx = if (flat) 0f else 17.dp.toPx().coerceAtMost(trackLength / 3f)
                                val usableLength = (trackLength - arrowPx * 2).coerceAtLeast(1f)
                                val minThumb = 16.dp.toPx().coerceAtMost(usableLength)
                                val (innerStart, thumbLength) = scrollThumbGeometry(
                                    trackLength = usableLength,
                                    value = currentValue,
                                    maxValue = effectiveMax,
                                    extentValue = effectiveExtent,
                                    minThumb = minThumb,
                                )
                                val thumbStart = arrowPx + innerStart
                                val position = if (vertical) down.position.y else down.position.x
                                if (arrowPx > 0f && (position < arrowPx || position > trackLength - arrowPx)) {
                                    val target = if (position < arrowPx) currentValue - unit else currentValue + unit
                                    currentOnValueChange(target.coerceIn(0, effectiveMax))
                                    waitForUpOrCancellation()
                                } else if (position >= thumbStart && position <= thumbStart + thumbLength) {
                                    val startValue = currentValue
                                    val travel = (trackLength - thumbLength).coerceAtLeast(1f)
                                    var accumulated = 0f
                                    drag(down.id) { change ->
                                        val delta = if (vertical) {
                                            change.positionChange().y
                                        } else {
                                            change.positionChange().x
                                        }
                                        accumulated += delta
                                        val target = startValue +
                                            ((accumulated / travel) * effectiveMax).roundToInt()
                                        val clamped = target.coerceIn(0, effectiveMax)
                                        if (clamped != currentValue) {
                                            currentOnValueChange(clamped)
                                        }
                                        change.consume()
                                    }
                                } else {
                                    val target = if (position < thumbStart) {
                                        currentValue - block
                                    } else {
                                        currentValue + block
                                    }
                                    currentOnValueChange(target.coerceIn(0, effectiveMax))
                                    waitForUpOrCancellation()
                                }
                            }
                        }
                    } else {
                        Modifier
                    },
                ),
        ) {
            val trackLength = if (vertical) size.height else size.width
            val cross = if (vertical) size.width else size.height
            if (trackLength <= 0f) return@Canvas
            val arrowPx = if (flat) 0f else 17.dp.toPx().coerceAtMost(trackLength / 3f)
            val usableLength = (trackLength - arrowPx * 2).coerceAtLeast(1f)
            val minThumb = 16.dp.toPx().coerceAtMost(usableLength)
            val (innerStart, thumbLength) = scrollThumbGeometry(
                trackLength = usableLength,
                value = value.coerceIn(0, effectiveMax),
                maxValue = effectiveMax,
                extentValue = effectiveExtent,
                minThumb = minThumb,
            )
            val thumbStart = arrowPx + innerStart
            val thumbTopLeft: Offset
            val thumbSize: Size
            val thumbCross: Float
            if (vertical) {
                thumbTopLeft = Offset(0f, thumbStart)
                thumbSize = Size(size.width, thumbLength)
                thumbCross = size.width
            } else {
                thumbTopLeft = Offset(thumbStart, 0f)
                thumbSize = Size(thumbLength, size.height)
                thumbCross = size.height
            }
            val thumbColor = if (hovered) colors.scrollbarThumbHover else colors.scrollbarThumb
            if (flat) {
                drawRoundRect(
                    color = colors.scrollbarTrack,
                    cornerRadius = CornerRadius(cross / 2f),
                )
                val inset = 2.dp.toPx()
                val crossSize = (thumbCross - inset * 2).coerceAtLeast(1f)
                val thumbRectTopLeft = if (vertical) {
                    Offset(inset, thumbStart)
                } else {
                    Offset(thumbStart, inset)
                }
                val thumbRectSize = if (vertical) {
                    Size(crossSize, thumbLength)
                } else {
                    Size(thumbLength, crossSize)
                }
                drawRoundRect(
                    color = thumbColor,
                    topLeft = thumbRectTopLeft,
                    size = thumbRectSize,
                    cornerRadius = CornerRadius(crossSize / 2f),
                )
            } else {
                val hairline = 1.dp.toPx()
                drawRect(colors.scrollbarTrack)
                drawLine(
                    colors.controlShadow,
                    Offset(0f, 0f),
                    Offset(size.width, 0f),
                    hairline,
                )
                drawLine(
                    colors.controlShadow,
                    Offset(0f, 0f),
                    Offset(0f, size.height),
                    hairline,
                )
                drawLine(
                    colors.controlHighlight,
                    Offset(0f, size.height),
                    Offset(size.width, size.height),
                    hairline,
                )
                drawLine(
                    colors.controlHighlight,
                    Offset(size.width, 0f),
                    Offset(size.width, size.height),
                    hairline,
                )
                fun arrowButton(start: Boolean) {
                    if (arrowPx <= 0f) return
                    val buttonTopLeft = if (vertical) {
                        Offset(0f, if (start) 0f else size.height - arrowPx)
                    } else {
                        Offset(if (start) 0f else size.width - arrowPx, 0f)
                    }
                    val buttonSize = if (vertical) Size(size.width, arrowPx) else Size(arrowPx, size.height)
                    val gradient = if (vertical) {
                        Brush.verticalGradient(
                            listOf(colors.buttonGradientStart, colors.buttonGradientHighlight, colors.buttonGradientEnd),
                        )
                    } else {
                        Brush.horizontalGradient(
                            listOf(colors.buttonGradientStart, colors.buttonGradientHighlight, colors.buttonGradientEnd),
                        )
                    }
                    drawRect(gradient, buttonTopLeft, buttonSize)
                    drawRect(colors.buttonBorder, buttonTopLeft, buttonSize, style = Stroke(hairline))
                    val cx = buttonTopLeft.x + buttonSize.width / 2f
                    val cy = buttonTopLeft.y + buttonSize.height / 2f
                    val half = 3.5.dp.toPx()
                    val arrow = Path().apply {
                        when {
                            vertical && start -> {
                                moveTo(cx - half, cy + half * 0.6f)
                                lineTo(cx + half, cy + half * 0.6f)
                                lineTo(cx, cy - half * 0.8f)
                            }

                            vertical -> {
                                moveTo(cx - half, cy - half * 0.6f)
                                lineTo(cx + half, cy - half * 0.6f)
                                lineTo(cx, cy + half * 0.8f)
                            }

                            start -> {
                                moveTo(cx + half * 0.6f, cy - half)
                                lineTo(cx + half * 0.6f, cy + half)
                                lineTo(cx - half * 0.8f, cy)
                            }

                            else -> {
                                moveTo(cx - half * 0.6f, cy - half)
                                lineTo(cx - half * 0.6f, cy + half)
                                lineTo(cx + half * 0.8f, cy)
                            }
                        }
                        close()
                    }
                    drawPath(arrow, if (enabled) colors.foreground else colors.disabledForeground)
                }

                val start = thumbColor.lighten(0.22f)
                val end = thumbColor.darken(0.12f)
                val brush = if (vertical) {
                    Brush.verticalGradient(listOf(start, end))
                } else {
                    Brush.horizontalGradient(listOf(start, end))
                }
                drawRect(brush = brush, topLeft = thumbTopLeft, size = thumbSize)
                drawRect(
                    color = colors.buttonBorder,
                    topLeft = thumbTopLeft,
                    size = thumbSize,
                    style = Stroke(hairline),
                )
                arrowButton(true)
                arrowButton(false)
                if (vertical) {
                    drawLine(
                        colors.controlHighlight,
                        Offset(thumbTopLeft.x + hairline, thumbTopLeft.y + hairline),
                        Offset(thumbTopLeft.x + thumbSize.width - hairline, thumbTopLeft.y + hairline),
                        hairline,
                    )
                    drawLine(
                        colors.controlHighlight,
                        Offset(thumbTopLeft.x + hairline, thumbTopLeft.y + hairline),
                        Offset(thumbTopLeft.x + hairline, thumbTopLeft.y + thumbSize.height - hairline),
                        hairline,
                    )
                    drawLine(
                        colors.controlShadow,
                        Offset(thumbTopLeft.x + hairline, thumbTopLeft.y + thumbSize.height - hairline),
                        Offset(thumbTopLeft.x + thumbSize.width - hairline, thumbTopLeft.y + thumbSize.height - hairline),
                        hairline,
                    )
                    drawLine(
                        colors.controlShadow,
                        Offset(thumbTopLeft.x + thumbSize.width - hairline, thumbTopLeft.y + hairline),
                        Offset(thumbTopLeft.x + thumbSize.width - hairline, thumbTopLeft.y + thumbSize.height - hairline),
                        hairline,
                    )
                } else {
                    drawLine(
                        colors.controlHighlight,
                        Offset(thumbTopLeft.x + hairline, thumbTopLeft.y + hairline),
                        Offset(thumbTopLeft.x + thumbSize.width - hairline, thumbTopLeft.y + hairline),
                        hairline,
                    )
                    drawLine(
                        colors.controlHighlight,
                        Offset(thumbTopLeft.x + hairline, thumbTopLeft.y + hairline),
                        Offset(thumbTopLeft.x + hairline, thumbTopLeft.y + thumbSize.height - hairline),
                        hairline,
                    )
                    drawLine(
                        colors.controlShadow,
                        Offset(thumbTopLeft.x + hairline, thumbTopLeft.y + thumbSize.height - hairline),
                        Offset(thumbTopLeft.x + thumbSize.width - hairline, thumbTopLeft.y + thumbSize.height - hairline),
                        hairline,
                    )
                    drawLine(
                        colors.controlShadow,
                        Offset(thumbTopLeft.x + thumbSize.width - hairline, thumbTopLeft.y + hairline),
                        Offset(thumbTopLeft.x + thumbSize.width - hairline, thumbTopLeft.y + thumbSize.height - hairline),
                        hairline,
                    )
                }
            }
            if (enabled && focused) {
                drawRect(
                    color = colors.focusColor,
                    style = Stroke(1.dp.toPx()),
                )
            }
        }
    }
}

private fun scrollThumbGeometry(
    trackLength: Float,
    value: Int,
    maxValue: Int,
    extentValue: Int,
    minThumb: Float,
): Pair<Float, Float> {
    if (trackLength <= 0f) return 0f to 0f
    val safeMax = maxValue.coerceAtLeast(0)
    val safeExtent = extentValue.coerceAtLeast(0)
    val total = safeMax + safeExtent
    val ratio = if (total <= 0) 1f else safeExtent.toFloat() / total
    var length = trackLength * ratio
    val minimum = minThumb.coerceIn(1f, trackLength)
    if (length < minimum) length = minimum
    if (length > trackLength) length = trackLength
    val travel = (trackLength - length).coerceAtLeast(0f)
    val fraction = if (safeMax > 0) {
        (value.toFloat() / safeMax).coerceIn(0f, 1f)
    } else {
        0f
    }
    return (travel * fraction) to length
}
