package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingWindowChrome
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import kotlin.math.roundToInt

/**
 * A genuine internal window for a [JDesktopPane].
 *
 * The frame has real position and size state: the title bar can be dragged to
 * move the window, the bottom-right grip resizes it (minimum 160x100 dp), and
 * clicking anywhere selects it. The caller positions the frame with
 * `Modifier.offset`, so multiple frames can be stacked inside a desktop pane.
 */
@Composable
fun JInternalFrame(
    title: String,
    modifier: Modifier = Modifier,
    closable: Boolean = true,
    resizable: Boolean = true,
    selected: Boolean = true,
    onClose: () -> Unit = {},
    onSelected: () -> Unit = {},
    content: @Composable BoxScope.() -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val density = LocalDensity.current
    val shape = RectangleShape

    var frameOffset by remember { mutableStateOf(IntOffset.Zero) }
    var frameWidth by remember { mutableStateOf(320.dp) }
    var frameHeight by remember { mutableStateOf(200.dp) }
    val currentOnSelected by rememberUpdatedState(onSelected)
    val titleInteraction = remember { MutableInteractionSource() }
    val bodyInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .offset { frameOffset }
            .width(frameWidth)
            .height(frameHeight)
            .shadow(if (look.flat) 8.dp else 2.dp, shape, clip = false)
            .background(colors.panelBackground, shape)
            .border(1.dp, colors.windowBorder, shape)
            .clipToBounds(),
    ) {
        Column(Modifier.fillMaxSize()) {
            SwingWindowChrome(
                title = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = titleInteraction,
                        indication = null,
                        onClick = onSelected,
                    ),
                active = selected,
                closable = closable,
                showIcon = true,
                onClose = onClose,
                height = 24.dp,
                contentModifier = Modifier.pointerInput(density) {
                    detectDragGestures(
                        onDragStart = { currentOnSelected() },
                    ) { change, dragAmount ->
                        change.consume()
                        frameOffset = frameOffset + IntOffset(
                            dragAmount.x.roundToInt(),
                            dragAmount.y.roundToInt(),
                        )
                    }
                },
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clickable(
                        interactionSource = bodyInteraction,
                        indication = null,
                        onClick = onSelected,
                    ),
            ) {
                content()
            }
        }

        if (resizable) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(14.dp)
                    .pointerInput(density) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val dx = with(density) { dragAmount.x.toDp() }
                            val dy = with(density) { dragAmount.y.toDp() }
                            frameWidth = (frameWidth + dx).coerceIn(160.dp, 1600.dp)
                            frameHeight = (frameHeight + dy).coerceIn(100.dp, 1200.dp)
                        }
                    }
                    .drawBehind {
                        val stroke = 1.dp.toPx()
                        val color = colors.controlDarkShadow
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
    }
}
