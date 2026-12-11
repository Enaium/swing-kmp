package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.swingBorder
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A Swing panel: a plain themed container with an optional [SwingBorder].
 *
 * The border is painted with [swingBorder], so it also reserves its own
 * layout insets (titled borders, etched borders, ...).
 */
@Composable
fun JPanel(
    modifier: Modifier = Modifier,
    background: Color = LocalSwingLookAndFeel.current.colors.panelBackground,
    border: SwingBorder? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .background(background)
            .swingBorder(border),
        content = content,
    )
}
