package cn.enaium.swing.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds

/**
 * A Swing layered pane. Layers are expressed with Compose's normal child
 * order: later children paint on top, and callers can use `Modifier.zIndex`
 * inside the supplied [BoxScope]. Painting is clipped to the pane bounds.
 */
@Composable
fun JLayeredPane(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.clipToBounds(),
        content = content,
    )
}
