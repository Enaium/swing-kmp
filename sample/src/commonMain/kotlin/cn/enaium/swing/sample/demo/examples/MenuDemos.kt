package cn.enaium.swing.sample.demo.examples

import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JMenuBar
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JMenuModel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JToolBar
import cn.enaium.swing.components.JToolBarSeparator
import cn.enaium.swing.components.JToolTip
import cn.enaium.swing.sample.gallery.DemoRow
import cn.enaium.swing.sample.gallery.DemoSection
import cn.enaium.swing.sample.gallery.HintText
import cn.enaium.swing.sample.gallery.LabeledRow
import cn.enaium.swing.sample.gallery.LocalGalleryStatus
import cn.enaium.swing.sample.gallery.OutputBox
import cn.enaium.swing.sample.gallery.ScrollableExample
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import kotlin.math.roundToInt

@Composable
fun MenuDemo() {
    val status = LocalGalleryStatus.current
    var showGrid by remember { mutableStateOf(true) }
    var wordWrap by remember { mutableStateOf(false) }
    var zoom by remember { mutableStateOf("Medium") }
    var lastCommand by remember { mutableStateOf("No menu item chosen yet.") }

    fun command(name: String) {
        lastCommand = name
        status.show("MenuDemo: $name")
    }

    val menus = listOf(
        JMenuModel(
            title = "File",
            items = listOf(
                JMenuItemModel.Action("New", { command("File → New") }, accelerator = "Ctrl+N"),
                JMenuItemModel.Action("Open…", { command("File → Open") }, accelerator = "Ctrl+O"),
                JMenuItemModel.Separator,
                JMenuItemModel.Action("Save", { command("File → Save") }, accelerator = "Ctrl+S"),
                JMenuItemModel.Action(
                    "Close (disabled)",
                    { command("File → Close") },
                    enabled = false,
                    accelerator = "Ctrl+W",
                ),
            ),
        ),
        JMenuModel(
            title = "Options",
            items = listOf(
                JMenuItemModel.CheckBox(
                    text = "Show grid",
                    checked = showGrid,
                    onClick = { showGrid = !showGrid },
                ),
                JMenuItemModel.CheckBox(
                    text = "Word wrap",
                    checked = wordWrap,
                    onClick = { wordWrap = !wordWrap },
                ),
                JMenuItemModel.Separator,
                JMenuItemModel.SubMenu(
                    text = "Zoom",
                    items = listOf(
                        JMenuItemModel.Action("Zoom in", { command("Options → Zoom → Zoom in") }),
                        JMenuItemModel.Action("Zoom out", { command("Options → Zoom → Zoom out") }),
                        JMenuItemModel.Separator,
                        JMenuItemModel.Action("Actual size", { command("Options → Zoom → Actual size") }),
                    ),
                ),
                JMenuItemModel.SubMenu(
                    text = "Size",
                    items = listOf("Small", "Medium", "Large").map { size ->
                        JMenuItemModel.Radio(
                            text = size,
                            checked = zoom == size,
                            onClick = {
                                zoom = size
                                command("Options → Size → $size")
                            },
                        )
                    },
                ),
            ),
        ),
        JMenuModel(
            title = "Help",
            items = listOf(
                JMenuItemModel.Action("Keyboard shortcuts", { command("Help → Keyboard shortcuts") }),
                JMenuItemModel.Action("About this menu", { command("Help → About this menu") }),
            ),
        ),
    )

    ScrollableExample {
        DemoSection("Menu bar") {
            JMenuBar(menus = menus)
            HintText("Open a menu, then choose an item, submenu, check box item or radio item.")
        }

        DemoSection("Menu state") {
            OutputBox(
                "Last command: $lastCommand\n" +
                    "Show grid: $showGrid  ·  Word wrap: $wordWrap  ·  Size: $zoom",
                emphasis = true,
            )
            HintText("Items display accelerators such as Ctrl+N; choose them from the open menu in this embedded sample.")
        }
    }
}

@Composable
fun PopupMenuDemo() {
    val status = LocalGalleryStatus.current
    val colors = LocalSwingLookAndFeel.current.colors
    var areaVisible by remember { mutableStateOf(false) }
    var areaOffset by remember { mutableStateOf(IntOffset.Zero) }
    var toolbarVisible by remember { mutableStateOf(false) }
    var showGrid by remember { mutableStateOf(true) }
    var lastChoice by remember { mutableStateOf("No popup command chosen yet.") }

    fun choose(name: String) {
        lastChoice = name
        areaVisible = false
        toolbarVisible = false
        status.show("PopupMenuDemo: $name")
    }

    val entries = listOf(
        JMenuItemModel.Action("Copy", { choose("Copy") }, accelerator = "Ctrl+C"),
        JMenuItemModel.Action("Paste", { choose("Paste") }, accelerator = "Ctrl+V"),
        JMenuItemModel.Action("Cut (disabled)", { choose("Cut") }, enabled = false, accelerator = "Ctrl+X"),
        JMenuItemModel.Separator,
        JMenuItemModel.CheckBox(
            text = "Show grid",
            checked = showGrid,
            onClick = {
                showGrid = !showGrid
                choose("Show grid ${if (showGrid) "on" else "off"}")
            },
        ),
        JMenuItemModel.Action("Select all", { choose("Select all") }),
    )

    ScrollableExample {
        DemoSection("Context menu surface") {
            JPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { position ->
                            areaOffset = IntOffset(position.x.roundToInt(), position.y.roundToInt())
                            areaVisible = true
                        }
                    },
                background = colors.fieldBackground,
                border = SwingBorder.Line(colors.fieldBorder),
            ) {
                JLabel(
                    text = "Click anywhere on this surface to open a JPopupMenu at that position.",
                    modifier = Modifier.align(Alignment.Center).padding(16.dp),
                    color = colors.disabledForeground,
                )
                JPopupMenu(
                    entries = entries,
                    visible = areaVisible,
                    onDismissRequest = { areaVisible = false },
                    modifier = Modifier.align(Alignment.TopStart),
                    offset = areaOffset,
                )
            }
        }

        DemoSection("Tool bar popup") {
            Box {
                JToolBar {
                    JButton(
                        text = "Toolbar menu",
                        onClick = { toolbarVisible = true },
                        toolTipText = "Open a popup anchored to the tool bar",
                    )
                    JToolBarSeparator()
                    JButton("Copy", onClick = { choose("Copy from tool bar") })
                    JButton("Paste", onClick = { choose("Paste from tool bar") })
                }
                JPopupMenu(
                    entries = entries,
                    visible = toolbarVisible,
                    onDismissRequest = { toolbarVisible = false },
                    modifier = Modifier.align(Alignment.TopStart),
                    offset = IntOffset(6, 34),
                )
            }
            HintText("The same entries can be reused by an area popup and a tool bar popup.")
        }

        DemoSection("Result") {
            OutputBox(lastChoice, emphasis = true)
        }
    }
}

@Composable
fun ToolTipDemo() {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    var checked by remember { mutableStateOf(true) }
    var text by remember { mutableStateOf("Hover the field") }

    ScrollableExample {
        DemoSection("Controls with tooltips") {
            DemoRow {
                JButton(
                    text = "Save",
                    onClick = {},
                    toolTipText = "A tooltip explaining the Save button",
                )
                JCheckBox(
                    text = "Enable preview",
                    checked = checked,
                    onCheckedChange = { checked = it },
                    toolTipText = "Tooltips can be attached to check boxes too",
                )
                JButton(
                    text = "Disabled",
                    onClick = {},
                    enabled = false,
                    toolTipText = "Disabled controls still expose their tooltip",
                )
            }
            LabeledRow("Text field:") {
                JTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f),
                    toolTipText = "Type inside the field; this tooltip appears after the Swing delay",
                )
            }
            JLabel(
                text = "A label can have a tooltip",
                toolTipText = "Labels, buttons, fields and many other components support tooltips",
                color = colors.link,
            )
        }

        DemoSection("Static JToolTip") {
            JToolTip("JToolTip: a static tooltip surface")
            HintText(
                "Hover tooltips appear after ${look.metrics.tooltipDelayMillis} ms. " +
                    "The component above is the same tooltip surface rendered directly in the panel.",
            )
        }
    }
}

@Composable
private fun BorderSample(
    label: String,
    border: SwingBorder,
    modifier: Modifier = Modifier,
) {
    val colors = LocalSwingLookAndFeel.current.colors
    JPanel(
        modifier = modifier.height(78.dp),
        background = colors.panelBackground,
        border = border,
    ) {
        JLabel(
            text = label,
            modifier = Modifier.align(Alignment.Center).padding(8.dp),
            fontSize = 12.sp,
            toolTipText = "SwingBorder sample: $label",
        )
    }
}

@Composable
fun BorderDemo() {
    val colors = LocalSwingLookAndFeel.current.colors

    ScrollableExample {
        DemoSection("Basic borders") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BorderSample("Line", SwingBorder.Line(), Modifier.weight(1f))
                BorderSample(
                    "Thick line",
                    SwingBorder.Line(colors.accent, thickness = 3.dp),
                    Modifier.weight(1f),
                )
                BorderSample("Etched", SwingBorder.Etched, Modifier.weight(1f))
            }
        }

        DemoSection("Bevel and matte") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BorderSample("Raised bevel", SwingBorder.Bevel(raised = true), Modifier.weight(1f))
                BorderSample("Lowered bevel", SwingBorder.Bevel(raised = false), Modifier.weight(1f))
                BorderSample(
                    "Matte",
                    SwingBorder.Matte(colors.warning, thickness = 3.dp),
                    Modifier.weight(1f),
                )
            }
        }

        DemoSection("Titled and compound") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BorderSample(
                    "Titled border",
                    SwingBorder.Titled("Title", border = SwingBorder.Line(colors.accent)),
                    Modifier.weight(1f),
                )
                BorderSample(
                    "Compound border",
                    SwingBorder.Compound(
                        outer = SwingBorder.Line(colors.error, 2.dp),
                        inner = SwingBorder.Empty(top = 3.dp, right = 3.dp, bottom = 3.dp, left = 3.dp),
                    ),
                    Modifier.weight(1f),
                )
                BorderSample(
                    "Titled + etched",
                    SwingBorder.Titled("Section", border = SwingBorder.Etched),
                    Modifier.weight(1f),
                )
            }
            HintText("Hover a sample to see its border name in a tooltip. All borders follow the active look and feel.")
        }
    }
}
