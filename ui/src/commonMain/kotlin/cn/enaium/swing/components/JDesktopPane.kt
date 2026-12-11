package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A Swing desktop pane: the themed desktop surface that hosts internal
 * frames. Children are positioned with `Modifier.offset` and painting is
 * clipped to the desktop bounds.
 */
@Composable
fun JDesktopPane(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(look.colors.desktopBackground)
            .clipToBounds(),
        content = content,
    )
}
