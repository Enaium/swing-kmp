package cn.enaium.swing.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingFieldFrame
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.internal.fillSwingViewportWidth
import cn.enaium.swing.internal.swingFieldTextStyle
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A Swing-compatible styled text pane.
 *
 * The hoisted [AnnotatedString] is rendered with all of its spans. Editing is
 * enabled when [editable] and [onTextChange] are supplied, and edits preserve
 * the style spans already present in the value.
 */
@Composable
fun JTextPane(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    editable: Boolean = false,
    onTextChange: ((AnnotatedString) -> Unit)? = null,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val textStyle = swingFieldTextStyle(enabled)
    var focused by remember { mutableStateOf(false) }
    val canEdit = enabled && editable && onTextChange != null

    SwingTooltipArea(toolTipText, modifier) {
        SwingFieldFrame(
            enabled = enabled,
            focused = focused,
            modifier = Modifier.fillSwingViewportWidth(),
            contentAlignment = Alignment.TopStart,
            contentPadding = PaddingValues(
                horizontal = look.metrics.horizontalPadding,
                vertical = 4.dp,
            ),
        ) {
            if (canEdit) {
                val change = onTextChange
                var fieldValue by remember {
                    mutableStateOf(TextFieldValue(text, TextRange(text.length)))
                }
                LaunchedEffect(text) {
                    if (fieldValue.annotatedString.text != text.text) {
                        fieldValue = TextFieldValue(text, TextRange(text.length))
                    }
                }
                BasicTextField(
                    value = fieldValue,
                    onValueChange = { newValue ->
                        fieldValue = newValue
                        change(newValue.annotatedString)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focused = it.isFocused },
                    enabled = enabled,
                    textStyle = textStyle,
                    minLines = 4,
                    maxLines = Int.MAX_VALUE,
                    cursorBrush = SolidColor(textStyle.color),
                )
            } else {
                val selectionStyle = TextStyle(
                    color = textStyle.color,
                    fontSize = look.metrics.fontSize,
                    fontFamily = look.metrics.fontFamily,
                )
                val content: @Composable () -> Unit = {
                    BasicText(
                        text = text,
                        modifier = Modifier.fillMaxWidth(),
                        style = selectionStyle,
                        minLines = 4,
                    )
                }
                if (enabled) {
                    SelectionContainer { content() }
                } else {
                    content()
                }
            }
        }
    }
}
