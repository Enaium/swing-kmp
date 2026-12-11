package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cn.enaium.swing.SwingSelectionMode
import cn.enaium.swing.internal.SwingText
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.internal.SwingVirtualColumn
import cn.enaium.swing.internal.swingApplySelection
import cn.enaium.swing.internal.swingDataClick
import cn.enaium.swing.internal.swingSelectionBackground
import cn.enaium.swing.internal.swingRowTextColor
import cn.enaium.swing.theme.LocalSwingContentColor
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A Swing list. Multiple selection supports Ctrl/Shift.
 *
 * Inside a [JScrollPane] only the visible rows are composed; models with tens
 * of thousands of entries therefore stay responsive.
 */
@Composable
fun <T> JList(
    items: List<T>,
    selectedIndices: Set<Int>,
    onSelectionChange: (Set<Int>) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selectionMode: SwingSelectionMode = SwingSelectionMode.Single,
    alternatingRows: Boolean = false,
    cell: (@Composable (index: Int, item: T) -> Unit)? = null,
    toolTipText: String? = null,
    selectionCornerRadius: Dp = 0.dp,
    selectionHorizontalInset: Dp = 0.dp,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val metrics = look.metrics
    val focusRequester = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    var anchor by remember { mutableStateOf<Int?>(null) }
    var leadIndex by remember { mutableStateOf<Int?>(null) }

    fun applySelection(target: Int, ctrl: Boolean, shift: Boolean) {
        if (target !in items.indices) return
        val current = if (ctrl && selectionMode == SwingSelectionMode.MultipleInterval &&
            selectedIndices.any { it !in items.indices }
        ) {
            selectedIndices.filterTo(mutableSetOf()) { it in items.indices }
        } else {
            selectedIndices
        }
        val result = swingApplySelection(
            mode = selectionMode,
            current = current,
            clicked = target,
            anchor = anchor?.takeIf { it in items.indices },
            ctrl = ctrl,
            shift = shift,
        )
        anchor = result.anchor
        leadIndex = target
        if (result.indices != selectedIndices) onSelectionChange(result.indices)
    }

    SwingTooltipArea(text = toolTipText, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.fieldBackground)
                .focusRequester(focusRequester)
                .onFocusChanged { focused = it.hasFocus }
                .onKeyEvent { event ->
                    if (!enabled || event.type != KeyEventType.KeyDown || items.isEmpty()) {
                        return@onKeyEvent false
                    }
                    val shift = event.isShiftPressed
                    val current = leadIndex?.takeIf { it in items.indices }
                        ?: selectedIndices.maxOfOrNull { if (it in items.indices) it else -1 }
                        ?: -1
                    when (event.key) {
                        Key.DirectionDown, Key.NumPadDirectionDown -> {
                            val next = if (current < 0) 0 else (current + 1).coerceAtMost(items.lastIndex)
                            applySelection(next, ctrl = false, shift = shift)
                            true
                        }

                        Key.DirectionUp, Key.NumPadDirectionUp -> {
                            val previous = if (current < 0) 0 else (current - 1).coerceAtLeast(0)
                            applySelection(previous, ctrl = false, shift = shift)
                            true
                        }

                        Key.MoveHome, Key.NumPadMoveHome -> {
                            applySelection(0, ctrl = false, shift = shift)
                            true
                        }

                        Key.MoveEnd, Key.NumPadMoveEnd -> {
                            applySelection(items.lastIndex, ctrl = false, shift = shift)
                            true
                        }

                        Key.Spacebar -> {
                            applySelection(current.coerceAtLeast(0), ctrl = true, shift = false)
                            true
                        }

                        else -> false
                    }
                }
                .focusable(enabled = enabled),
        ) {
            SwingVirtualColumn(
                itemCount = items.size,
                rowHeight = metrics.listRowHeight,
            ) { index ->
                val item = items[index]
                val selected = index in selectedIndices
                val interactionSource = remember(index) { MutableInteractionSource() }
                val hovered by interactionSource.collectIsHoveredAsState()
                val contentColor = colors.swingRowTextColor(selected, enabled, focused)
                var rowModifier = Modifier
                    .fillMaxWidth()
                    .height(metrics.listRowHeight)
                    .hoverable(interactionSource, enabled)
                rowModifier = when {
                    selected -> rowModifier.swingSelectionBackground(
                        color = colors.swingSelectionBackground(focused),
                        cornerRadius = selectionCornerRadius,
                        horizontalInset = selectionHorizontalInset,
                        top = index == 0 || index - 1 !in selectedIndices,
                        bottom = index == items.lastIndex || index + 1 !in selectedIndices,
                    )
                    hovered && enabled -> rowModifier.background(colors.menuHoverBackground.copy(alpha = 0.35f))
                    alternatingRows && index % 2 == 1 -> rowModifier.background(colors.alternateRowBackground)
                    else -> rowModifier
                }
                rowModifier = rowModifier
                    .swingDataClick(enabled = enabled, onClick = { ctrl, shift ->
                        focusRequester.requestFocus()
                        applySelection(index, ctrl, shift)
                    })
                    .padding(horizontal = 6.dp)
                Box(
                    modifier = rowModifier,
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (cell != null) {
                        CompositionLocalProvider(LocalSwingContentColor provides contentColor) { cell(index, item) }
                    } else {
                        SwingText(
                            text = item.toString(),
                            modifier = Modifier.fillMaxWidth(),
                            color = contentColor,
                            fontSize = metrics.fontSize,
                            fontWeight = metrics.fontWeight,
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
