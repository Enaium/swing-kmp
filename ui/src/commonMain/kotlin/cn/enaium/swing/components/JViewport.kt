package cn.enaium.swing.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.scrollBy
import androidx.compose.ui.semantics.scrollByOffset
import androidx.compose.ui.semantics.semantics
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import kotlinx.coroutines.launch

/**
 * A Swing-compatible viewport: a clipped, two-axis scrollable surface that
 * fills with the theme's field background and reuses the supplied states.
 */
@Composable
fun JViewport(
    verticalScrollState: ScrollState = rememberScrollState(),
    horizontalScrollState: ScrollState = rememberScrollState(),
    modifier: Modifier = Modifier,
    horizontalScrollable: Boolean = true,
    content: @Composable () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val scope = rememberCoroutineScope()
    val horizontalModifier = if (horizontalScrollable) {
        // Two scroll modifiers on one node expose two ranges but only one ScrollBy action.
        // Route accessibility requests to both states so a row can be brought into view.
        Modifier.semantics {
            suspend fun move(delta: Offset): Offset {
                val x = if (delta.x == 0f) 0f else horizontalScrollState.scrollBy(delta.x)
                val y = if (delta.y == 0f) 0f else verticalScrollState.scrollBy(delta.y)
                return Offset(x, y)
            }
            scrollByOffset(::move)
            scrollBy { x, y ->
                scope.launch { move(Offset(x, y)) }
                true
            }
        }.horizontalScroll(horizontalScrollState)
    } else Modifier
    Box(
        modifier = modifier
            .clipToBounds()
            .background(look.colors.fieldBackground)
            .then(horizontalModifier)
            .verticalScroll(verticalScrollState),
    ) {
        content()
    }
}
