package cn.enaium.swing.internal

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * Paints the Swing field chrome. Native Metal uses a 1px dark outline with an
 * inner bevel; flat themes use a rounded surface with a focus outline.
 */
@Composable
internal fun SwingFieldFrame(
    enabled: Boolean,
    focused: Boolean,
    modifier: Modifier = Modifier,
    minHeight: Dp = LocalSwingLookAndFeel.current.metrics.textFieldHeight,
    contentAlignment: Alignment = Alignment.CenterStart,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = LocalSwingLookAndFeel.current.metrics.horizontalPadding,
        vertical = 2.dp,
    ),
    content: @Composable BoxScope.() -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val flat = look.flat
    val corner = look.metrics.textFieldCornerRadius.takeOrElse { look.metrics.fieldCornerRadius }
    val shape = RoundedCornerShape(corner)
    val background = if (enabled) colors.fieldBackground else colors.controlBackground
    val borderWidth = look.metrics.borderWidth.coerceAtLeast(1.dp)

    SwingFieldSelectionColorsProvider {
        Box(
            modifier = modifier
                .heightIn(min = minHeight)
                .background(background, shape)
                .drawWithCache {
                    val borderPx = borderWidth.toPx()
                    val focusPx = 2.dp.toPx()
                    val hairline = 1.dp.toPx()
                    val cornerPx = corner.toPx()
                    onDrawBehind {
                        if (flat) {
                            val color = when {
                                !enabled -> colors.controlShadow
                                focused -> colors.fieldFocusedBorder
                                else -> colors.fieldBorder
                            }
                            val stroke = if (enabled && focused) focusPx else borderPx
                            val inset = stroke / 2f
                            drawRoundRect(
                                color = color,
                                topLeft = Offset(inset, inset),
                                size = Size(
                                    (size.width - stroke).coerceAtLeast(0f),
                                    (size.height - stroke).coerceAtLeast(0f),
                                ),
                                cornerRadius = CornerRadius(cornerPx),
                                style = Stroke(stroke),
                            )
                        } else {
                            drawRect(
                                color = if (enabled) colors.fieldBorder else colors.controlShadow,
                                style = Stroke(borderPx),
                            )
                            val start = borderPx
                            val endX = size.width - borderPx
                            val endY = size.height - borderPx
                            val shadow = if (enabled) colors.fieldBorder else colors.controlShadow
                            val highlight = colors.controlHighlight
                            drawLine(highlight, Offset(start, start), Offset(endX, start), hairline)
                            drawLine(highlight, Offset(start, start), Offset(start, endY), hairline)
                            drawLine(shadow, Offset(start, endY), Offset(endX, endY), hairline)
                            drawLine(shadow, Offset(endX, start), Offset(endX, endY), hairline)
                        }
                    }
                }
                .padding(contentPadding),
            contentAlignment = contentAlignment,
            content = content,
        )
    }
}

/** Provides the active Swing selection colors to text fields and text views. */
@Composable
internal fun SwingFieldSelectionColorsProvider(content: @Composable () -> Unit) {
    val colors = LocalSwingLookAndFeel.current.colors
    CompositionLocalProvider(
        LocalTextSelectionColors provides TextSelectionColors(
            handleColor = colors.selectionBackground,
            backgroundColor = colors.selectionBackground,
        ),
        content = content,
    )
}

/** Themed text style for field content, honoring the enabled state. */
@Composable
internal fun swingFieldTextStyle(
    enabled: Boolean,
    textAlign: TextAlign = TextAlign.Start,
): TextStyle {
    val look = LocalSwingLookAndFeel.current
    return TextStyle(
        color = if (enabled) look.colors.fieldForeground else look.colors.disabledForeground,
        fontSize = look.metrics.fontSize,
        fontFamily = look.metrics.fontFamily,
        fontWeight = look.metrics.inputFontWeight,
        textAlign = textAlign,
    )
}

/** A single-line BasicTextField with a Swing placeholder. */
@Composable
internal fun SwingSingleLineInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    editable: Boolean = true,
    placeholder: String? = null,
    textAlign: TextAlign = TextAlign.Start,
    textStyle: TextStyle = swingFieldTextStyle(enabled, textAlign),
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onFocusChanged: (Boolean) -> Unit = {},
) {
    val colors = LocalSwingLookAndFeel.current.colors
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { onFocusChanged(it.isFocused) },
        enabled = enabled,
        readOnly = !editable,
        singleLine = true,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        cursorBrush = SolidColor(textStyle.color),
        decorationBox = { innerTextField ->
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                innerTextField()
                if (value.isEmpty() && placeholder != null) {
                    SwingText(
                        text = placeholder,
                        color = colors.disabledForeground,
                        fontSize = textStyle.fontSize,
                        textAlign = textAlign,
                        maxLines = 1,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
    )
}

/**
 * A multi-line BasicTextField. With [lineWrap] disabled the text is measured
 * without wrapping and can be scrolled horizontally inside the field.
 */
@Composable
internal fun SwingMultiLineInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    editable: Boolean = true,
    lineWrap: Boolean = true,
    rows: Int = 4,
    placeholder: String? = null,
    textStyle: TextStyle = swingFieldTextStyle(enabled),
    onFocusChanged: (Boolean) -> Unit = {},
) {
    val colors = LocalSwingLookAndFeel.current.colors
    val minLines = rows.coerceAtLeast(1)
    val decoration: @Composable (@Composable () -> Unit) -> Unit = { innerTextField ->
        Box(Modifier.fillMaxWidth()) {
            innerTextField()
            if (value.isEmpty() && placeholder != null) {
                SwingText(
                    text = placeholder,
                    color = colors.disabledForeground,
                    fontSize = textStyle.fontSize,
                    softWrap = lineWrap,
                    maxLines = if (lineWrap) Int.MAX_VALUE else 1,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
    if (lineWrap) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier
                .fillMaxWidth()
                .onFocusChanged { onFocusChanged(it.isFocused) },
            enabled = enabled,
            readOnly = !editable,
            singleLine = false,
            minLines = minLines,
            maxLines = Int.MAX_VALUE,
            textStyle = textStyle,
            cursorBrush = SolidColor(textStyle.color),
            decorationBox = decoration,
        )
    } else {
        BoxWithConstraints(modifier.fillMaxWidth()) {
            if (!constraints.hasBoundedWidth) {
                // A parent viewport already provides horizontal scrolling.
                // Nesting another horizontalScroll would receive infinite
                // constraints and crash, so render the field unbounded.
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { onFocusChanged(it.isFocused) },
                    enabled = enabled,
                    readOnly = !editable,
                    singleLine = false,
                    minLines = minLines,
                    maxLines = Int.MAX_VALUE,
                    textStyle = textStyle,
                    cursorBrush = SolidColor(textStyle.color),
                    decorationBox = decoration,
                )
            } else {
                val viewportWidth = maxWidth
                val scrollState = rememberScrollState()
                Box(Modifier.horizontalScroll(scrollState)) {
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier
                            .widthIn(min = viewportWidth)
                            .onFocusChanged { onFocusChanged(it.isFocused) },
                        enabled = enabled,
                        readOnly = !editable,
                        singleLine = false,
                        minLines = minLines,
                        maxLines = Int.MAX_VALUE,
                        textStyle = textStyle,
                        cursorBrush = SolidColor(textStyle.color),
                        decorationBox = decoration,
                    )
                }
            }
        }
    }
}

/**
 * Masks every Unicode code point with [echoChar] (a surrogate pair becomes a
 * single mask character) while keeping caret mapping usable for editing.
 */
internal class SwingPasswordVisualTransformation(
    private val echoChar: Char,
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val source = text.text
        val masked = buildString(source.length) {
            var index = 0
            while (index < source.length) {
                append(echoChar)
                index += codePointLength(source, index)
            }
        }
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safeOffset = offset.coerceIn(0, source.length)
                var original = 0
                var transformed = 0
                while (original < safeOffset) {
                    original += codePointLength(source, original)
                    transformed++
                }
                return transformed
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safeOffset = offset.coerceIn(0, masked.length)
                var original = 0
                var transformed = 0
                while (transformed < safeOffset && original < source.length) {
                    original += codePointLength(source, original)
                    transformed++
                }
                return original
            }
        }
        return TransformedText(AnnotatedString(masked), offsetMapping)
    }
}

private fun codePointLength(text: CharSequence, index: Int): Int {
    if (index + 1 >= text.length) return 1
    val high = text[index].code
    val low = text[index + 1].code
    return if (high in 0xD800..0xDBFF && low in 0xDC00..0xDFFF) 2 else 1
}
