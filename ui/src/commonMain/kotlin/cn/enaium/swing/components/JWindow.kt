package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A Swing window: an undecorated, non-modal dialog surface without a title
 * bar.
 *
 * The content is wrapped in the themed window border at [width], with the
 * height capping to a fraction of the screen and a vertical scroll when the
 * content is taller. Dismissal is left to the platform back gesture or the
 * content itself; clicking outside never dismisses it.
 */
@Composable
fun JWindow(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 420.dp,
    content: @Composable () -> Unit,
) {
    if (!visible) return
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
            dismissOnBackPress = true,
        ),
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val maxPanelWidth = (maxWidth - 32.dp).coerceAtLeast(200.dp)
            val maxPanelHeight = (maxHeight * 0.85f).coerceAtLeast(120.dp)
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .then(modifier)
                        .width(width.coerceAtMost(maxPanelWidth))
                        .heightIn(max = maxPanelHeight)
                        .shadow(if (look.flat) 16.dp else 6.dp)
                        .background(colors.panelBackground)
                        .border(1.dp, colors.windowBorder)
                        .clipToBounds(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        content()
                    }
                }
            }
        }
    }
}
