package cn.enaium.swing.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.theme.SwingColors
import cn.enaium.swing.theme.SwingLookAndFeel
import cn.enaium.swing.theme.isDarkColor
import cn.enaium.swing.theme.lighten
import cn.enaium.swing.theme.mix
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * A Swing progress bar.
 *
 * Determinate bars clamp [value] to the supplied bounds. Indeterminate bars
 * expose indeterminate progress and paint a moving block. The string is either
 * supplied through [string] or the rounded percentage for determinate progress.
 */
@Composable
fun JProgressBar(
    value: Int,
    modifier: Modifier = Modifier,
    min: Int = 0,
    max: Int = 100,
    orientation: SwingOrientation = SwingOrientation.Horizontal,
    indeterminate: Boolean = false,
    stringPainted: Boolean = false,
    string: String? = null,
    enabled: Boolean = true,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val horizontal = orientation == SwingOrientation.Horizontal
    val low = minOf(min, max)
    val high = maxOf(min, max)
    val current = value.coerceIn(low, high)
    val span = high.toLong() - low
    val fraction = if (span == 0L) 0f else ((current.toLong() - low).toDouble() / span).toFloat()

    val barThickness = if (stringPainted) 20.dp else look.metrics.progressHeight
    val rootSize = if (horizontal) {
        Modifier.defaultMinSize(minWidth = look.metrics.progressLength, minHeight = barThickness)
    } else {
        Modifier.defaultMinSize(minWidth = barThickness, minHeight = look.metrics.progressLength)
    }

    val indeterminatePhase = if (indeterminate) {
        val cycleMillis = look.metrics.progressCycleMillis.coerceAtLeast(1)
        key(cycleMillis) {
            val transition = rememberInfiniteTransition(label = "swing-progress-indeterminate")
            transition.animateFloat(
                initialValue = 0f,
                targetValue = 2f,
                animationSpec = infiniteRepeatable(tween(durationMillis = cycleMillis, easing = LinearEasing)),
                label = "swing-progress-phase",
            )
        }
    } else {
        null
    }

    val label = when {
        !stringPainted -> ""
        string != null -> string
        indeterminate -> "..."
        else -> "${(fraction * 100).roundToInt()}%"
    }
    val textMeasurer = if (label.isNotEmpty()) rememberTextMeasurer() else null
    val rangeInfo = when {
        indeterminate -> ProgressBarRangeInfo.Indeterminate
        low.toFloat() < high.toFloat() -> ProgressBarRangeInfo(current.toFloat(), low.toFloat()..high.toFloat())
        // A singleton or two bounds that round to the same Float need a representable range.
        else -> ProgressBarRangeInfo(fraction, 0f..1f)
    }

    SwingTooltipArea(toolTipText) {
        Box(
            modifier = modifier
                .semantics {
                    progressBarRangeInfo = rangeInfo
                    if (!enabled) disabled()
                }
                .paintProgressBar(fraction, indeterminatePhase, horizontal, look, enabled, label, textMeasurer)
                .then(rootSize),
        )
    }
}

private fun Modifier.paintProgressBar(
    fraction: Float,
    indeterminatePhase: State<Float>?,
    horizontal: Boolean,
    look: SwingLookAndFeel,
    enabled: Boolean,
    label: String,
    textMeasurer: TextMeasurer?,
): Modifier = drawWithCache {
    val colors = look.colors
    val track = if (enabled) colors.progressTrack else colors.progressTrack.mix(colors.controlBackground, 0.45f)
    val fill = if (enabled) colors.progressBar else colors.progressBar.mix(colors.controlBackground, 0.55f)
    val inset = if (look.flat) 0f else 1.dp.toPx()
    val innerSize = Size(
        (size.width - 2 * inset).coerceAtLeast(0f),
        (size.height - 2 * inset).coerceAtLeast(0f),
    )
    val length = if (horizontal) innerSize.width else innerSize.height
    val thickness = if (horizontal) innerSize.height else innerSize.width
    val fillLength = when {
        indeterminatePhase == null -> length * fraction
        look.flat -> (length * 0.3f).coerceAtLeast(thickness).coerceAtMost(length)
        else -> (length * 0.28f).coerceAtLeast(4 * inset).coerceAtMost(length)
    }
    val travel = length - fillLength
    val fillSize = if (horizontal) Size(fillLength, thickness) else Size(thickness, fillLength)
    val corner = CornerRadius(thickness / 2)
    val highlight = if (!look.flat && indeterminatePhase != null && horizontal) fill.lighten(0.25f) else colors.accent

    val layout = textMeasurer?.measure(
        text = label,
        style = TextStyle(
            fontFamily = look.metrics.fontFamily,
            fontSize = look.metrics.fontSize,
            fontWeight = if (look.flat) null else look.metrics.fontWeight,
        ),
        softWrap = false,
        maxLines = 1,
        density = this,
    )
    val textColor = when {
        !enabled -> colors.disabledForeground
        look.flat -> colors.foreground
        else -> colors.accent
    }
    val filledTextColor = when {
        layout == null || !enabled || !look.flat -> textColor
        fill.isDarkColor() -> Color.White
        else -> Color.Black
    }
    val textClip = if (filledTextColor != textColor && fillLength > 0f) {
        Path().apply { addRoundRect(RoundRect(Rect(Offset.Zero, fillSize), corner)) }
    } else null

    onDrawBehind {
        val start = when {
            indeterminatePhase != null -> travel * (1f - abs(1f - indeterminatePhase.value))
            horizontal -> 0f
            else -> travel
        }
        val fillOrigin = if (horizontal) Offset(inset + start, inset) else Offset(inset, inset + start)
        if (look.flat) {
            drawRoundRect(track, cornerRadius = corner)
            if (fillLength > 0f) drawRoundRect(fill, fillOrigin, fillSize, corner)
        } else {
            drawMetalProgress(
                colors, track, fill, inset, innerSize, fillOrigin, fillSize,
                horizontal = horizontal, highlight = highlight, indeterminate = indeterminatePhase != null,
            )
        }

        if (layout != null) {
            if (textClip == null) {
                drawProgressLabel(layout, textColor, center, horizontal)
            } else {
                translate(fillOrigin.x, fillOrigin.y) {
                    val labelCenter = center - fillOrigin
                    clipPath(textClip, ClipOp.Difference) {
                        drawProgressLabel(layout, textColor, labelCenter, horizontal)
                    }
                    clipPath(textClip) { drawProgressLabel(layout, filledTextColor, labelCenter, horizontal) }
                }
            }
        }
    }
}

private fun DrawScope.drawMetalProgress(
    colors: SwingColors,
    track: Color,
    fill: Color,
    inset: Float,
    innerSize: Size,
    fillOrigin: Offset,
    fillSize: Size,
    horizontal: Boolean,
    highlight: Color,
    indeterminate: Boolean,
) {
    drawRect(colors.controlDarkShadow)
    drawRect(track, Offset(inset, inset), innerSize)
    if (!fillSize.isEmpty()) {
        clipRect(inset, inset, inset + innerSize.width, inset + innerSize.height) {
            if (indeterminate) {
                val radius = minOf(fillSize.width, fillSize.height) / 2f
                drawRoundRect(fill, fillOrigin, fillSize, CornerRadius(radius))
                if (horizontal) {
                    val y = fillOrigin.y + inset / 2f
                    drawLine(highlight, Offset(fillOrigin.x + radius, y), Offset(fillOrigin.x + fillSize.width - radius, y), inset)
                }
            } else {
                drawRect(fill, fillOrigin, fillSize)
                val end = if (horizontal) Offset(fillSize.width, 0f) else Offset(0f, fillSize.height)
                drawLine(highlight, fillOrigin, fillOrigin + end, inset)
            }
        }
    }
    drawLine(colors.controlShadow, Offset(inset, inset), Offset(size.width - inset, inset), inset)
    drawLine(colors.controlShadow, Offset(inset, inset), Offset(inset, size.height - inset), inset)
}

private fun DrawScope.drawProgressLabel(layout: TextLayoutResult, color: Color, pivot: Offset, horizontal: Boolean) {
    val topLeft = Offset(pivot.x - layout.size.width / 2f, pivot.y - layout.size.height / 2f)
    if (horizontal) {
        drawText(layout, color = color, topLeft = topLeft)
    } else {
        rotate(90f, pivot) { drawText(layout, color = color, topLeft = topLeft) }
    }
}
