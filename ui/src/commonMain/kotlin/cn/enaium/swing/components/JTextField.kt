package cn.enaium.swing.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingFieldFrame
import cn.enaium.swing.internal.SwingGlyph
import cn.enaium.swing.internal.SwingGlyphKind
import cn.enaium.swing.internal.SwingSingleLineInput
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.internal.swingFieldTextStyle
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import androidx.compose.foundation.gestures.detectTapGestures

/**
 * A Swing-compatible single line text field.
 *
 * The displayed text follows the active look and feel: Metal paints a beveled
 * white field; flat themes paint a rounded field with a focus ring. [editable]
 * set to false keeps the content selectable while rejecting edits.
 */
@Composable
fun JTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    editable: Boolean = true,
    placeholder: String? = null,
    horizontalAlignment: TextAlign = TextAlign.Start,
    leadingIcon: Painter? = null,
    trailingIcon: Painter? = null,
    showClearButton: Boolean = false,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    var focused by remember { mutableStateOf(false) }
    val textStyle = swingFieldTextStyle(enabled, horizontalAlignment)
    val iconColorFilter = if (enabled) {
        null
    } else {
        ColorFilter.tint(colors.disabledForeground, BlendMode.SrcIn)
    }

    SwingTooltipArea(toolTipText, modifier) {
        SwingFieldFrame(
            enabled = enabled,
            focused = focused,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    Image(
                        painter = leadingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        colorFilter = iconColorFilter,
                    )
                    Spacer(Modifier.width(4.dp))
                }
                SwingSingleLineInput(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.weight(1f),
                    enabled = enabled,
                    editable = editable,
                    placeholder = placeholder,
                    textAlign = horizontalAlignment,
                    textStyle = textStyle,
                    onFocusChanged = { focused = it },
                )
                if (trailingIcon != null) {
                    Spacer(Modifier.width(4.dp))
                    Image(
                        painter = trailingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        colorFilter = iconColorFilter,
                    )
                }
                if (showClearButton && value.isNotEmpty() && editable && enabled) {
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .pointerInput(Unit) {
                                detectTapGestures { onValueChange("") }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        SwingGlyph(
                            kind = SwingGlyphKind.Cross,
                            color = colors.foreground,
                            size = 10.dp,
                            strokeWidth = 1.2.dp,
                        )
                    }
                }
            }
        }
    }
}
