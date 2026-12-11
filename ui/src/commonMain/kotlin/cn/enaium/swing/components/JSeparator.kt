package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A Swing separator. Native Metal paints a two-pixel etched line; flat themes
 * use a one-pixel inset line.
 */
@Composable
fun JSeparator(
    modifier: Modifier = Modifier,
    orientation: SwingOrientation = SwingOrientation.Horizontal,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val inset = if (look.flat) 3.dp else 0.dp
    val thickness = if (look.flat) 1.dp else 2.dp
    val etched = Modifier.drawBehind {
        val stroke = 1.dp.toPx()
        val shadow = if (look.dark) colors.controlShadow else Color(0xFFB8CFE5)
        val highlight = if (look.dark) colors.controlDarkShadow else colors.controlHighlight
        if (orientation == SwingOrientation.Horizontal) {
            drawLine(shadow, Offset(0f, stroke / 2f), Offset(size.width, stroke / 2f), stroke)
            drawLine(
                highlight,
                Offset(0f, size.height - stroke / 2f),
                Offset(size.width, size.height - stroke / 2f),
                stroke,
            )
        } else {
            drawLine(shadow, Offset(stroke / 2f, 0f), Offset(stroke / 2f, size.height), stroke)
            drawLine(
                highlight,
                Offset(size.width - stroke / 2f, 0f),
                Offset(size.width - stroke / 2f, size.height),
                stroke,
            )
        }
    }
    if (orientation == SwingOrientation.Horizontal) {
        Box(
            modifier
                .fillMaxWidth()
                .height(thickness)
                .padding(horizontal = inset)
                .then(if (look.flat) Modifier.background(colors.border) else etched),
        )
    } else {
        Box(
            modifier
                .fillMaxHeight()
                .width(thickness)
                .padding(vertical = inset)
                .then(if (look.flat) Modifier.background(colors.border) else etched),
        )
    }
}
