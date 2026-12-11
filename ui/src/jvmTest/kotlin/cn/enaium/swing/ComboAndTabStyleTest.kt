package cn.enaium.swing

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JTab
import cn.enaium.swing.components.JTabbedPane
import cn.enaium.swing.components.SwingTabLayoutPolicy
import cn.enaium.swing.components.SwingTabPlacement
import cn.enaium.swing.components.SwingTabRotation
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingComboButtonStyle
import cn.enaium.swing.theme.SwingTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ComboAndTabStyleTest {
    private val look = MetalLookAndFeel.copy(
        colors = MetalLookAndFeel.colors.copy(
            fieldBackground = Color.Black, selectionForeground = Color.White, accent = Color.Blue,
            icon = Color.White, foreground = Color.White,
        ),
        style = MetalLookAndFeel.style.copy(
            flatSurfaces = true, rotateVerticalTabLabels = false, comboButtonStyle = SwingComboButtonStyle.PairedChevrons,
        ),
    )

    @Test
    fun sideTabsShareWidthAndKeepTheirCloseTargetsOnBothEdges() = runSkikoComposeUiTest(size = Size(480f, 180f)) {
        var placement by mutableStateOf(SwingTabPlacement.Left)
        var direction by mutableStateOf(LayoutDirection.Ltr)
        var selected by mutableStateOf(0)
        var closed = -1
        val tabs = listOf(JTab("Short") {}, JTab("A much longer tab title") {})
        setContent {
            SwingTheme(look) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    JTabbedPane(
                        tabs, selected, { selected = it }, Modifier.size(420.dp, 160.dp).testTag("pane"),
                        tabPlacement = placement, tabLayoutPolicy = SwingTabLayoutPolicy.Scroll,
                        closable = true, onTabClose = { closed = it },
                    )
                }
            }
        }
        for (edge in listOf(SwingTabPlacement.Left, SwingTabPlacement.Right)) {
            for (layoutDirection in listOf(LayoutDirection.Ltr, LayoutDirection.Rtl)) {
                runOnIdle {
                    placement = edge
                    direction = layoutDirection
                    selected = 0
                    closed = -1
                }
                val pane = onNodeWithTag("pane").fetchSemanticsNode().boundsInRoot
                val short = onNodeWithText(tabs[0].title)
                val bounds = short.fetchSemanticsNode().boundsInRoot
                val long = onNodeWithText(tabs[1].title)
                val other = long.fetchSemanticsNode().boundsInRoot
                assertTrue(bounds.width > bounds.height * 3)
                assertEquals(bounds.width, other.width)
                assertEquals(bounds.bottom, other.top)
                if (edge == SwingTabPlacement.Left) {
                    assertEquals(pane.left, bounds.left)
                } else {
                    assertEquals(pane.right, bounds.right)
                }
                val image = short.captureToImage().toPixelMap()
                val indicatorX = if (edge == SwingTabPlacement.Left) image.width - 2 else 1
                assertEquals(look.colors.accent, image[indicatorX, image.height / 2])
                long.performMouseInput { click(center) }
                onNodeWithContentDescription("Close Short").performMouseInput { click(center) }
                runOnIdle {
                    assertEquals(1, selected)
                    assertEquals(0, closed)
                }
            }
        }
    }

    @Test
    fun explicitRotationMovesTheCloseTargetWithTheTitle() = runSkikoComposeUiTest(size = Size(320f, 180f)) {
        var rotation by mutableStateOf(SwingTabRotation.Left)
        var closes = 0
        setContent {
            SwingTheme(look) {
                JTabbedPane(
                    listOf(JTab("Closable tab") {}), 0, {}, tabRotation = rotation,
                    modifier = Modifier.size(300.dp, 160.dp), closable = true, onTabClose = { closes++ },
                )
            }
        }
        for (value in listOf(SwingTabRotation.Left, SwingTabRotation.Right)) {
            runOnIdle { rotation = value }
            val tab = onNodeWithText("Closable tab").fetchSemanticsNode().boundsInRoot
            val close = onNodeWithContentDescription("Close Closable tab")
            assertTrue(tab.height > tab.width)
            val closeAtTop = close.fetchSemanticsNode().boundsInRoot.center.y < tab.center.y
            assertEquals(value == SwingTabRotation.Left, closeAtTop)
            close.performMouseInput { click(center) }
        }
        runOnIdle { assertEquals(2, closes) }
    }

    @Test
    fun flatComboChevronAndTriangleRemainDistinctAndPointDownWhileOpen() = runSkikoComposeUiTest(size = Size(320f, 180f)) {
        var style by mutableStateOf(SwingComboButtonStyle.Chevron)
        setContent {
            SwingTheme(look.copy(style = look.style.copy(comboButtonStyle = style))) {
                JComboBox(listOf("One", "Two"), 0, {}, Modifier.width(180.dp).testTag("combo"))
            }
        }
        val combo = onNodeWithTag("combo")
        fun arrowMask(): Set<Pair<Int, Int>> {
            val image = combo.captureToImage().toPixelMap()
            val center = image.width - image.height / 2
            return buildSet {
                for (y in image.height / 4 until image.height * 3 / 4) {
                    for (x in center - 6..center + 6) if (image[x, y].red > 0.5f) add(x to y)
                }
            }
        }
        fun assertDownArrow(type: SwingComboButtonStyle) {
            val rows = arrowMask().groupBy { it.second }.toSortedMap()
            val base = rows.values.first().map { it.first }
            val tip = rows.values.last().map { it.first }
            assertTrue(base.max() - base.min() > tip.max() - tip.min(), "Down arrow for $type")
            val middle = (base.min() + base.max()) / 2
            assertEquals(type == SwingComboButtonStyle.Triangle, middle in base, "Filled or open arrow for $type")
        }
        for (type in listOf(SwingComboButtonStyle.Chevron, SwingComboButtonStyle.Triangle)) {
            runOnIdle { style = type }
            assertDownArrow(type)
            combo.performMouseInput { click(center) }
            assertDownArrow(type)
            onNodeWithText("Two").performMouseInput { click(center) }
        }
    }

    @Test
    fun pairedComboShowsBothDirectionsAndRestoresEditableFocusInRtl() = runSkikoComposeUiTest(size = Size(320f, 180f)) {
        var editable by mutableStateOf(false)
        var enabled by mutableStateOf(true)
        var selected by mutableStateOf(0)
        setContent {
            SwingTheme(look) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    JComboBox(
                        listOf("One", "Two"), selected, { selected = it }, Modifier.width(180.dp).testTag("combo"),
                        editable = editable, enabled = enabled,
                    )
                }
            }
        }
        val combo = onNodeWithTag("combo")
        fun countChevronBands(): Int {
            val image = combo.captureToImage().toPixelMap()
            val centerX = image.height / 2
            val brightRows = (image.height / 4 until image.height * 3 / 4).filter { y ->
                (centerX - 4..centerX + 4).any { x -> image[x, y].red > 0.65f }
            }
            return brightRows.count { y -> y - 1 !in brightRows }
        }
        assertEquals(2, countChevronBands())
        runOnIdle { editable = true }
        assertEquals(1, countChevronBands())
        combo.performMouseInput { click(Offset(2f, center.y)) }
        onNodeWithText("Two").performMouseInput { click(center) }
        runOnIdle { assertEquals(1, selected) }
        onNode(hasSetTextAction()).assertIsFocused()
        runOnIdle { enabled = false }
        val image = combo.captureToImage().toPixelMap()
        assertTrue((0 until image.height).none { x -> image[x, image.height / 2] == look.colors.accent })
    }
}
