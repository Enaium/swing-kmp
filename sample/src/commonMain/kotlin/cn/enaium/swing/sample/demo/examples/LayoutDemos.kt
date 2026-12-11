package cn.enaium.swing.sample.demo.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.zIndex
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.sample.gallery.DemoRow
import cn.enaium.swing.sample.gallery.DemoSection
import cn.enaium.swing.sample.gallery.HintText
import cn.enaium.swing.sample.gallery.LocalGalleryStatus
import cn.enaium.swing.sample.gallery.ScrollableExample
import cn.enaium.swing.theme.LocalSwingLookAndFeel

@Composable
private fun LayoutBlock(
    label: String,
    modifier: Modifier = Modifier,
    background: Color? = null,
) {
    val look = LocalSwingLookAndFeel.current
    JPanel(
        modifier = modifier,
        background = background ?: look.colors.controlBackground,
        border = SwingBorder.Line(look.colors.border),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            JLabel(label, maxLines = 1)
        }
    }
}

@Composable
fun BorderLayoutDemo() {
    val status = LocalGalleryStatus.current
    var gap by remember { mutableIntStateOf(6) }
    ScrollableExample {
        DemoSection("BorderLayout") {
            DemoRow {
                JLabel("Gap: $gap dp")
                JSlider(gap, { gap = it }, min = 0, max = 24, modifier = Modifier.width(220.dp))
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .background(LocalSwingLookAndFeel.current.colors.fieldBackground)
                    .border(1.dp, LocalSwingLookAndFeel.current.colors.border)
                    .padding(6.dp),
            ) {
                LayoutBlock("NORTH", Modifier.fillMaxWidth().height(42.dp))
                Spacer(Modifier.height(gap.dp))
                Row(Modifier.fillMaxWidth().weight(1f)) {
                    LayoutBlock("WEST", Modifier.width(120.dp).fillMaxHeight())
                    Spacer(Modifier.width(gap.dp))
                    LayoutBlock("CENTER", Modifier.weight(1f).fillMaxHeight())
                    Spacer(Modifier.width(gap.dp))
                    LayoutBlock("EAST", Modifier.width(120.dp).fillMaxHeight())
                }
                Spacer(Modifier.height(gap.dp))
                LayoutBlock("SOUTH", Modifier.fillMaxWidth().height(42.dp))
            }
            HintText("BorderLayout has five regions. Resize the gallery and adjust the gap to see the center absorb the remaining space.")
            JButton("Report layout", onClick = { status.show("BorderLayoutDemo: North/South span the width; Center stretches.") })
        }
    }
}

@Composable
fun BoxLayoutDemo() {
    val look = LocalSwingLookAndFeel.current
    val items = remember { mutableStateListOf("Alpha", "Beta", "Gamma", "Delta") }
    var vertical by remember { mutableStateOf(false) }
    var alignment by remember { mutableIntStateOf(0) }
    var glue by remember { mutableStateOf(false) }
    val crossAlignment = when (alignment) {
        0 -> Alignment.CenterHorizontally
        1 -> Alignment.Start
        else -> Alignment.End
    }
    val rowAlignment = when (alignment) {
        0 -> Alignment.CenterVertically
        1 -> Alignment.Top
        else -> Alignment.Bottom
    }
    ScrollableExample {
        DemoSection("BoxLayout") {
            DemoRow {
                JCheckBox("Vertical", checked = vertical, onCheckedChange = { vertical = it })
                JCheckBox("Insert glue", checked = glue, onCheckedChange = { glue = it })
                JLabel("Alignment:")
                JComboBox(listOf("Center", "Leading", "Trailing"), alignment, { alignment = it }, modifier = Modifier.width(130.dp))
                JButton("Add", onClick = { items.add("Item ${items.size + 1}") })
                JButton("Remove", onClick = { if (items.isNotEmpty()) items.removeAt(items.lastIndex) }, enabled = items.isNotEmpty())
            }
            JPanel(
                Modifier.fillMaxWidth().height(210.dp),
                background = look.colors.fieldBackground,
                border = SwingBorder.Line(look.colors.border),
            ) {
                if (vertical) {
                    Column(
                        Modifier.fillMaxSize().padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = crossAlignment,
                    ) {
                        items.forEachIndexed { index, item ->
                            LayoutBlock(item, Modifier.width(150.dp).height(32.dp))
                            if (glue && index == items.size / 2) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                    Row(
                        Modifier.fillMaxSize().padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = rowAlignment,
                    ) {
                        items.forEachIndexed { index, item ->
                            LayoutBlock(item, Modifier.width(100.dp).height(44.dp))
                            if (glue && index == items.size / 2) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
            HintText("BoxLayout supports horizontal or vertical axes, cross-axis alignment, and glue that consumes the remaining space.")
        }
    }
}

@Composable
fun CardLayoutDemo() {
    val look = LocalSwingLookAndFeel.current
    var card by remember { mutableIntStateOf(0) }
    val cards = listOf(
        "First card" to "CardLayout shows exactly one card at a time.",
        "Second card" to "The container keeps the same outer size while its child changes.",
        "Third card" to "Next/Previous wrap or clamp depending on the chosen controls.",
    )
    ScrollableExample {
        DemoSection("CardLayout") {
            DemoRow {
                JButton("First", onClick = { card = 0 }, enabled = card != 0)
                JButton("Previous", onClick = { card = (card - 1).mod(cards.size) })
                JButton("Next", onClick = { card = (card + 1).mod(cards.size) })
                JButton("Last", onClick = { card = cards.lastIndex }, enabled = card != cards.lastIndex)
                JComboBox(cards.indices.map { "Card ${it + 1}" }, card, { card = it }, modifier = Modifier.width(120.dp))
            }
            JPanel(
                Modifier.fillMaxWidth().height(190.dp),
                background = look.colors.fieldBackground,
                border = SwingBorder.Line(look.colors.border),
            ) {
                Column(
                    Modifier.fillMaxSize().padding(18.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    JLabel(cards[card].first, fontSize = 18.sp)
                    JLabel(cards[card].second, maxLines = 2)
                }
            }
            HintText("All cards occupy the same region; only the selected card is composed and painted.")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowLayoutDemo() {
    val look = LocalSwingLookAndFeel.current
    var alignment by remember { mutableIntStateOf(0) }
    var gap by remember { mutableIntStateOf(8) }
    val horizontal = when (alignment) {
        0 -> Alignment.Start
        1 -> Alignment.CenterHorizontally
        else -> Alignment.End
    }
    ScrollableExample {
        DemoSection("FlowLayout") {
            DemoRow {
                JLabel("Alignment:")
                JComboBox(listOf("Left", "Center", "Right"), alignment, { alignment = it }, modifier = Modifier.width(130.dp))
                JLabel("Gap: $gap dp")
                JSlider(gap, { gap = it }, min = 0, max = 20, modifier = Modifier.width(180.dp))
            }
            JPanel(
                Modifier.fillMaxWidth().height(240.dp),
                background = look.colors.fieldBackground,
                border = SwingBorder.Line(look.colors.border),
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(gap.dp, horizontal),
                    verticalArrangement = Arrangement.spacedBy(gap.dp),
                ) {
                    repeat(14) { index ->
                        JButton("Flow ${index + 1}", onClick = {}, minWidth = 80.dp)
                    }
                }
            }
            HintText("FlowLayout wraps components into new rows as the available width shrinks. Try resizing the gallery window.")
        }
    }
}

@Composable
fun GridLayoutDemo() {
    val look = LocalSwingLookAndFeel.current
    var rows by remember { mutableIntStateOf(3) }
    var columns by remember { mutableIntStateOf(4) }
    val rowChoices = (1..6).toList()
    val columnChoices = (1..6).toList()
    ScrollableExample {
        DemoSection("GridLayout") {
            DemoRow {
                JLabel("Rows:")
                JComboBox(rowChoices.map(Int::toString), rows - 1, { rows = rowChoices[it] }, modifier = Modifier.width(90.dp))
                JLabel("Columns:")
                JComboBox(columnChoices.map(Int::toString), columns - 1, { columns = columnChoices[it] }, modifier = Modifier.width(90.dp))
                JLabel("${rows * columns} equal cells")
            }
            JPanel(
                Modifier.fillMaxWidth().height(280.dp),
                background = look.colors.fieldBackground,
                border = SwingBorder.Line(look.colors.border),
            ) {
                Column(Modifier.fillMaxSize().padding(6.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(rows) { row ->
                        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            repeat(columns) { column ->
                                LayoutBlock(
                                    "${row + 1},${column + 1}",
                                    Modifier.weight(1f).fillMaxHeight(),
                                    background = if ((row + column) % 2 == 0) look.colors.controlBackground else look.colors.alternateRowBackground,
                                )
                            }
                        }
                    }
                }
            }
            HintText("GridLayout divides the container into equal cells; every component receives the same width and height.")
        }
    }
}

private data class GridBagCell(
    val column: Int,
    val row: Int,
    val columnSpan: Int = 1,
    val rowSpan: Int = 1,
)

@Composable
private fun GridBagDemoLayout(
    cells: List<GridBagCell>,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val columns = cells.maxOf { it.column + it.columnSpan }.coerceAtLeast(1)
        val rows = cells.maxOf { it.row + it.rowSpan }.coerceAtLeast(1)
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else 600
        val height = if (constraints.hasBoundedHeight) constraints.maxHeight else 300
        val columnWidth = width / columns
        val rowHeight = height / rows
        val placeables = measurables.mapIndexed { index, measurable ->
            val cell = cells[index]
            measurable.measure(
                Constraints.fixed(
                    width = (columnWidth * cell.columnSpan - 8).coerceAtLeast(1),
                    height = (rowHeight * cell.rowSpan - 8).coerceAtLeast(1),
                ),
            )
        }
        layout(width, height) {
            placeables.forEachIndexed { index, placeable ->
                val cell = cells[index]
                placeable.place(
                    x = cell.column * columnWidth + 4,
                    y = cell.row * rowHeight + 4,
                )
            }
        }
    }
}

@Composable
fun GridBagLayoutDemo() {
    val look = LocalSwingLookAndFeel.current
    var name by remember { mutableStateOf("Ada Lovelace") }
    var email by remember { mutableStateOf("ada@example.com") }
    var notes by remember { mutableStateOf("GridBag places labels, fields and a multi-row notes area.") }
    val cells = remember {
        listOf(
            GridBagCell(0, 0),
            GridBagCell(1, 0, columnSpan = 2),
            GridBagCell(0, 1),
            GridBagCell(1, 1, columnSpan = 2),
            GridBagCell(0, 2),
            GridBagCell(1, 2, columnSpan = 2, rowSpan = 2),
        )
    }
    ScrollableExample {
        DemoSection("GridBagLayout") {
            JPanel(
                Modifier.fillMaxWidth().height(270.dp),
                background = look.colors.fieldBackground,
                border = SwingBorder.Line(look.colors.border),
            ) {
                GridBagDemoLayout(cells, Modifier.fillMaxSize().padding(4.dp)) {
                    JLabel("Name:")
                    JTextField(name, { name = it })
                    JLabel("Email:")
                    JTextField(email, { email = it })
                    JLabel("Notes:")
                    JTextArea(notes, { notes = it }, rows = 4)
                }
            }
            DemoRow {
                JButton("Reset", onClick = {
                    name = "Ada Lovelace"
                    email = "ada@example.com"
                    notes = "GridBag places labels, fields and a multi-row notes area."
                })
                JLabel("Name: $name · Email: $email")
            }
            HintText("GridBagLayout uses grid coordinates plus constraints; this demo uses a three-column grid and a two-row notes cell. Real GridBag weights, spans and insets map directly onto the same model.")
        }
    }
}

@Composable
fun GroupLayoutDemo() {
    var find by remember { mutableStateOf("Swing") }
    var replace by remember { mutableStateOf("Compose") }
    var result by remember { mutableStateOf("Sequential groups: label + field. Parallel group: action buttons.") }
    ScrollableExample {
        DemoSection("GroupLayout") {
            Column(
                Modifier.fillMaxWidth().padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    JLabel("Find:", modifier = Modifier.width(90.dp))
                    JTextField(find, { find = it }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    JLabel("Replace:", modifier = Modifier.width(90.dp))
                    JTextField(replace, { replace = it }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Spacer(Modifier.width(90.dp))
                    JButton("Find Next", onClick = { result = "Find: $find" }, minWidth = 110.dp)
                    JButton("Replace", onClick = { result = "Replace: $find $replace" }, minWidth = 110.dp)
                    JButton("Replace All", onClick = { result = "Replace all: $find → $replace" }, minWidth = 110.dp)
                }
            }
            HintText("GroupLayout composes sequential groups (label then field) and parallel groups (equally sized buttons). Compose rows, columns, weights and spacers express the same structure.")
            JLabel(result, fontWeight = null)
        }
    }
}

@Composable
private fun SpringDemoLayout(
    margin: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else 600
        val height = if (constraints.hasBoundedHeight) constraints.maxHeight else 280
        val marginPx = margin.dp.roundToPx()
        val placeables = measurables.map { it.measure(Constraints()) }
        layout(width, height) {
            val northWest = placeables[0]
            val northEast = placeables[1]
            val center = placeables[2]
            val south = placeables[3]
            northWest.place(marginPx, marginPx)
            northEast.place(
                (width - northEast.width - marginPx).coerceAtLeast(0),
                marginPx,
            )
            center.place(
                ((width - center.width) / 2).coerceAtLeast(0),
                ((height - center.height) / 2).coerceAtLeast(0),
            )
            south.place(
                ((width - south.width) / 2).coerceAtLeast(0),
                (height - south.height - marginPx).coerceAtLeast(0),
            )
        }
    }
}

@Composable
fun SpringLayoutDemo() {
    val look = LocalSwingLookAndFeel.current
    var margin by remember { mutableIntStateOf(18) }
    ScrollableExample {
        DemoSection("SpringLayout") {
            DemoRow {
                JLabel("Margin: $margin dp")
                JSlider(margin, { margin = it }, min = 0, max = 80, modifier = Modifier.width(240.dp))
            }
            JPanel(
                Modifier.fillMaxWidth().height(300.dp),
                background = look.colors.fieldBackground,
                border = SwingBorder.Line(look.colors.border),
            ) {
                SpringDemoLayout(margin, Modifier.fillMaxSize()) {
                    LayoutBlock("North West", Modifier.size(140.dp, 64.dp), look.colors.selectionBackground.copy(alpha = 0.35f))
                    LayoutBlock("North East", Modifier.size(140.dp, 64.dp), look.colors.selectionBackground.copy(alpha = 0.45f))
                    LayoutBlock("Center", Modifier.size(180.dp, 80.dp), look.colors.selectionBackground.copy(alpha = 0.25f))
                    LayoutBlock("South", Modifier.size(160.dp, 56.dp), look.colors.selectionBackground.copy(alpha = 0.55f))
                }
            }
            HintText("SpringLayout positions components relative to container and component edges. Drag the margin and resize the window to see the springs resolve.")
        }
    }
}

@Composable
fun OverlayLayoutDemo() {
    val look = LocalSwingLookAndFeel.current
    var alignment by remember { mutableIntStateOf(1) }
    var blueOnTop by remember { mutableStateOf(true) }
    val alignments = listOf(Alignment.TopStart, Alignment.Center, Alignment.BottomEnd)
    val alignmentName = listOf("Top left", "Center", "Bottom right")
    ScrollableExample {
        DemoSection("OverlayLayout") {
            DemoRow {
                JLabel("Alignment:")
                JComboBox(alignmentName, alignment, { alignment = it }, modifier = Modifier.width(140.dp))
                JCheckBox("Raise blue layer", checked = blueOnTop, onCheckedChange = { blueOnTop = it })
            }
            JPanel(
                Modifier.fillMaxWidth().height(280.dp),
                background = look.colors.fieldBackground,
                border = SwingBorder.Line(look.colors.border),
            ) {
                Box(Modifier.fillMaxSize().padding(12.dp), contentAlignment = alignments[alignment]) {
                    LayoutBlock(
                        "Red 220×150",
                        Modifier.size(220.dp, 150.dp).zIndex(if (blueOnTop) 1f else 2f),
                        look.colors.error.copy(alpha = 0.35f),
                    )
                    LayoutBlock(
                        "Green 170×120",
                        Modifier.size(170.dp, 120.dp).zIndex(if (blueOnTop) 2f else 1f),
                        look.colors.success.copy(alpha = 0.30f),
                    )
                    LayoutBlock(
                        "Blue 120×90",
                        Modifier.size(120.dp, 90.dp).zIndex(if (blueOnTop) 3f else 0.5f),
                        look.colors.info.copy(alpha = 0.35f),
                    )
                }
            }
            HintText("OverlayLayout stacks components on top of one another and aligns each overlay against the container.")
        }
    }
}
