package cn.enaium.swing

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.dp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JToggleButton
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TooltipControlBoundsTest {
    private val tooltips = listOf(null, "Help")

    @Test
    fun buttonsReceiveMouseClicksNearTheirRightEdge() = runSkikoComposeUiTest(size = Size(360f, 180f)) {
        val clicks = mutableListOf<String>()
        setContent {
            SwingTheme(MetalLookAndFeel) {
                Column {
                    for ((index, tooltip) in tooltips.withIndex()) {
                        JButton(
                            "OK",
                            onClick = { clicks.add("button$index") },
                            modifier = Modifier.width(240.dp).testTag("button$index"),
                            toolTipText = tooltip,
                        )
                        JToggleButton(
                            text = { JLabel("On") },
                            selected = false,
                            onSelectedChange = { selected -> if (selected) clicks.add("toggle$index") },
                            modifier = Modifier.width(240.dp).testTag("toggle$index"),
                            toolTipText = tooltip,
                        )
                    }
                }
            }
        }
        val expected = listOf("button0", "toggle0", "button1", "toggle1")
        for (tag in expected) {
            onNodeWithTag(tag).assertWidthIsEqualTo(240.dp).performMouseInput {
                moveTo(Offset(width * 0.95f, center.y))
                press()
                release()
            }
        }
        runOnIdle { assertEquals(expected, clicks) }
    }

    @Test
    fun fullWidthLabelsPositionTextAtCenterAndEnd() = runSkikoComposeUiTest(size = Size(360f, 180f)) {
        setContent {
            SwingTheme(MetalLookAndFeel) {
                Column(Modifier.width(240.dp).testTag("column")) {
                    for ((index, tooltip) in tooltips.withIndex()) {
                        JLabel(
                            "Center$index",
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            toolTipText = tooltip,
                        )
                        JLabel(
                            text = { JLabel("End$index") },
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.End,
                            toolTipText = tooltip,
                        )
                    }
                }
            }
        }
        val column = onNodeWithTag("column").fetchSemanticsNode().boundsInRoot
        for (index in tooltips.indices) {
            val centered = onNodeWithText("Center$index", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val end = onNodeWithText("End$index", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            assertTrue(centered.width < column.width / 2 && end.width < column.width / 2)
            assertEquals(column.center.x, centered.center.x, 1f, "Center alignment, tooltip index $index")
            assertEquals(column.right, end.right, 1f, "End alignment, tooltip index $index")
        }
    }

    @Test
    fun unconstrainedControlsKeepTheirPreferredSizes() = runSkikoComposeUiTest(size = Size(360f, 180f)) {
        val slotSize = 16.dp
        val metrics = MetalLookAndFeel.metrics
        setContent {
            SwingTheme(MetalLookAndFeel) {
                Column {
                    for ((index, tooltip) in tooltips.withIndex()) {
                        JButton(
                            text = { Spacer(Modifier.size(slotSize)) },
                            onClick = {},
                            modifier = Modifier.testTag("button$index"),
                            toolTipText = tooltip,
                        )
                        JLabel(
                            text = { Spacer(Modifier.size(slotSize)) },
                            modifier = Modifier.testTag("label$index"),
                            toolTipText = tooltip,
                        )
                    }
                }
            }
        }
        for (index in tooltips.indices) {
            onNodeWithTag("button$index")
                .assertWidthIsEqualTo(slotSize + metrics.buttonHorizontalPadding * 2)
                .assertHeightIsEqualTo(metrics.buttonHeight)
            onNodeWithTag("label$index").assertWidthIsEqualTo(slotSize).assertHeightIsEqualTo(slotSize)
        }
    }
}
