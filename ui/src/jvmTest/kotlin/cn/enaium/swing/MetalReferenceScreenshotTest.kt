package cn.enaium.swing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.dp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JPasswordField
import cn.enaium.swing.components.JProgressBar
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.SwingScrollBarPolicy
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.components.JTab
import cn.enaium.swing.components.JTabbedPane
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.theme.MetalDarkLookAndFeel
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import java.io.File
import kotlin.test.Test
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image

@OptIn(ExperimentalTestApi::class)
class MetalReferenceScreenshotTest {
    @Test
    fun captureNativeControls() = runSkikoComposeUiTest(size = Size(920f, 760f)) {
        val theme = androidx.compose.runtime.mutableStateOf<SwingLookAndFeel>(MetalLookAndFeel)
        setContent { SwingTheme(theme.value) { MetalReference() } }
        capture("metal-controls.png")
        runOnIdle { theme.value = MetalDarkLookAndFeel }
        waitForIdle()
        capture("metal-dark-controls.png")
    }

    private fun ComposeUiTest.capture(name: String) {
        val bitmap = onRoot().captureToImage()
        val image = Image.makeFromBitmap(bitmap.asSkiaBitmap())
        val data = image.encodeToData(EncodedImageFormat.PNG) ?: error("PNG encoding failed")
        val directory = File("build/screenshots").apply { mkdirs() }
        File(directory, name).writeBytes(data.bytes)
    }
}

@Composable
private fun MetalReference() {
    val theme = cn.enaium.swing.theme.LocalSwingLookAndFeel.current
    var comboIndex by remember { mutableIntStateOf(0) }
    var checkbox by remember { mutableStateOf(true) }
    var radio by remember { mutableIntStateOf(0) }
    var slider by remember { mutableIntStateOf(35) }
    var spinner by remember { mutableIntStateOf(42) }
    var text by remember { mutableStateOf("Text field") }
    var password by remember { mutableStateOf("password") }
    var tab by remember { mutableIntStateOf(0) }
    var tableRow by remember { mutableStateOf<Int?>(1) }

    Box(Modifier.fillMaxSize().background(theme.colors.background)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            JLabel("Metal Look and Feel — Swing KMP reference")
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JLabel("JLabel:")
                JLabel("Enabled")
                JLabel("Disabled", enabled = false)
                JLabel("JButton:")
                JButton("Enabled", onClick = {})
                JButton("Disabled", onClick = {}, enabled = false)
                JButton("Default", onClick = {}, isDefault = true)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JCheckBox("Checked", checked = checkbox, onCheckedChange = { checkbox = it })
                JCheckBox("Unchecked", checked = false, onCheckedChange = {})
                JCheckBox("Disabled", checked = true, onCheckedChange = {}, enabled = false)
                JRadioButton("One", selected = radio == 0, onSelectedChange = { radio = 0 })
                JRadioButton("Two", selected = radio == 1, onSelectedChange = { radio = 1 })
                JRadioButton("Disabled", selected = false, onSelectedChange = {}, enabled = false)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JLabel("JTextField:")
                JTextField(text, { text = it }, Modifier.width(160.dp))
                JLabel("Disabled:")
                JTextField("Disabled", {}, Modifier.width(120.dp), enabled = false)
                JLabel("Password:")
                JPasswordField(password, { password = it }, Modifier.width(130.dp))
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JLabel("JComboBox:")
                JComboBox(
                    items = listOf("Kotlin", "Java", "Swing"),
                    selectedIndex = comboIndex,
                    onSelectedIndexChange = { comboIndex = it },
                    modifier = Modifier.width(170.dp),
                )
                JLabel("JSpinner:")
                JSpinner(spinner, { spinner = it }, Modifier.width(80.dp))
                JLabel("JSlider:")
                JSlider(slider, { slider = it }, Modifier.width(200.dp))
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JLabel("JProgressBar:")
                JProgressBar(40, modifier = Modifier.width(200.dp))
                JProgressBar(65, modifier = Modifier.width(150.dp), stringPainted = true)
            }
            JTabbedPane(
                tabs = listOf(
                    JTab("Tab 1", content = { JLabel(" tab content 1 ", Modifier.padding(12.dp)) }),
                    JTab("Tab 2", content = { JLabel(" tab content 2 ", Modifier.padding(12.dp)) }),
                ),
                selectedIndex = tab,
                onSelectedIndexChange = { tab = it },
                modifier = Modifier.fillMaxWidth().height(100.dp),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                JTable(
                    columns = listOf(JTableColumn("Name"), JTableColumn("Value"), JTableColumn("Type")),
                    rows = listOf(
                        listOf("Alpha", "1", "A"),
                        listOf("Beta", "2", "B"),
                        listOf("Gamma", "3", "C"),
                    ),
                    selectedRow = tableRow,
                    onSelectedRowChange = { tableRow = it },
                    modifier = Modifier.width(360.dp).height(110.dp),
                )
                JScrollPane(modifier = Modifier.width(160.dp).height(110.dp)) {
                    JList(
                        items = listOf("item 1", "item 2", "item 3", "item 4"),
                        selectedIndices = setOf(1),
                        onSelectionChange = {},
                    )
                }
                val treeRoot = remember {
                    JTreeNode(
                        "Root",
                        listOf(
                            JTreeNode("Folder A", listOf(JTreeNode("Leaf 1"), JTreeNode("Leaf 2"))),
                            JTreeNode("Folder B"),
                        ),
                    )
                }
                JTree(
                    root = treeRoot,
                    selected = null,
                    onSelectionChange = {},
                    expandedNodes = setOf(treeRoot),
                    onExpandedChange = {},
                )
            }
            JScrollPane(modifier = Modifier.fillMaxWidth().height(60.dp)) {
                JTextArea("JTextArea\nsecond line", {}, rows = 2, lineWrap = false)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                JScrollPane(
                    modifier = Modifier.width(280.dp).height(110.dp),
                    verticalScrollBarPolicy = SwingScrollBarPolicy.Always,
                    horizontalScrollBarPolicy = SwingScrollBarPolicy.Always,
                ) {
                    JList(
                        items = (1..16).map { "Scroll item $it" },
                        selectedIndices = emptySet(),
                        onSelectionChange = {},
                    )
                }
                JScrollPane(
                    modifier = Modifier.width(280.dp).height(110.dp),
                    verticalScrollBarPolicy = SwingScrollBarPolicy.Always,
                ) {
                    JTable(
                        columns = listOf(JTableColumn("A"), JTableColumn("B")),
                        rows = (1..10).map { listOf("row $it", "value $it") },
                        modifier = Modifier.fillMaxWidth().height(360.dp),
                    )
                }
            }
        }
    }
}
