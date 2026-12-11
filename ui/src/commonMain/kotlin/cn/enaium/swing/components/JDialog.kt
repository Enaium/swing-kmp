package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import cn.enaium.swing.internal.SwingWindowChrome
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A Swing dialog: an undecorated platform dialog window painted with the
 * Swing title bar and window border.
 *
 * The panel starts at [width] and wraps its content height, but is capped to a
 * fraction of the screen with an internal vertical scroll. When [resizable]
 * the bottom-right grip changes the width and height within their bounds.
 * [modal] only controls whether the platform back gesture dismisses the
 * dialog; the close glyph always calls [onDismissRequest].
 */
@Composable
fun JDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    modal: Boolean = true,
    resizable: Boolean = true,
    width: Dp = 480.dp,
    content: @Composable () -> Unit,
) {
    if (!visible) return
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val density = LocalDensity.current

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
            dismissOnBackPress = modal,
        ),
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val maxPanelWidth = (maxWidth - 32.dp).coerceAtLeast(200.dp)
            val maxPanelHeight = (maxHeight * 0.85f).coerceAtLeast(120.dp)

            var panelWidth by remember { mutableStateOf(width.coerceAtMost(maxPanelWidth)) }
            var panelHeight by remember { mutableStateOf<Dp?>(null) }
            var measuredHeight by remember { mutableStateOf(120.dp) }

            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .then(modifier)
                        .width(panelWidth)
                        .then(
                            if (panelHeight != null) {
                                Modifier.height(panelHeight!!)
                            } else {
                                Modifier.heightIn(max = maxPanelHeight)
                            },
                        )
                        .shadow(if (look.flat) 16.dp else 6.dp)
                        .background(colors.panelBackground)
                        .border(1.dp, colors.windowBorder)
                        .clipToBounds()
                        .onGloballyPositioned {
                            measuredHeight = with(density) { it.size.height.toDp() }
                        },
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        SwingWindowChrome(
                            title = title,
                            modifier = Modifier.fillMaxWidth(),
                            active = true,
                            closable = true,
                            showIcon = true,
                            onClose = onDismissRequest,
                            height = 26.dp,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                        ) {
                            content()
                        }
                    }
                    if (resizable) {
                        DialogResizeGrip(
                            modifier = Modifier.align(Alignment.BottomEnd),
                            onDrag = { dx, dy ->
                                panelWidth = (panelWidth + dx).coerceIn(200.dp, maxPanelWidth)
                                panelHeight = ((panelHeight ?: measuredHeight) + dy)
                                    .coerceIn(120.dp, maxPanelHeight)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogResizeGrip(
    modifier: Modifier = Modifier,
    onDrag: (dx: Dp, dy: Dp) -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val density = LocalDensity.current
    val currentOnDrag by rememberUpdatedState(onDrag)
    Box(
        modifier = modifier
            .size(16.dp)
            .pointerInput(density) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    currentOnDrag(
                        with(density) { dragAmount.x.toDp() },
                        with(density) { dragAmount.y.toDp() },
                    )
                }
            }
            .drawBehind {
                val stroke = 1.dp.toPx()
                val color = look.colors.windowBorder
                val inset = 2.dp.toPx()
                for (i in 1..3) {
                    val step = i * 3.dp.toPx()
                    drawLine(
                        color = color,
                        start = Offset(size.width - step - inset, size.height - inset),
                        end = Offset(size.width - inset, size.height - step - inset),
                        strokeWidth = stroke,
                    )
                }
            },
    )
}
