package cn.enaium.swing.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import cn.enaium.swing.theme.LocalSwingContentColor
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * Renders an [ImageVector] using the Swing icon color by default.
 *
 * This is a Compose-style image helper, not a Swing component. Icon-bearing
 * components also accept [ImageVector] directly through their `icon`
 * parameters.
 */
@Composable
fun Icon(
    imageVector: ImageVector,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    tint: Color? = null,
) {
    val resolvedTint = tint ?: LocalSwingContentColor.current ?: LocalSwingLookAndFeel.current.colors.icon
    Image(
        painter = rememberVectorPainter(imageVector),
        contentDescription = contentDescription,
        modifier = modifier,
        colorFilter = ColorFilter.tint(resolvedTint),
    )
}

/** Renders a [Painter], optionally applying [tint]. */
@Composable
fun Icon(
    painter: Painter,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    tint: Color? = null,
) {
    Image(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier,
        colorFilter = tint?.let { ColorFilter.tint(it) },
    )
}
