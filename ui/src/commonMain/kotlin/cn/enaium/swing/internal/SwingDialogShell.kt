package cn.enaium.swing.internal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import kotlinx.coroutines.delay

/**
 * Shared in-app dialog window used by option panes and file choosers. The
 * dialog is undecorated at the OS level and paints the active Swing look.
 */
@Composable
internal fun SwingDialogShell(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    width: Dp,
    modifier: Modifier = Modifier,
    showCloseButton: Boolean = true,
    onDefaultAction: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!visible) return
    val look = LocalSwingLookAndFeel.current
    val shape = RoundedCornerShape(if (look.flat) 8.dp else 0.dp)
    val focusRequester = androidx.compose.runtime.remember { FocusRequester() }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        delay(50)
        runCatching { focusRequester.requestFocus() }
    }
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
            dismissOnBackPress = true,
        ),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = modifier
                    .width(width)
                    .heightIn(max = 760.dp)
                    .padding(12.dp)
                    .shadow(if (look.flat) 18.dp else 6.dp, shape)
                    .background(look.colors.panelBackground, shape)
                    .border(
                        if (look.flat) 1.dp else look.metrics.borderWidth,
                        look.colors.windowBorder,
                        shape,
                    )
                    .focusRequester(focusRequester)
                    .focusable()
                    .onKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) {
                            false
                        } else {
                            when (event.key) {
                                Key.Escape -> {
                                    onDismissRequest()
                                    true
                                }

                                Key.Enter, Key.NumPadEnter -> {
                                    val action = onDefaultAction
                                    if (action != null) {
                                        action()
                                        true
                                    } else {
                                        false
                                    }
                                }

                                else -> false
                            }
                        }
                    },
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(if (look.flat) 32.dp else 26.dp)
                        .background(look.colors.titleBarBackground)
                        .padding(start = 8.dp, end = if (showCloseButton) 2.dp else 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SwingText(
                        text = title,
                        modifier = Modifier.weight(1f),
                        color = look.colors.titleBarForeground,
                    )
                    if (showCloseButton) {
                        Box(
                            Modifier
                                .size(20.dp)
                                .clickable(onClick = onDismissRequest),
                            contentAlignment = Alignment.Center,
                        ) {
                            SwingGlyph(
                                kind = SwingGlyphKind.Cross,
                                color = look.colors.titleBarForeground,
                                size = 11.dp,
                            )
                        }
                    }
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    content()
                }
                if (actions != null) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                        content = actions,
                    )
                }
                Spacer(Modifier.height(0.dp))
            }
        }
    }
}
