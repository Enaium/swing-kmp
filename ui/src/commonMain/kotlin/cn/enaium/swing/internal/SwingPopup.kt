package cn.enaium.swing.internal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import cn.enaium.swing.theme.LocalSwingLookAndFeel

internal enum class SwingPopupPlacement {
    /** Below the anchor, left aligned. Flips above when clipped. */
    Below,

    /** To the right of the anchor, top aligned. Flips left when clipped. */
    Right,

    /** At the anchor's top-left plus [SwingPopup.offset] (context menus). */
    AtOffset,
}

private class SwingPopupPositionProvider(
    private val placement: SwingPopupPlacement,
    private val offset: IntOffset,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val popupWidth = popupContentSize.width
        val popupHeight = popupContentSize.height
        return when (placement) {
            SwingPopupPlacement.Below -> {
                val x = anchorBounds.left + offset.x
                val below = anchorBounds.bottom + offset.y
                val above = anchorBounds.top - popupHeight + offset.y
                val y = if (below + popupHeight <= windowSize.height || above < 0) below else above
                IntOffset(
                    x = x.coerceIn(0, (windowSize.width - popupWidth).coerceAtLeast(0)),
                    y = y.coerceIn(0, (windowSize.height - popupHeight).coerceAtLeast(0)),
                )
            }

            SwingPopupPlacement.Right -> {
                val right = anchorBounds.right + offset.x
                val left = anchorBounds.left - popupWidth + offset.x
                val x = if (right + popupWidth <= windowSize.width || left < 0) right else left
                val y = (anchorBounds.top + offset.y).coerceIn(0, (windowSize.height - popupHeight).coerceAtLeast(0))
                IntOffset(
                    x = x.coerceIn(0, (windowSize.width - popupWidth).coerceAtLeast(0)),
                    y = y,
                )
            }

            SwingPopupPlacement.AtOffset -> IntOffset(
                x = (anchorBounds.left + offset.x).coerceIn(0, (windowSize.width - popupWidth).coerceAtLeast(0)),
                y = (anchorBounds.top + offset.y).coerceIn(0, (windowSize.height - popupHeight).coerceAtLeast(0)),
            )
        }
    }
}

/**
 * A themed Swing popup. Used by menus, combo boxes, tooltips and context menus.
 */
@Composable
internal fun SwingPopup(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    placement: SwingPopupPlacement = SwingPopupPlacement.Below,
    offset: IntOffset = IntOffset.Zero,
    width: Dp? = null,
    focusable: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!expanded) return
    val look = LocalSwingLookAndFeel.current
    val shape = RoundedCornerShape(look.metrics.popupCornerRadius)
    val background = look.colors.popupBackground
    val border = look.colors.popupBorder
    Popup(
        popupPositionProvider = SwingPopupPositionProvider(placement, offset),
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(
            focusable = focusable,
            dismissOnClickOutside = true,
            dismissOnBackPress = true,
            clippingEnabled = false,
        ),
    ) {
        val surface = modifier
            .then(
                if (width != null) {
                    Modifier.width(width)
                } else {
                    Modifier.width(IntrinsicSize.Max)
                },
            )
            .shadow(if (look.flat) 10.dp else 0.dp, shape)
            .background(background, shape)
            .border(if (look.flat) 1.dp else look.metrics.borderWidth, border, shape)
            .padding(contentPadding)
        Box(surface) {
            androidx.compose.foundation.layout.Column(content = content)
        }
    }
}

/** Shared shape for popup surfaces. */
@Composable
internal fun swingPopupShape(): Shape {
    val look = LocalSwingLookAndFeel.current
    return RoundedCornerShape(look.metrics.popupCornerRadius)
}

/** Shared popup border color. */
@Composable
internal fun swingPopupBorder() = LocalSwingLookAndFeel.current.colors.popupBorder
