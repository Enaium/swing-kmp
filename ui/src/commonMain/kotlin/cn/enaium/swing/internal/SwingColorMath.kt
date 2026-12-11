package cn.enaium.swing.internal

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.math.abs

/**
 * Hue/saturation/value representation used by `JColorChooser`.
 *
 * [hue] is in degrees (`0..360`), [saturation] and [value] are in `0..1`, and
 * [alpha] is in `0..1` just like [Color.alpha].
 */
internal data class SwingHsv(
    val hue: Float,
    val saturation: Float,
    val value: Float,
    val alpha: Float,
)

/** Converts this color to HSV while preserving its alpha component. */
internal fun Color.toSwingHsv(): SwingHsv {
    val maximum = maxOf(red, green, blue)
    val minimum = minOf(red, green, blue)
    val delta = maximum - minimum

    val rawHue = when {
        delta <= 0.00001f -> 0f
        maximum == red -> 60f * (((green - blue) / delta) % 6f)
        maximum == green -> 60f * (((blue - red) / delta) + 2f)
        else -> 60f * (((red - green) / delta) + 4f)
    }
    val hue = if (rawHue < 0f) rawHue + 360f else rawHue
    val saturation = if (maximum <= 0.00001f) 0f else delta / maximum
    return SwingHsv(
        hue = hue,
        saturation = saturation,
        value = maximum,
        alpha = alpha,
    )
}

/**
 * Builds a color from HSV. The hue wraps around, the remaining components are
 * clamped to their valid range.
 */
internal fun swingHsvColor(
    hue: Float,
    saturation: Float,
    value: Float,
    alpha: Float = 1f,
): Color {
    val h = ((hue % 360f) + 360f) % 360f
    val s = saturation.coerceIn(0f, 1f)
    val v = value.coerceIn(0f, 1f)
    val a = alpha.coerceIn(0f, 1f)

    val chroma = v * s
    val x = chroma * (1f - abs((h / 60f) % 2f - 1f))
    val m = v - chroma
    val section = (h / 60f).toInt()
    val (r, g, b) = when (section) {
        0 -> Triple(chroma, x, 0f)
        1 -> Triple(x, chroma, 0f)
        2 -> Triple(0f, chroma, x)
        3 -> Triple(0f, x, chroma)
        4 -> Triple(x, 0f, chroma)
        else -> Triple(chroma, 0f, x)
    }
    return Color(
        red = (r + m).coerceIn(0f, 1f),
        green = (g + m).coerceIn(0f, 1f),
        blue = (b + m).coerceIn(0f, 1f),
        alpha = a,
    )
}

/** Builds an sRGB color from integer `0..255` components. */
internal fun swingColorFromRgb(
    red: Int,
    green: Int,
    blue: Int,
    alpha: Float = 1f,
): Color = Color(
    red = red.coerceIn(0, 255) / 255f,
    green = green.coerceIn(0, 255) / 255f,
    blue = blue.coerceIn(0, 255) / 255f,
    alpha = alpha.coerceIn(0f, 1f),
)

/**
 * Formats [color] as `#RRGGBB`, or `#AARRGGBB` when [includeAlpha] is true.
 */
internal fun swingColorToHex(color: Color, includeAlpha: Boolean = false): String {
    val argb = color.toArgb()
    val a = (argb ushr 24) and 0xFF
    val r = (argb ushr 16) and 0xFF
    val g = (argb ushr 8) and 0xFF
    val b = argb and 0xFF
    return buildString(9) {
        append('#')
        if (includeAlpha) append(hexByte(a))
        append(hexByte(r))
        append(hexByte(g))
        append(hexByte(b))
    }
}

/**
 * Parses the hex formats understood by the color chooser field: `#RGB`,
 * `#RGBA`, `#RRGGBB` and `#AARRGGBB` (the `#` and `0x` prefix are optional).
 * Returns `null` for incomplete or malformed input. Inputs without an alpha
 * component use [defaultAlpha].
 */
internal fun parseSwingHexColor(input: String, defaultAlpha: Float = 1f): Color? {
    val trimmed = input.trim()
    val withoutPrefix = when {
        trimmed.startsWith("#") -> trimmed.substring(1)
        trimmed.startsWith("0x", ignoreCase = true) -> trimmed.substring(2)
        else -> trimmed
    }
    val clean = withoutPrefix.filter { character ->
        character.isDigit() || character.lowercaseChar() in 'a'..'f'
    }
    val value = clean.toLongOrNull(16) ?: return null
    return when (clean.length) {
        3 -> {
            val r = ((value shr 8) and 0xF).toInt() * 17
            val g = ((value shr 4) and 0xF).toInt() * 17
            val b = (value and 0xF).toInt() * 17
            swingColorFromRgb(r, g, b, defaultAlpha)
        }

        4 -> {
            val a = ((value shr 12) and 0xF).toInt() * 17
            val r = ((value shr 8) and 0xF).toInt() * 17
            val g = ((value shr 4) and 0xF).toInt() * 17
            val b = (value and 0xF).toInt() * 17
            swingColorFromRgb(r, g, b, a / 255f)
        }

        6 -> {
            val r = ((value shr 16) and 0xFF).toInt()
            val g = ((value shr 8) and 0xFF).toInt()
            val b = (value and 0xFF).toInt()
            swingColorFromRgb(r, g, b, defaultAlpha)
        }

        8 -> {
            val a = ((value shr 24) and 0xFF).toInt()
            val r = ((value shr 16) and 0xFF).toInt()
            val g = ((value shr 8) and 0xFF).toInt()
            val b = (value and 0xFF).toInt()
            swingColorFromRgb(r, g, b, a / 255f)
        }

        else -> null
    }
}

/** Shortest distance between two hue values, in degrees. */
internal fun swingHueDistance(first: Float, second: Float): Float {
    val difference = abs((first - second) % 360f)
    return if (difference > 180f) 360f - difference else difference
}

private fun hexByte(value: Int): String =
    (value and 0xFF).toString(16).uppercase().padStart(2, '0')
