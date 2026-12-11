package cn.enaium.swing.sample.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import kotlin.math.roundToInt

/**
 * Lets any example push a message into the gallery status bar.
 *
 * The instance is remembered by the shell, so publishing a message only
 * updates the status text and never re-creates the examples.
 */
class GalleryStatus(private val publish: (String) -> Unit = {}) {
    fun show(message: String) = publish(message)
}

val LocalGalleryStatus = staticCompositionLocalOf { GalleryStatus() }

/** A vertically scrollable example body. */
@Composable
fun ScrollableExample(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

/** A titled Swing panel used to group the controls of one example. */
@Composable
fun DemoSection(
    title: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    content: @Composable ColumnScope.() -> Unit,
) {
    JPanel(
        modifier = modifier,
        border = SwingBorder.Titled(title),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

@Composable
fun DemoRow(
    modifier: Modifier = Modifier.fillMaxWidth(),
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(10.dp),
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = horizontalArrangement,
        content = content,
    )
}

@Composable
fun LabeledRow(
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    labelWidth: Dp = 150.dp,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        JLabel(
            text = label,
            modifier = Modifier.width(labelWidth),
            color = LocalSwingLookAndFeel.current.colors.foreground,
        )
        content()
    }
}

@Composable
fun HintText(
    text: String,
    modifier: Modifier = Modifier,
) {
    JLabel(
        text = text,
        modifier = modifier,
        color = LocalSwingLookAndFeel.current.colors.disabledForeground,
        fontWeight = null,
        maxLines = 3,
    )
}

/** A read-only, field-coloured result surface used by most examples. */
@Composable
fun OutputBox(
    text: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    emphasis: Boolean = false,
) {
    val look = LocalSwingLookAndFeel.current
    JPanel(
        modifier = modifier,
        background = look.colors.fieldBackground,
        border = SwingBorder.Line(look.colors.fieldBorder),
    ) {
        JLabel(
            text = text,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            color = if (emphasis) look.colors.foreground else look.colors.fieldForeground,
            fontWeight = if (emphasis) look.metrics.fontWeight else null,
            maxLines = 4,
        )
    }
}

/** A theme-bordered preview swatch for the chosen colour. */
@Composable
fun ColorSwatch(
    color: Color,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    Box(
        modifier = modifier
            .background(color)
            .border(1.dp, look.colors.border),
    )
}

/** `#RRGGBB` rendering for a Compose colour. */
fun Color.toHexRgb(): String {
    fun channel(value: Float): String {
        return (value.coerceIn(0f, 1f) * 255f).roundToInt()
            .toString(16)
            .uppercase()
            .padStart(2, '0')
    }
    return "#${channel(red)}${channel(green)}${channel(blue)}"
}
