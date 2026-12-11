package cn.enaium.swing.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingGlyph
import cn.enaium.swing.internal.SwingGlyphKind
import cn.enaium.swing.internal.SwingHtmlText
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.theme.darken
import cn.enaium.swing.theme.lighten
import cn.enaium.swing.theme.mix

/** A Swing checkbox. Selection is hoisted to the caller, like `setSelected`. */
@Composable
fun JCheckBox(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val metrics = look.metrics
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    var focused by remember { mutableStateOf(false) }
    val size = metrics.checkboxSize
    val corner = if (look.flat) 3.dp else 0.dp
    val filled = look.style.filledSelectionControls && checked

    val fill = when {
        !enabled -> colors.background
        filled -> when {
            pressed -> colors.accent.darken(0.1f)
            hovered -> colors.accent.lighten(0.05f)
            else -> colors.accent
        }

        pressed -> colors.buttonPressedBackground
        hovered -> if (look.flat) colors.buttonHoverBackground else colors.fieldBackground
        else -> colors.fieldBackground
    }
    val borderColor = when {
        !enabled -> colors.border.mix(colors.background, 0.6f)
        filled -> colors.accent
        hovered || (look.flat && focused) -> colors.fieldFocusedBorder
        else -> if (look.flat) colors.border else colors.fieldBorder
    }
    val markColor = when {
        !enabled -> colors.disabledForeground
        filled -> Color.White
        look.flat -> colors.accent
        else -> colors.foreground
    }
    val fillBrush: Brush = if (!look.flat && !filled) {
        val hoverShift = if (enabled && hovered) 0.10f else 0f
        Brush.verticalGradient(
            0f to colors.buttonGradientStart.lighten(hoverShift),
            0.35f to colors.buttonGradientHighlight,
            1f to colors.buttonGradientEnd.lighten(hoverShift),
        )
    } else {
        SolidColor(fill)
    }

    SwingTooltipArea(toolTipText, modifier) {
        Row(
            modifier = Modifier
                .heightIn(min = metrics.controlHeight)
                .onFocusChanged { focused = it.isFocused }
                .focusable(enabled)
                .onKeyEvent { event ->
                    if (enabled && event.type == KeyEventType.KeyUp &&
                        (event.key == Key.Spacebar || event.key == Key.Enter || event.key == Key.NumPadEnter)
                    ) {
                        onCheckedChange(!checked)
                        true
                    } else {
                        false
                    }
                }
                .toggleable(
                    value = checked,
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Checkbox,
                    onValueChange = onCheckedChange,
                )
                .padding(horizontal = 2.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(size)
                    .drawBehind {
                        val stroke = 1.dp.toPx()
                        val nativeInset = if (look.flat) stroke else 2.dp.toPx()
                        val radius = corner.toPx()
                        drawRoundRect(
                            brush = fillBrush,
                            topLeft = Offset.Zero,
                            size = this.size,
                            cornerRadius = CornerRadius(radius, radius),
                        )
                        if (!look.flat && !filled) {
                            drawLine(
                                colors.controlHighlight,
                                Offset(nativeInset, nativeInset),
                                Offset(this.size.width - nativeInset, nativeInset),
                                stroke,
                            )
                            drawLine(
                                colors.controlHighlight,
                                Offset(nativeInset, nativeInset),
                                Offset(nativeInset, this.size.height - nativeInset),
                                stroke,
                            )
                            drawLine(
                                colors.controlShadow,
                                Offset(nativeInset, this.size.height - nativeInset),
                                Offset(this.size.width - nativeInset, this.size.height - nativeInset),
                                stroke,
                            )
                            drawLine(
                                colors.controlShadow,
                                Offset(this.size.width - nativeInset, nativeInset),
                                Offset(this.size.width - nativeInset, this.size.height - nativeInset),
                                stroke,
                            )
                        }
                        drawRoundRect(
                            color = borderColor,
                            topLeft = Offset(stroke / 2f, stroke / 2f),
                            size = Size(this.size.width - stroke, this.size.height - stroke),
                            cornerRadius = CornerRadius(
                                (radius - stroke / 2f).coerceAtLeast(0f),
                                (radius - stroke / 2f).coerceAtLeast(0f),
                            ),
                            style = Stroke(if (look.flat) stroke else 1.5f * stroke),
                        )
                        if (focused && enabled) {
                            drawRoundRect(
                                color = colors.focusColor,
                                topLeft = Offset(-1.dp.toPx(), -1.dp.toPx()),
                                size = Size(this.size.width + 2.dp.toPx(), this.size.height + 2.dp.toPx()),
                                cornerRadius = CornerRadius(radius + 1.dp.toPx(), radius + 1.dp.toPx()),
                                style = Stroke(
                                    width = if (look.flat) look.metrics.focusWidth.toPx() else 1.dp.toPx(),
                                    pathEffect = if (look.flat) null else PathEffect.dashPathEffect(floatArrayOf(1.5f, 1.5f)),
                                ),
                            )
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (checked) {
                    SwingGlyph(
                        kind = SwingGlyphKind.Check,
                        color = markColor,
                        size = size - if (look.flat) 2.dp else 4.dp,
                        strokeWidth = if (look.flat) 1.6.dp else 1.8.dp,
                    )
                }
            }
            if (text.isNotEmpty()) {
                SwingHtmlText(
                    text = text,
                    color = if (enabled) colors.foreground else colors.disabledForeground,
                    fontWeight = metrics.fontWeight,
                )
            }
        }
    }
}
