package cn.enaium.swing.components

import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingFieldFrame
import cn.enaium.swing.internal.SwingHrefAnnotation
import cn.enaium.swing.internal.SwingText
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.internal.fillSwingViewportWidth
import cn.enaium.swing.internal.parseSwingHtml
import cn.enaium.swing.internal.swingFieldTextStyle
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/** Content interpretation for [JEditorPane]. */
enum class JEditorContentType { Plain, Html }

/**
 * A Swing-compatible editor pane.
 *
 * `Html` content is rendered through the internal Swing HTML subset. When
 * [onHyperlinkActivated] is supplied, anchors become clickable. With
 * [onTextChange] the pane is genuinely editable; HTML edits are reported as
 * plain (parsed) text so the hoisted value stays plain.
 */
@Composable
fun JEditorPane(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    editable: Boolean = false,
    contentType: JEditorContentType = JEditorContentType.Plain,
    onTextChange: ((String) -> Unit)? = null,
    onHyperlinkActivated: ((String) -> Unit)? = null,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val textStyle = swingFieldTextStyle(enabled)
    val effectiveColor = if (enabled) colors.fieldForeground else colors.disabledForeground
    var focused by remember { mutableStateOf(false) }
    val canEdit = enabled && editable && onTextChange != null
    val parsed = remember(text, contentType, effectiveColor, look) {
        if (contentType == JEditorContentType.Html) {
            parseSwingHtml(text, colors, look.metrics.fontSize, effectiveColor)
        } else {
            AnnotatedString(text)
        }
    }
    val plainStyle = TextStyle(
        color = effectiveColor,
        fontSize = look.metrics.fontSize,
        fontFamily = look.metrics.fontFamily,
    )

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
                if (contentType == JEditorContentType.Html) {
                    var fieldValue by remember {
                        mutableStateOf(TextFieldValue(parsed, TextRange(parsed.length)))
                    }
                    LaunchedEffect(text, parsed) {
                        if (fieldValue.annotatedString.text != parsed.text) {
                            fieldValue = TextFieldValue(parsed, TextRange(parsed.length))
                        }
                    }
                    BasicTextField(
                        value = fieldValue,
                        onValueChange = { newValue ->
                            fieldValue = newValue
                            change(newValue.annotatedString.text)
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
                    BasicTextField(
                        value = text,
                        onValueChange = { change(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { focused = it.isFocused },
                        enabled = enabled,
                        textStyle = textStyle,
                        minLines = 4,
                        maxLines = Int.MAX_VALUE,
                        cursorBrush = SolidColor(textStyle.color),
                    )
                }
            } else if (contentType == JEditorContentType.Html) {
                if (enabled) {
                    SelectionContainer {
                        SwingHtmlContent(
                            text = parsed,
                            style = plainStyle,
                            onHyperlinkActivated = onHyperlinkActivated,
                        )
                    }
                } else {
                    SwingText(
                        text = parsed,
                        color = effectiveColor,
                        fontSize = look.metrics.fontSize,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                val plain = AnnotatedString(text)
                if (enabled) {
                    SelectionContainer {
                        SwingText(
                            text = plain,
                            color = effectiveColor,
                            fontSize = look.metrics.fontSize,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    SwingText(
                        text = plain,
                        color = effectiveColor,
                        fontSize = look.metrics.fontSize,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun SwingHtmlContent(
    text: AnnotatedString,
    style: TextStyle,
    onHyperlinkActivated: ((String) -> Unit)?,
) {
    if (onHyperlinkActivated == null) {
        SwingText(
            text = text,
            color = style.color,
            fontSize = style.fontSize,
            modifier = Modifier.fillMaxWidth(),
        )
        return
    }
    val layoutResult = remember { mutableStateOf<TextLayoutResult?>(null) }
    BasicText(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(text, onHyperlinkActivated) {
                detectTapGestures { position ->
                    val layout = layoutResult.value ?: return@detectTapGestures
                    val offset = layout.getOffsetForPosition(position)
                    val annotation = text
                        .getStringAnnotations(SwingHrefAnnotation, offset, offset)
                        .firstOrNull()
                    if (annotation != null) onHyperlinkActivated.invoke(annotation.item)
                }
            },
        style = style,
        onTextLayout = { layoutResult.value = it },
    )
}
