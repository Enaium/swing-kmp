package cn.enaium.swing.sample.demo.examples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cn.enaium.swing.SwingSelectionMode
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.sample.gallery.DemoRow
import cn.enaium.swing.sample.gallery.DemoSection
import cn.enaium.swing.sample.gallery.HintText
import cn.enaium.swing.sample.gallery.LabeledRow
import cn.enaium.swing.sample.gallery.LocalGalleryStatus
import cn.enaium.swing.sample.gallery.OutputBox
import cn.enaium.swing.sample.gallery.ScrollableExample

@Composable
fun ComboBoxDemo() {
    val status = LocalGalleryStatus.current
    val choices = remember { listOf("Bird", "Cat", "Dog", "Rabbit", "Pig") }
    val details = remember {
        mapOf(
            "Bird" to "A small companion that communicates with songs and body language.",
            "Cat" to "An independent companion with retractable claws and a quiet purr.",
            "Dog" to "A social companion that reads human gestures remarkably well.",
            "Rabbit" to "A quiet companion that needs space to hop and hay to chew.",
            "Pig" to "An intelligent companion with a strong sense of smell.",
        )
    }
    var selected by remember { mutableIntStateOf(0) }
    var editableSelection by remember { mutableIntStateOf(2) }
    var editableText by remember { mutableStateOf("Dog") }

    ScrollableExample {
        DemoSection("Read-only combo box") {
            LabeledRow("Pet:") {
                JComboBox(
                    items = choices,
                    selectedIndex = selected,
                    onSelectedIndexChange = {
                        selected = it
                        status.show("ComboBoxDemo: selected ${choices[it]}")
                    },
                    modifier = Modifier.width(220.dp),
                    toolTipText = "Choose a pet to update the detail text",
                )
            }
            OutputBox("${choices[selected]}\n${details.getValue(choices[selected])}", emphasis = true)
        }

        DemoSection("Editable combo box") {
            LabeledRow("Pet:") {
                JComboBox(
                    items = choices,
                    selectedIndex = editableSelection,
                    onSelectedIndexChange = {
                        editableSelection = it
                        editableText = choices[it]
                        status.show("ComboBoxDemo: editable selection ${choices[it]}")
                    },
                    modifier = Modifier.width(220.dp),
                    editable = true,
                    text = editableText,
                    onTextChange = { editableText = it },
                )
            }
            LabeledRow("Typed text:") {
                JTextField(
                    value = editableText,
                    onValueChange = { editableText = it },
                    modifier = Modifier.weight(1f),
                )
                JButton(
                    text = "Describe",
                    onClick = {
                        status.show("ComboBoxDemo: custom value \"$editableText\"")
                    },
                )
            }
            HintText("Selecting an item writes its text into the editable field; typing does not move the selection.")
        }
    }
}

@Composable
fun ListDemo() {
    val status = LocalGalleryStatus.current
    val items = remember {
        listOf(
            "Aardvark", "Bear", "Cougar", "Dolphin", "Eagle", "Ferret",
            "Giraffe", "Hedgehog", "Ibis", "Jaguar", "Koala", "Lemur",
        )
    }
    var single by remember { mutableStateOf(setOf(2)) }
    var multiple by remember { mutableStateOf(setOf(1, 4, 5)) }
    var alternating by remember { mutableStateOf(false) }

    ScrollableExample {
        JCheckBox(
            text = "Alternating rows",
            checked = alternating,
            onCheckedChange = { alternating = it },
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DemoSection("Single selection", modifier = Modifier.weight(1f)) {
                JScrollPane(
                    modifier = Modifier.fillMaxWidth().height(240.dp),
                    content = {
                        JList(
                            items = items,
                            selectedIndices = single,
                            onSelectionChange = {
                                single = it
                                val name = it.firstOrNull()?.let(items::get) ?: "none"
                                status.show("ListDemo: selected $name")
                            },
                            alternatingRows = alternating,
                            selectionMode = SwingSelectionMode.Single,
                        )
                    },
                )
                HintText("Selected: ${single.firstOrNull()?.let(items::get) ?: "none"}")
            }
            DemoSection("Multiple selection", modifier = Modifier.weight(1f)) {
                JScrollPane(
                    modifier = Modifier.fillMaxWidth().height(240.dp),
                    content = {
                        JList(
                            items = items,
                            selectedIndices = multiple,
                            onSelectionChange = {
                                multiple = it
                                status.show("ListDemo: ${it.size} items selected")
                            },
                            alternatingRows = alternating,
                            selectionMode = SwingSelectionMode.MultipleInterval,
                        )
                    },
                )
                HintText("Ctrl-click toggles an item; Shift-click extends a range.")
            }
        }
        DemoSection("Selection summary") {
            OutputBox(
                "Single list: ${single.map { items[it] }.joinToString(", ").ifEmpty { "nothing" }}\n" +
                    "Multiple list: ${multiple.sorted().map { items[it] }.joinToString(", ").ifEmpty { "nothing" }}",
                emphasis = true,
            )
        }
    }
}

@Composable
fun TableDemo() {
    val status = LocalGalleryStatus.current
    val columns = remember {
        listOf(
            JTableColumn("Product"),
            JTableColumn("Price", width = 90.dp),
            JTableColumn("Stock", width = 70.dp),
            JTableColumn("Status", width = 120.dp),
        )
    }
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("Laptop", "$1,299", "24", "In stock"),
                listOf("Monitor", "$399", "108", "In stock"),
                listOf("Keyboard", "$99", "0", "Ordered"),
                listOf("Mouse", "$59", "312", "In stock"),
                listOf("Headphones", "$199", "17", "Low stock"),
                listOf("Webcam", "$89", "42", "In stock"),
                listOf("Docking station", "$249", "8", "Low stock"),
                listOf("USB-C cable", "$19", "1,204", "In stock"),
            ),
        )
    }
    var selectedRow by remember { mutableStateOf<Int?>(1) }
    var showHeader by remember { mutableStateOf(true) }
    var horizontalLines by remember { mutableStateOf(true) }
    var verticalLines by remember { mutableStateOf(true) }
    var alternatingRows by remember { mutableStateOf(true) }
    var editableCells by remember { mutableStateOf(true) }

    ScrollableExample {
        DemoSection("JTable") {
            DemoRow {
                JCheckBox("Header", showHeader, { showHeader = it })
                JCheckBox("Horizontal lines", horizontalLines, { horizontalLines = it })
                JCheckBox("Vertical lines", verticalLines, { verticalLines = it })
            }
            DemoRow {
                JCheckBox("Alternating rows", alternatingRows, { alternatingRows = it })
                JCheckBox("Editable cells", editableCells, { editableCells = it })
            }
            JScrollPane(
                modifier = Modifier.fillMaxWidth().height(240.dp),
                content = {
                    JTable(
                        columns = columns,
                        rows = rows,
                        selectedRow = selectedRow,
                        onSelectedRowChange = {
                            selectedRow = it
                            status.show("TableDemo: row ${(it ?: 0) + 1} selected")
                        },
                        showHorizontalLines = horizontalLines,
                        showVerticalLines = verticalLines,
                        alternatingRows = alternatingRows,
                        showHeader = showHeader,
                        editableCells = editableCells,
                        onCellEdit = { row, column, value ->
                            rows = rows.mapIndexed { index, cells ->
                                if (index == row) {
                                    cells.mapIndexed { cellIndex, cell ->
                                        if (cellIndex == column) value else cell
                                    }
                                } else {
                                    cells
                                }
                            }
                            val columnName = columns.getOrNull(column)?.title ?: "cell"
                            status.show("TableDemo: $columnName changed to \"$value\"")
                        },
                    )
                },
            )
        }
        DemoSection("Selection") {
            OutputBox(
                selectedRow?.let { row ->
                    rows.getOrNull(row)?.let { cells ->
                        "Row ${row + 1}: ${cells.joinToString("  ·  ")}"
                    }
                } ?: "No row is selected.",
                emphasis = true,
            )
            HintText("Double-click or press Enter on a cell when editing is enabled.")
        }
    }
}

private fun allTreeNodes(node: JTreeNode): Set<JTreeNode> = buildSet {
    add(node)
    node.children.forEach { addAll(allTreeNodes(it)) }
}

@Composable
fun TreeDemo() {
    val status = LocalGalleryStatus.current
    val root = remember {
        JTreeNode(
            label = "Swing Components",
            children = listOf(
                JTreeNode(
                    label = "Containers",
                    children = listOf(
                        JTreeNode("JPanel"),
                        JTreeNode("JScrollPane"),
                        JTreeNode("JSplitPane"),
                        JTreeNode("JTabbedPane"),
                        JTreeNode("JToolBar"),
                        JTreeNode("JDesktopPane"),
                    ),
                ),
                JTreeNode(
                    label = "Data",
                    children = listOf(
                        JTreeNode(
                            label = "JTable",
                            children = listOf(JTreeNode("JTableHeader"), JTreeNode("TableModel")),
                        ),
                        JTreeNode("JList"),
                        JTreeNode(
                            label = "JTree",
                            children = listOf(JTreeNode("TreeModel"), JTreeNode("TreeSelection")),
                        ),
                        JTreeNode("JComboBox"),
                        JTreeNode("JSpinner"),
                    ),
                ),
                JTreeNode(
                    label = "Text",
                    children = listOf(
                        JTreeNode("JTextField"),
                        JTreeNode("JTextArea"),
                        JTreeNode("JEditorPane"),
                        JTreeNode("JTextPane"),
                    ),
                ),
                JTreeNode("Menus"),
                JTreeNode("Dialogs"),
            ),
        )
    }
    var expanded by remember { mutableStateOf(setOf(root)) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    var alternating by remember { mutableStateOf(false) }
    var showRootHandles by remember { mutableStateOf(true) }

    ScrollableExample {
        DemoSection("JTree") {
            JScrollPane(
                modifier = Modifier.fillMaxWidth().height(300.dp),
                content = {
                    JTree(
                        root = root,
                        selected = selected,
                        onSelectionChange = {
                            selected = it
                            status.show("TreeDemo: selected ${it.label}")
                        },
                        expandedNodes = expanded,
                        onExpandedChange = { expanded = it },
                        showRootHandles = showRootHandles,
                        alternatingRows = alternating,
                    )
                },
            )
            DemoRow {
                JButton(
                    text = "Expand all",
                    onClick = {
                        expanded = allTreeNodes(root)
                        status.show("TreeDemo: all nodes expanded")
                    },
                )
                JButton(
                    text = "Collapse all",
                    onClick = {
                        expanded = setOf(root)
                        status.show("TreeDemo: collapsed to the root")
                    },
                )
                JCheckBox("Alternating rows", alternating, { alternating = it })
                JCheckBox("Root handles", showRootHandles, { showRootHandles = it })
            }
        }
        DemoSection("Selection") {
            OutputBox(
                selected?.let { node ->
                    val children = if (node.children.isEmpty()) "no children" else "${node.children.size} children"
                    "${node.label}  ·  $children"
                } ?: "No node selected.",
                emphasis = true,
            )
            HintText("Chevrons expand branches; clicking a row selects it without toggling expansion.")
        }
    }
}
