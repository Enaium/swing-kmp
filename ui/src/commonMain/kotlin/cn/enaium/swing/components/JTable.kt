package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingText
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.internal.fillSwingViewportWidth
import cn.enaium.swing.internal.isPrintableCharacter
import cn.enaium.swing.internal.swingDataClick
import cn.enaium.swing.internal.SwingVirtualColumn
import cn.enaium.swing.internal.swingSelectionBackground
import cn.enaium.swing.internal.swingRowTextColor
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/** A column definition for [JTable]. */
data class JTableColumn(
    val title: String,
    val width: Dp? = null,
    val horizontalAlignment: Alignment.Horizontal = Alignment.Start,
)

private data class TableEditState(val row: Int, val column: Int)

/**
 * A Swing table with selection and optional cell editing.
 *
 * When both selection axes are enabled, their intersection is selected.
 * [intercellSpacing] reserves space within each cell's assigned width and row height.
 *
 * Inside a [JScrollPane] only the visible body rows are composed, keeping
 * large models responsive. Columns with an explicit [JTableColumn.width] use
 * it, all remaining columns share the leftover width equally.
 */
@Composable
fun JTable(
    columns: List<JTableColumn>,
    rows: List<List<String>>,
    modifier: Modifier = Modifier,
    selectedRow: Int? = null,
    onSelectedRowChange: (Int?) -> Unit = {},
    showHorizontalLines: Boolean = LocalSwingLookAndFeel.current.style.tableShowHorizontalLines,
    showVerticalLines: Boolean = LocalSwingLookAndFeel.current.style.tableShowVerticalLines,
    alternatingRows: Boolean = false,
    showHeader: Boolean = true,
    editableCells: Boolean = false,
    onCellEdit: (row: Int, column: Int, value: String) -> Unit = { _, _, _ -> },
    toolTipText: String? = null,
    gridColor: Color = LocalSwingLookAndFeel.current.colors.tableGrid,
    intercellSpacing: DpSize = DpSize.Zero,
    selectionCornerRadius: Dp = 0.dp,
    selectionHorizontalInset: Dp = 0.dp,
    rowSelectionAllowed: Boolean = true,
    columnSelectionAllowed: Boolean = false,
    selectedColumn: Int? = null,
    onSelectedColumnChange: (Int?) -> Unit = {},
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val metrics = look.metrics
    val focusRequester = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    var leadColumn by remember { mutableStateOf(0) }
    val currentColumn = selectedColumn ?: leadColumn
    var editing by remember { mutableStateOf<TableEditState?>(null) }
    var draft by remember { mutableStateOf("") }

    fun cellText(row: Int, column: Int): String =
        rows.getOrNull(row)?.getOrNull(column).orEmpty()

    fun commitCurrent() {
        val current = editing ?: return
        editing = null
        if (current.row in rows.indices && current.column in columns.indices) {
            onCellEdit(current.row, current.column, draft)
        }
    }

    fun selectColumn(column: Int) {
        leadColumn = column
        if (selectedColumn != column) onSelectedColumnChange(column)
    }

    fun beginEdit(row: Int, column: Int, initial: String? = null) {
        if (!editableCells) return
        if (row !in rows.indices || column !in columns.indices) return
        commitCurrent()
        leadColumn = column
        draft = initial ?: cellText(row, column)
        editing = TableEditState(row, column)
    }

    fun commitAndMoveDown() {
        val current = editing ?: return
        val value = draft
        editing = null
        if (current.row in rows.indices && current.column in columns.indices) {
            onCellEdit(current.row, current.column, value)
        }
        val nextRow = current.row + 1
        if (nextRow in rows.indices) {
            onSelectedRowChange(nextRow)
            beginEdit(nextRow, current.column)
        } else {
            focusRequester.requestFocus()
        }
    }

    fun selectCell(row: Int, column: Int) {
        if (row !in rows.indices) return
        selectColumn(column)
        if (selectedRow != row) onSelectedRowChange(row)
        focusRequester.requestFocus()
    }

    fun selectRowFromKeyboard(row: Int) {
        if (columnSelectionAllowed && columns.isNotEmpty() &&
            (selectedColumn == null || selectedColumn !in columns.indices)
        ) {
            selectColumn(0)
        }
        if (selectedRow != row) onSelectedRowChange(row)
    }

    fun moveSelection(delta: Int) {
        if (rows.isEmpty()) return
        val current = selectedRow ?: if (delta > 0) -1 else 1
        val next = (current + delta).coerceIn(rows.indices)
        selectRowFromKeyboard(next)
    }

    val fixedColumnWidth = columns.fold(0.dp) { width, column -> width + (column.width ?: 0.dp) }
    val rootModifier = Modifier
        .fillSwingViewportWidth(fixedColumnWidth)
        .background(colors.fieldBackground)
        .focusRequester(focusRequester)
        .onFocusChanged { focused = it.hasFocus }
        .onKeyEvent { event ->
            if (event.type != KeyEventType.KeyDown || editing != null) return@onKeyEvent false
            when (event.key) {
                Key.DirectionDown, Key.NumPadDirectionDown -> {
                    if (rows.isEmpty()) {
                        false
                    } else {
                        moveSelection(1)
                        true
                    }
                }

                Key.DirectionUp, Key.NumPadDirectionUp -> {
                    if (rows.isEmpty()) {
                        false
                    } else {
                        moveSelection(-1)
                        true
                    }
                }

                Key.DirectionLeft, Key.NumPadDirectionLeft, Key.DirectionRight, Key.NumPadDirectionRight -> {
                    if (!columnSelectionAllowed || columns.isEmpty() || rows.isEmpty()) return@onKeyEvent false
                    val right = event.key == Key.DirectionRight || event.key == Key.NumPadDirectionRight
                    val delta = if (right) 1 else -1
                    val next = if (selectedColumn == null) 0 else selectedColumn + delta
                    selectColumn(next.coerceIn(columns.indices))
                    if (selectedRow == null) onSelectedRowChange(0)
                    true
                }

                Key.MoveHome, Key.NumPadMoveHome -> {
                    if (rows.isEmpty()) {
                        false
                    } else {
                        selectRowFromKeyboard(0)
                        true
                    }
                }

                Key.MoveEnd, Key.NumPadMoveEnd -> {
                    if (rows.isEmpty()) {
                        false
                    } else {
                        selectRowFromKeyboard(rows.lastIndex)
                        true
                    }
                }

                Key.Enter, Key.NumPadEnter -> {
                    val row = selectedRow
                    if (editableCells && row != null && columns.isNotEmpty()) {
                        beginEdit(row, currentColumn.coerceIn(columns.indices))
                        true
                    } else {
                        false
                    }
                }

                else -> {
                    val row = selectedRow
                    if (editableCells && row != null && columns.isNotEmpty() &&
                        event.isPrintableCharacter()
                    ) {
                        val typed = Char(event.utf16CodePoint).toString()
                        beginEdit(row, currentColumn.coerceIn(columns.indices), typed)
                        true
                    } else {
                        false
                    }
                }
            }
        }
        .focusable()

    SwingTooltipArea(text = toolTipText, modifier = modifier) {
        Column(modifier = rootModifier) {
            if (showHeader && columns.isNotEmpty()) {
                val headerStroke = 1.dp
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(metrics.tableHeaderHeight)
                        .background(colors.tableHeaderBackground)
                        .drawBehind {
                            val stroke = headerStroke.toPx()
                            drawLine(
                                color = colors.tableHeaderBorder,
                                start = Offset(0f, size.height - stroke / 2f),
                                end = Offset(size.width, size.height - stroke / 2f),
                                strokeWidth = stroke,
                            )
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    columns.forEachIndexed { index, column ->
                        val widthModifier = if (column.width != null) {
                            Modifier.width(column.width)
                        } else {
                            Modifier.weight(1f)
                        }
                        Box(
                            modifier = widthModifier
                                .fillMaxHeight()
                                .drawBehind {
                                    // Gridless tables still separate their column headers.
                                    if (index < columns.lastIndex && (showVerticalLines || !look.style.tableShowVerticalLines)) {
                                        val stroke = 1.dp.toPx()
                                        drawLine(
                                            color = colors.tableHeaderBorder,
                                            start = Offset(size.width - stroke / 2f, 0f),
                                            end = Offset(size.width - stroke / 2f, size.height),
                                            strokeWidth = stroke,
                                        )
                                        if (!look.flat) {
                                            drawLine(
                                                colors.controlHighlight,
                                                Offset(size.width - stroke * 1.5f, 0f),
                                                Offset(size.width - stroke * 1.5f, size.height),
                                                stroke,
                                            )
                                        }
                                    }
                                    if (!look.flat) {
                                        val stroke = 1.dp.toPx()
                                        drawLine(
                                            colors.controlHighlight,
                                            Offset(0f, stroke / 2f),
                                            Offset(size.width, stroke / 2f),
                                            stroke,
                                        )
                                        drawLine(
                                            colors.controlHighlight,
                                            Offset(stroke / 2f, 0f),
                                            Offset(stroke / 2f, size.height),
                                            stroke,
                                        )
                                        drawLine(
                                            colors.controlDarkShadow,
                                            Offset(0f, size.height - stroke / 2f),
                                            Offset(size.width, size.height - stroke / 2f),
                                            stroke,
                                        )
                                    }
                                }
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            SwingText(
                                text = column.title,
                                modifier = Modifier.fillMaxWidth(),
                                color = colors.tableHeaderForeground,
                                fontSize = metrics.fontSize,
                                fontWeight = if (look.flat) FontWeight.SemiBold else look.metrics.inputFontWeight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                softWrap = false,
                            )
                        }
                    }
                }
            }

            if (rows.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(metrics.tableRowHeight)
                        .swingDataClick(onClick = { _, _ ->
                            onSelectedRowChange(null)
                            focusRequester.requestFocus()
                        }),
                )
            }

            SwingVirtualColumn(
                itemCount = rows.size,
                rowHeight = metrics.tableRowHeight,
            ) { rowIndex ->
                val row = rows[rowIndex]
                val selectedRowMatches = rowIndex == selectedRow
                val rowInteraction = remember(rowIndex) { MutableInteractionSource() }
                val rowHovered by rowInteraction.collectIsHoveredAsState()
                val rowModifier = Modifier
                    .fillMaxWidth()
                    .height(metrics.tableRowHeight)
                    .hoverable(rowInteraction)
                Row(
                    modifier = rowModifier,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    columns.forEachIndexed { columnIndex, column ->
                        val widthModifier = if (column.width != null) {
                            Modifier.width(column.width)
                        } else {
                            Modifier.weight(1f)
                        }
                        val cellSelected = (rowSelectionAllowed || columnSelectionAllowed) &&
                            (!rowSelectionAllowed || selectedRowMatches) &&
                            (!columnSelectionAllowed || selectedColumn == columnIndex)
                        val cellBackground = when {
                            cellSelected -> Modifier.swingSelectionBackground(
                                color = colors.swingSelectionBackground(focused),
                                cornerRadius = selectionCornerRadius,
                                horizontalInset = selectionHorizontalInset,
                                top = rowSelectionAllowed || rowIndex == 0,
                                bottom = rowSelectionAllowed || rowIndex == rows.lastIndex,
                                start = columnSelectionAllowed || columnIndex == 0,
                                end = columnSelectionAllowed || columnIndex == columns.lastIndex,
                            )
                            rowHovered -> Modifier.background(colors.menuHoverBackground.copy(alpha = 0.35f))
                            alternatingRows && rowIndex % 2 == 1 -> Modifier.background(colors.alternateRowBackground)
                            else -> Modifier
                        }
                        val isEditing = editing?.row == rowIndex && editing?.column == columnIndex
                        Box(
                            modifier = widthModifier
                                .fillMaxHeight()
                                .drawWithContent {
                                    drawContent()
                                    val stroke = 1.dp.toPx()
                                    if (showVerticalLines && columnIndex < columns.lastIndex) {
                                        drawLine(
                                            color = gridColor,
                                            start = Offset(size.width - stroke / 2f, 0f),
                                            end = Offset(size.width - stroke / 2f, size.height),
                                            strokeWidth = stroke,
                                        )
                                    }
                                    if (showHorizontalLines && rowIndex < rows.lastIndex) {
                                        drawLine(
                                            color = gridColor,
                                            start = Offset(0f, size.height - stroke / 2f),
                                            end = Offset(size.width, size.height - stroke / 2f),
                                            strokeWidth = stroke,
                                        )
                                    }
                                }
                                .swingDataClick(
                                    enabled = true,
                                    onClick = { _, _ -> selectCell(rowIndex, columnIndex) },
                                    onDoubleClick = { beginEdit(rowIndex, columnIndex) },
                                )
                                .padding(end = intercellSpacing.width, bottom = intercellSpacing.height)
                                .then(cellBackground),
                        ) {
                            if (isEditing) {
                                TableCellEditor(
                                    value = draft,
                                    textStyle = TextStyle(
                                        color = colors.fieldForeground,
                                        fontSize = metrics.fontSize,
                                        fontFamily = metrics.fontFamily,
                                    ),
                                    cursorColor = colors.fieldForeground,
                                    background = colors.fieldBackground,
                                    borderColor = colors.fieldFocusedBorder,
                                    onValueChange = { draft = it },
                                    onCommitAndMoveDown = { commitAndMoveDown() },
                                    onCancel = {
                                        editing = null
                                        focusRequester.requestFocus()
                                    },
                                    onFocusLost = {
                                        val stillEditing = editing?.row == rowIndex &&
                                            editing?.column == columnIndex
                                        if (stillEditing) commitCurrent()
                                    },
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 6.dp),
                                    contentAlignment = column.horizontalAlignment.toBoxAlignment(),
                                ) {
                                    SwingText(
                                        text = row.getOrNull(columnIndex).orEmpty(),
                                        modifier = Modifier.fillMaxWidth(),
                                        color = colors.swingRowTextColor(
                                            selected = cellSelected,
                                            enabled = true,
                                            focused = focused,
                                        ),
                                        fontSize = metrics.fontSize,
                                        textAlign = column.horizontalAlignment.toTextAlign(),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TableCellEditor(
    value: String,
    textStyle: TextStyle,
    cursorColor: Color,
    background: Color,
    borderColor: Color,
    onValueChange: (String) -> Unit,
    onCommitAndMoveDown: () -> Unit,
    onCancel: () -> Unit,
    onFocusLost: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    var hadFocus by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .border(1.dp, borderColor),
        contentAlignment = Alignment.CenterStart,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 5.dp)
                .focusRequester(focusRequester)
                .onFocusChanged { state ->
                    if (state.isFocused) {
                        hadFocus = true
                    } else if (hadFocus) {
                        hadFocus = false
                        onFocusLost()
                    }
                }
                .onKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                    when (event.key) {
                        Key.Enter, Key.NumPadEnter -> {
                            onCommitAndMoveDown()
                            true
                        }

                        Key.Escape -> {
                            onCancel()
                            true
                        }

                        else -> false
                    }
                },
            textStyle = textStyle,
            singleLine = true,
            cursorBrush = SolidColor(cursorColor),
        )
    }
}

private fun Alignment.Horizontal.toBoxAlignment(): Alignment = when (this) {
    Alignment.CenterHorizontally -> Alignment.Center
    Alignment.End -> Alignment.CenterEnd
    else -> Alignment.CenterStart
}

private fun Alignment.Horizontal.toTextAlign(): TextAlign = when (this) {
    Alignment.CenterHorizontally -> TextAlign.Center
    Alignment.End -> TextAlign.End
    else -> TextAlign.Start
}
