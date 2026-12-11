package cn.enaium.swing.internal

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * Shared title-bar chrome for Swing top-level windows and internal frames.
 *
 * Paints the themed title background, the window icon, the title text and an
 * optional close button. Gestures (dragging, selection) are supplied by the
 * caller through [modifier] and [contentModifier] so each window type can
 * implement its own native behaviour.
 *
 * @param active whether the window is focused; inactive windows use the
 *   inactive title colors.
 * @param closable whether the close glyph is shown.
 * @param showIcon whether the small themed window icon is shown.
 * @param contentModifier applied inside the bar, e.g. a drag gesture.
 */
@Composable
internal fun SwingWindowChrome(
    title: String,
    modifier: Modifier = Modifier,
    active: Boolean = true,
    closable: Boolean = true,
    showIcon: Boolean = true,
    onClose: () -> Unit = {},
    height: Dp = 26.dp,
    titleFontSize: TextUnit = LocalSwingLookAndFeel.current.metrics.fontSize,
    contentModifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val background = if (active) colors.titleBarBackground else colors.titleBarInactiveBackground
    val foreground = if (active) colors.titleBarForeground else colors.titleBarInactiveForeground

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(background)
            .then(contentModifier)
            .drawBehind {
                val stroke = 1.dp.toPx()
                drawLine(
                    color = colors.windowBorder,
                    start = Offset(0f, size.height - stroke / 2f),
                    end = Offset(size.width, size.height - stroke / 2f),
                    strokeWidth = stroke,
                )
                if (!look.flat) {
                    drawLine(
                        color = colors.controlHighlight,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = stroke,
                    )
                }
            }
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (showIcon) {
            WindowIcon(foreground)
        }
        SwingText(
            text = title,
            color = foreground,
            fontSize = titleFontSize,
            fontWeight = look.metrics.fontWeight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (closable) {
            WindowCloseGlyph(foreground, onClose)
        }
    }
}

@Composable
private fun WindowIcon(color: Color) {
    Canvas(Modifier.size(12.dp)) {
        drawRect(color = color.copy(alpha = 0.22f))
        drawRect(
            color = color.copy(alpha = 0.65f),
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}

@Composable
private fun WindowCloseGlyph(color: Color, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .size(16.dp)
            .background(
                color = if (hovered) color.copy(alpha = 0.16f) else Color.Transparent,
                shape = RoundedCornerShape(2.dp),
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        SwingGlyph(
            kind = SwingGlyphKind.Cross,
            color = color,
            size = 9.dp,
            strokeWidth = 1.2.dp,
        )
    }
}
