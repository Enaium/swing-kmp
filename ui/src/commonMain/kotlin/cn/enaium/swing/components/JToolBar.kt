package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A docked Swing toolbar.
 *
 * A horizontal toolbar lays its items out in a row and fills the available
 * width; a vertical toolbar stacks them and fills the available height. When
 * [borderPainted] is true, a one pixel separator edge is painted on the bottom
 * (horizontal) or right (vertical) side.
 */
@Composable
fun JToolBar(
    modifier: Modifier = Modifier,
    orientation: SwingOrientation = SwingOrientation.Horizontal,
    borderPainted: Boolean = true,
    content: @Composable () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val separator = Modifier.drawBehind {
        val stroke = 1.dp.toPx()
        if (look.flat) {
            if (orientation == SwingOrientation.Horizontal) {
                drawLine(
                    color = colors.windowBorder,
                    start = Offset(0f, size.height - stroke / 2f),
                    end = Offset(size.width, size.height - stroke / 2f),
                    strokeWidth = stroke,
                )
            } else {
                drawLine(
                    color = colors.windowBorder,
                    start = Offset(size.width - stroke / 2f, 0f),
                    end = Offset(size.width - stroke / 2f, size.height),
                    strokeWidth = stroke,
                )
            }
        } else {
            // Metal toolbar: a raised bevel plus a dotted drag grip.
            if (orientation == SwingOrientation.Horizontal) {
                drawLine(colors.controlHighlight, Offset(0f, 0f), Offset(size.width, 0f), stroke)
                drawLine(colors.controlHighlight, Offset(0f, 0f), Offset(0f, size.height), stroke)
                drawLine(colors.controlDarkShadow, Offset(0f, size.height - stroke / 2f), Offset(size.width, size.height - stroke / 2f), stroke)
                drawLine(colors.controlDarkShadow, Offset(size.width - stroke / 2f, 0f), Offset(size.width - stroke / 2f, size.height), stroke)
                val dot = 1.dp.toPx()
                var y = 4.dp.toPx()
                while (y < size.height - 4.dp.toPx()) {
                    drawCircle(colors.controlDarkShadow, radius = dot / 2f, center = Offset(5.dp.toPx(), y))
                    drawCircle(colors.controlHighlight, radius = dot / 2f, center = Offset(5.dp.toPx() + dot, y))
                    y += 4.dp.toPx()
                }
            } else {
                drawLine(colors.controlHighlight, Offset(0f, 0f), Offset(size.width, 0f), stroke)
                drawLine(colors.controlHighlight, Offset(0f, 0f), Offset(0f, size.height), stroke)
                drawLine(colors.controlDarkShadow, Offset(0f, size.height - stroke / 2f), Offset(size.width, size.height - stroke / 2f), stroke)
                drawLine(colors.controlDarkShadow, Offset(size.width - stroke / 2f, 0f), Offset(size.width - stroke / 2f, size.height), stroke)
            }
        }
    }
    val surface = modifier
        .background(colors.controlBackground)
        .then(if (borderPainted) separator else Modifier)
        .padding(start = if (borderPainted && !look.flat && orientation == SwingOrientation.Horizontal) 10.dp else 3.dp, top = 3.dp, end = 3.dp, bottom = 3.dp)

    if (orientation == SwingOrientation.Horizontal) {
        Row(
            modifier = surface.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            content()
        }
    } else {
        Column(
            modifier = surface.fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            content()
        }
    }
}

/**
 * A toolbar separator line. Horizontal separators are vertical lines and
 * vertical separators are horizontal lines, matching the toolbar orientation.
 */
@Composable
fun JToolBarSeparator(
    modifier: Modifier = Modifier,
    orientation: SwingOrientation = SwingOrientation.Horizontal,
) {
    val look = LocalSwingLookAndFeel.current
    val color = look.colors.controlDarkShadow
    if (orientation == SwingOrientation.Horizontal) {
        Box(
            modifier = modifier
                .padding(horizontal = 2.dp)
                .width(1.dp)
                .height(18.dp)
                .background(color),
        )
    } else {
        Box(
            modifier = modifier
                .padding(vertical = 2.dp)
                .height(1.dp)
                .fillMaxWidth()
                .background(color),
        )
    }
}
