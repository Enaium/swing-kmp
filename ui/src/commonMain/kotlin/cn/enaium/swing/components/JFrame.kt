package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingWindowChrome
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * An in-app Swing frame surface.
 *
 * This is the window content plus its Swing title bar and menu bar, meant to
 * be embedded in a Compose tree on every platform. On desktop an OS window
 * still surrounds it. Undecorated by default; [decorated] paints the themed
 * Swing title bar with the close glyph.
 */
@Composable
fun JFrame(
    modifier: Modifier = Modifier,
    title: String? = null,
    menuBar: (@Composable () -> Unit)? = null,
    decorated: Boolean = false,
    closable: Boolean = false,
    onCloseRequest: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .border(1.dp, colors.windowBorder)
            .clipToBounds(),
    ) {
        if (decorated) {
            SwingWindowChrome(
                title = title.orEmpty(),
                active = true,
                closable = closable,
                showIcon = true,
                onClose = onCloseRequest,
                height = 28.dp,
            )
        }
        if (menuBar != null) {
            menuBar()
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            content()
        }
    }
}
