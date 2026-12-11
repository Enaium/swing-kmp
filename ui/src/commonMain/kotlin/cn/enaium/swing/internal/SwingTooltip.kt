package cn.enaium.swing.internal

import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import kotlinx.coroutines.delay

private class TooltipPositionProvider : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val x = anchorBounds.left
            .coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
        val below = anchorBounds.bottom + 4
        val above = anchorBounds.top - popupContentSize.height - 4
        val y = if (below + popupContentSize.height <= windowSize.height || above < 0) below else above
        return IntOffset(x, y.coerceIn(0, (windowSize.height - popupContentSize.height).coerceAtLeast(0)))
    }
}

/**
 * Shows a Swing tooltip for the wrapped content after the Swing hover delay.
 */
@Composable
internal fun SwingTooltipArea(
    text: String?,
    modifier: Modifier = Modifier,
    propagateMinConstraints: Boolean = false,
    content: @Composable () -> Unit,
) {
    if (text.isNullOrBlank()) {
        Box(modifier, propagateMinConstraints = propagateMinConstraints) { content() }
        return
    }
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    var visible by remember { mutableStateOf(false) }
    val delayMillis = LocalSwingLookAndFeel.current.metrics.tooltipDelayMillis
    LaunchedEffect(hovered, text) {
        if (hovered) {
            delay(delayMillis)
            if (hovered) visible = true
        } else {
            visible = false
        }
    }
    Box(
        modifier.hoverable(interactionSource),
        propagateMinConstraints = propagateMinConstraints,
    ) {
        content()
        if (visible && hovered) {
            Popup(
                popupPositionProvider = TooltipPositionProvider(),
                onDismissRequest = { visible = false },
                properties = PopupProperties(
                    focusable = false,
                    dismissOnClickOutside = false,
                    dismissOnBackPress = false,
                    clippingEnabled = false,
                ),
            ) {
                SwingTooltipBubble(text)
            }
        }
    }
}

/** The tooltip surface itself, also used by the public `JToolTip` component. */
@Composable
internal fun SwingTooltipBubble(text: String) {
    val look = LocalSwingLookAndFeel.current
    val shape = RoundedCornerShape(if (look.flat) look.metrics.popupCornerRadius else 0.dp)
    Box(
        Modifier
            .background(look.colors.tooltipBackground, shape)
            .border(1.dp, look.colors.tooltipBorder, shape)
            .padding(horizontal = 5.dp, vertical = 3.dp),
    ) {
        SwingText(
            text = text,
            color = look.colors.tooltipForeground,
            fontSize = look.metrics.fontSize,
        )
    }
}
