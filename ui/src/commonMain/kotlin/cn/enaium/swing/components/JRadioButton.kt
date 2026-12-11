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
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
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
import cn.enaium.swing.internal.SwingHtmlText
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.theme.darken
import cn.enaium.swing.theme.lighten
import cn.enaium.swing.theme.mix

/** A Swing radio button. Grouping/state is hoisted to the caller. */
@Composable
fun JRadioButton(
    text: String,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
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
    val size = metrics.radioSize
    val filled = look.style.filledSelectionControls

    val fill = when {
        !enabled -> colors.background
        filled && selected -> if (pressed) colors.accent.darken(0.1f) else colors.accent
        pressed -> colors.buttonPressedBackground
        hovered -> if (look.flat) colors.buttonHoverBackground else colors.fieldBackground
        else -> colors.fieldBackground
    }
    val borderColor = when {
        !enabled -> colors.border.mix(colors.background, 0.6f)
        look.flat && selected -> colors.accent
        hovered || (look.flat && focused) -> colors.fieldFocusedBorder
        else -> if (look.flat) colors.border else colors.fieldBorder
    }
    val dotColor = when {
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
                        if (!selected) onSelectedChange(true)
                        true
                    } else {
                        false
                    }
                }
                .selectable(
                    selected = selected,
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.RadioButton,
                    onClick = { if (!selected) onSelectedChange(true) },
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
                        drawCircle(
                            brush = fillBrush,
                            radius = this.size.minDimension / 2f,
                            center = center,
                        )
                        drawCircle(
                            color = borderColor,
                            radius = (this.size.minDimension - stroke) / 2f,
                            center = center,
                            style = Stroke(stroke),
                        )
                        if (selected) {
                            drawCircle(
                                color = dotColor,
                                radius = this.size.minDimension * if (look.style.filledSelectionControls) 0.27f else 0.32f,
                                center = center,
                            )
                        }
                        if (focused && enabled) {
                            drawCircle(
                                color = colors.focusColor,
                                radius = this.size.minDimension / 2f + 1.dp.toPx(),
                                center = center,
                                style = Stroke(
                                    width = if (look.flat) look.metrics.focusWidth.toPx() else 1.dp.toPx(),
                                    pathEffect = if (look.flat) null else PathEffect.dashPathEffect(floatArrayOf(1.5f, 1.5f)),
                                ),
                            )
                        }
                    },
            )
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
