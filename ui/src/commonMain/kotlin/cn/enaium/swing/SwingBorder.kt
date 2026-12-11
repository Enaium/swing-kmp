package cn.enaium.swing

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/** Title placement for [SwingBorder.Titled]. */
enum class SwingTitlePosition { TopLeft, TopCenter, TopRight }

/**
 * Swing-compatible borders.
 *
 * Borders are drawn by [swingBorder], which also reserves the space required by
 * the border (title height, insets, etc.).
 */
sealed interface SwingBorder {
    data object None : SwingBorder

    data class Empty(
        val top: Dp = 0.dp,
        val right: Dp = 0.dp,
        val bottom: Dp = 0.dp,
        val left: Dp = 0.dp,
    ) : SwingBorder

    data class Line(
        val color: Color? = null,
        val thickness: Dp = 1.dp,
        val rounded: Boolean = false,
    ) : SwingBorder

    data class Bevel(val raised: Boolean = true) : SwingBorder

    data object Etched : SwingBorder

    data class Matte(val color: Color, val thickness: Dp = 1.dp) : SwingBorder

    data class Titled(
        val title: String,
        val position: SwingTitlePosition = SwingTitlePosition.TopLeft,
        val border: SwingBorder = Line(),
        val color: Color? = null,
        val fontSize: TextUnit? = null,
    ) : SwingBorder

    data class Compound(
        val outer: SwingBorder,
        val inner: SwingBorder,
    ) : SwingBorder
}

/** Common Swing border presets. */
object SwingBorders {
    val None: SwingBorder = SwingBorder.None
    fun line(color: Color? = null, thickness: Dp = 1.dp) = SwingBorder.Line(color, thickness)
    fun titled(title: String, border: SwingBorder = SwingBorder.Line()) =
        SwingBorder.Titled(title, border = border)

    fun empty(top: Dp = 0.dp, right: Dp = 0.dp, bottom: Dp = 0.dp, left: Dp = 0.dp) =
        SwingBorder.Empty(top, right, bottom, left)
}

/**
 * Draws [border] around and inside this modifier and reserves layout space for
 * it. Borders use the active look and feel for default colors and font.
 */
@Composable
fun Modifier.swingBorder(border: SwingBorder?): Modifier {
    if (border == null || border == SwingBorder.None) return this
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val metrics = look.metrics
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    var insetTop = 0.dp
    var insetRight = 0.dp
    var insetBottom = 0.dp
    var insetLeft = 0.dp
    var titleTop = 0.dp
    var titleHeight = 0.dp

    fun measureInsets(value: SwingBorder) {
        when (value) {
            SwingBorder.None -> Unit
            is SwingBorder.Empty -> {
                insetTop += value.top
                insetRight += value.right
                insetBottom += value.bottom
                insetLeft += value.left
            }

            is SwingBorder.Line -> {
                val thickness = value.thickness.coerceAtLeast(1.dp)
                insetTop += thickness
                insetRight += thickness
                insetBottom += thickness
                insetLeft += thickness
            }

            is SwingBorder.Bevel, SwingBorder.Etched -> {
                insetTop += 2.dp
                insetRight += 2.dp
                insetBottom += 2.dp
                insetLeft += 2.dp
            }

            is SwingBorder.Matte -> {
                val thickness = value.thickness.coerceAtLeast(1.dp)
                insetTop += thickness
                insetRight += thickness
                insetBottom += thickness
                insetLeft += thickness
            }

            is SwingBorder.Titled -> {
                titleHeight = with(density) { (metrics.fontSize.toDp()) } + 6.dp
                titleTop = titleHeight
                insetTop += titleHeight + 2.dp
                insetRight += 6.dp
                insetBottom += 4.dp
                insetLeft += 6.dp
                measureInsets(value.border)
            }

            is SwingBorder.Compound -> {
                measureInsets(value.outer)
                measureInsets(value.inner)
            }
        }
    }
    measureInsets(border)

    val borderModifier = drawWithCache {
        val stroke = with(density) { 1.dp.toPx() }
        val titleStyle = TextStyle(
            color = colors.foreground,
            fontSize = metrics.fontSize,
            fontFamily = metrics.fontFamily,
        )
        val titleLayout = when (border) {
            is SwingBorder.Titled -> textMeasurer.measure(
                text = border.title,
                style = titleStyle.copy(
                    color = border.color ?: colors.foreground,
                    fontSize = border.fontSize ?: metrics.fontSize,
                ),
            )

            else -> null
        }
        val titleHeightPx = with(density) { titleHeight.toPx() }

        onDrawBehind {
            fun drawBorder(value: SwingBorder, depth: Int = 0) {
                val inset = with(density) { depth.dp.toPx() }
                val topLeft = Offset(inset, inset)
                val size = Size(
                    (this.size.width - inset * 2).coerceAtLeast(0f),
                    (this.size.height - inset * 2).coerceAtLeast(0f),
                )
                when (value) {
                    SwingBorder.None -> Unit
                    is SwingBorder.Empty -> Unit
                    is SwingBorder.Line -> {
                        val thickness = with(density) { value.thickness.toPx() }
                        val color = value.color ?: colors.border
                        if (value.rounded) {
                            drawRoundRect(
                                color = color,
                                topLeft = topLeft,
                                size = size,
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                                    with(density) { metrics.cornerRadius.toPx() },
                                ),
                                style = Stroke(width = thickness),
                            )
                        } else {
                            drawRect(
                                color = color,
                                topLeft = topLeft,
                                size = size,
                                style = Stroke(width = thickness),
                            )
                        }
                    }

                    is SwingBorder.Bevel -> {
                        val light = colors.controlHighlight
                        val dark = colors.controlDarkShadow
                        val topColor = if (value.raised) light else dark
                        val bottomColor = if (value.raised) dark else light
                        drawLine(topColor, topLeft, Offset(topLeft.x + size.width, topLeft.y), stroke)
                        drawLine(topColor, topLeft, Offset(topLeft.x, topLeft.y + size.height), stroke)
                        drawLine(bottomColor, Offset(topLeft.x, topLeft.y + size.height), Offset(topLeft.x + size.width, topLeft.y + size.height), stroke)
                        drawLine(bottomColor, Offset(topLeft.x + size.width, topLeft.y), Offset(topLeft.x + size.width, topLeft.y + size.height), stroke)
                        val inner = Offset(topLeft.x + stroke, topLeft.y + stroke)
                        val innerSize = Size((size.width - stroke * 2).coerceAtLeast(0f), (size.height - stroke * 2).coerceAtLeast(0f))
                        drawLine(colors.controlShadow, inner, Offset(inner.x + innerSize.width, inner.y), stroke)
                        drawLine(colors.controlShadow, inner, Offset(inner.x, inner.y + innerSize.height), stroke)
                    }

                    SwingBorder.Etched -> {
                        drawRect(colors.controlDarkShadow, topLeft, size, style = Stroke(stroke))
                        val inner = Offset(topLeft.x + stroke, topLeft.y + stroke)
                        drawRect(
                            colors.controlHighlight,
                            inner,
                            Size((size.width - stroke * 2).coerceAtLeast(0f), (size.height - stroke * 2).coerceAtLeast(0f)),
                            style = Stroke(stroke),
                        )
                    }

                    is SwingBorder.Matte -> {
                        drawRect(value.color, topLeft, size, style = Stroke(with(density) { value.thickness.toPx() }))
                    }

                    is SwingBorder.Titled -> {
                        val lineY = titleHeightPx / 2f
                        val borderColor = value.color ?: colors.border
                        drawLine(
                            borderColor,
                            Offset(0f, lineY),
                            Offset(size.width, lineY),
                            with(density) { 1.dp.toPx() },
                        )
                        drawBorder(value.border, depth + 1)
                    }

                    is SwingBorder.Compound -> {
                        drawBorder(value.outer, depth)
                        drawBorder(value.inner, depth + 1)
                    }
                }
            }
            drawBorder(border)
            if (border is SwingBorder.Titled && titleLayout != null) {
                val textWidth = titleLayout.size.width.toFloat()
                val x = when (border.position) {
                    SwingTitlePosition.TopLeft -> with(density) { 10.dp.toPx() }
                    SwingTitlePosition.TopCenter -> (size.width - textWidth) / 2f
                    SwingTitlePosition.TopRight -> size.width - textWidth - with(density) { 10.dp.toPx() }
                }
                val y = (titleHeightPx - titleLayout.size.height) / 2f
                drawRect(
                    color = colors.panelBackground,
                    topLeft = Offset(x - with(density) { 3.dp.toPx() }, y - 1f),
                    size = Size(textWidth + with(density) { 6.dp.toPx() }, titleLayout.size.height.toFloat() + 2f),
                )
                drawText(titleLayout, topLeft = Offset(x, y))
            }
        }
    }

    return this
        .then(borderModifier)
        .then(
            BorderPadding(
                top = insetTop,
                right = insetRight,
                bottom = insetBottom,
                left = insetLeft,
            ),
        )
}

private data class BorderPadding(
    val top: Dp,
    val right: Dp,
    val bottom: Dp,
    val left: Dp,
) : LayoutModifier {
    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val topPx = top.roundToPx()
        val rightPx = right.roundToPx()
        val bottomPx = bottom.roundToPx()
        val leftPx = left.roundToPx()
        val horizontal = leftPx + rightPx
        val vertical = topPx + bottomPx
        val childMinWidth = if (constraints.hasBoundedWidth) {
            (constraints.minWidth - horizontal).coerceAtLeast(0)
        } else {
            0
        }
        val childMinHeight = if (constraints.hasBoundedHeight) {
            (constraints.minHeight - vertical).coerceAtLeast(0)
        } else {
            0
        }
        val childMaxWidth = if (constraints.hasBoundedWidth) {
            (constraints.maxWidth - horizontal).coerceAtLeast(childMinWidth)
        } else {
            constraints.maxWidth
        }
        val childMaxHeight = if (constraints.hasBoundedHeight) {
            (constraints.maxHeight - vertical).coerceAtLeast(childMinHeight)
        } else {
            constraints.maxHeight
        }
        val placeable = measurable.measure(
            Constraints(
                maxWidth = childMaxWidth,
                maxHeight = childMaxHeight,
                minWidth = childMinWidth,
                minHeight = childMinHeight,
            ),
        )
        return layout(placeable.width + leftPx + rightPx, placeable.height + topPx + bottomPx) {
            placeable.place(leftPx, topPx)
        }
    }
}
