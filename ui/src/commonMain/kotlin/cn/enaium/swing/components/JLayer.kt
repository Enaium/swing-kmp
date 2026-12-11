package cn.enaium.swing.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Swing `JLayer`: decorates [content] with an overlay [layer]. The overlay is
 * composed above the view and can draw or intercept input, mirroring a
 * `LayerUI` that paints over the view.
 */
@Composable
fun JLayer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
    layer: (@Composable BoxScope.() -> Unit)? = null,
) {
    Box(modifier = modifier) {
        content()
        layer?.invoke(this)
    }
}
