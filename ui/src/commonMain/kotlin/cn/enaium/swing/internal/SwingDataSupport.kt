package cn.enaium.swing.internal

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerKeyboardModifiers
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isMetaPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.isAltPressed as keyIsAltPressed
import androidx.compose.ui.input.key.isCtrlPressed as keyIsCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed as keyIsMetaPressed
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import cn.enaium.swing.SwingSelectionMode
import cn.enaium.swing.theme.SwingColors
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import kotlinx.coroutines.withTimeoutOrNull

// ---------------------------------------------------------------------------
// Selection model shared by JList and JTree
// ---------------------------------------------------------------------------

/** Result of a selection gesture: the new selection plus the new anchor. */
internal data class SwingSelectionResult(
    val indices: Set<Int>,
    val anchor: Int?,
)

/** Every index between [from] and [to], inclusive and direction agnostic. */
internal fun swingRange(from: Int, to: Int): Set<Int> {
    val low = if (from <= to) from else to
    val high = if (from <= to) to else from
    return (low..high).toSet()
}

/**
 * Applies Swing's `ListSelectionModel` gesture rules.
 *
 * `Ctrl` toggles one row in [SwingSelectionMode.MultipleInterval], `Shift`
 * extends from the anchor, and a plain click replaces the selection.
 */
internal fun swingApplySelection(
    mode: SwingSelectionMode,
    current: Set<Int>,
    clicked: Int,
    anchor: Int?,
    ctrl: Boolean,
    shift: Boolean,
): SwingSelectionResult = when (mode) {
    SwingSelectionMode.Single -> SwingSelectionResult(setOf(clicked), clicked)

    SwingSelectionMode.SingleInterval -> {
        if (shift) {
            val from = anchor ?: clicked
            SwingSelectionResult(swingRange(from, clicked), from)
        } else {
            SwingSelectionResult(setOf(clicked), clicked)
        }
    }

    SwingSelectionMode.MultipleInterval -> when {
        shift -> {
            val from = anchor ?: clicked
            val base = if (ctrl) current else emptySet()
            SwingSelectionResult(base + swingRange(from, clicked), from)
        }

        ctrl -> SwingSelectionResult(
            indices = if (clicked in current) current - clicked else current + clicked,
            anchor = clicked,
        )

        else -> SwingSelectionResult(setOf(clicked), clicked)
    }
}

// ---------------------------------------------------------------------------
// Row painting
// ---------------------------------------------------------------------------

internal fun SwingColors.swingSelectionBackground(focused: Boolean): Color =
    if (focused) selectionBackground else inactiveSelectionBackground

internal fun SwingColors.swingRowTextColor(selected: Boolean, enabled: Boolean, focused: Boolean): Color = when {
    selected -> if (focused) selectionForeground else inactiveSelectionForeground
    enabled -> fieldForeground
    else -> disabledForeground
}

/** Insets only exposed ends. Adjacent selected cells share square edges. */
internal fun Modifier.swingSelectionBackground(
    color: Color,
    cornerRadius: Dp,
    horizontalInset: Dp,
    top: Boolean = true,
    bottom: Boolean = true,
    start: Boolean = true,
    end: Boolean = true,
): Modifier {
    if (cornerRadius <= 0.dp && horizontalInset <= 0.dp) return background(color)
    return drawWithCache {
        val left = if (layoutDirection == LayoutDirection.Ltr) start else end
        val right = if (layoutDirection == LayoutDirection.Ltr) end else start
        val inset = horizontalInset.toPx().coerceIn(0f, size.width / 2)
        val x1 = if (left) inset else 0f
        val x2 = if (right) size.width - inset else size.width
        val radius = CornerRadius(cornerRadius.toPx().coerceIn(0f, minOf(x2 - x1, size.height) / 2))
        val path = Path().apply {
            addRoundRect(RoundRect(
                left = x1, top = 0f, right = x2, bottom = size.height,
                topLeftCornerRadius = if (top && left) radius else CornerRadius.Zero,
                topRightCornerRadius = if (top && right) radius else CornerRadius.Zero,
                bottomRightCornerRadius = if (bottom && right) radius else CornerRadius.Zero,
                bottomLeftCornerRadius = if (bottom && left) radius else CornerRadius.Zero,
            ))
        }
        onDrawBehind { drawPath(path, color) }
    }
}

// ---------------------------------------------------------------------------
// Pointer gestures
// ---------------------------------------------------------------------------

/**
 * Row/cell tap handling that also reports the keyboard modifiers held during
 * the press. [onClick] fires as soon as the primary pointer is released, so a
 * double click still selects the row before [onDoubleClick] runs.
 *
 * A child control that consumes the press (for example a tree disclosure
 * chevron) suppresses [onClick].
 */
@Composable
internal fun Modifier.swingDataClick(
    enabled: Boolean = true,
    onDoubleClick: (() -> Unit)? = null,
    onClick: (ctrl: Boolean, shift: Boolean) -> Unit,
): Modifier {
    if (!enabled) return this
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnDoubleClick by rememberUpdatedState(onDoubleClick)
    return this.then(
        Modifier.pointerInput(enabled) {
            awaitEachGesture {
                awaitFirstDown()
                val modifiers: PointerKeyboardModifiers = currentEvent.keyboardModifiers
                val ctrl = modifiers.isCtrlPressed || modifiers.isMetaPressed
                val shift = modifiers.isShiftPressed
                val up = waitForUpOrCancellation() ?: return@awaitEachGesture
                up.consume()
                currentOnClick(ctrl, shift)
                val doubleClick = currentOnDoubleClick
                if (doubleClick != null) {
                    val secondDown = withTimeoutOrNull(viewConfiguration.doubleTapTimeoutMillis) {
                        awaitFirstDown()
                    }
                    if (secondDown != null) {
                        val secondUp = waitForUpOrCancellation() ?: return@awaitEachGesture
                        secondUp.consume()
                        doubleClick()
                    }
                }
            }
        },
    )
}

/** Whether the key event carries a printable character typed without shortcuts. */
internal fun KeyEvent.isPrintableCharacter(): Boolean {
    if (keyIsCtrlPressed || keyIsMetaPressed || keyIsAltPressed) return false
    val code = utf16CodePoint
    return code in 32..0xFFFF && code != 127
}

// ---------------------------------------------------------------------------
// Field chrome
// ---------------------------------------------------------------------------

/**
 * Paints a Swing text-field style frame behind the receiver: a square inset
 * bevel for native Metal and a rounded border plus focus ring for flat themes.
 */
@Composable
internal fun Modifier.swingDataFieldChrome(
    focused: Boolean,
    enabled: Boolean = true,
): Modifier {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val metrics = look.metrics
    return drawWithContent {
        drawContent()
        val stroke = 1.dp.toPx()
        val borderColor = when {
            !enabled -> colors.controlShadow
            focused -> colors.fieldFocusedBorder
            else -> colors.fieldBorder
        }
        if (look.flat) {
            val radius = CornerRadius(metrics.fieldCornerRadius.toPx())
            drawRoundRect(
                color = borderColor,
                cornerRadius = radius,
                style = Stroke(width = if (focused) stroke * 1.5f else stroke),
            )
            if (focused && enabled) {
                val inset = stroke * 1.5f
                drawRoundRect(
                    color = colors.focusColor.copy(alpha = 0.45f),
                    topLeft = Offset(inset, inset),
                    size = androidx.compose.ui.geometry.Size(
                        (size.width - inset * 2).coerceAtLeast(0f),
                        (size.height - inset * 2).coerceAtLeast(0f),
                    ),
                    cornerRadius = CornerRadius(
                        (metrics.fieldCornerRadius.toPx() - inset).coerceAtLeast(0f),
                    ),
                    style = Stroke(width = stroke),
                )
            }
        } else {
            drawRect(color = borderColor, style = Stroke(width = stroke))
            val highlight = if (enabled) colors.controlHighlight else colors.controlShadow
            drawLine(
                color = highlight,
                start = Offset(stroke, stroke),
                end = Offset(size.width - stroke, stroke),
                strokeWidth = stroke,
            )
            drawLine(
                color = highlight,
                start = Offset(stroke, stroke),
                end = Offset(stroke, size.height - stroke),
                strokeWidth = stroke,
            )
            drawLine(
                color = colors.controlShadow,
                start = Offset(stroke, size.height - stroke),
                end = Offset(size.width - stroke, size.height - stroke),
                strokeWidth = stroke,
            )
            drawLine(
                color = colors.controlShadow,
                start = Offset(size.width - stroke, stroke),
                end = Offset(size.width - stroke, size.height - stroke),
                strokeWidth = stroke,
            )
        }
    }
}
