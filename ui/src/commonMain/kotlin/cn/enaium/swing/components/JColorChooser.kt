package cn.enaium.swing.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import cn.enaium.swing.internal.SwingText
import cn.enaium.swing.internal.parseSwingHexColor
import cn.enaium.swing.internal.swingColorFromRgb
import cn.enaium.swing.internal.swingColorToHex
import cn.enaium.swing.internal.swingHsvColor
import cn.enaium.swing.internal.swingHueDistance
import cn.enaium.swing.internal.toSwingHsv
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import kotlin.math.roundToInt

private data class SwingChooserSwatch(val name: String, val color: Color)

/** The thirteen standard AWT/Swing swatches. */
private val SwingChooserSwatches = listOf(
    SwingChooserSwatch("Black", Color(0xFF000000)),
    SwingChooserSwatch("Blue", Color(0xFF0000FF)),
    SwingChooserSwatch("Cyan", Color(0xFF00FFFF)),
    SwingChooserSwatch("Dark Gray", Color(0xFF404040)),
    SwingChooserSwatch("Gray", Color(0xFF808080)),
    SwingChooserSwatch("Green", Color(0xFF00FF00)),
    SwingChooserSwatch("Light Gray", Color(0xFFC0C0C0)),
    SwingChooserSwatch("Magenta", Color(0xFFFF00FF)),
    SwingChooserSwatch("Orange", Color(0xFFFFC800)),
    SwingChooserSwatch("Pink", Color(0xFFFFAFAF)),
    SwingChooserSwatch("Red", Color(0xFFFF0000)),
    SwingChooserSwatch("White", Color(0xFFFFFFFF)),
    SwingChooserSwatch("Yellow", Color(0xFFFFFF00)),
)

/**
 * An embedded Swing color chooser.
 *
 * The saturation/value square, hue bar, optional alpha bar, RGB/hex fields and
 * standard swatches all report through [onColorChange] immediately; no OK or
 * Cancel button is part of the embedded panel. The [color] parameter is the
 * single source of truth, so changing it externally updates every control.
 */
@Composable
fun JColorChooser(
    color: Color,
    onColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
    showAlpha: Boolean = false,
) {
    val look = LocalSwingLookAndFeel.current
    val hsv = color.toSwingHsv()
    var hue by remember { mutableStateOf(hsv.hue) }
    LaunchedEffect(color) {
        val incoming = color.toSwingHsv()
        if (incoming.saturation > 0.001f && incoming.value > 0.001f &&
            swingHueDistance(hue, incoming.hue) > 0.01f
        ) {
            hue = incoming.hue
        }
    }
    val initialColor = remember { color }
    val shape = RoundedCornerShape(if (look.flat) look.metrics.fieldCornerRadius else 0.dp)
    val currentHue = hue

    Column(
        modifier = modifier
            .widthIn(min = 300.dp)
            .clip(shape)
            .background(look.colors.panelBackground, shape)
            .border(1.dp, look.colors.border, shape)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SaturationValuePicker(
            hue = currentHue,
            saturation = hsv.saturation,
            value = hsv.value,
            onPick = { saturation, value ->
                onColorChange(swingHsvColor(currentHue, saturation, value, color.alpha))
            },
            modifier = Modifier
                .widthIn(min = 280.dp)
                .fillMaxWidth()
                .height(150.dp),
        )

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            SwingText(
                text = "Hue",
                color = look.colors.foreground,
                fontSize = look.metrics.smallFontSize,
            )
            HueSlider(
                hue = currentHue,
                onHueChange = { newHue ->
                    hue = newHue
                    onColorChange(swingHsvColor(newHue, hsv.saturation, hsv.value, color.alpha))
                },
            )
        }

        if (showAlpha) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SwingText(
                    text = "Alpha",
                    color = look.colors.foreground,
                    fontSize = look.metrics.smallFontSize,
                )
                AlphaSlider(
                    color = color,
                    alpha = color.alpha,
                    onAlphaChange = { alpha -> onColorChange(color.copy(alpha = alpha)) },
                )
            }
        }

        ColorFieldsRow(
            color = color,
            showAlpha = showAlpha,
            onColorChange = onColorChange,
        )

        SwatchGrid(color = color, onColorChange = onColorChange)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            JButton(
                text = "Reset",
                onClick = { onColorChange(initialColor) },
                minWidth = if (look.flat) 64.dp else 0.dp,
            )
        }
    }
}

/**
 * A modal Swing color chooser dialog with its own title bar, embedded
 * [JColorChooser] and Cancel/OK buttons.
 *
 * The selection is seeded from [initialColor] every time [visible] transitions
 * to `true`. OK reports the chosen color and then requests dismissal; Cancel,
 * the title-bar close button and the platform back/escape action only request
 * dismissal.
 */
@Composable
fun JColorChooserDialog(
    visible: Boolean,
    initialColor: Color = Color.White,
    onDismissRequest: () -> Unit,
    onColorSelected: (Color) -> Unit,
    showAlpha: Boolean = false,
) {
    var selected by remember { mutableStateOf(initialColor) }
    var wasVisible by remember { mutableStateOf(false) }
    LaunchedEffect(visible, initialColor) {
        if (visible && !wasVisible) selected = initialColor
        wasVisible = visible
    }
    if (!visible) return

    val look = LocalSwingLookAndFeel.current
    val shape = RoundedCornerShape(if (look.flat) 8.dp else 0.dp)
    val titleShape = RoundedCornerShape(
        topStart = if (look.flat) 8.dp else 0.dp,
        topEnd = if (look.flat) 8.dp else 0.dp,
    )

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(min = 320.dp, max = 400.dp)
                    .shadow(if (look.flat) 16.dp else 6.dp, shape)
                    .clip(shape)
                    .background(look.colors.panelBackground, shape)
                    .border(1.dp, look.colors.windowBorder, shape),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(look.colors.titleBarBackground, titleShape)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SwingText(
                        text = "Choose Color",
                        color = look.colors.titleBarForeground,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .clickable { onDismissRequest() }
                            .semantics { contentDescription = "Close" },
                        contentAlignment = Alignment.Center,
                    ) {
                        SwingText(
                            text = "✕",
                            color = look.colors.titleBarForeground,
                            fontSize = look.metrics.smallFontSize,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(look.colors.windowBorder),
                )
                JColorChooser(
                    color = selected,
                    onColorChange = { selected = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    showAlpha = showAlpha,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ColorPreview(
                        color = selected,
                        showAlpha = showAlpha,
                        modifier = Modifier.size(46.dp, 26.dp),
                    )
                    SwingText(
                        text = swingColorToHex(selected, showAlpha),
                        color = look.colors.foreground,
                        fontSize = look.metrics.smallFontSize,
                    )
                    Spacer(Modifier.weight(1f))
                    JButton(
                        text = "Cancel",
                        onClick = onDismissRequest,
                        minWidth = if (look.flat) 72.dp else 0.dp,
                    )
                    JButton(
                        text = "OK",
                        onClick = {
                            onColorSelected(selected)
                            onDismissRequest()
                        },
                        isDefault = true,
                        minWidth = if (look.flat) 72.dp else 0.dp,
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Color controls
// ---------------------------------------------------------------------------

@Composable
private fun SaturationValuePicker(
    hue: Float,
    saturation: Float,
    value: Float,
    onPick: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val latestOnPick by rememberUpdatedState(onPick)
    val shape = RoundedCornerShape(look.metrics.fieldCornerRadius)
    Canvas(
        modifier = modifier
            .clip(shape)
            .border(1.dp, look.colors.fieldBorder, shape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val applyAt: (Offset) -> Unit = { position ->
                        val width = size.width.toFloat()
                        val height = size.height.toFloat()
                        if (width > 0f && height > 0f) {
                            val newSaturation = (position.x / width).coerceIn(0f, 1f)
                            val newValue = (1f - position.y / height).coerceIn(0f, 1f)
                            latestOnPick(newSaturation, newValue)
                        }
                    }
                    applyAt(down.position)
                    down.consume()
                    drag(down.id) { change ->
                        applyAt(change.position)
                        change.consume()
                    }
                }
            },
    ) {
        drawRect(color = Color.White)
        drawRect(brush = Brush.horizontalGradient(listOf(Color.White, swingHsvColor(hue, 1f, 1f))))
        drawRect(brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))

        val markerX = saturation.coerceIn(0f, 1f) * size.width
        val markerY = (1f - value.coerceIn(0f, 1f)) * size.height
        drawCircle(
            color = Color.White,
            radius = 5.dp.toPx(),
            center = Offset(markerX, markerY),
            style = Stroke(width = 2.dp.toPx()),
        )
        drawCircle(
            color = Color.Black.copy(alpha = 0.55f),
            radius = 6.dp.toPx(),
            center = Offset(markerX, markerY),
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}

@Composable
private fun HueSlider(
    hue: Float,
    onHueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val latestOnHueChange by rememberUpdatedState(onHueChange)
    val shape = RoundedCornerShape(look.metrics.fieldCornerRadius)
    Canvas(
        modifier = modifier
            .widthIn(min = 280.dp)
            .fillMaxWidth()
            .height(18.dp)
            .clip(shape)
            .border(1.dp, look.colors.fieldBorder, shape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val applyAt: (Offset) -> Unit = { position ->
                        if (size.width > 0) {
                            latestOnHueChange((position.x / size.width.toFloat()).coerceIn(0f, 1f) * 360f)
                        }
                    }
                    applyAt(down.position)
                    down.consume()
                    drag(down.id) { change ->
                        applyAt(change.position)
                        change.consume()
                    }
                }
            },
    ) {
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(
                    Color(0xFFFF0000),
                    Color(0xFFFFFF00),
                    Color(0xFF00FF00),
                    Color(0xFF00FFFF),
                    Color(0xFF0000FF),
                    Color(0xFFFF00FF),
                    Color(0xFFFF0000),
                ),
            ),
        )
        val normalized = ((hue % 360f) + 360f) % 360f
        val markerWidth = 3.dp.toPx()
        val centerX = normalized / 360f * size.width
        val left = (centerX - markerWidth / 2f).coerceIn(0f, (size.width - markerWidth).coerceAtLeast(0f))
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(left, 0f),
            size = Size(markerWidth, size.height),
            cornerRadius = CornerRadius(1.dp.toPx()),
        )
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.55f),
            topLeft = Offset(left, 0f),
            size = Size(markerWidth, size.height),
            cornerRadius = CornerRadius(1.dp.toPx()),
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}

@Composable
private fun AlphaSlider(
    color: Color,
    alpha: Float,
    onAlphaChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val latestOnAlphaChange by rememberUpdatedState(onAlphaChange)
    val shape = RoundedCornerShape(look.metrics.fieldCornerRadius)
    Canvas(
        modifier = modifier
            .widthIn(min = 280.dp)
            .fillMaxWidth()
            .height(18.dp)
            .clip(shape)
            .border(1.dp, look.colors.fieldBorder, shape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val applyAt: (Offset) -> Unit = { position ->
                        if (size.width > 0) {
                            latestOnAlphaChange((position.x / size.width.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                    applyAt(down.position)
                    down.consume()
                    drag(down.id) { change ->
                        applyAt(change.position)
                        change.consume()
                    }
                }
            },
    ) {
        drawCheckerboard(
            light = Color(0xFFFFFFFF),
            dark = Color(0xFFC8C8C8),
            cellSize = 5.dp.toPx(),
        )
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(color.copy(alpha = 0f), color.copy(alpha = 1f)),
            ),
        )
        val markerWidth = 3.dp.toPx()
        val centerX = alpha.coerceIn(0f, 1f) * size.width
        val left = (centerX - markerWidth / 2f).coerceIn(0f, (size.width - markerWidth).coerceAtLeast(0f))
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(left, 0f),
            size = Size(markerWidth, size.height),
            cornerRadius = CornerRadius(1.dp.toPx()),
        )
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.55f),
            topLeft = Offset(left, 0f),
            size = Size(markerWidth, size.height),
            cornerRadius = CornerRadius(1.dp.toPx()),
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}

@Composable
private fun ColorFieldsRow(
    color: Color,
    showAlpha: Boolean,
    onColorChange: (Color) -> Unit,
) {
    val red = (color.red * 255f).roundToInt().coerceIn(0, 255)
    val green = (color.green * 255f).roundToInt().coerceIn(0, 255)
    val blue = (color.blue * 255f).roundToInt().coerceIn(0, 255)
    Row(
        modifier = Modifier
            .widthIn(min = 280.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ColorPreview(
            color = color,
            showAlpha = showAlpha,
            modifier = Modifier.size(58.dp, 46.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RgbField(
                    label = "R",
                    value = red,
                    onValueChange = { onColorChange(swingColorFromRgb(it, green, blue, color.alpha)) },
                    modifier = Modifier.width(62.dp),
                )
                RgbField(
                    label = "G",
                    value = green,
                    onValueChange = { onColorChange(swingColorFromRgb(red, it, blue, color.alpha)) },
                    modifier = Modifier.width(62.dp),
                )
                RgbField(
                    label = "B",
                    value = blue,
                    onValueChange = { onColorChange(swingColorFromRgb(red, green, it, color.alpha)) },
                    modifier = Modifier.width(62.dp),
                )
            }
            HexField(
                color = color,
                showAlpha = showAlpha,
                onColorChange = onColorChange,
                modifier = Modifier
                    .widthIn(min = 200.dp)
                    .fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun RgbField(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val shape = RoundedCornerShape(look.metrics.fieldCornerRadius)
    var text by remember { mutableStateOf(value.toString()) }
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(value, focused) {
        if (!focused) text = value.toString()
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        SwingText(
            text = label,
            color = look.colors.foreground,
            fontSize = look.metrics.smallFontSize,
        )
        BasicTextField(
            value = text,
            onValueChange = { raw ->
                val digits = raw.filter { it.isDigit() }.take(3)
                text = digits
                digits.toIntOrNull()?.let { onValueChange(it.coerceIn(0, 255)) }
            },
            modifier = Modifier
                .weight(1f)
                .height(22.dp)
                .background(look.colors.fieldBackground, shape)
                .border(1.dp, if (focused) look.colors.fieldFocusedBorder else look.colors.fieldBorder, shape)
                .padding(horizontal = 4.dp, vertical = 3.dp)
                .onFocusChanged { state ->
                    focused = state.isFocused
                    if (!state.isFocused) text = value.toString()
                },
            enabled = true,
            singleLine = true,
            textStyle = TextStyle(
                color = look.colors.fieldForeground,
                fontFamily = look.metrics.fontFamily,
                fontSize = look.metrics.fontSize,
                textAlign = TextAlign.End,
            ),
            cursorBrush = SolidColor(look.colors.fieldForeground),
        )
    }
}

@Composable
private fun HexField(
    color: Color,
    showAlpha: Boolean,
    onColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val shape = RoundedCornerShape(look.metrics.fieldCornerRadius)
    val maxDigits = if (showAlpha) 8 else 6
    var text by remember(showAlpha) { mutableStateOf(swingColorToHex(color, showAlpha).removePrefix("#")) }
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(color, showAlpha, focused) {
        if (!focused) text = swingColorToHex(color, showAlpha).removePrefix("#")
    }
    Row(
        modifier = modifier
            .height(24.dp)
            .background(look.colors.fieldBackground, shape)
            .border(1.dp, if (focused) look.colors.fieldFocusedBorder else look.colors.fieldBorder, shape)
            .padding(horizontal = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SwingText(
            text = "#",
            color = look.colors.disabledForeground,
            fontSize = look.metrics.smallFontSize,
        )
        Spacer(Modifier.width(2.dp))
        BasicTextField(
            value = text,
            onValueChange = { raw ->
                val cleaned = raw
                    .filter { it.isDigit() || it.lowercaseChar() in 'a'..'f' }
                    .take(maxDigits)
                text = cleaned
                if (cleaned.length == maxDigits) {
                    parseSwingHexColor(cleaned, defaultAlpha = color.alpha)?.let(onColorChange)
                }
            },
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { state ->
                    focused = state.isFocused
                    if (!state.isFocused) {
                        text = swingColorToHex(color, showAlpha).removePrefix("#")
                    }
                },
            enabled = true,
            singleLine = true,
            textStyle = TextStyle(
                color = look.colors.fieldForeground,
                fontFamily = look.metrics.fontFamily,
                fontSize = look.metrics.fontSize,
            ),
            cursorBrush = SolidColor(look.colors.fieldForeground),
        )
    }
}

@Composable
private fun ColorPreview(
    color: Color,
    showAlpha: Boolean,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val shape = RoundedCornerShape(2.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .border(1.dp, look.colors.fieldBorder, shape),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            if (showAlpha) {
                drawCheckerboard(
                    light = Color(0xFFFFFFFF),
                    dark = Color(0xFFC8C8C8),
                    cellSize = 6.dp.toPx(),
                )
                drawRect(color = color)
            } else {
                drawRect(color = color.copy(alpha = 1f))
            }
        }
    }
}

@Composable
private fun SwatchGrid(
    color: Color,
    onColorChange: (Color) -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SwingText(
            text = "Swatches",
            color = look.colors.foreground,
            fontSize = look.metrics.smallFontSize,
        )
        SwingChooserSwatches.chunked(8).forEach { rowSwatches ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                rowSwatches.forEach { swatch ->
                    val selected = color.toArgb() == swatch.color.toArgb()
                    val shape = RoundedCornerShape(2.dp)
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(shape)
                            .background(swatch.color)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) look.colors.focusColor else look.colors.fieldBorder,
                                shape = shape,
                            )
                            .clickable { onColorChange(swatch.color) }
                            .semantics { contentDescription = swatch.name },
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Shared painting
// ---------------------------------------------------------------------------

private fun DrawScope.drawCheckerboard(
    light: Color,
    dark: Color,
    cellSize: Float,
) {
    drawRect(color = light)
    if (cellSize <= 0f) return
    val columns = (size.width / cellSize).toInt() + 1
    val rows = (size.height / cellSize).toInt() + 1
    for (row in 0 until rows) {
        for (column in 0 until columns) {
            if ((row + column) % 2 == 0) continue
            val left = column * cellSize
            val top = row * cellSize
            drawRect(
                color = dark,
                topLeft = Offset(left, top),
                size = Size(
                    width = cellSize.coerceAtMost(size.width - left),
                    height = cellSize.coerceAtMost(size.height - top),
                ),
            )
        }
    }
}
