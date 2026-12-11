package cn.enaium.swing

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerKeyboardModifiers
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, InternalComposeUiApi::class)
class SelectionInteractionTest {
    private val look = MetalLookAndFeel.copy(
        colors = MetalLookAndFeel.colors.copy(
            fieldBackground = Color.White,
            selectionBackground = Color.Blue,
            inactiveSelectionBackground = Color.Yellow,
            selectionForeground = Color.White,
            inactiveSelectionForeground = Color.Red,
        ),
        metrics = MetalLookAndFeel.metrics.copy(
            listRowHeight = 24.dp, treeRowHeight = 24.dp, tableRowHeight = 27.dp,
            fontSize = 16.sp, fontWeight = FontWeight.Bold,
        ),
        style = MetalLookAndFeel.style.copy(tableShowHorizontalLines = false, tableShowVerticalLines = false),
    )

    @Test
    fun selectedColorsTrackMouseKeyboardAndCellEditorFocus() = runSkikoComposeUiTest(density = Density(1f)) {
        val root = JTreeNode("Tree")
        setContent {
            SwingTheme(look) {
                Column(Modifier.width(200.dp)) {
                    JList(listOf("List"), setOf(0), {}, modifier = Modifier.testTag("list"))
                    JTree(root, selected = root, modifier = Modifier.testTag("tree"))
                    JTable(
                        listOf(JTableColumn("A"), JTableColumn("B")), listOf(listOf("Edit", "Table")),
                        selectedRow = 0, showHeader = false, editableCells = true, modifier = Modifier.testTag("table"),
                    )
                }
            }
        }

        fun checkSelection(tag: String, active: Boolean) {
            val pixels = onNodeWithTag(tag).captureToImage().toPixelMap()
            val background = if (active) Color.Blue else Color.Yellow
            val foreground = if (active) Color.White else Color.Red
            assertEquals(background, pixels[pixels.width - 3, pixels.height / 2], "Background of $tag")
            val startX = if (tag == "table") pixels.width / 2 else 0
            assertTrue((startX until pixels.width).any { x ->
                (0 until pixels.height).any { y -> pixels[x, y] == foreground }
            }, "Foreground of $tag")
        }

        onNodeWithText("List").performMouseInput { click() }
        checkSelection("list", true)
        checkSelection("tree", false)
        checkSelection("table", false)
        press(Key.Tab)
        checkSelection("list", false)
        checkSelection("tree", true)
        onNodeWithText("Edit").performMouseInput { click() }
        checkSelection("tree", false)
        checkSelection("table", true)
        press(Key.Enter)
        onNode(hasSetTextAction()).assertIsFocused()
        checkSelection("table", true)
        onNodeWithText("List").performMouseInput { click() }
        checkSelection("table", false)
    }

    @Test
    fun roundedListAndTreeJoinAdjacentRowsAndPreserveTheirInsets() = runSkikoComposeUiTest(density = Density(1f)) {
        val child = JTreeNode("Child")
        val root = JTreeNode("Root", listOf(child, JTreeNode("Other")))
        var selection by mutableStateOf(setOf(root))
        var wide by mutableStateOf(true)
        setContent {
            SwingTheme(look) {
                Column(Modifier.width(200.dp)) {
                    JList(
                        listOf("one", "two", "three"), setOf(0, 1), {}, modifier = Modifier.testTag("list"),
                        selectionCornerRadius = 8.dp, selectionHorizontalInset = 3.dp,
                    )
                    JTree(
                        root, modifier = Modifier.testTag("tree"), selectedNodes = selection,
                        onSelectedNodesChange = { selection = it }, wideSelection = wide,
                        selectionCornerRadius = 8.dp, selectionHorizontalInset = 3.dp,
                    )
                }
            }
        }

        onNodeWithText("Root").performMouseInput { click() }
        press(Key.DirectionDown, shift = true)
        runOnIdle { assertEquals(setOf(root, child), selection) }
        for (tag in listOf("list", "tree")) {
            val pixels = onNodeWithTag(tag).captureToImage().toPixelMap()
            val color = if (tag == "list") Color.Yellow else Color.Blue
            assertEquals(Color.White, pixels[2, 23], "$tag inset")
            assertEquals(Color.White, pixels[3, 0], "$tag outer top corner")
            assertEquals(color, pixels[3, 23], "$tag upper row join")
            assertEquals(color, pixels[3, 24], "$tag lower row join")
            assertEquals(Color.White, pixels[3, 47], "$tag outer bottom corner")
        }
        runOnIdle { wide = false }
        val narrow = onNodeWithTag("tree").captureToImage().toPixelMap()
        assertEquals(Color.White, narrow[narrow.width - 10, 12])
        assertTrue((0 until narrow.width).any { narrow[it, 12] == Color.Blue })
    }

    @Test
    fun tableGridAndIntercellSpacingRespectTheAssignedRowHeight() = runSkikoComposeUiTest(
        size = Size(240f, 160f), density = Density(1f),
    ) {
        var spacing by mutableStateOf(DpSize.Zero)
        var lines by mutableStateOf(false)
        var rowAllowed by mutableStateOf(true)
        var columnAllowed by mutableStateOf(false)
        setContent {
            SwingTheme(look) {
                JTable(
                    listOf(JTableColumn("A"), JTableColumn("B")), listOf(listOf("a", "b"), listOf("c", "d")),
                    modifier = Modifier.width(160.dp).testTag("table"), selectedRow = 0, selectedColumn = 1,
                    rowSelectionAllowed = rowAllowed, columnSelectionAllowed = columnAllowed,
                    showHeader = false, showHorizontalLines = lines, showVerticalLines = lines,
                    gridColor = Color.Magenta, intercellSpacing = spacing, selectionCornerRadius = 8.dp,
                    selectionHorizontalInset = 2.dp,
                )
            }
        }
        fun pixels() = onNodeWithTag("table").captureToImage().toPixelMap()
        val joined = pixels()
        assertEquals(54, joined.height)
        assertEquals(Color.White, joined[2, 0])
        assertEquals(Color.Yellow, joined[79, 0])
        assertEquals(Color.Yellow, joined[80, 0])
        runOnIdle { spacing = DpSize(3.dp, 2.dp) }
        val spaced = pixels()
        assertEquals(joined.height, spaced.height)
        assertEquals(Color.White, spaced[78, 12])
        assertEquals(Color.White, spaced[65, 25])
        assertEquals(Color.Yellow, spaced[76, 12])
        runOnIdle { lines = true }
        val grid = pixels()
        assertEquals(Color.Magenta, grid[79, 12])
        assertEquals(Color.Magenta, grid[65, 26])
        runOnIdle { columnAllowed = true }
        val cell = pixels()
        assertEquals(Color.White, cell[60, 12])
        assertEquals(Color.Yellow, cell[140, 12])
        assertEquals(Color.White, cell[140, 40])
        runOnIdle { rowAllowed = false }
        assertEquals(Color.Yellow, pixels()[140, 40])
    }

    @Test
    fun tableReadsGridDefaultsFromTheCurrentLook() = runSkikoComposeUiTest(density = Density(1f)) {
        var style by mutableStateOf(look.style.copy(tableShowHorizontalLines = true, tableShowVerticalLines = false))
        setContent {
            SwingTheme(look.copy(style = style)) {
                JTable(
                    listOf(JTableColumn("A"), JTableColumn("B")), listOf(listOf("a", "b"), listOf("c", "d")),
                    modifier = Modifier.width(160.dp).testTag("table"), showHeader = false, gridColor = Color.Magenta,
                )
            }
        }
        val horizontal = onNodeWithTag("table").captureToImage().toPixelMap()
        assertEquals(Color.Magenta, horizontal[60, 26])
        assertEquals(Color.White, horizontal[79, 12])
        runOnIdle { style = style.copy(tableShowHorizontalLines = false, tableShowVerticalLines = true) }
        val vertical = onNodeWithTag("table").captureToImage().toPixelMap()
        assertEquals(Color.White, vertical[60, 26])
        assertEquals(Color.Magenta, vertical[79, 12])
    }

    @Test
    fun filteredListStartsNewPointerRangeAtClickedRow() = runSkikoComposeUiTest {
        var items by mutableStateOf((0..9).toList())
        var selection by mutableStateOf(emptySet<Int>())
        setContent {
            SwingTheme {
                JList(items, selection, { selection = it }, selectionMode = SwingSelectionMode.MultipleInterval)
            }
        }

        clickListRow(9)
        runOnIdle {
            assertEquals(setOf(9), selection)
            items = items.take(3)
            selection = emptySet()
        }
        clickListRow(1, shift = true)
        runOnIdle { assertEquals(setOf(1), selection) }
        clickListRow(2, shift = true)
        runOnIdle {
            assertEquals(setOf(1, 2), selection)
            selection += 9
        }
        clickListRow(0, ctrl = true)
        runOnIdle { assertEquals(setOf(0, 1, 2), selection) }
    }

    @Test
    fun filteredListStartsNewKeyboardRangeAtTargetRow() = runSkikoComposeUiTest {
        var items by mutableStateOf((0..9).toList())
        var selection by mutableStateOf(emptySet<Int>())
        setContent {
            SwingTheme {
                JList(items, selection, { selection = it }, selectionMode = SwingSelectionMode.MultipleInterval)
            }
        }

        clickListRow(9)
        runOnIdle {
            assertEquals(setOf(9), selection)
            items = items.take(3)
            selection = emptySet()
        }
        press(Key.MoveEnd, shift = true)
        runOnIdle { assertEquals(setOf(2), selection) }
        press(Key.DirectionUp, shift = true)
        runOnIdle {
            assertEquals(setOf(1, 2), selection)
            selection += 9
        }
        press(Key.Spacebar)
        runOnIdle { assertEquals(setOf(2), selection) }
    }

    @Test
    fun identicalTreeRowsSelectExpandAndNavigateIndependently() = runSkikoComposeUiTest {
        val firstLeaf = JTreeNode("README")
        val secondLeaf = firstLeaf.copy()
        val firstFolder = JTreeNode("Folder", listOf(firstLeaf))
        val secondFolder = firstFolder.copy(children = listOf(secondLeaf))
        val root = JTreeNode("Root", listOf(firstFolder, secondFolder))
        var selection by mutableStateOf<JTreeNode?>(null)
        var expanded by mutableStateOf(setOf(root, firstFolder, secondFolder))
        setContent {
            SwingTheme {
                JTree(root, selected = selection, onSelectionChange = { selection = it },
                    expandedNodes = expanded, onExpandedChange = { expanded = it })
            }
        }

        val leaves = onAllNodesWithText("README")
        leaves.assertCountEquals(2)
        leaves[0].performMouseInput { click() }
        runOnIdle { assertSame(firstLeaf, selection) }
        press(Key.DirectionLeft)
        runOnIdle { assertSame(firstFolder, selection) }
        leaves[0].performMouseInput { click() }
        leaves[1].performMouseInput { click() }
        runOnIdle { assertSame(secondLeaf, selection) }
        press(Key.DirectionLeft)
        runOnIdle { assertSame(secondFolder, selection) }
        press(Key.DirectionLeft)
        leaves.assertCountEquals(1)
        runOnIdle { assertEquals(setOf(root, firstFolder), expanded) }
        leaves[0].performMouseInput { click() }
        runOnIdle { assertSame(firstLeaf, selection) }
    }

    // Skiko's mouse injection scope does not forward keyboard modifiers on pointer events.
    private fun SkikoComposeUiTest.clickListRow(index: Int, shift: Boolean = false, ctrl: Boolean = false) {
        val position = onNodeWithText(index.toString()).fetchSemanticsNode().boundsInRoot.center
        val modifiers = PointerKeyboardModifiers(isShiftPressed = shift, isCtrlPressed = ctrl)
        runOnIdle {
            scene.sendPointerEvent(PointerEventType.Press, position, keyboardModifiers = modifiers, button = PointerButton.Primary)
            scene.sendPointerEvent(PointerEventType.Release, position, keyboardModifiers = modifiers, button = PointerButton.Primary)
        }
    }

    private fun SkikoComposeUiTest.press(key: Key, shift: Boolean = false) {
        runOnIdle {
            scene.sendKeyEvent(KeyEvent(key, KeyEventType.KeyDown, isShiftPressed = shift))
            scene.sendKeyEvent(KeyEvent(key, KeyEventType.KeyUp, isShiftPressed = shift))
        }
    }
}
