package cn.enaium.swing

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.theme.MetalLookAndFeel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ScrollPaneRegressionTest {
    @Test
    fun highDensityListKeepsPixelOffsetsPastThePackedConstraintLimit() = runSkikoComposeUiTest(
        size = Size(640f, 320f), density = Density(2f),
    ) {
        val count = 20_000
        val items = List(count) { it }
        val rowPx = with(Density(2f)) { MetalLookAndFeel.metrics.listRowHeight.roundToPx() }
        val scroll = ScrollState(0)
        setContent {
            JScrollPane(Modifier.size(240.dp, 120.dp), border = null, verticalScrollState = scroll) {
                Column {
                    Spacer(Modifier.height(20.dp))
                    JList(items, emptySet(), {})
                }
            }
        }
        waitForIdle()
        assertEquals(40 + count * rowPx - scroll.viewportSize, scroll.maxValue)
        scroll.scrollTo(40 + 12_345 * rowPx)
        waitForIdle()
        onNodeWithText("12345").assertIsDisplayed()
        scroll.scrollTo(scroll.maxValue)
        waitForIdle()
        onNodeWithText("19999").assertIsDisplayed()
    }

    @Test
    fun lastItemIsReachableBeyondTheComposeLayoutSizeLimit() = runSkikoComposeUiTest(size = Size(400f, 240f)) {
        val count = 2_000_000
        val items = object : AbstractList<Int>() {
            override val size = count
            override fun get(index: Int) = index
        }
        val scroll = ScrollState(0)
        setContent {
            JScrollPane(Modifier.size(250.dp, 160.dp), border = null, verticalScrollState = scroll) {
                JList(items, emptySet(), {})
            }
        }
        waitForIdle()
        onNodeWithText("0").assertIsDisplayed()
        scroll.scrollTo(scroll.maxValue)
        waitForIdle()
        onNodeWithText("1999999").assertIsDisplayed()
        scroll.scrollTo(0)
        waitForIdle()
        onNodeWithText("0").assertIsDisplayed()
    }

    @Test
    fun asNeededScrollsWideContentAndReleasesBothBarsWhenItFits() = runSkikoComposeUiTest(
        size = Size(420f, 300f), density = Density(1f),
    ) {
        val horizontal = ScrollState(0)
        val vertical = ScrollState(0)
        val contentWidth = mutableStateOf(900.dp)
        val contentHeight = mutableStateOf(250.dp)
        val policy = mutableStateOf(SwingScrollBarPolicy.AsNeeded)
        setContent {
            JScrollPane(
                modifier = Modifier.size(240.dp, 120.dp), border = null,
                horizontalScrollBarPolicy = policy.value,
                horizontalScrollState = horizontal, verticalScrollState = vertical,
            ) {
                Row(Modifier.width(contentWidth.value).height(contentHeight.value)) {
                    Spacer(Modifier.weight(1f))
                    JLabel("Right edge")
                }
            }
        }
        waitForIdle()
        assertTrue(horizontal.maxValue > 0 && vertical.maxValue > 0)
        assertEquals(900 - horizontal.viewportSize, horizontal.maxValue)
        horizontal.scrollTo(horizontal.maxValue)
        waitForIdle()
        onNodeWithText("Right edge").assertIsDisplayed()
        runOnIdle {
            // Fits the whole pane, but not the smaller viewport with both bars still present.
            contentWidth.value = 235.dp
            contentHeight.value = 115.dp
        }
        waitForIdle()
        assertEquals(0, horizontal.maxValue)
        assertEquals(0, horizontal.value)
        assertEquals(0, vertical.maxValue)
        assertEquals(120, vertical.viewportSize)
        runOnIdle { policy.value = SwingScrollBarPolicy.Always }
        waitForIdle()
        assertTrue(vertical.viewportSize < 120)
        runOnIdle {
            policy.value = SwingScrollBarPolicy.Never
            contentWidth.value = 900.dp
            contentHeight.value = 32.dp
        }
        waitForIdle()
        assertEquals(120, vertical.viewportSize)
    }

    @Test
    fun accessibilityScrollMovesBothAxes() = runSkikoComposeUiTest(size = Size(400f, 300f)) {
        val horizontal = ScrollState(0)
        val vertical = ScrollState(0)
        setContent {
            JScrollPane(Modifier.size(180.dp, 130.dp), horizontalScrollState = horizontal, verticalScrollState = vertical) {
                Spacer(Modifier.size(480.dp, 360.dp))
            }
        }
        onNode(hasScrollAction()).performSemanticsAction(SemanticsActions.ScrollBy) { it(45f, 75f) }
        runOnIdle {
            assertEquals(45, horizontal.value)
            assertEquals(75, vertical.value)
        }
    }

    @Test
    fun weightedTableCellsFillTheViewportAndFixedColumnsCanOverflow() = runSkikoComposeUiTest(
        size = Size(420f, 300f), density = Density(1f),
    ) {
        val horizontal = ScrollState(0)
        val fixed = mutableStateOf(false)
        setContent {
            JScrollPane(Modifier.size(240.dp, 120.dp), border = null, horizontalScrollState = horizontal) {
                val width = if (fixed.value) 180.dp else null
                JTable(listOf(JTableColumn("First", width), JTableColumn("Last", width)), listOf(listOf("a", "b")))
            }
        }
        waitForIdle()
        assertEquals(0, horizontal.maxValue)
        onNodeWithText("Last").assertIsDisplayed()
        onNodeWithText("b").assertIsDisplayed()
        runOnIdle { fixed.value = true }
        waitForIdle()
        assertEquals(120, horizontal.maxValue)
        horizontal.scrollTo(horizontal.maxValue)
        waitForIdle()
        onNodeWithText("b").assertIsDisplayed()
    }
}
