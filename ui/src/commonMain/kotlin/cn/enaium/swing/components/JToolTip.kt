package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingHtmlText
import cn.enaium.swing.internal.SwingText
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A Swing tooltip surface.
 *
 * Unlike `JToolTip` in Swing this composable does not manage a popup; it paints
 * the themed bubble itself so it can be embedded anywhere. Text starting with
 * `<html>` is rendered with the built-in Swing HTML subset.
 */
@Composable
fun JToolTip(
    text: String,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val shape = RoundedCornerShape(if (look.flat) look.metrics.popupCornerRadius else 0.dp)
    Box(
        modifier = modifier
            .background(look.colors.tooltipBackground, shape)
            .border(1.dp, look.colors.tooltipBorder, shape)
            .padding(horizontal = 5.dp, vertical = 3.dp),
    ) {
        if (text.trimStart().startsWith("<html", ignoreCase = true)) {
            SwingHtmlText(
                text = text,
                color = look.colors.tooltipForeground,
                fontSize = look.metrics.fontSize,
            )
        } else {
            SwingText(
                text = text,
                color = look.colors.tooltipForeground,
                fontSize = look.metrics.fontSize,
            )
        }
    }
}
