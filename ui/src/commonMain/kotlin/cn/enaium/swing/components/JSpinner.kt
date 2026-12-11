package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingGlyph
import cn.enaium.swing.internal.SwingGlyphKind
import cn.enaium.swing.internal.SwingText
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.internal.swingDataFieldChrome
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.theme.darken
import cn.enaium.swing.theme.lighten

/**
 * A numeric Swing spinner.
 *
 * Typed values are parsed on Enter or focus loss, clamped to [min]..[max] and
 * snapped to [step] from [min]. The arrow buttons step the current value.
 */
@Composable
fun JSpinner(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 0,
    max: Int = 100,
    step: Int = 1,
    enabled: Boolean = true,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val metrics = look.metrics
    val low = minOf(min, max)
    val high = maxOf(min, max)
    val safeStep = step.coerceAtLeast(1)
    var draft by remember { mutableStateOf(value.toString()) }
    var focused by remember { mutableStateOf(false) }
    val contentColor = if (enabled) colors.fieldForeground else colors.disabledForeground

    fun snap(raw: Int): Int {
        val clamped = raw.coerceIn(low, high)
        if (safeStep == 1) return clamped
        val offset = clamped - low
        val snapped = low + ((offset + safeStep / 2) / safeStep) * safeStep
        return snapped.coerceIn(low, high)
    }

    fun commitDraft(): Int {
        val parsed = draft.trim().toIntOrNull()
        val next = if (parsed == null) value.coerceIn(low, high) else snap(parsed)
        draft = next.toString()
        if (next != value) onValueChange(next)
        return next
    }

    fun adjust(delta: Int) {
        val parsed = draft.trim().toIntOrNull()
        val base = if (parsed != null) snap(parsed) else value.coerceIn(low, high)
        val next = (base + delta * safeStep).coerceIn(low, high)
        draft = next.toString()
        if (next != value) onValueChange(next)
    }

    LaunchedEffect(value, focused) {
        if (!focused) {
            val text = value.toString()
            if (draft != text) draft = text
        }
    }

    SpinnerFrame(
        modifier = modifier,
        focused = focused,
        enabled = enabled,
        toolTipText = toolTipText,
        onUp = { adjust(1) },
        onDown = { adjust(-1) },
    ) {
        BasicTextField(
            value = draft,
            onValueChange = { input -> draft = sanitizeSpinnerInput(input) },
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { state ->
                    if (state.isFocused) {
                        focused = true
                    } else if (focused) {
                        focused = false
                        commitDraft()
                    }
                }
                .onKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                    when (event.key) {
                        Key.Enter, Key.NumPadEnter -> {
                            commitDraft()
                            true
                        }

                        else -> false
                    }
                },
            enabled = enabled,
            textStyle = TextStyle(
                color = contentColor,
                fontSize = metrics.fontSize,
                fontFamily = metrics.fontFamily,
                fontWeight = metrics.fontWeight,
            ),
            singleLine = true,
            cursorBrush = SolidColor(contentColor),
        )
    }
}

/**
 * A list spinner. The value is the selected index; the arrow buttons clamp
 * within the list instead of wrapping.
 */
@Composable
fun JSpinner(
    values: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val metrics = look.metrics
    val contentColor = if (enabled) colors.fieldForeground else colors.disabledForeground
    val currentIndex = if (values.isEmpty()) -1 else selectedIndex.coerceIn(values.indices)

    SpinnerFrame(
        modifier = modifier,
        focused = false,
        enabled = enabled,
        toolTipText = toolTipText,
        onUp = {
            if (currentIndex > 0) onSelectedIndexChange(currentIndex - 1)
        },
        onDown = {
            if (currentIndex >= 0 && currentIndex < values.lastIndex) {
                onSelectedIndexChange(currentIndex + 1)
            }
        },
    ) {
        SwingText(
            text = values.getOrNull(currentIndex).orEmpty(),
            modifier = Modifier.fillMaxWidth(),
            color = contentColor,
            fontSize = metrics.fontSize,
            fontWeight = metrics.fontWeight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            softWrap = false,
        )
    }
}

@Composable
private fun SpinnerFrame(
    modifier: Modifier,
    focused: Boolean,
    enabled: Boolean,
    toolTipText: String?,
    onUp: () -> Unit,
    onDown: () -> Unit,
    content: @Composable () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val metrics = look.metrics
    val shape = if (look.flat) RoundedCornerShape(metrics.fieldCornerRadius) else RectangleShape
    val buttonWidth = 17.dp
    val dividerThickness = if (look.flat) 1.dp else metrics.borderWidth

    SwingTooltipArea(text = toolTipText, modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(metrics.spinnerHeight)
                .clip(shape)
                .background(colors.fieldBackground, shape)
                .swingDataFieldChrome(focused = focused, enabled = enabled),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                content()
            }
            Box(
                modifier = Modifier
                    .width(dividerThickness)
                    .fillMaxHeight()
                    .background(if (look.flat) colors.controlShadow else colors.controlDarkShadow),
            )
            Column(
                modifier = Modifier
                    .width(buttonWidth)
                    .fillMaxHeight(),
            ) {
                SpinnerButton(
                    up = true,
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                    onClick = onUp,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dividerThickness)
                        .background(if (look.flat) colors.controlShadow else colors.controlDarkShadow),
                )
                SpinnerButton(
                    up = false,
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                    onClick = onDown,
                )
            }
        }
    }
}

@Composable
private fun SpinnerButton(
    up: Boolean,
    enabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val background: Brush = if (look.flat) {
        SolidColor(
            when {
                pressed && enabled -> colors.buttonPressedBackground
                hovered && enabled -> colors.buttonHoverBackground
                else -> colors.controlBackground
            },
        )
    } else {
        val shift = when {
            pressed -> 0f
            hovered -> 0.10f
            else -> 0f
        }
        Brush.verticalGradient(
            0f to (if (pressed) colors.buttonPressedBackground else colors.buttonGradientStart).lighten(shift),
            0.32f to colors.buttonGradientHighlight,
            1f to (if (pressed) colors.buttonPressedBackground else colors.buttonGradientEnd).lighten(shift),
        )
    }
    val arrowColor = if (enabled) colors.foreground else colors.disabledForeground
    Box(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .background(background)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (look.flat) {
            SwingGlyph(
                kind = if (up) SwingGlyphKind.ArrowUp else SwingGlyphKind.ArrowDown,
                color = arrowColor,
                size = 9.dp,
                strokeWidth = 1.2.dp,
            )
        } else {
            SwingGlyph(
                kind = if (up) SwingGlyphKind.TriangleUp else SwingGlyphKind.TriangleDown,
                color = arrowColor,
                size = 6.dp,
            )
        }
    }
}

private fun sanitizeSpinnerInput(input: String): String {
    val negative = input.startsWith("-")
    val digits = input.filter { it.isDigit() }
    return if (negative) "-$digits" else digits
}
