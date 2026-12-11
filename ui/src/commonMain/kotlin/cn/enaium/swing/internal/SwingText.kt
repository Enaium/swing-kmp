package cn.enaium.swing.internal

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/** Themed single-style text used across Swing KMP components. */
@Composable
internal fun SwingText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalSwingLookAndFeel.current.colors.foreground,
    fontSize: TextUnit = LocalSwingLookAndFeel.current.metrics.fontSize,
    fontWeight: FontWeight? = null,
    fontStyle: FontStyle? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    style: TextStyle = TextStyle.Default,
) {
    val look = LocalSwingLookAndFeel.current
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(
            color = color,
            fontSize = fontSize,
            fontFamily = look.metrics.fontFamily,
            fontWeight = fontWeight,
            fontStyle = fontStyle,
            textAlign = textAlign ?: TextAlign.Unspecified,
        ),
        maxLines = maxLines,
        overflow = overflow,
        softWrap = softWrap,
    )
}

/** Themed text with inline spans and annotations (used for HTML rendering). */
@Composable
internal fun SwingText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    color: Color = LocalSwingLookAndFeel.current.colors.foreground,
    fontSize: TextUnit = LocalSwingLookAndFeel.current.metrics.fontSize,
    fontWeight: FontWeight? = null,
    fontStyle: FontStyle? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
) {
    val look = LocalSwingLookAndFeel.current
    BasicText(
        text = text,
        modifier = modifier,
        style = TextStyle(
            color = color,
            fontSize = fontSize,
            fontFamily = look.metrics.fontFamily,
            fontWeight = fontWeight,
            fontStyle = fontStyle,
            textAlign = textAlign ?: TextAlign.Unspecified,
        ),
        maxLines = maxLines,
        overflow = overflow,
        softWrap = softWrap,
    )
}

/** Renders plain text or Swing HTML (`<html>...`) with the active theme. */
@Composable
internal fun SwingHtmlText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalSwingLookAndFeel.current.colors.foreground,
    fontSize: TextUnit = LocalSwingLookAndFeel.current.metrics.fontSize,
    fontWeight: FontWeight? = null,
    fontStyle: FontStyle? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
) {
    val look = LocalSwingLookAndFeel.current
    if (isSwingHtml(text)) {
        SwingText(
            text = parseSwingHtml(text, look.colors, fontSize, color),
            modifier = modifier,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            fontStyle = fontStyle,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow,
            softWrap = softWrap,
        )
    } else {
        SwingText(
            text = text,
            modifier = modifier,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            fontStyle = fontStyle,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow,
            softWrap = softWrap,
        )
    }
}
