package cn.enaium.swing.internal

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import cn.enaium.swing.theme.SwingColors

/** Annotation tag used for links produced by the small Swing HTML renderer. */
internal const val SwingHrefAnnotation = "SwingHref"

private val tagRegex = Regex("<(/?)([a-zA-Z][a-zA-Z0-9]*)([^>]*)>")
private val attributeRegex = Regex("([a-zA-Z-]+)\\s*=\\s*[\"']([^\"']*)[\"']")

/** Swing interprets markup only if the string starts with `<html>`. */
internal fun isSwingHtml(text: String): Boolean =
    text.trimStart().startsWith("<html", ignoreCase = true) ||
        text.trimStart().startsWith("<!doctype html", ignoreCase = true)

/**
 * A deliberately small HTML renderer covering the tags Swing's own labels and
 * option panes use: html, body, p, br, b, strong, i, em, u, s, strike, font,
 * a, h1-h6, ul, ol, li, and the common character entities.
 */
internal fun parseSwingHtml(
    html: String,
    colors: SwingColors,
    fontSize: TextUnit,
    defaultColor: Color = colors.foreground,
): AnnotatedString {
    if (!isSwingHtml(html)) return AnnotatedString(html)

    var boldDepth = 0
    var italicDepth = 0
    var underlineDepth = 0
    var strikeDepth = 0
    var headingScale = 1f
    var currentColor = defaultColor
    val colorStack = ArrayDeque<Color>()
    var href: String? = null
    val hrefStack = ArrayDeque<String>()
    var listDepth = 0
    var orderedList = false
    val orderedCounters = ArrayDeque<Int>()

    return buildAnnotatedString {
        fun appendText(value: String) {
            if (value.isEmpty()) return
            val activeHref = href
            val style = SpanStyle(
                color = if (activeHref != null) colors.link else currentColor,
                fontWeight = if (boldDepth > 0) FontWeight.Bold else null,
                fontStyle = if (italicDepth > 0) FontStyle.Italic else null,
                textDecoration = when {
                    activeHref != null -> TextDecoration.Underline
                    underlineDepth > 0 && strikeDepth > 0 ->
                        TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough))
                    underlineDepth > 0 -> TextDecoration.Underline
                    strikeDepth > 0 -> TextDecoration.LineThrough
                    else -> null
                },
                fontSize = (fontSize.value * headingScale).sp,
            )
            if (activeHref != null) pushStringAnnotation(SwingHrefAnnotation, activeHref)
            withStyle(style) { append(decodeEntities(value)) }
            if (activeHref != null) pop()
        }

        fun newline(count: Int = 1) {
            repeat(count) { append('\n') }
        }

        var last = 0
        for (match in tagRegex.findAll(html)) {
            appendText(html.substring(last, match.range.first))
            last = match.range.last + 1

            val closing = match.groupValues[1].isNotEmpty()
            val tag = match.groupValues[2].lowercase()
            val attributes = match.groupValues[3]

            when (tag) {
                "html", "body", "head", "span", "div" -> Unit
                "br" -> newline()
                "p" -> {
                    if (!closing) newline(2)
                }

                "b", "strong" -> if (closing) boldDepth = (boldDepth - 1).coerceAtLeast(0) else boldDepth++
                "i", "em" -> if (closing) italicDepth = (italicDepth - 1).coerceAtLeast(0) else italicDepth++
                "u" -> if (closing) underlineDepth = (underlineDepth - 1).coerceAtLeast(0) else underlineDepth++
                "s", "strike", "del" -> if (closing) strikeDepth = (strikeDepth - 1).coerceAtLeast(0) else strikeDepth++
                "a" -> {
                    if (closing) {
                        href = hrefStack.removeLastOrNull()
                    } else {
                        hrefStack.addLast(href ?: "")
                        val value = attributeRegex.find(attributes)?.groupValues?.getOrNull(2)
                        href = value
                    }
                }

                "font" -> {
                    if (closing) {
                        currentColor = colorStack.removeLastOrNull() ?: defaultColor
                    } else {
                        colorStack.addLast(currentColor)
                        val colorValue = Regex("color\\s*=\\s*[\"']?([^\"' >]+)", RegexOption.IGNORE_CASE)
                            .find(attributes)?.groupValues?.getOrNull(1)
                        currentColor = parseHtmlColor(colorValue) ?: currentColor
                    }
                }

                "h1", "h2", "h3", "h4", "h5", "h6" -> {
                    if (closing) {
                        headingScale = 1f
                        boldDepth = (boldDepth - 1).coerceAtLeast(0)
                        newline(2)
                    } else {
                        headingScale = when (tag) {
                            "h1" -> 1.6f
                            "h2" -> 1.4f
                            "h3" -> 1.2f
                            "h4" -> 1.1f
                            "h5" -> 1f
                            else -> 0.9f
                        }
                        boldDepth++
                        if (length > 0) newline(2)
                    }
                }

                "ul", "ol" -> {
                    if (closing) listDepth = (listDepth - 1).coerceAtLeast(0)
                    else {
                        if (listDepth == 0 && length > 0) newline()
                        listDepth++
                        orderedList = tag == "ol"
                        if (orderedList) orderedCounters.addLast(1)
                    }
                }

                "li" -> {
                    if (!closing) {
                        newline()
                        repeat((listDepth - 1).coerceAtLeast(0)) { append("    ") }
                        if (orderedList) {
                            val next = orderedCounters.removeLastOrNull() ?: 1
                            append("$next. ")
                            orderedCounters.addLast(next + 1)
                        } else {
                            append("• ")
                        }
                    }
                }

                "tr" -> if (!closing) newline()
                "td", "th" -> if (!closing) append("    ")
                "hr" -> {
                    newline(2)
                    append("────────────────")
                    newline(2)
                }

                else -> Unit
            }
        }
        appendText(html.substring(last))
    }
}

internal fun decodeEntities(value: String): String {
    if (!value.contains('&')) return value
    return buildString(value.length) {
        var index = 0
        while (index < value.length) {
            val char = value[index]
            if (char == '&') {
                val end = value.indexOf(';', index + 1)
                if (end != -1) {
                    val entity = value.substring(index + 1, end)
                    val decoded = when {
                        entity == "nbsp" -> " "
                        entity == "lt" -> "<"
                        entity == "gt" -> ">"
                        entity == "amp" -> "&"
                        entity == "quot" -> "\""
                        entity == "apos" -> "'"
                        entity == "copy" -> "©"
                        entity == "reg" -> "®"
                        entity == "trade" -> "™"
                        entity == "mdash" -> "—"
                        entity == "ndash" -> "–"
                        entity == "hellip" -> "…"
                        entity.startsWith("#x", ignoreCase = true) ->
                            entity.drop(2).toIntOrNull(16)?.let { codePointToString(it) }
                        entity.startsWith("#") ->
                            entity.drop(1).toIntOrNull()?.let { codePointToString(it) }
                        else -> null
                    }
                    if (decoded != null) {
                        append(decoded)
                        index = end + 1
                        continue
                    }
                }
            }
            append(char)
            index++
        }
    }
}

private fun codePointToString(codePoint: Int): String? {
    if (codePoint < 0 || codePoint > 0x10FFFF) return null
    return if (codePoint <= 0xFFFF) {
        codePoint.toChar().toString()
    } else {
        val offset = codePoint - 0x10000
        charArrayOf(
            ((offset shr 10) + 0xD800).toChar(),
            ((offset and 0x3FF) + 0xDC00).toChar(),
        ).concatToString()
    }
}

internal fun parseHtmlColor(value: String?): Color? {
    if (value.isNullOrBlank()) return null
    val trimmed = value.trim()
    namedHtmlColors[trimmed.lowercase()]?.let { return it }
    if (!trimmed.startsWith("#")) return null
    val hex = trimmed.drop(1)
    return when (hex.length) {
        3 -> {
            val r = hex[0].digitToIntOrNull(16) ?: return null
            val g = hex[1].digitToIntOrNull(16) ?: return null
            val b = hex[2].digitToIntOrNull(16) ?: return null
            Color(0xFF000000L or ((r * 17) shl 16).toLong() or ((g * 17) shl 8).toLong() or (b * 17).toLong())
        }

        6 -> {
            val rgb = hex.toLongOrNull(16) ?: return null
            Color(0xFF000000 or rgb)
        }

        8 -> {
            val argb = hex.toLongOrNull(16) ?: return null
            Color(argb)
        }

        else -> null
    }
}

private val namedHtmlColors = mapOf(
    "black" to Color(0xFF000000),
    "white" to Color(0xFFFFFFFF),
    "red" to Color(0xFFFF0000),
    "green" to Color(0xFF008000),
    "blue" to Color(0xFF0000FF),
    "yellow" to Color(0xFFFFFF00),
    "orange" to Color(0xFFFFA500),
    "pink" to Color(0xFFFFC0CB),
    "gray" to Color(0xFF808080),
    "grey" to Color(0xFF808080),
    "lightgray" to Color(0xFFD3D3D3),
    "lightgrey" to Color(0xFFD3D3D3),
    "darkgray" to Color(0xFFA9A9A9),
    "darkgrey" to Color(0xFFA9A9A9),
    "magenta" to Color(0xFFFF00FF),
    "cyan" to Color(0xFF00FFFF),
    "purple" to Color(0xFF800080),
    "navy" to Color(0xFF000080),
    "maroon" to Color(0xFF800000),
    "olive" to Color(0xFF808000),
    "teal" to Color(0xFF008080),
    "silver" to Color(0xFFC0C0C0),
)
