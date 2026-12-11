package cn.enaium.swing.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import cn.enaium.swing.internal.SwingFieldFrame
import cn.enaium.swing.internal.SwingText
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.internal.swingFieldTextStyle
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * Converts between a user-facing payload and the text displayed in a field.
 *
 * [format] receives the raw payload (`"1234567890"`) and returns the display
 * text (`"(123) 456-7890"`). [parse] performs the inverse and returns `null`
 * when the text cannot represent a valid payload yet.
 */
interface SwingFormatter {
    fun format(value: String): String
    fun parse(text: String): String?
}

/**
 * A MaskFormatter-compatible mask editor.
 *
 * Mask characters: `#` digit or space, `0` required digit, `A` letter,
 * `?` letter or space, `*` any character. Every other mask character is a
 * literal that is inserted automatically. `format` inserts literals into a raw
 * payload and `parse` strips them again, so `parse(format(raw)) == raw` for a
 * payload that fits the mask.
 */
class SwingMaskFormatter(val mask: String) : SwingFormatter {

    override fun format(value: String): String {
        if (mask.isEmpty()) return value
        val out = StringBuilder()
        var valueIndex = 0
        var maskIndex = 0
        while (maskIndex < mask.length && valueIndex < value.length) {
            val maskChar = mask[maskIndex]
            if (isMaskPlaceholder(maskChar)) {
                val char = value[valueIndex]
                if (acceptsMaskChar(maskChar, char)) {
                    out.append(char)
                    valueIndex++
                    maskIndex++
                } else {
                    valueIndex++
                }
            } else {
                out.append(maskChar)
                maskIndex++
            }
        }
        if (valueIndex >= value.length && !mask.substring(maskIndex).any { isMaskPlaceholder(it) }) {
            while (maskIndex < mask.length) {
                if (isMaskPlaceholder(mask[maskIndex])) break
                out.append(mask[maskIndex])
                maskIndex++
            }
        }
        return out.toString()
    }

    override fun parse(text: String): String? {
        val out = StringBuilder()
        var textIndex = 0
        var maskIndex = 0
        while (maskIndex < mask.length) {
            val maskChar = mask[maskIndex]
            if (isMaskPlaceholder(maskChar)) {
                if (textIndex >= text.length) {
                    if (mask.substring(maskIndex).any { it == '0' }) return null
                    break
                }
                val char = text[textIndex]
                if (!acceptsMaskChar(maskChar, char)) return null
                out.append(char)
                textIndex++
                maskIndex++
            } else {
                if (textIndex >= text.length) break
                if (text[textIndex] == maskChar) {
                    textIndex++
                    maskIndex++
                } else {
                    val nextMask = mask.getOrNull(maskIndex + 1)
                    if (nextMask != null && isMaskPlaceholder(nextMask) &&
                        acceptsMaskChar(nextMask, text[textIndex])
                    ) {
                        maskIndex++
                    } else {
                        return null
                    }
                }
            }
        }
        if (textIndex < text.length) return null
        if (maskIndex < mask.length && mask.substring(maskIndex).any { it == '0' }) return null
        return out.toString()
    }

    /** Lenient payload extraction used while the user is typing. */
    internal fun extractRaw(text: String): String {
        val out = StringBuilder()
        var textIndex = 0
        var maskIndex = 0
        while (maskIndex < mask.length && textIndex < text.length) {
            val maskChar = mask[maskIndex]
            val char = text[textIndex]
            if (isMaskPlaceholder(maskChar)) {
                if (acceptsMaskChar(maskChar, char)) {
                    out.append(char)
                    textIndex++
                    maskIndex++
                } else {
                    textIndex++
                }
            } else {
                if (char == maskChar) {
                    textIndex++
                    maskIndex++
                } else {
                    maskIndex++
                }
            }
        }
        return out.toString()
    }

    internal fun payloadCountBefore(text: String, offset: Int): Int {
        val safeOffset = offset.coerceIn(0, text.length)
        return extractRaw(text.substring(0, safeOffset)).length
    }

    /** Maps a payload count to a caret offset, stopping before trailing literals. */
    internal fun offsetForPayloadCount(formatted: String, count: Int): Int {
        if (count <= 0) {
            var textIndex = 0
            var maskIndex = 0
            while (maskIndex < mask.length && textIndex < formatted.length) {
                val maskChar = mask[maskIndex]
                if (isMaskPlaceholder(maskChar)) return textIndex
                if (formatted[textIndex] == maskChar) {
                    textIndex++
                    maskIndex++
                } else {
                    break
                }
            }
            return textIndex
        }
        var textIndex = 0
        var maskIndex = 0
        var payload = 0
        var result = 0
        while (maskIndex < mask.length && textIndex < formatted.length) {
            val maskChar = mask[maskIndex]
            if (isMaskPlaceholder(maskChar)) {
                val char = formatted[textIndex]
                if (acceptsMaskChar(maskChar, char)) {
                    payload++
                    textIndex++
                    maskIndex++
                    result = textIndex
                    if (payload >= count) return result
                } else {
                    textIndex++
                }
            } else {
                if (formatted[textIndex] == maskChar) {
                    textIndex++
                    maskIndex++
                } else {
                    maskIndex++
                }
            }
        }
        return result
    }
}

private fun isMaskPlaceholder(char: Char): Boolean =
    char == '#' || char == '0' || char == 'A' || char == '?' || char == '*'

private fun acceptsMaskChar(maskChar: Char, char: Char): Boolean = when (maskChar) {
    '#' -> char.isDigit() || char == ' '
    '0' -> char.isDigit()
    'A' -> char.isLetter()
    '?' -> char.isLetter() || char == ' '
    '*' -> true
    else -> false
}

/**
 * A Swing-compatible formatted text field.
 *
 * When a [formatter] (or [mask]) is supplied, `value` and `onValueChange`
 * carry the raw payload while the field displays the formatted text. Without a
 * formatter this behaves exactly like [JTextField].
 */
@Composable
fun JFormattedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    editable: Boolean = true,
    formatter: SwingFormatter? = null,
    mask: String? = null,
    placeholder: String? = null,
    toolTipText: String? = null,
) {
    val maskFormatter = remember(mask) { mask?.let { SwingMaskFormatter(it) } }
    val activeFormatter = formatter ?: maskFormatter
    if (activeFormatter == null) {
        JTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            editable = editable,
            placeholder = placeholder,
            toolTipText = toolTipText,
        )
        return
    }

    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val textStyle = swingFieldTextStyle(enabled)
    val display = activeFormatter.format(value)
    var focused by remember { mutableStateOf(false) }
    var editValue by remember(activeFormatter) {
        mutableStateOf(TextFieldValue(display, TextRange(display.length)))
    }

    var lastDisplayed by remember(activeFormatter) { mutableStateOf(editValue) }
    val fieldValue = when (display) {
        editValue.text -> editValue
        lastDisplayed.text -> lastDisplayed
        else -> editValue.copy(text = display, composition = null)
    }
    SideEffect {
        editValue = fieldValue
        lastDisplayed = fieldValue
    }

    SwingTooltipArea(toolTipText, modifier) {
        SwingFieldFrame(
            enabled = enabled,
            focused = focused,
            modifier = Modifier.fillMaxWidth(),
        ) {
            BasicTextField(
                value = fieldValue,
                onValueChange = edit@{ newValue ->
                    if (newValue.text == fieldValue.text) {
                        editValue = newValue
                        return@edit
                    }
                    val raw = if (activeFormatter is SwingMaskFormatter) {
                        activeFormatter.extractRaw(newValue.text)
                    } else {
                        activeFormatter.parse(newValue.text) ?: newValue.text
                    }
                    val formatted = activeFormatter.format(raw)
                    editValue = when {
                        formatted == newValue.text -> newValue
                        activeFormatter is SwingMaskFormatter -> {
                            fun mapCaret(offset: Int): Int {
                                val payload = activeFormatter.payloadCountBefore(newValue.text, offset)
                                return activeFormatter.offsetForPayloadCount(formatted, payload)
                            }
                            fun mapRange(range: TextRange) = TextRange(mapCaret(range.start), mapCaret(range.end))
                            newValue.copy(
                                text = formatted,
                                selection = mapRange(newValue.selection),
                                composition = newValue.composition?.let(::mapRange)?.takeUnless { it.collapsed },
                            )
                        }
                        else -> newValue.copy(text = formatted, composition = null)
                    }
                    if (raw != value) onValueChange(raw)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused },
                enabled = enabled,
                readOnly = !editable,
                singleLine = true,
                textStyle = textStyle,
                cursorBrush = SolidColor(textStyle.color),
                decorationBox = { innerTextField ->
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                        innerTextField()
                        if (fieldValue.text.isEmpty() && placeholder != null) {
                            SwingText(
                                text = placeholder,
                                color = colors.disabledForeground,
                                fontSize = textStyle.fontSize,
                                maxLines = 1,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                },
            )
        }
    }
}
