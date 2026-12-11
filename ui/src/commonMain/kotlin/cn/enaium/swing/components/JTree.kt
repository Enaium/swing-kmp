package cn.enaium.swing.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingGlyph
import cn.enaium.swing.internal.SwingGlyphKind
import cn.enaium.swing.internal.SwingText
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.internal.SwingVirtualColumn
import cn.enaium.swing.internal.swingDataClick
import cn.enaium.swing.internal.swingSelectionBackground
import cn.enaium.swing.internal.swingRowTextColor
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A node in a [JTree]. Selection and expansion use node instances. Reuse nodes across
 * recompositions and immutable tree updates. [copy] creates a distinct node.
 */
data class JTreeNode(
    val label: String,
    val children: List<JTreeNode> = emptyList(),
    val icon: Painter? = null,
    val imageVector: ImageVector? = null,
    val iconTint: Color? = null,
) {
    override fun equals(other: Any?): Boolean = this === other

    override fun hashCode(): Int = super.hashCode()
}

private data class FlatTreeNode(
    val node: JTreeNode,
    val depth: Int,
    val ancestorContinues: List<Boolean>,
    val isLast: Boolean,
)

private fun flattenTree(
    node: JTreeNode,
    depth: Int,
    expanded: Set<JTreeNode>,
    parents: MutableMap<JTreeNode, JTreeNode?>,
    parent: JTreeNode?,
    out: MutableList<FlatTreeNode>,
    ancestorContinues: List<Boolean> = emptyList(),
    isLast: Boolean = true,
) {
    parents[node] = parent
    out += FlatTreeNode(node, depth, ancestorContinues, isLast)
    if (node in expanded) {
        node.children.forEachIndexed { index, child ->
            flattenTree(
                node = child,
                depth = depth + 1,
                expanded = expanded,
                parents = parents,
                parent = node,
                out = out,
                ancestorContinues = ancestorContinues + (index < node.children.lastIndex),
                isLast = index == node.children.lastIndex,
            )
        }
    }
}

/**
 * A Swing tree.
 *
 * Expansion is either controlled through [expandedNodes]/[onExpandedChange] or
 * remembered locally, with the root expanded by default. Clicking the
 * disclosure chevron toggles a branch without selecting the row.
 * Supply [selectedNodes] and [onSelectedNodesChange] for Ctrl/Shift multiple selection.
 * Otherwise [selected] and [onSelectionChange] control single selection.
 *
 * Inside a [JScrollPane] only the visible rows are composed.
 */
@Composable
fun JTree(
    root: JTreeNode,
    modifier: Modifier = Modifier,
    selected: JTreeNode? = null,
    onSelectionChange: (JTreeNode) -> Unit = {},
    expandedNodes: Set<JTreeNode>? = null,
    onExpandedChange: ((Set<JTreeNode>) -> Unit)? = null,
    showRootHandles: Boolean = true,
    alternatingRows: Boolean = false,
    toolTipText: String? = null,
    selectionCornerRadius: Dp = 0.dp,
    selectionHorizontalInset: Dp = 0.dp,
    wideSelection: Boolean = true,
    selectedNodes: Set<JTreeNode>? = null,
    onSelectedNodesChange: (Set<JTreeNode>) -> Unit = {},
    enabled: Boolean = true,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val metrics = look.metrics
    val focusRequester = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    var anchor by remember(root) { mutableStateOf<JTreeNode?>(null) }
    var lead by remember(root) { mutableStateOf<JTreeNode?>(null) }
    var localExpanded by remember(root) {
        mutableStateOf(if (root.children.isNotEmpty()) setOf(root) else emptySet())
    }
    val expanded = expandedNodes ?: localExpanded

    fun setExpanded(node: JTreeNode, expand: Boolean) {
        if (node.children.isEmpty()) return
        val base = expandedNodes ?: localExpanded
        val next = if (expand) base + node else base - node
        if (expandedNodes == null) localExpanded = next
        onExpandedChange?.invoke(next)
    }

    fun toggleExpanded(node: JTreeNode) {
        setExpanded(node, node !in expanded)
    }

    val (flat, parents) = remember(root, expanded) {
        val rows = mutableListOf<FlatTreeNode>()
        val parentMap = mutableMapOf<JTreeNode, JTreeNode?>()
        flattenTree(root, 0, expanded, parentMap, null, rows)
        rows to parentMap
    }

    fun isSelected(node: JTreeNode): Boolean = selectedNodes?.contains(node) ?: (node == selected)

    fun select(node: JTreeNode?, ctrl: Boolean = false, shift: Boolean = false) {
        if (node == null) return
        if (selectedNodes == null) {
            if (node != selected) onSelectionChange(node)
            return
        }
        val next = when {
            shift -> {
                val to = flat.indexOfFirst { it.node == node }
                val anchorIndex = flat.indexOfFirst { it.node == anchor }
                val from = if (anchorIndex >= 0) anchorIndex else to.also { anchor = node }
                buildSet {
                    if (ctrl) addAll(selectedNodes)
                    for (row in minOf(from, to)..maxOf(from, to)) add(flat[row].node)
                }
            }
            ctrl -> if (node in selectedNodes) selectedNodes - node else selectedNodes + node
            else -> setOf(node)
        }
        if (!shift) anchor = node
        lead = node
        if (next != selectedNodes) onSelectedNodesChange(next)
    }

    SwingTooltipArea(text = toolTipText, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.fieldBackground)
                .focusRequester(focusRequester)
                .onFocusChanged { focused = it.hasFocus }
                .onKeyEvent { event ->
                    if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                    val current = if (selectedNodes == null) selected else lead?.takeIf { it in parents }
                        ?: flat.firstOrNull { isSelected(it.node) }?.node
                    val currentIndex = flat.indexOfFirst { it.node == current }
                    when (event.key) {
                        Key.DirectionDown, Key.NumPadDirectionDown -> {
                            if (flat.isEmpty()) {
                                false
                            } else {
                                val next = if (currentIndex < 0) 0 else (currentIndex + 1).coerceAtMost(flat.lastIndex)
                                select(flat[next].node, shift = event.isShiftPressed)
                                true
                            }
                        }

                        Key.DirectionUp, Key.NumPadDirectionUp -> {
                            if (flat.isEmpty()) {
                                false
                            } else {
                                val previous = when {
                                    currentIndex < 0 -> flat.lastIndex
                                    currentIndex == 0 -> 0
                                    else -> currentIndex - 1
                                }
                                select(flat[previous].node, shift = event.isShiftPressed)
                                true
                            }
                        }

                        Key.DirectionLeft, Key.NumPadDirectionLeft -> {
                            val node = current ?: return@onKeyEvent false
                            if (node.children.isNotEmpty() && node in expanded) {
                                setExpanded(node, false)
                            } else {
                                select(parents[node])
                            }
                            true
                        }

                        Key.DirectionRight, Key.NumPadDirectionRight -> {
                            val node = current ?: return@onKeyEvent false
                            if (node.children.isNotEmpty() && node !in expanded) {
                                setExpanded(node, true)
                            } else if (node.children.isNotEmpty()) {
                                select(node.children.first())
                            }
                            true
                        }

                        Key.MoveHome, Key.NumPadMoveHome -> {
                            if (flat.isEmpty()) {
                                false
                            } else {
                                select(flat.first().node, shift = event.isShiftPressed)
                                true
                            }
                        }

                        Key.MoveEnd, Key.NumPadMoveEnd -> {
                            if (flat.isEmpty()) {
                                false
                            } else {
                                select(flat.last().node, shift = event.isShiftPressed)
                                true
                            }
                        }

                        Key.Spacebar -> {
                            if (selectedNodes == null || current == null) return@onKeyEvent false
                            select(current, ctrl = true)
                            true
                        }

                        else -> false
                    }
                }
                .focusable(enabled = enabled),
        ) {
            SwingVirtualColumn(
                itemCount = flat.size,
                rowHeight = metrics.treeRowHeight,
            ) { index ->
                val flatNode = flat[index]
                val node = flatNode.node
                TreeRow(
                    node = node,
                    depth = flatNode.depth,
                    isRoot = flatNode.depth == 0,
                    selected = isSelected(node),
                    focused = focused,
                    enabled = enabled,
                    wideSelection = wideSelection,
                    selectionCornerRadius = selectionCornerRadius,
                    selectionHorizontalInset = selectionHorizontalInset,
                    top = index == 0 || !isSelected(flat[index - 1].node),
                    bottom = index == flat.lastIndex || !isSelected(flat[index + 1].node),
                    alternate = alternatingRows && index % 2 == 1,
                    expanded = node in expanded,
                    showHandle = node.children.isNotEmpty() &&
                        !(flatNode.depth == 0 && !showRootHandles),
                    showRootHandles = showRootHandles,
                    onSelect = { ctrl, shift ->
                        focusRequester.requestFocus()
                        select(node, ctrl, shift)
                    },
                    onToggle = {
                        focusRequester.requestFocus()
                        toggleExpanded(node)
                    },
                    ancestorContinues = flatNode.ancestorContinues,
                    isLast = flatNode.isLast,
                )
            }
        }
    }
}

@Composable
private fun TreeRow(
    node: JTreeNode,
    depth: Int,
    isRoot: Boolean,
    selected: Boolean,
    focused: Boolean,
    enabled: Boolean,
    wideSelection: Boolean,
    selectionCornerRadius: Dp,
    selectionHorizontalInset: Dp,
    top: Boolean,
    bottom: Boolean,
    alternate: Boolean,
    expanded: Boolean,
    showHandle: Boolean,
    showRootHandles: Boolean,
    onSelect: (ctrl: Boolean, shift: Boolean) -> Unit,
    onToggle: () -> Unit,
    ancestorContinues: List<Boolean>,
    isLast: Boolean,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val metrics = look.metrics
    val interactionSource = remember(node) { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val selection = if (selected) Modifier.swingSelectionBackground(
        color = colors.swingSelectionBackground(focused),
        cornerRadius = selectionCornerRadius,
        horizontalInset = selectionHorizontalInset,
        top = top,
        bottom = bottom,
    ) else Modifier
    val contentColor = colors.swingRowTextColor(selected, enabled, focused)
    val iconColor = if (selected && wideSelection) contentColor else colors.icon
    val startPadding = 4.dp + (depth * 16).dp
    val handleIndent = if (isRoot && !showRootHandles) 0.dp else 16.dp

    var rowModifier = Modifier
        .fillMaxWidth()
        .height(metrics.treeRowHeight)
        .hoverable(interactionSource, enabled)
    rowModifier = when {
        selected && wideSelection -> rowModifier.then(selection)
        hovered && enabled && !selected -> rowModifier.background(colors.menuHoverBackground.copy(alpha = 0.35f))
        alternate -> rowModifier.background(colors.alternateRowBackground)
        else -> rowModifier
    }
    if (!look.flat && depth > 0) {
        rowModifier = rowModifier.drawBehind {
            val stroke = 1.dp.toPx()
            val lineColor = colors.treeLine
            val centerY = size.height / 2f
            fun indentCenter(level: Int) = 4.dp.toPx() + level * 16.dp.toPx() + 8.dp.toPx()
            for (level in 0 until depth) {
                val x = indentCenter(level)
                drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), stroke)
            }
            val x = indentCenter(depth)
            drawLine(
                lineColor,
                Offset(x, 0f),
                Offset(x, if (isLast) centerY else size.height),
                stroke,
            )
            drawLine(
                lineColor,
                Offset(x, centerY),
                Offset(4.dp.toPx() + depth * 16.dp.toPx() + 16.dp.toPx(), centerY),
                stroke,
            )
        }
    }
    rowModifier = rowModifier
        .swingDataClick(enabled = enabled && wideSelection, onClick = onSelect)
        .padding(start = startPadding, end = 6.dp)
    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (handleIndent > 0.dp) {
            Box(
                modifier = Modifier
                    .width(handleIndent)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                if (showHandle) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(16.dp)
                            .clickable(
                                enabled = enabled,
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = onToggle,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        SwingGlyph(
                            kind = if (expanded) SwingGlyphKind.ChevronDown else SwingGlyphKind.ChevronRight,
                            color = iconColor,
                            size = 12.dp,
                            strokeWidth = 1.3.dp,
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier.swingDataClick(enabled = enabled && !wideSelection, onClick = onSelect),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when {
                node.icon != null -> Image(
                    painter = node.icon,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
                node.imageVector != null -> Icon(
                    imageVector = node.imageVector,
                    modifier = Modifier.size(14.dp),
                    tint = node.iconTint ?: iconColor,
                )
                else -> SwingGlyph(
                    kind = when {
                        node.children.isNotEmpty() && expanded -> SwingGlyphKind.FolderOpen
                        node.children.isNotEmpty() -> SwingGlyphKind.Folder
                        else -> SwingGlyphKind.File
                    },
                    color = iconColor,
                    size = 14.dp,
                )
            }
            Spacer(Modifier.width(4.dp))
            Box(
                modifier = if (wideSelection) Modifier else Modifier.fillMaxHeight().then(selection).padding(horizontal = 2.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                SwingText(
                    text = node.label,
                    color = contentColor,
                    fontSize = metrics.fontSize,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false,
                )
            }
        }
    }
}
