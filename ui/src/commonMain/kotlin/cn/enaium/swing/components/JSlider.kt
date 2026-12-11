package cn.enaium.swing.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.theme.SwingLookAndFeel
import cn.enaium.swing.theme.darken
import cn.enaium.swing.theme.lighten
import cn.enaium.swing.theme.mix
import kotlin.math.roundToInt

/**
 * A Swing slider.
 *
 * The thumb is draggable and the track accepts click-to-jump. While focused the
 * arrow keys move the value by one, `PageUp`/`PageDown` by [majorTickSpacing],
 * and `Home`/`End` jump to the ends. Values are clamped but never snapped, just
 * like a stock `JSlider` without `snapToTicks`.
 */
@Composable
fun JSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 0,
    max: Int = 100,
    orientation: SwingOrientation = SwingOrientation.Horizontal,
    enabled: Boolean = true,
    paintTicks: Boolean = false,
    paintLabels: Boolean = false,
    majorTickSpacing: Int = 25,
    minorTickSpacing: Int = 5,
    labelTable: Map<Int, String>? = null,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val horizontal = orientation == SwingOrientation.Horizontal
    val low = minOf(min, max)
    val high = maxOf(min, max)
    val current = value.coerceIn(low, high)
    val fraction = valueFraction(current, low, high)

    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestValue by rememberUpdatedState(current)
    var focused by remember { mutableStateOf(false) }
    var keyboardValue by remember { mutableStateOf(current) }
    LaunchedEffect(current, focused) { if (!focused) keyboardValue = current }

    val focusRequester = remember { FocusRequester() }
    var dragging by remember { mutableStateOf(false) }
    val textMeasurer = rememberTextMeasurer()

    val labels: List<Pair<Int, String>> = if (!paintLabels) {
        emptyList()
    } else {
        val table = labelTable
        if (table != null) {
            table.entries
                .sortedBy { it.key }
                .filter { it.key in low..high }
                .take(200)
                .map { it.key to it.value }
        } else {
            val values = if (majorTickSpacing > 0) {
                tickValues(low, high, majorTickSpacing, limit = 200)
            } else {
                listOf(low, high).distinct()
            }
            values.map { it to it.toString() }
        }
    }

    val labelStyle = TextStyle(
        fontFamily = look.metrics.fontFamily,
        fontSize = look.metrics.fontSize,
        fontWeight = if (look.flat) null else look.metrics.fontWeight,
        color = if (enabled) look.colors.foreground else look.colors.disabledForeground,
    )

    val thumbAlong = if (look.flat) look.metrics.sliderThumbSize else 13.dp
    val thumbCross = if (look.flat) look.metrics.sliderThumbSize else 14.dp
    val unraised = look.flat && !look.style.raisedSliderThumb
    val focusPadding = if (unraised) 4.dp else 0.dp
    val tickSpace = if (paintTicks) 6.dp else 0.dp
    val labelSpace = if (paintLabels) (if (horizontal) 20.dp else 26.dp) else 0.dp
    val crossMin = (if (look.flat) maxOf(thumbCross + 8.dp, look.metrics.sliderTrackWidth) else 24.dp) + tickSpace + labelSpace
    val alongMin = maxOf(160.dp, thumbAlong + focusPadding * 2)
    val rootSize = if (horizontal) {
        Modifier.defaultMinSize(minWidth = alongMin, minHeight = crossMin)
    } else {
        Modifier.defaultMinSize(minWidth = crossMin, minHeight = alongMin)
    }
    val semanticsRange = if (high > low) low.toFloat()..high.toFloat() else low.toFloat()..(low + 1).toFloat()

    fun Density.layoutFor(width: Float, height: Float): SliderLayout {
        val cross = if (horizontal) height else width
        val length = if (horizontal) width else height
        val crossCenter = (cross - tickSpace.toPx() - labelSpace.toPx()) / 2f
        val half = thumbAlong.toPx() / 2f + focusPadding.toPx()
        val start = if (unraised) minOf(half, length / 2f) else half
        return SliderLayout(
            trackCenter = if (unraised) crossCenter.coerceAtLeast(0f) else crossCenter.coerceAtLeast(thumbCross.toPx() / 2f),
            trackStart = start,
            trackEnd = if (unraised) length - start else (length - start).coerceAtLeast(start + 1f),
            thumbCross = thumbCross.toPx(),
            thumbAlong = thumbAlong.toPx(),
            tickLength = tickSpace.toPx(),
            focusPadding = focusPadding.toPx(),
        )
    }

    SwingTooltipArea(toolTipText) {
        Box(
            modifier = modifier
                .semantics {
                    progressBarRangeInfo = ProgressBarRangeInfo(current.toFloat(), semanticsRange)
                    if (!enabled) disabled()
                    setProgress { target ->
                        val newValue = target.roundToInt().coerceIn(low, high)
                        if (newValue != latestValue) {
                            keyboardValue = newValue
                            latestOnValueChange(newValue)
                        }
                        true
                    }
                }
                .focusRequester(focusRequester)
                .onFocusChanged { focused = it.isFocused }
                .onKeyEvent { event ->
                    if (!enabled || event.type != KeyEventType.KeyDown) {
                        false
                    } else {
                        val base = keyboardValue.coerceIn(low, high)
                        val pageStep = if (majorTickSpacing > 0) majorTickSpacing else (high - low).coerceAtLeast(1)
                        val next = when (event.key) {
                            Key.DirectionRight, Key.DirectionUp -> base + 1
                            Key.DirectionLeft, Key.DirectionDown -> base - 1
                            Key.PageUp -> base + pageStep
                            Key.PageDown -> base - pageStep
                            Key.MoveHome -> low
                            Key.MoveEnd -> high
                            else -> return@onKeyEvent false
                        }
                        val clamped = next.coerceIn(low, high)
                        if (clamped != base) {
                            keyboardValue = clamped
                            latestOnValueChange(clamped)
                        }
                        true
                    }
                }
                .focusable(enabled = enabled)
                .pointerInput(enabled, low, high, horizontal, paintTicks, paintLabels, thumbCross, thumbAlong, focusPadding) {
                    if (!enabled) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var measuredSize = size
                        var layout = layoutFor(measuredSize.width.toFloat(), measuredSize.height.toFloat())
                        val downAlong = if (horizontal) down.position.x else down.position.y
                        val downAcross = if (horizontal) down.position.y else down.position.x
                        val thumbAt = sliderPosition(latestValue, low, high, horizontal, layout)
                        val alongOffset = downAlong - thumbAt
                        val crossOffset = downAcross - layout.trackCenter
                        val halfAlong = layout.thumbAlong / 2f + layout.focusPadding
                        val halfCross = layout.thumbCross / 2f + layout.focusPadding
                        val onThumb = unraised && alongOffset >= -halfAlong && alongOffset < halfAlong &&
                            crossOffset >= -halfCross && crossOffset < halfCross
                        val grabOffset = if (onThumb) alongOffset else 0f
                        runCatching { focusRequester.requestFocus() }
                        keyboardValue = latestValue
                        dragging = true
                        try {
                            val applyAt: (Offset) -> Unit = { position ->
                                if (size != measuredSize) {
                                    measuredSize = size
                                    layout = layoutFor(measuredSize.width.toFloat(), measuredSize.height.toFloat())
                                }
                                val along = (if (horizontal) position.x else position.y) - grabOffset
                                val trackLength = layout.trackEnd - layout.trackStart
                                if (trackLength > 0f) {
                                    val alongFraction = (if (horizontal) {
                                        (along - layout.trackStart) / trackLength
                                    } else {
                                        (layout.trackEnd - along) / trackLength
                                    }).coerceIn(0f, 1f)
                                    val newValue = (low + alongFraction.toDouble() * (high.toLong() - low)).roundToInt().coerceIn(low, high)
                                    if (newValue != latestValue) {
                                        keyboardValue = newValue
                                        latestOnValueChange(newValue)
                                    }
                                }
                            }
                            if (!onThumb) applyAt(down.position)
                            down.consume()
                            drag(down.id) { change ->
                                applyAt(change.position)
                                change.consume()
                            }
                        } finally {
                            dragging = false
                        }
                    }
                }
                .then(if (unraised) Modifier.clipToBounds() else Modifier)
                .drawBehind {
                    drawJSlider(
                        layout = layoutFor(size.width, size.height),
                        fraction = fraction,
                        horizontal = horizontal,
                        look = look,
                        enabled = enabled,
                        focused = focused,
                        dragging = dragging,
                        paintTicks = paintTicks,
                        paintLabels = paintLabels,
                        majorTickSpacing = majorTickSpacing,
                        minorTickSpacing = minorTickSpacing,
                        min = low,
                        max = high,
                        labels = labels,
                        textMeasurer = textMeasurer,
                        labelStyle = labelStyle,
                    )
                }
                .then(rootSize),
        )
    }
}

// ---------------------------------------------------------------------------
// Geometry and painting
// ---------------------------------------------------------------------------

private data class SliderLayout(
    val trackCenter: Float,
    val trackStart: Float,
    val trackEnd: Float,
    val thumbCross: Float,
    val thumbAlong: Float,
    val tickLength: Float,
    val focusPadding: Float,
)

private fun valueFraction(value: Int, min: Int, max: Int): Float =
    if (max <= min) 0f else ((value.coerceIn(min, max).toLong() - min).toDouble() / (max.toLong() - min)).toFloat()

private fun tickValues(min: Int, max: Int, step: Int, limit: Int = 512): List<Int> {
    if (max < min) return emptyList()
    if (step <= 0) return listOf(min, max).distinct()
    val result = ArrayList<Int>()
    var value = min
    while (value <= max && result.size < limit) {
        result.add(value)
        if (value > Int.MAX_VALUE - step) break
        value += step
    }
    return result
}

private fun DrawScope.drawTrackSegment(
    startAlong: Float,
    endAlong: Float,
    horizontal: Boolean,
    center: Float,
    thickness: Float,
    color: Color,
    corner: Float,
) {
    if (endAlong <= startAlong) return
    if (horizontal) {
        drawRoundRect(
            color = color,
            topLeft = Offset(startAlong, center - thickness / 2f),
            size = Size(endAlong - startAlong, thickness),
            cornerRadius = CornerRadius(corner),
        )
    } else {
        drawRoundRect(
            color = color,
            topLeft = Offset(center - thickness / 2f, startAlong),
            size = Size(thickness, endAlong - startAlong),
            cornerRadius = CornerRadius(corner),
        )
    }
}

private fun DrawScope.drawJSlider(
    layout: SliderLayout,
    fraction: Float,
    horizontal: Boolean,
    look: SwingLookAndFeel,
    enabled: Boolean,
    focused: Boolean,
    dragging: Boolean,
    paintTicks: Boolean,
    paintLabels: Boolean,
    majorTickSpacing: Int,
    minorTickSpacing: Int,
    min: Int,
    max: Int,
    labels: List<Pair<Int, String>>,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
) {
    val center = layout.trackCenter
    val flat = look.flat
    val trackThickness = (if (flat) look.metrics.sliderTrackWidth else 6.dp).toPx()
    val trackHalf = trackThickness / 2f
    val accent = if (enabled) {
        look.colors.sliderTrack
    } else {
        look.colors.sliderTrack.mix(look.colors.controlBackground, 0.55f)
    }
    val unfilled = look.colors.sliderUnfilledTrack.takeOrElse { look.colors.progressTrack }
    val trackBase = if (enabled) unfilled else unfilled.mix(look.colors.controlBackground, 0.45f)
    val thumbFill = when {
        !enabled -> look.colors.sliderThumb.mix(look.colors.controlBackground, 0.5f)
        flat && !look.style.raisedSliderThumb && dragging -> {
            if (look.dark) look.colors.sliderThumb.lighten(0.08f) else look.colors.sliderThumb.darken(0.08f)
        }
        else -> look.colors.sliderThumb
    }
    val thumbBorder = look.colors.sliderThumbBorder
    val alongFraction = if (horizontal) fraction else 1f - fraction
    val thumbAlong = layout.trackStart + (layout.trackEnd - layout.trackStart) * alongFraction
    val thumbCenter = if (horizontal) Offset(thumbAlong, center) else Offset(center, thumbAlong)
    val stroke = 1.dp.toPx()

    // Track.
    if (flat) {
        drawTrackSegment(
            startAlong = layout.trackStart,
            endAlong = layout.trackEnd,
            horizontal = horizontal,
            center = center,
            thickness = trackThickness,
            color = trackBase,
            corner = trackHalf,
        )
        val fillStart = if (horizontal) layout.trackStart else thumbAlong
        val fillEnd = if (horizontal) thumbAlong else layout.trackEnd
        if (fillEnd > fillStart) {
            drawTrackSegment(
                startAlong = fillStart,
                endAlong = fillEnd,
                horizontal = horizontal,
                center = center,
                thickness = trackThickness,
                color = accent,
                corner = trackHalf,
            )
        }
    } else {
        val trackCorner = CornerRadius(2.dp.toPx())
        val trackRectTopLeft = if (horizontal) {
            Offset(layout.trackStart, center - trackHalf)
        } else {
            Offset(center - trackHalf, layout.trackStart)
        }
        val trackRectSize = if (horizontal) {
            Size(layout.trackEnd - layout.trackStart, trackThickness)
        } else {
            Size(trackThickness, layout.trackEnd - layout.trackStart)
        }
        drawRoundRect(
            color = trackBase,
            topLeft = trackRectTopLeft,
            size = trackRectSize,
            cornerRadius = trackCorner,
        )
        val fillStart = if (horizontal) layout.trackStart else thumbAlong
        val fillEnd = if (horizontal) thumbAlong else layout.trackEnd
        if (fillEnd > fillStart) {
            val fillTopLeft = if (horizontal) {
                Offset(fillStart, center - trackHalf)
            } else {
                Offset(center - trackHalf, fillStart)
            }
            val fillSize = if (horizontal) {
                Size(fillEnd - fillStart, trackThickness)
            } else {
                Size(trackThickness, fillEnd - fillStart)
            }
            val fillBrush = if (horizontal) {
                Brush.verticalGradient(
                    0f to look.colors.controlHighlight,
                    0.5f to look.colors.tabSelectedBackground,
                    1f to look.colors.scrollbarThumb,
                )
            } else {
                Brush.horizontalGradient(
                    0f to look.colors.controlHighlight,
                    1f to look.colors.scrollbarThumb,
                )
            }
            drawRoundRect(
                brush = fillBrush,
                topLeft = fillTopLeft,
                size = fillSize,
                cornerRadius = trackCorner,
            )
            if (horizontal) {
                drawLine(
                    color = look.colors.accent,
                    start = Offset(fillStart, center - trackHalf + stroke / 2f),
                    end = Offset(fillEnd, center - trackHalf + stroke / 2f),
                    strokeWidth = stroke,
                )
                drawLine(
                    color = look.colors.accent,
                    start = Offset(fillStart, center + trackHalf - stroke / 2f),
                    end = Offset(fillEnd, center + trackHalf - stroke / 2f),
                    strokeWidth = stroke,
                )
            } else {
                drawLine(
                    color = look.colors.accent,
                    start = Offset(center - trackHalf + stroke / 2f, fillStart),
                    end = Offset(center - trackHalf + stroke / 2f, fillEnd),
                    strokeWidth = stroke,
                )
                drawLine(
                    color = look.colors.accent,
                    start = Offset(center + trackHalf - stroke / 2f, fillStart),
                    end = Offset(center + trackHalf - stroke / 2f, fillEnd),
                    strokeWidth = stroke,
                )
            }
        }
        drawRoundRect(
            color = look.colors.controlDarkShadow,
            topLeft = trackRectTopLeft,
            size = trackRectSize,
            cornerRadius = trackCorner,
            style = Stroke(width = stroke),
        )
    }

    // Ticks.
    if (paintTicks) {
        val tickColor = when {
            !enabled -> look.colors.disabledForeground
            flat && thumbBorder.alpha > 0f -> thumbBorder
            flat -> look.colors.disabledForeground
            else -> look.colors.controlDarkShadow
        }
        val majorValues = if (majorTickSpacing > 0) {
            tickValues(min, max, majorTickSpacing)
        } else {
            listOf(min, max).distinct()
        }
        val majorSet = majorValues.toSet()
        val gap = if (flat && !look.style.raisedSliderThumb) {
            maxOf(layout.thumbCross / 2f + layout.focusPadding, trackHalf)
        } else trackHalf + 1.dp.toPx()
        val minorLength = (layout.tickLength * 0.5f).coerceAtLeast(2.dp.toPx())
        if (minorTickSpacing > 0) {
            for (tick in tickValues(min, max, minorTickSpacing)) {
                if (tick !in majorSet) {
                    val along = sliderPosition(tick, min, max, horizontal, layout)
                    if (horizontal) {
                        drawLine(
                            color = tickColor,
                            start = Offset(along, center + gap),
                            end = Offset(along, center + gap + minorLength),
                            strokeWidth = stroke,
                        )
                    } else {
                        drawLine(
                            color = tickColor,
                            start = Offset(center + gap, along),
                            end = Offset(center + gap + minorLength, along),
                            strokeWidth = stroke,
                        )
                    }
                }
            }
        }
        for (tick in majorValues) {
            val along = sliderPosition(tick, min, max, horizontal, layout)
            if (horizontal) {
                drawLine(
                    color = tickColor,
                    start = Offset(along, center + gap),
                    end = Offset(along, center + gap + layout.tickLength),
                    strokeWidth = stroke,
                )
            } else {
                drawLine(
                    color = tickColor,
                    start = Offset(center + gap, along),
                    end = Offset(center + gap + layout.tickLength, along),
                    strokeWidth = stroke,
                )
            }
        }
    }

    // Labels.
    if (paintLabels && labels.isNotEmpty()) {
        labels.forEach { (labelValue, text) ->
            if (text.isEmpty()) return@forEach
            val result = textMeasurer.measure(
                text = text,
                style = labelStyle,
                softWrap = false,
                maxLines = 1,
                density = this,
            )
            val along = sliderPosition(labelValue, min, max, horizontal, layout)
            if (horizontal) {
                val maxX = (size.width - result.size.width).coerceAtLeast(0f)
                val x = (along - result.size.width / 2f).coerceIn(0f, maxX)
                val y = (center + layout.thumbCross / 2f + layout.focusPadding + (if (paintTicks) layout.tickLength else 0f) + 2.dp.toPx())
                    .coerceAtMost((size.height - result.size.height).coerceAtLeast(0f))
                drawText(result, topLeft = Offset(x, y))
            } else {
                val maxY = (size.height - result.size.height).coerceAtLeast(0f)
                val y = (along - result.size.height / 2f).coerceIn(0f, maxY)
                val x = (center + layout.thumbCross / 2f + layout.focusPadding + (if (paintTicks) layout.tickLength else 0f) + 3.dp.toPx())
                    .coerceAtMost((size.width - result.size.width).coerceAtLeast(0f))
                drawText(result, topLeft = Offset(x, y))
            }
        }
    }

    // Thumb.
    if (flat) {
        val radius = layout.thumbCross / 2f
        val raised = look.style.raisedSliderThumb
        if (raised) {
            drawCircle(
                color = Color.Black.copy(alpha = if (dragging) 0.18f else 0.10f),
                radius = radius + 1.dp.toPx(),
                center = thumbCenter + Offset(0f, 1.dp.toPx()),
            )
        } else if (focused) {
            drawCircle(look.colors.focusColor, radius + layout.focusPadding, thumbCenter)
        }
        drawCircle(color = thumbFill, radius = radius, center = thumbCenter)
        if (thumbBorder.alpha > 0f) {
            drawCircle(
                color = if (enabled) thumbBorder else look.colors.disabledForeground,
                radius = if (raised) radius else (radius - stroke / 2f).coerceAtLeast(0f),
                center = thumbCenter,
                style = Stroke(width = stroke),
            )
        }
        if (raised && focused) {
            drawCircle(
                color = look.colors.focusColor,
                radius = radius + 2.dp.toPx(),
                center = thumbCenter,
                style = Stroke(width = stroke),
            )
        }
    } else {
        val width = if (horizontal) layout.thumbAlong else layout.thumbCross
        val height = if (horizontal) layout.thumbCross else layout.thumbAlong
        val topLeft = Offset(thumbCenter.x - width / 2f, thumbCenter.y - height / 2f)
        val corner = CornerRadius(1.dp.toPx())
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    look.colors.tabSelectedBackground,
                    look.colors.controlHighlight,
                    look.colors.tabSelectedBackground,
                ),
                startY = topLeft.y,
                endY = topLeft.y + height,
            ),
            topLeft = topLeft,
            size = Size(width, height),
            cornerRadius = corner,
        )
        drawRoundRect(
            color = look.colors.foreground,
            topLeft = topLeft,
            size = Size(width, height),
            cornerRadius = corner,
            style = Stroke(width = stroke),
        )
        if (focused) {
            val ring = 2.dp.toPx()
            drawRoundRect(
                color = look.colors.focusColor,
                topLeft = Offset(topLeft.x - ring, topLeft.y - ring),
                size = Size(width + ring * 2f, height + ring * 2f),
                cornerRadius = CornerRadius(5.dp.toPx()),
                style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.5f, 1.5f))),
            )
        }
    }
}

private fun sliderPosition(
    value: Int,
    min: Int,
    max: Int,
    horizontal: Boolean,
    layout: SliderLayout,
): Float {
    val fraction = valueFraction(value, min, max)
    val span = layout.trackEnd - layout.trackStart
    return if (horizontal) {
        layout.trackStart + fraction * span
    } else {
        layout.trackEnd - fraction * span
    }
}
