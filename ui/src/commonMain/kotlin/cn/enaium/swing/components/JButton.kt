package cn.enaium.swing.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingButtonBase
import cn.enaium.swing.internal.SwingHtmlText
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.internal.buttonContentColor
import cn.enaium.swing.theme.LocalSwingContentColor
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/** Themed corners, square corners, pill-shaped ends, or a circular help icon. */
enum class JButtonType { Normal, Square, Round, Help }

/**
 * A Swing push button with plain or HTML text.
 *
 * Native Metal uses the stock gradient/bevel painting; flat themes use
 * rounded painting. [isDefault] paints the default-button border and, for
 * themes that request it, a filled accent background.
 * [JButtonType.Help] shows a question mark and uses [text] as its accessible name.
 *
 * For icons and mixed content use the composable [text] overload together
 * with [Icon] and [JLabel].
 */
@Composable
fun JButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isDefault: Boolean = false,
    minWidth: Dp? = null,
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    toolTipText: String? = null,
    type: JButtonType = JButtonType.Normal,
) {
    val look = LocalSwingLookAndFeel.current
    JButtonContent(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        isDefault = isDefault,
        minWidth = minWidth ?: if (look.flat && text.isNotEmpty() && type != JButtonType.Help) 72.dp else null,
        horizontalAlignment = horizontalAlignment,
        toolTipText = toolTipText,
        type = type,
        helpLabel = text,
    ) {
        SwingHtmlText(
            text = text,
            color = LocalSwingContentColor.current ?: look.colors.foreground,
            fontWeight = if (isDefault && look.metrics.defaultButtonFontWeight != null) {
                look.metrics.defaultButtonFontWeight
            } else {
                look.metrics.fontWeight
            },
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * A Swing push button whose label is arbitrary Compose content.
 *
 * The content receives [RowScope] and inherits the button's effective content
 * color, so nested [Icon] and [JLabel] calls are tinted automatically:
 *
 * ```
 * JButton(text = {
 *     Icon(Icons.Default.Save)
 *     JLabel("Save")
 * }, onClick = {})
 * ```
 *
 * [JButtonType.Help] replaces the slot with a question mark and uses
 * [toolTipText], or "Help" if omitted, as its accessible name.
 */
@Composable
fun JButton(
    text: @Composable RowScope.() -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isDefault: Boolean = false,
    minWidth: Dp? = null,
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    toolTipText: String? = null,
    type: JButtonType = JButtonType.Normal,
) {
    JButtonContent(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        isDefault = isDefault,
        minWidth = minWidth,
        horizontalAlignment = horizontalAlignment,
        toolTipText = toolTipText,
        type = type,
        helpLabel = toolTipText,
        content = text,
    )
}

@Composable
private fun JButtonContent(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    isDefault: Boolean,
    minWidth: Dp?,
    horizontalAlignment: Alignment.Horizontal,
    toolTipText: String?,
    type: JButtonType,
    helpLabel: String?,
    content: @Composable RowScope.() -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val effectiveMinWidth = minWidth ?: 0.dp
    val contentAlignment = when (horizontalAlignment) {
        Alignment.Start -> Alignment.CenterStart
        Alignment.End -> Alignment.CenterEnd
        else -> Alignment.Center
    }
    val contentColor = if (enabled) buttonContentColor(isDefault) else look.colors.disabledForeground
    SwingTooltipArea(toolTipText, modifier, propagateMinConstraints = true) {
        SwingButtonBase(
            enabled = enabled,
            isDefault = isDefault,
            type = type,
            onClick = onClick,
            minWidth = effectiveMinWidth,
            contentAlignment = contentAlignment,
        ) {
            if (type == JButtonType.Help) {
                HelpMark(contentColor, helpLabel?.takeIf { it.isNotBlank() } ?: "Help")
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    CompositionLocalProvider(LocalSwingContentColor provides contentColor) {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpMark(color: Color, label: String) {
    val curve = remember {
        Path().apply {
            moveTo(8f, 8.5f)
            cubicTo(8.25f, 7f, 9.67f, 6f, 11f, 6f)
            cubicTo(12.5f, 6f, 14f, 7f, 14f, 8.5f)
            cubicTo(14f, 10.5f, 11f, 11f, 11f, 13f)
        }
    }
    val stroke = remember { Stroke(2f, cap = StrokeCap.Round, join = StrokeJoin.Round) }
    Canvas(Modifier.size(22.dp).semantics { contentDescription = label }) {
        scale(size.minDimension / 22f, pivot = Offset.Zero) {
            drawPath(curve, color, style = stroke)
            drawCircle(color, radius = 1.2f, center = Offset(11f, 16f))
        }
    }
}

/** A Swing toggle button with plain or HTML text. */
@Composable
fun JToggleButton(
    text: String,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minWidth: Dp? = null,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    JToggleButtonContent(
        selected = selected,
        onSelectedChange = onSelectedChange,
        modifier = modifier,
        enabled = enabled,
        minWidth = minWidth ?: if (look.flat && text.isNotEmpty()) 72.dp else null,
        toolTipText = toolTipText,
    ) {
        SwingHtmlText(
            text = text,
            color = LocalSwingContentColor.current ?: look.colors.foreground,
            fontWeight = look.metrics.fontWeight,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** A Swing toggle button whose label is arbitrary Compose content. */
@Composable
fun JToggleButton(
    text: @Composable RowScope.() -> Unit,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minWidth: Dp? = null,
    toolTipText: String? = null,
) {
    JToggleButtonContent(
        selected = selected,
        onSelectedChange = onSelectedChange,
        modifier = modifier,
        enabled = enabled,
        minWidth = minWidth,
        toolTipText = toolTipText,
        content = text,
    )
}

@Composable
private fun JToggleButtonContent(
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    minWidth: Dp?,
    toolTipText: String?,
    content: @Composable RowScope.() -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val effectiveMinWidth = minWidth ?: 0.dp
    val contentColor = if (enabled) look.colors.foreground else look.colors.disabledForeground
    SwingTooltipArea(toolTipText, modifier, propagateMinConstraints = true) {
        SwingButtonBase(
            enabled = enabled,
            selected = selected,
            minWidth = effectiveMinWidth,
            onClick = { onSelectedChange(!selected) },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                CompositionLocalProvider(LocalSwingContentColor provides contentColor) {
                    content()
                }
            }
        }
    }
}
