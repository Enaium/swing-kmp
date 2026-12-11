package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A Swing root pane: optional menu bar, the main content and an optional
 * glass pane that covers everything.
 *
 * The glass pane is painted in a full-size overlay and does not take part in
 * the column layout, mirroring `JRootPane.glassPane`.
 */
@Composable
fun JRootPane(
    modifier: Modifier = Modifier,
    menuBar: (@Composable () -> Unit)? = null,
    glassPane: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Box(modifier = modifier.background(look.colors.background)) {
        Column(Modifier.fillMaxSize()) {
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
        if (glassPane != null) {
            Box(Modifier.fillMaxSize(), content = glassPane)
        }
    }
}
