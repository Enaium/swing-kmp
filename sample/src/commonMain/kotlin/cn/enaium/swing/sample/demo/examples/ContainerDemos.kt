package cn.enaium.swing.sample.demo.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.SwingScrollBarPolicy
import cn.enaium.swing.components.Icon
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JDesktopPane
import cn.enaium.swing.components.JInternalFrame
import cn.enaium.swing.components.JLayeredPane
import cn.enaium.swing.components.JLayer
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSplitPane
import cn.enaium.swing.components.JTab
import cn.enaium.swing.components.JTabbedPane
import cn.enaium.swing.components.JToolBar
import cn.enaium.swing.components.JToolBarSeparator
import cn.enaium.swing.components.SwingTabLayoutPolicy
import cn.enaium.swing.components.SwingTabPlacement
import cn.enaium.swing.sample.gallery.DemoRow
import cn.enaium.swing.sample.gallery.DemoSection
import cn.enaium.swing.sample.gallery.HintText
import cn.enaium.swing.sample.gallery.LabeledRow
import cn.enaium.swing.sample.gallery.LocalGalleryStatus
import cn.enaium.swing.sample.gallery.OutputBox
import cn.enaium.swing.sample.gallery.SampleIcon
import cn.enaium.swing.sample.gallery.ScrollableExample
import cn.enaium.swing.sample.gallery.rememberSampleIcon
import cn.enaium.swing.theme.LocalSwingLookAndFeel

@Composable
fun TabbedPaneDemo() {
    val status = LocalGalleryStatus.current
    val placements = remember { listOf("Top", "Bottom", "Left", "Right") }
    val layouts = remember { listOf("Wrap", "Scroll") }
    var placement by remember { mutableStateOf(SwingTabPlacement.Top) }
    var layout by remember { mutableStateOf(SwingTabLayoutPolicy.Wrap) }
    var tabIds by remember { mutableStateOf(listOf(1, 2, 3, 4)) }
    var selected by remember { mutableIntStateOf(0) }
    var nextId by remember { mutableIntStateOf(5) }
    var closable by remember { mutableStateOf(true) }

    val tabs = tabIds.map { id ->
        JTab("Tab $id", toolTipText = "Document tab $id") {
            Column(
                Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                JLabel("Content of tab $id", fontSize = 13.sp)
                JLabel(
                    "<html>The tab strip supports top, bottom, left and right placement.<br>" +
                        "Switch placement and layout policy above.</html>",
                    maxLines = 3,
                )
                JLabel("Closable tabs show a close affordance on each tab.")
            }
        }
    }

    fun closeAt(index: Int) {
        if (index !in tabIds.indices) return
        val removed = tabIds[index]
        tabIds = tabIds.filterIndexed { i, _ -> i != index }
        selected = when {
            index < selected -> selected - 1
            else -> selected.coerceAtMost((tabIds.size - 1).coerceAtLeast(0))
        }
        status.show("TabbedPaneDemo: closed tab $removed")
    }

    ScrollableExample {
        DemoSection("Tab placement") {
            DemoRow {
                JLabel("Placement:")
                JComboBox(
                    items = placements,
                    selectedIndex = placement.ordinal,
                    onSelectedIndexChange = {
                        placement = SwingTabPlacement.entries[it]
                        status.show("TabbedPaneDemo: placement ${placements[it]}")
                    },
                    modifier = Modifier.width(130.dp),
                )
                JLabel("Layout:")
                JComboBox(
                    items = layouts,
                    selectedIndex = layout.ordinal,
                    onSelectedIndexChange = {
                        layout = SwingTabLayoutPolicy.entries[it]
                    },
                    modifier = Modifier.width(130.dp),
                )
                JCheckBox("Closable", closable, { closable = it })
            }
            DemoRow {
                JButton(
                    text = "Add tab",
                    onClick = {
                        tabIds = tabIds + nextId
                        selected = tabIds.lastIndex
                        status.show("TabbedPaneDemo: added Tab $nextId")
                        nextId++
                    },
                )
                JButton(
                    text = "Close selected",
                    onClick = { closeAt(selected) },
                    enabled = tabIds.isNotEmpty(),
                )
            }
            if (tabIds.isEmpty()) {
                OutputBox("All tabs are closed. Choose Add tab to create another one.")
            } else {
                JTabbedPane(
                    tabs = tabs,
                    selectedIndex = selected,
                    onSelectedIndexChange = { selected = it },
                    modifier = Modifier.fillMaxWidth().height(280.dp),
                    tabPlacement = placement,
                    tabLayoutPolicy = layout,
                    closable = closable,
                    onTabClose = { closeAt(it) },
                )
            }
        }
    }
}

@Composable
fun SplitPaneDemo() {
    val colors = LocalSwingLookAndFeel.current.colors
    var horizontal by remember { mutableFloatStateOf(0.42f) }
    var vertical by remember { mutableFloatStateOf(0.5f) }
    var oneTouch by remember { mutableStateOf(true) }

    @Composable
    fun PaneContent(title: String, detail: String) {
        JPanel(
            modifier = Modifier.fillMaxSize(),
            background = colors.fieldBackground,
            border = SwingBorder.Line(colors.fieldBorder),
        ) {
            Column(
                Modifier.fillMaxSize().padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                JLabel(title, fontSize = 13.sp)
                JLabel(detail, maxLines = 4)
            }
        }
    }

    ScrollableExample {
        JCheckBox("One-touch expandable dividers", oneTouch, { oneTouch = it })
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DemoSection("Horizontal split", modifier = Modifier.weight(1f)) {
                JSplitPane(
                    first = { PaneContent("Left pane", "Drag the divider sideways.") },
                    second = { PaneContent("Right pane", "The divider reports a fraction from 0 to 1.") },
                    modifier = Modifier.fillMaxWidth().height(300.dp),
                    orientation = SwingOrientation.Horizontal,
                    dividerLocation = horizontal,
                    onDividerLocationChange = { horizontal = it },
                    oneTouchExpandable = oneTouch,
                    border = SwingBorder.Line(colors.border),
                )
                HintText("Divider: ${(horizontal * 100).toInt()}%")
            }
            DemoSection("Vertical split", modifier = Modifier.weight(1f)) {
                JSplitPane(
                    first = { PaneContent("Top pane", "Drag the divider up or down.") },
                    second = { PaneContent("Bottom pane", "One-touch arrows collapse and restore the pane.") },
                    modifier = Modifier.fillMaxWidth().height(300.dp),
                    orientation = SwingOrientation.Vertical,
                    dividerLocation = vertical,
                    onDividerLocationChange = { vertical = it },
                    oneTouchExpandable = oneTouch,
                    border = SwingBorder.Line(colors.border),
                )
                HintText("Divider: ${(vertical * 100).toInt()}%")
            }
        }
    }
}

@Composable
fun ScrollPaneDemo() {
    val status = LocalGalleryStatus.current
    val policies = remember { listOf("As needed", "Always", "Never") }
    val policiesByIndex = remember {
        listOf(SwingScrollBarPolicy.AsNeeded, SwingScrollBarPolicy.Always, SwingScrollBarPolicy.Never)
    }
    var vertical by remember { mutableStateOf(SwingScrollBarPolicy.AsNeeded) }
    var horizontal by remember { mutableStateOf(SwingScrollBarPolicy.Always) }

    ScrollableExample {
        DemoSection("Scroll bar policies") {
            DemoRow {
                JLabel("Vertical:")
                JComboBox(
                    items = policies,
                    selectedIndex = policiesByIndex.indexOf(vertical).coerceAtLeast(0),
                    onSelectedIndexChange = {
                        vertical = policiesByIndex[it]
                        status.show("ScrollPaneDemo: vertical ${policies[it]}")
                    },
                    modifier = Modifier.width(150.dp),
                )
                JLabel("Horizontal:")
                JComboBox(
                    items = policies,
                    selectedIndex = policiesByIndex.indexOf(horizontal).coerceAtLeast(0),
                    onSelectedIndexChange = {
                        horizontal = policiesByIndex[it]
                        status.show("ScrollPaneDemo: horizontal ${policies[it]}")
                    },
                    modifier = Modifier.width(150.dp),
                )
            }
            JScrollPane(
                modifier = Modifier.fillMaxWidth().height(330.dp),
                verticalScrollBarPolicy = vertical,
                horizontalScrollBarPolicy = horizontal,
                content = {
                    Column(
                        modifier = Modifier.width(900.dp).padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        JLabel("A deliberately large panel", fontSize = 14.sp)
                        JLabel("Scroll horizontally because this column is 900 dp wide.")
                        repeat(40) { row ->
                            JLabel(
                                "Row ${row + 1}: JScrollPane keeps its viewport scrolled and shows " +
                                    "policy-controlled scroll bars.",
                            )
                        }
                    }
                },
            )
            HintText("Change the two policies to make scroll bars appear, stay visible, or disappear.")
        }
    }
}

@Composable
fun ToolBarDemo() {
    val status = LocalGalleryStatus.current
    val colors = LocalSwingLookAndFeel.current.colors
    var lastAction by remember { mutableStateOf("No tool bar action yet.") }
    var zoom by remember { mutableIntStateOf(100) }

    fun act(name: String) {
        lastAction = name
        status.show("ToolBarDemo: $name")
    }

    ScrollableExample {
        DemoSection("Horizontal tool bar") {
            JToolBar {
                JButton(
                    text = {
                        Icon(painter = rememberSampleIcon(SampleIcon.Document), modifier = Modifier.size(16.dp))
                        JLabel("New")
                    },
                    onClick = { act("New document") },
                    toolTipText = "Create a new document",
                )
                JButton(
                    text = {
                        Icon(painter = rememberSampleIcon(SampleIcon.Folder), modifier = Modifier.size(16.dp))
                        JLabel("Open")
                    },
                    onClick = { act("Open document") },
                    toolTipText = "Open an existing document",
                )
                JButton(
                    text = {
                        Icon(
                            painter = rememberSampleIcon(SampleIcon.Save, colors.success),
                            modifier = Modifier.size(16.dp),
                        )
                        JLabel("Save")
                    },
                    onClick = { act("Save document") },
                    toolTipText = "Save the current document",
                )
                JToolBarSeparator()
                JButton(
                    text = {
                        Icon(
                            painter = rememberSampleIcon(SampleIcon.Search, colors.info),
                            modifier = Modifier.size(16.dp),
                        )
                        JLabel("Search")
                    },
                    onClick = { act("Search") },
                    toolTipText = "Search this document",
                )
                JButton(
                    text = {
                        Icon(
                            painter = rememberSampleIcon(SampleIcon.Trash, colors.error),
                            modifier = Modifier.size(16.dp),
                        )
                        JLabel("Delete")
                    },
                    onClick = { act("Delete") },
                    toolTipText = "Delete the selection",
                    enabled = false,
                )
            }
            HintText("Separators are painted by JToolBarSeparator; disabled buttons ignore clicks.")
        }

        DemoSection("Vertical tool bar") {
            Row(
                modifier = Modifier.fillMaxWidth().height(300.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                JToolBar(
                    modifier = Modifier.height(300.dp),
                    orientation = SwingOrientation.Vertical,
                ) {
                    JButton(
                        text = {
                            Icon(
                                painter = rememberSampleIcon(SampleIcon.Star, colors.accent),
                                modifier = Modifier.size(16.dp),
                            )
                            JLabel("Zoom in")
                        },
                        onClick = {
                            zoom = (zoom + 10).coerceAtMost(300)
                            act("Zoom in to $zoom%")
                        },
                        toolTipText = "Increase the zoom level",
                    )
                    JButton(
                        text = {
                            Icon(painter = rememberSampleIcon(SampleIcon.ArrowLeft), modifier = Modifier.size(16.dp))
                            JLabel("Zoom out")
                        },
                        onClick = {
                            zoom = (zoom - 10).coerceAtLeast(30)
                            act("Zoom out to $zoom%")
                        },
                        toolTipText = "Decrease the zoom level",
                    )
                    JToolBarSeparator(orientation = SwingOrientation.Vertical)
                    JButton(
                        text = {
                            Icon(painter = rememberSampleIcon(SampleIcon.Home), modifier = Modifier.size(16.dp))
                            JLabel("Reset")
                        },
                        onClick = {
                            zoom = 100
                            act("Zoom reset")
                        },
                        toolTipText = "Reset the zoom to 100%",
                    )
                }
                JPanel(
                    modifier = Modifier.weight(1f).fillMaxSize(),
                    background = colors.fieldBackground,
                    border = SwingBorder.Line(colors.fieldBorder),
                ) {
                    Column(
                        Modifier.fillMaxSize().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        JLabel("Document view", fontSize = 14.sp)
                        JLabel("Current zoom: $zoom%", fontSize = 13.sp)
                        JLabel("Last action: $lastAction")
                        JLabel("Hover a tool bar button to see its tooltip.")
                    }
                }
            }
        }

        DemoSection("Status") {
            OutputBox(lastAction, emphasis = true)
        }
    }
}

@Composable
fun InternalFrameDemo() {
    val status = LocalGalleryStatus.current
    val colors = LocalSwingLookAndFeel.current.colors
    var openFrames by remember { mutableStateOf(listOf(1, 2)) }
    var selectedFrame by remember { mutableIntStateOf(1) }
    var nextFrame by remember { mutableIntStateOf(3) }

    fun close(id: Int) {
        openFrames = openFrames - id
        selectedFrame = openFrames.lastOrNull() ?: 0
        status.show("InternalFrameDemo: closed frame $id")
    }

    fun open() {
        val id = nextFrame
        openFrames = openFrames + id
        selectedFrame = id
        nextFrame++
        status.show("InternalFrameDemo: opened frame $id")
    }

    ScrollableExample {
        DemoSection("JDesktopPane") {
            JDesktopPane(modifier = Modifier.fillMaxWidth().height(420.dp)) {
                if (openFrames.isEmpty()) {
                    JLabel(
                        text = "All internal frames are closed. Use New frame to reopen one.",
                        modifier = Modifier.align(Alignment.Center),
                        color = colors.disabledForeground,
                    )
                }
                openFrames.forEachIndexed { index, id ->
                    JInternalFrame(
                        title = "Internal Frame $id",
                        modifier = Modifier.offset(
                            x = (20 + index * 36).dp,
                            y = (18 + index * 30).dp,
                        ),
                        closable = true,
                        resizable = true,
                        selected = selectedFrame == id,
                        onClose = { close(id) },
                        onSelected = { selectedFrame = id },
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            JLabel("Document $id", fontSize = 13.sp)
                            JLabel("Drag the title bar to move this frame.")
                            JLabel("Drag the lower-right corner to resize.")
                            JButton("Close", onClick = { close(id) })
                        }
                    }
                }
            }
            DemoRow {
                JButton("New frame", onClick = { open() })
                JButton(
                    text = "Reset frames",
                    onClick = {
                        openFrames = listOf(1, 2)
                        selectedFrame = 1
                        nextFrame = 3
                        status.show("InternalFrameDemo: desktop reset")
                    },
                )
                JLabel("Open: ${openFrames.size}  ·  Selected: ${selectedFrame.takeIf { it != 0 } ?: "none"}")
            }
        }
    }
}

private data class LayerBlock(
    val id: Int,
    val name: String,
    val color: Color,
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
)

@Composable
fun LayeredPaneDemo() {
    val status = LocalGalleryStatus.current
    val colors = LocalSwingLookAndFeel.current.colors
    val blocks = remember(colors.error, colors.warning, colors.info, colors.success) {
        listOf(
            LayerBlock(1, "Red layer", colors.error, x = 24, y = 24, width = 300, height = 150),
            LayerBlock(2, "Green layer", colors.success, x = 110, y = 70, width = 300, height = 150),
            LayerBlock(3, "Blue layer", colors.info, x = 196, y = 116, width = 300, height = 150),
        )
    }
    var order by remember { mutableStateOf(listOf(1, 2, 3)) }

    fun bringToFront(id: Int) {
        order = order.filter { it != id } + id
        status.show("LayeredPaneDemo: ${blocks.first { it.id == id }.name} moved to the front")
    }

    ScrollableExample {
        DemoSection("JLayeredPane and JLayer") {
            JLayer(
                modifier = Modifier.fillMaxWidth().height(330.dp),
                content = {
                    JLayeredPane(modifier = Modifier.fillMaxSize()) {
                        order.forEach { id ->
                            val block = blocks.first { it.id == id }
                            val textColor = if (block.color.luminance() > 0.48f) Color(0xFF202020) else Color.White
                            JPanel(
                                modifier = Modifier
                                    .offset(block.x.dp, block.y.dp)
                                    .size(block.width.dp, block.height.dp),
                                background = block.color.copy(alpha = 0.94f),
                                border = SwingBorder.Compound(SwingBorder.Line(), SwingBorder.Bevel(raised = true)),
                            ) {
                                JLabel(
                                    text = "${block.name} (id ${block.id})",
                                    modifier = Modifier.align(Alignment.Center),
                                    color = textColor,
                                    fontSize = 14.sp,
                                )
                            }
                        }
                    }
                },
                layer = {
                    JPanel(
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                        background = colors.popupBackground,
                        border = SwingBorder.Line(colors.popupBorder),
                    ) {
                        JLabel(
                            text = "JLayer overlay",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            fontSize = 11.sp,
                        )
                    }
                },
            )
        }
        DemoSection("Layer order") {
            DemoRow {
                blocks.forEach { block ->
                    JButton(
                        text = "Bring ${block.name.substringBefore(" ").lowercase()} front",
                        onClick = { bringToFront(block.id) },
                    )
                }
                JButton(
                    text = "Reset order",
                    onClick = {
                        order = listOf(1, 2, 3)
                        status.show("LayeredPaneDemo: layer order reset")
                    },
                )
            }
            HintText("The last block in the order paints on top. The JLayer badge is painted above the whole layered pane.")
        }
    }
}
