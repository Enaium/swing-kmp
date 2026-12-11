package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingGlyph
import cn.enaium.swing.internal.SwingGlyphKind
import cn.enaium.swing.internal.SwingText
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/** One page of a [JTabbedPane]. */
data class JTab(
    val title: String,
    val enabled: Boolean = true,
    val toolTipText: String? = null,
    val content: @Composable () -> Unit,
)

/** Edge of a [JTabbedPane] on which the tab strip is placed. */
enum class SwingTabPlacement { Top, Bottom, Left, Right }

/** How [JTabbedPane] lays out a tab strip that does not fit. */
enum class SwingTabLayoutPolicy { Wrap, Scroll }

/** Label orientation. [SwingTabRotation.Auto] rotates only labels on the sides of the pane. */
enum class SwingTabRotation { None, Auto, Left, Right }

/**
 * A Swing tabbed pane with a real tab strip and a dedicated content area.
 *
 * Disabled tabs cannot be selected or reached with the keyboard. Side tabs use
 * the look and feel's label orientation. Pass [SwingTabRotation] to override it.
 */
@Composable
fun JTabbedPane(
    tabs: List<JTab>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    tabPlacement: SwingTabPlacement = SwingTabPlacement.Top,
    tabLayoutPolicy: SwingTabLayoutPolicy = SwingTabLayoutPolicy.Wrap,
    closable: Boolean = false,
    onTabClose: (Int) -> Unit = {},
) {
    val side = tabPlacement == SwingTabPlacement.Left || tabPlacement == SwingTabPlacement.Right
    val rotate = side && LocalSwingLookAndFeel.current.style.rotateVerticalTabLabels
    JTabbedPane(
        tabs, selectedIndex, onSelectedIndexChange,
        tabRotation = if (rotate) SwingTabRotation.Left else SwingTabRotation.None,
        modifier = modifier, tabPlacement = tabPlacement, tabLayoutPolicy = tabLayoutPolicy,
        closable = closable, onTabClose = onTabClose,
    )
}

/** Tabbed pane with an explicit per-instance label rotation. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun JTabbedPane(
    tabs: List<JTab>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    tabRotation: SwingTabRotation,
    modifier: Modifier = Modifier,
    tabPlacement: SwingTabPlacement = SwingTabPlacement.Top,
    tabLayoutPolicy: SwingTabLayoutPolicy = SwingTabLayoutPolicy.Wrap,
    closable: Boolean = false,
    onTabClose: (Int) -> Unit = {},
) {
    val selected = if (tabs.isEmpty()) -1 else selectedIndex.coerceIn(0, tabs.lastIndex)
    val horizontal = tabPlacement == SwingTabPlacement.Top || tabPlacement == SwingTabPlacement.Bottom
    val rotation = when (tabRotation) {
        SwingTabRotation.None -> 0f
        SwingTabRotation.Left -> -90f
        SwingTabRotation.Right -> 90f
        SwingTabRotation.Auto -> when (tabPlacement) {
            SwingTabPlacement.Left -> -90f
            SwingTabPlacement.Right -> 90f
            else -> 0f
        }
    }
    val tabStrip: @Composable () -> Unit = {
        JTabStrip(
            tabs = tabs, selectedIndex = selected, placement = tabPlacement, rotation = rotation,
            policy = tabLayoutPolicy, closable = closable, onSelect = onSelectedIndexChange, onClose = onTabClose,
        )
    }

    fun moveSelection(step: Int) {
        if (tabs.isEmpty()) return
        var index = selected
        repeat(tabs.size) {
            index = (index + step + tabs.size) % tabs.size
            if (tabs[index].enabled) {
                onSelectedIndexChange(index)
                return
            }
        }
    }

    Box(
        modifier = modifier
            .focusable()
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) {
                    false
                } else {
                    when (event.key) {
                        Key.DirectionLeft -> {
                            moveSelection(-1)
                            true
                        }

                        Key.DirectionRight -> {
                            moveSelection(1)
                            true
                        }

                        else -> false
                    }
                }
            },
    ) {
        if (horizontal) {
            Column(Modifier.fillMaxSize()) {
                if (tabPlacement == SwingTabPlacement.Top) {
                    tabStrip()
                }
                JTabContent(
                    tabs = tabs,
                    selectedIndex = selected,
                    placement = tabPlacement,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                )
                if (tabPlacement == SwingTabPlacement.Bottom) {
                    tabStrip()
                }
            }
        } else {
            val stripAtStart = (tabPlacement == SwingTabPlacement.Left) == (LocalLayoutDirection.current == LayoutDirection.Ltr)
            Row(Modifier.fillMaxSize()) {
                if (stripAtStart) {
                    tabStrip()
                }
                JTabContent(
                    tabs = tabs,
                    selectedIndex = selected,
                    placement = tabPlacement,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                if (!stripAtStart) {
                    tabStrip()
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JTabStrip(
    tabs: List<JTab>,
    selectedIndex: Int,
    placement: SwingTabPlacement,
    rotation: Float,
    policy: SwingTabLayoutPolicy,
    closable: Boolean,
    onSelect: (Int) -> Unit,
    onClose: (Int) -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val horizontal = placement == SwingTabPlacement.Top || placement == SwingTabPlacement.Bottom
    val tabsContent: @Composable () -> Unit = {
        tabs.forEachIndexed { index, tab ->
            key(index) {
                JTabItem(
                    tab = tab,
                    selected = index == selectedIndex,
                    placement = placement,
                    rotation = rotation,
                    closable = closable,
                    onSelect = { onSelect(index) },
                    onClose = { onClose(index) },
                )
            }
        }
    }

    if (horizontal) {
        val stripModifier = Modifier
            .fillMaxWidth()
            .background(look.colors.panelBackground)
        when (policy) {
            SwingTabLayoutPolicy.Wrap -> FlowRow(
                modifier = stripModifier,
                horizontalArrangement = Arrangement.Start,
                verticalArrangement = Arrangement.Top,
            ) {
                tabsContent()
            }

            SwingTabLayoutPolicy.Scroll -> Row(
                modifier = stripModifier.horizontalScroll(rememberScrollState()),
            ) {
                tabsContent()
            }
        }
    } else {
        val stripModifier = Modifier
            .then(if (rotation == 0f) Modifier.width(IntrinsicSize.Max) else Modifier.width(look.metrics.tabHeight))
            .fillMaxHeight()
            .background(look.colors.panelBackground)
        if (policy == SwingTabLayoutPolicy.Scroll) {
            Column(
                modifier = stripModifier
                    .verticalScroll(rememberScrollState()),
            ) {
                tabsContent()
            }
        } else {
            Column(modifier = stripModifier) {
                tabsContent()
            }
        }
    }
}

@Composable
private fun JTabContent(
    tabs: List<JTab>,
    selectedIndex: Int,
    placement: SwingTabPlacement,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    Box(
        modifier = modifier
            .background(if (look.flat) colors.panelBackground else colors.tabSelectedBackground)
            .drawBehind { drawTabContentBorder(colors.tabBorder, placement) },
    ) {
        val tab = tabs.getOrNull(selectedIndex)
        if (tab != null) {
            tab.content()
        }
    }
}

@Composable
private fun JTabItem(
    tab: JTab,
    selected: Boolean,
    placement: SwingTabPlacement,
    rotation: Float,
    closable: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val metrics = look.metrics
    val horizontal = placement == SwingTabPlacement.Top || placement == SwingTabPlacement.Bottom
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    var focused by remember { mutableStateOf(false) }

    val effectiveShape = if (!look.flat) RectangleShape else when (placement) {
        SwingTabPlacement.Top -> RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
        SwingTabPlacement.Bottom -> RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp)
        SwingTabPlacement.Left -> AbsoluteRoundedCornerShape(topLeft = 4.dp, bottomLeft = 4.dp)
        SwingTabPlacement.Right -> AbsoluteRoundedCornerShape(topRight = 4.dp, bottomRight = 4.dp)
    }

    val background = when {
        !tab.enabled -> colors.tabBackground
        selected -> colors.tabSelectedBackground
        hovered -> colors.tabHoverBackground
        else -> colors.tabBackground
    }
    val contentColor = when {
        !tab.enabled -> colors.disabledForeground
        selected -> colors.tabSelectedForeground
        else -> colors.foreground
    }
    val sideWithHorizontalLabels = !horizontal && rotation == 0f
    val sizeModifier = when {
        sideWithHorizontalLabels -> Modifier.fillMaxWidth().heightIn(min = metrics.tabHeight)
        rotation != 0f -> Modifier.width(metrics.tabHeight)
        else -> Modifier.heightIn(min = metrics.tabHeight)
    }
    val surfaceModifier = sizeModifier
        .clip(effectiveShape)
        .background(background, effectiveShape)
        .then(
            if (look.flat) {
                Modifier
            } else {
                Modifier.border(1.dp, if (selected) colors.accent else colors.tabBorder, effectiveShape)
            },
        )
        .drawBehind {
            if (focused && tab.enabled) {
                val inset = 2.dp.toPx()
                drawRect(
                    color = colors.focusColor,
                    topLeft = Offset(inset, inset),
                    size = Size(
                        (size.width - inset * 2).coerceAtLeast(0f),
                        (size.height - inset * 2).coerceAtLeast(0f),
                    ),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
            if (look.flat) {
                if (selected) {
                    val accentWidth = 3.dp.toPx()
                    when (placement) {
                        SwingTabPlacement.Top -> drawRect(
                            colors.accent,
                            topLeft = Offset(0f, size.height - accentWidth),
                            size = androidx.compose.ui.geometry.Size(size.width, accentWidth),
                        )

                        SwingTabPlacement.Bottom -> drawRect(
                            colors.accent,
                            topLeft = Offset.Zero,
                            size = androidx.compose.ui.geometry.Size(size.width, accentWidth),
                        )

                        SwingTabPlacement.Left -> drawRect(
                            colors.accent,
                            topLeft = Offset(size.width - accentWidth, 0f),
                            size = androidx.compose.ui.geometry.Size(accentWidth, size.height),
                        )

                        SwingTabPlacement.Right -> drawRect(
                            colors.accent,
                            topLeft = Offset.Zero,
                            size = androidx.compose.ui.geometry.Size(accentWidth, size.height),
                        )
                    }
                }
            } else if (selected) {
                drawMetalTabBevel(placement, true, colors.controlHighlight, colors.accent)
            }
        }
        .onFocusChanged { focused = it.isFocused }
        .clickable(
            interactionSource = interaction,
            indication = null,
            enabled = tab.enabled,
            role = Role.Tab,
            onClick = onSelect,
        )
        .semantics {
            if (!tab.enabled) disabled()
        }

    val label: @Composable () -> Unit = {
        Row(
            modifier = (if (sideWithHorizontalLabels && closable) Modifier.fillMaxWidth() else Modifier)
                .padding(horizontal = if (rotation == 0f) 9.dp else 6.dp, vertical = if (rotation == 0f) 3.dp else 0.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (rotation == 0f) 6.dp else 4.dp),
        ) {
            SwingText(
                text = tab.title,
                modifier = if (sideWithHorizontalLabels && closable) Modifier.weight(1f) else Modifier,
                color = contentColor,
                fontSize = metrics.fontSize,
                fontWeight = metrics.fontWeight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                softWrap = false,
            )
            if (closable) JTabCloseGlyph(tab.title, contentColor, onClose)
        }
    }
    SwingTooltipArea(tab.toolTipText) {
        Box(
            modifier = surfaceModifier,
            contentAlignment = if (horizontal && rotation == 0f) Alignment.TopStart else Alignment.Center,
        ) {
            if (rotation == 0f) label() else RotatedTabContent(rotation, label)
        }
    }
}

@Composable
private fun JTabCloseGlyph(title: String, color: Color, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .size(14.dp)
            .semantics { contentDescription = "Close $title" }
            .clip(RoundedCornerShape(2.dp))
            .background(if (hovered) color.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        SwingGlyph(
            kind = SwingGlyphKind.Cross,
            color = color,
            size = 8.dp,
            strokeWidth = 1.1.dp,
        )
    }
}

/** Reports the rotated bounds for layout, pointer input and accessibility. */
@Composable
private fun RotatedTabContent(rotation: Float, content: @Composable () -> Unit) {
    Layout(content = content) { measurables, constraints ->
        val label = measurables.single().measure(
            Constraints(constraints.minHeight, constraints.maxHeight, constraints.minWidth, constraints.maxWidth),
        )
        layout(label.height, label.width) {
            label.placeWithLayer((label.height - label.width) / 2, (label.width - label.height) / 2) {
                rotationZ = rotation
            }
        }
    }
}

private fun DrawScope.drawMetalTabBevel(
    placement: SwingTabPlacement,
    selected: Boolean,
    highlight: Color,
    shadow: Color,
) {
    val stroke = 1.dp.toPx()
    val w = size.width
    val h = size.height
    val selectedFill = Color.Transparent

    fun topEdge(color: Color) = drawLine(color, Offset(0f, stroke / 2f), Offset(w, stroke / 2f), stroke)
    fun bottomEdge(color: Color) =
        drawLine(color, Offset(0f, h - stroke / 2f), Offset(w, h - stroke / 2f), stroke)

    fun leftEdge(color: Color) = drawLine(color, Offset(stroke / 2f, 0f), Offset(stroke / 2f, h), stroke)
    fun rightEdge(color: Color) =
        drawLine(color, Offset(w - stroke / 2f, 0f), Offset(w - stroke / 2f, h), stroke)

    when (placement) {
        SwingTabPlacement.Top -> {
            topEdge(highlight)
            leftEdge(highlight)
            rightEdge(shadow)
            bottomEdge(if (selected) selectedFill else shadow)
        }

        SwingTabPlacement.Bottom -> {
            bottomEdge(highlight)
            leftEdge(highlight)
            rightEdge(shadow)
            topEdge(if (selected) selectedFill else shadow)
        }

        SwingTabPlacement.Left -> {
            topEdge(highlight)
            leftEdge(highlight)
            bottomEdge(shadow)
            rightEdge(if (selected) selectedFill else shadow)
        }

        SwingTabPlacement.Right -> {
            topEdge(highlight)
            rightEdge(highlight)
            bottomEdge(shadow)
            leftEdge(if (selected) selectedFill else shadow)
        }
    }
}

private fun DrawScope.drawTabContentBorder(color: Color, placement: SwingTabPlacement) {
    val stroke = 1.dp.toPx()
    val w = size.width
    val h = size.height
    val half = stroke / 2f

    fun top() = drawLine(color, Offset(0f, half), Offset(w, half), stroke)
    fun bottom() = drawLine(color, Offset(0f, h - half), Offset(w, h - half), stroke)
    fun left() = drawLine(color, Offset(half, 0f), Offset(half, h), stroke)
    fun right() = drawLine(color, Offset(w - half, 0f), Offset(w - half, h), stroke)

    when (placement) {
        SwingTabPlacement.Top -> {
            left()
            right()
            bottom()
        }

        SwingTabPlacement.Bottom -> {
            left()
            right()
            top()
        }

        SwingTabPlacement.Left -> {
            top()
            bottom()
            right()
        }

        SwingTabPlacement.Right -> {
            top()
            bottom()
            left()
        }
    }
}
