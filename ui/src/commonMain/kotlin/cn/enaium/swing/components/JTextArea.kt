package cn.enaium.swing.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingFieldFrame
import cn.enaium.swing.internal.SwingMultiLineInput
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.internal.fillSwingViewportWidth
import cn.enaium.swing.internal.swingFieldTextStyle
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A Swing-compatible multi-line text area.
 *
 * [rows] sets the minimum visible line count; the field keeps growing with its
 * content. When [lineWrap] is false long lines scroll horizontally instead of
 * wrapping, and the content remains selectable when [editable] is false.
 */
@Composable
fun JTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    editable: Boolean = true,
    lineWrap: Boolean = true,
    rows: Int = 4,
    placeholder: String? = null,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    var focused by remember { mutableStateOf(false) }
    val textStyle = swingFieldTextStyle(enabled)

    SwingTooltipArea(toolTipText, modifier) {
        SwingFieldFrame(
            enabled = enabled,
            focused = focused,
            modifier = Modifier.fillSwingViewportWidth(allowOverflow = !lineWrap),
            contentAlignment = Alignment.TopStart,
            contentPadding = PaddingValues(
                horizontal = look.metrics.horizontalPadding,
                vertical = 4.dp,
            ),
        ) {
            SwingMultiLineInput(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                editable = editable,
                lineWrap = lineWrap,
                rows = rows,
                placeholder = placeholder,
                textStyle = textStyle,
                onFocusChanged = { focused = it },
            )
        }
    }
}
