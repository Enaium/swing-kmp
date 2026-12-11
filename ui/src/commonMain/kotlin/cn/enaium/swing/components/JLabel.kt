package cn.enaium.swing.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import cn.enaium.swing.internal.SwingHtmlText
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.theme.LocalSwingContentColor
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A Swing-compatible label with plain or HTML text.
 *
 * Text starting with `<html>` is rendered with the built-in Swing HTML subset.
 * The text color follows the active look and feel unless [color] is supplied.
 * For mixed icon/text content use the composable [text] overload.
 */
@Composable
fun JLabel(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    color: Color = LocalSwingContentColor.current ?: LocalSwingLookAndFeel.current.colors.foreground,
    fontSize: TextUnit = LocalSwingLookAndFeel.current.metrics.fontSize,
    fontWeight: FontWeight? = LocalSwingLookAndFeel.current.metrics.fontWeight,
    fontStyle: FontStyle? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val effectiveColor = if (enabled) color else look.colors.disabledForeground
    val arrangement = when (horizontalAlignment) {
        Alignment.CenterHorizontally -> Arrangement.Center
        Alignment.End -> Arrangement.End
        else -> Arrangement.Start
    }
    SwingTooltipArea(toolTipText, modifier, propagateMinConstraints = true) {
        Row(
            verticalAlignment = verticalAlignment,
            horizontalArrangement = arrangement,
        ) {
            if (text.isNotEmpty()) {
                SwingHtmlText(
                    text = text,
                    color = effectiveColor,
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    fontStyle = fontStyle,
                    textAlign = textAlign,
                    maxLines = maxLines,
                    overflow = overflow,
                )
            }
        }
    }
}

/**
 * A label whose content is arbitrary Compose content.
 *
 * The content receives [RowScope] and inherits the label's effective text
 * color, so nested [Icon] and [JLabel] calls match automatically.
 */
@Composable
fun JLabel(
    text: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    color: Color = LocalSwingContentColor.current ?: LocalSwingLookAndFeel.current.colors.foreground,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val effectiveColor = if (enabled) color else look.colors.disabledForeground
    val arrangement = when (horizontalAlignment) {
        Alignment.CenterHorizontally -> Arrangement.Center
        Alignment.End -> Arrangement.End
        else -> Arrangement.Start
    }
    SwingTooltipArea(toolTipText, modifier, propagateMinConstraints = true) {
        Row(
            verticalAlignment = verticalAlignment,
            horizontalArrangement = arrangement,
        ) {
            CompositionLocalProvider(LocalSwingContentColor provides effectiveColor) {
                text()
            }
        }
    }
}
