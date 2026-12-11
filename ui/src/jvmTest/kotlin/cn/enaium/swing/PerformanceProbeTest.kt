package cn.enaium.swing

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runSkikoComposeUiTest
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import java.awt.image.BufferedImage
import javax.swing.JList as SwingJList
import javax.swing.JScrollPane as SwingJScrollPane
import javax.swing.JTable as SwingJTable
import javax.swing.JTree as SwingJTree
import javax.swing.UIManager
import javax.swing.tree.DefaultMutableTreeNode
import javax.swing.tree.DefaultTreeModel
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import org.junit.FixMethodOrder
import org.junit.runners.MethodSorters

/**
 * Manual performance probe comparing Swing KMP virtualized data controls with
 * the Java Swing equivalents. Run explicitly with:
 *
 * ./gradlew :ui:jvmTest --tests '*PerformanceProbeTest*'
 */
@OptIn(ExperimentalTestApi::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class PerformanceProbeTest {
    private val rowCount = 10_000

    @Test
    fun a_warmup() = runSkikoComposeUiTest(size = Size(300f, 200f)) {
        setContent {
            SwingTheme(MetalLookAndFeel) {
                JScrollPane(modifier = Modifier.fillMaxSize()) {
                    JList(items = (1..32).map { "Warmup $it" }, selectedIndices = emptySet(), onSelectionChange = {})
                }
            }
        }
        waitForIdle()
        render()
    }

    @Test
    fun b_list10k() = runSkikoComposeUiTest(size = Size(600f, 500f), testTimeout = 5.minutes) {
        val items = List(rowCount) { "Row ${it + 1}" }
        val scrollState = ScrollState(0)
        val started = System.nanoTime()
        setContent {
            SwingTheme(MetalLookAndFeel) {
                JScrollPane(
                    modifier = Modifier.fillMaxSize(),
                    verticalScrollState = scrollState,
                ) {
                    JList(items = items, selectedIndices = emptySet(), onSelectionChange = {})
                }
            }
        }
        waitForIdle()
        render()
        println("KMP JList 10k initial: " + (System.nanoTime() - started) / 1_000_000 + " ms")
        onNodeWithText("Row 1").assertExists()
        assertTrue(onAllNodesWithText("Row 10000").fetchSemanticsNodes().isEmpty())
        val scrollStarted = System.nanoTime()
        scrollState.scrollTo(scrollState.maxValue)
        waitForIdle()
        render()
        println("KMP JList 10k scroll-to-end: " + (System.nanoTime() - scrollStarted) / 1_000_000 + " ms")
        onNodeWithText("Row 10000").assertExists()
    }

    @Test
    fun c_table10k() = runSkikoComposeUiTest(size = Size(700f, 500f), testTimeout = 5.minutes) {
        val columns = listOf(JTableColumn("ID"), JTableColumn("Name"), JTableColumn("Value"), JTableColumn("Status"))
        val rows = List(rowCount) { "Row ${it + 1}" }.mapIndexed { index, name ->
            listOf(index.toString(), name, (index * 17).toString(), if (index % 2 == 0) "Even" else "Odd")
        }
        val scrollState = ScrollState(0)
        val started = System.nanoTime()
        setContent {
            SwingTheme(MetalLookAndFeel) {
                JScrollPane(
                    modifier = Modifier.fillMaxSize(),
                    verticalScrollState = scrollState,
                ) {
                    JTable(columns = columns, rows = rows)
                }
            }
        }
        waitForIdle()
        render()
        println("KMP JTable 10k initial: " + (System.nanoTime() - started) / 1_000_000 + " ms")
        onNodeWithText("Row 1").assertExists()
        assertTrue(onAllNodesWithText("Row 10000").fetchSemanticsNodes().isEmpty())
        val scrollStarted = System.nanoTime()
        scrollState.scrollTo(scrollState.maxValue)
        waitForIdle()
        render()
        println("KMP JTable 10k scroll-to-end: " + (System.nanoTime() - scrollStarted) / 1_000_000 + " ms")
        onNodeWithText("Row 10000").assertExists()
    }

    @Test
    fun d_tree10k() = runSkikoComposeUiTest(size = Size(600f, 500f), testTimeout = 5.minutes) {
        val root = JTreeNode("Root", List(rowCount) { JTreeNode("Node ${it + 1}") })
        val scrollState = ScrollState(0)
        val started = System.nanoTime()
        setContent {
            SwingTheme(MetalLookAndFeel) {
                JScrollPane(
                    modifier = Modifier.fillMaxSize(),
                    verticalScrollState = scrollState,
                ) {
                    JTree(
                        root = root,
                        expandedNodes = setOf(root),
                        onExpandedChange = {},
                    )
                }
            }
        }
        waitForIdle()
        render()
        println("KMP JTree 10k initial: " + (System.nanoTime() - started) / 1_000_000 + " ms")
        onNodeWithText("Node 1").assertExists()
        assertTrue(onAllNodesWithText("Node 10000").fetchSemanticsNodes().isEmpty())
        val scrollStarted = System.nanoTime()
        scrollState.scrollTo(scrollState.maxValue)
        waitForIdle()
        render()
        println("KMP JTree 10k scroll-to-end: " + (System.nanoTime() - scrollStarted) / 1_000_000 + " ms")
        onNodeWithText("Node 10000").assertExists()
    }

    @Test
    fun e_swingControls10k() {
        UIManager.setLookAndFeel(javax.swing.plaf.metal.MetalLookAndFeel())
        val list = SwingJList((1..rowCount).map { "Row $it" }.toTypedArray())
        val listPane = SwingJScrollPane(list).apply { setSize(600, 500) }
        println("Swing JList 10k paint: " + "%.3f".format(paintMillis(listPane)) + " ms")

        val table = SwingJTable(
            Array(rowCount) { index ->
                arrayOf<Any>(index, "Row ${index + 1}", index * 17, if (index % 2 == 0) "Even" else "Odd")
            },
            arrayOf("ID", "Name", "Value", "Status"),
        )
        val tablePane = SwingJScrollPane(table).apply { setSize(700, 500) }
        println("Swing JTable 10k paint: " + "%.3f".format(paintMillis(tablePane)) + " ms")

        val treeRoot = DefaultMutableTreeNode("Root")
        repeat(rowCount) { treeRoot.add(DefaultMutableTreeNode("Node ${it + 1}")) }
        val tree = SwingJTree(DefaultTreeModel(treeRoot)).apply { expandRow(0) }
        val treePane = SwingJScrollPane(tree).apply { setSize(600, 500) }
        println("Swing JTree 10k paint: " + "%.3f".format(paintMillis(treePane)) + " ms")
    }

    private fun ComposeUiTest.render() {
        val bitmap = onRoot().captureToImage()
        bitmap.asSkiaBitmap()
    }

    private fun paintMillis(pane: javax.swing.JComponent): Double {
        layoutTree(pane)
        val image = BufferedImage(pane.width, pane.height, BufferedImage.TYPE_INT_ARGB)
        val graphics = image.createGraphics()
        try {
            // Warm up Swing's UI delegates and font caches.
            pane.paintAll(graphics)
            val started = System.nanoTime()
            val iterations = 100
            repeat(iterations) {
                graphics.color = java.awt.Color.WHITE
                graphics.fillRect(0, 0, pane.width, pane.height)
                pane.paintAll(graphics)
            }
            return (System.nanoTime() - started) / 1_000_000.0 / iterations
        } finally {
            graphics.dispose()
        }
    }

    private fun layoutTree(component: java.awt.Container) {
        component.doLayout()
        component.components.filterIsInstance<java.awt.Container>().forEach(::layoutTree)
    }
}
