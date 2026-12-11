package cn.enaium.swing.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.drawscope.Stroke
import cn.enaium.swing.internal.SwingGlyph
import cn.enaium.swing.internal.SwingGlyphKind
import cn.enaium.swing.internal.SwingHtmlText
import cn.enaium.swing.internal.SwingPopup
import cn.enaium.swing.internal.SwingPopupPlacement
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import kotlinx.coroutines.delay

/** A single entry in a [JMenuModel] or popup menu. */
sealed interface JMenuItemModel {
    val text: String
    val enabled: Boolean

    /** Optional vector icon; ignored when [icon] is set. */
    val imageVector: ImageVector? get() = null

    /** Optional tint for [imageVector]; defaults to the menu foreground. */
    val iconTint: Color? get() = null

    data class Action(
        override val text: String,
        val onClick: () -> Unit,
        override val enabled: Boolean = true,
        val icon: Painter? = null,
        val accelerator: String? = null,
        override val imageVector: ImageVector? = null,
        override val iconTint: Color? = null,
    ) : JMenuItemModel

    data class CheckBox(
        override val text: String,
        val checked: Boolean,
        val onClick: () -> Unit,
        override val enabled: Boolean = true,
        val icon: Painter? = null,
        val accelerator: String? = null,
        override val imageVector: ImageVector? = null,
        override val iconTint: Color? = null,
    ) : JMenuItemModel

    data class Radio(
        override val text: String,
        val checked: Boolean,
        val onClick: () -> Unit,
        override val enabled: Boolean = true,
        val icon: Painter? = null,
        val accelerator: String? = null,
        override val imageVector: ImageVector? = null,
        override val iconTint: Color? = null,
    ) : JMenuItemModel

    data class SubMenu(
        override val text: String,
        val items: List<JMenuItemModel>,
        override val enabled: Boolean = true,
        val icon: Painter? = null,
        override val imageVector: ImageVector? = null,
        override val iconTint: Color? = null,
    ) : JMenuItemModel

    data object Separator : JMenuItemModel {
        override val text: String get() = ""
        override val enabled: Boolean get() = false
    }
}

/** A menu (the model behind a menu-bar entry). */
data class JMenuModel(
    val title: String,
    val items: List<JMenuItemModel>,
    val enabled: Boolean = true,
    val icon: Painter? = null,
    val imageVector: ImageVector? = null,
    val iconTint: Color? = null,
)

private fun JMenuItemModel.isSelectable(): Boolean =
    this !is JMenuItemModel.Separator && enabled

/**
 * A Swing menu bar. Menus open in popups; every action, checkbox, radio item
 * and submenu is interactive.
 */
@Composable
fun JMenuBar(
    menus: List<JMenuModel>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val look = LocalSwingLookAndFeel.current
    var openIndex by remember { mutableIntStateOf(-1) }
    Row(
        modifier = modifier
            .background(look.colors.menuBarBackground)
            .height(look.metrics.menuBarHeight)
            .drawBehind {
                if (!look.flat) {
                    val stroke = 1.dp.toPx()
                    drawLine(
                        look.colors.controlHighlight,
                        Offset(0f, stroke / 2f),
                        Offset(size.width, stroke / 2f),
                        stroke,
                    )
                    drawLine(
                        look.colors.controlDarkShadow,
                        Offset(0f, size.height - stroke / 2f),
                        Offset(size.width, size.height - stroke / 2f),
                        stroke,
                    )
                }
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        menus.forEachIndexed { index, menu ->
            MenuBarEntry(
                menu = menu,
                enabled = enabled,
                open = openIndex == index,
                onToggle = {
                    if (menu.enabled && enabled) {
                        openIndex = if (openIndex == index) -1 else index
                    }
                },
                onDismiss = { if (openIndex == index) openIndex = -1 },
            )
        }
    }
}

@Composable
private fun MenuBarEntry(
    menu: JMenuModel,
    enabled: Boolean,
    open: Boolean,
    onToggle: () -> Unit,
    onDismiss: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val active = menu.enabled && enabled
    val background = when {
        !active -> Color.Transparent
        open -> look.colors.menuSelectionBackground
        hovered -> look.colors.menuHoverBackground
        else -> Color.Transparent
    }
    val foreground = when {
        !active -> look.colors.disabledForeground
        open -> look.colors.menuSelectionForeground
        else -> look.colors.menuForeground
    }
    Box {
        Row(
            modifier = Modifier
                .height(look.metrics.menuBarHeight)
                .background(background)
                .hoverable(interactionSource)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = active,
                    role = Role.Button,
                    onClick = onToggle,
                )
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            when {
                menu.icon != null -> Image(menu.icon, null, Modifier.size(16.dp))
                menu.imageVector != null -> Icon(
                    imageVector = menu.imageVector,
                    modifier = Modifier.size(16.dp),
                    tint = menu.iconTint ?: foreground,
                )
            }
            SwingHtmlText(
                text = menu.title,
                color = foreground,
                fontWeight = look.metrics.fontWeight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (active) {
            SwingPopup(
                expanded = open,
                onDismissRequest = onDismiss,
                width = null,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp),
            ) {
                MenuEntries(
                    entries = menu.items,
                    onDismiss = onDismiss,
                    minWidth = 140.dp,
                )
            }
        }
    }
}

/**
 * A menu component that can be used outside a menu bar. In normal Swing code
 * this is [JMenuBar]'s child; here it is a standalone popup trigger as well.
 */
@Composable
fun JMenu(
    menu: JMenuModel,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val active = menu.enabled && enabled
    SwingTooltipArea(toolTipText, modifier) {
        Box {
            Row(
                modifier = Modifier
                    .height(look.metrics.buttonHeight)
                    .background(
                        when {
                            !active -> Color.Transparent
                            expanded -> look.colors.menuSelectionBackground
                            hovered -> look.colors.menuHoverBackground
                            else -> Color.Transparent
                        },
                    )
                    .hoverable(interactionSource)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = active,
                        role = Role.Button,
                        onClick = { onExpandedChange(!expanded) },
                    )
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                when {
                    menu.icon != null -> Image(menu.icon, null, Modifier.size(16.dp))
                    menu.imageVector != null -> Icon(
                        imageVector = menu.imageVector,
                        modifier = Modifier.size(16.dp),
                        tint = menu.iconTint ?: when {
                            !active -> look.colors.disabledForeground
                            expanded -> look.colors.menuSelectionForeground
                            else -> look.colors.menuForeground
                        },
                    )
                }
                SwingHtmlText(
                    text = menu.title,
                    color = when {
                        !active -> look.colors.disabledForeground
                        expanded -> look.colors.menuSelectionForeground
                        else -> look.colors.menuForeground
                    },
                    fontWeight = look.metrics.fontWeight,
                )
            }
            if (active) {
                SwingPopup(
                    expanded = expanded,
                    onDismissRequest = { onExpandedChange(false) },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp),
                ) {
                    MenuEntries(
                        entries = menu.items,
                        onDismiss = { onExpandedChange(false) },
                        minWidth = 140.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuEntries(
    entries: List<JMenuItemModel>,
    onDismiss: () -> Unit,
    minWidth: androidx.compose.ui.unit.Dp = 120.dp,
    onSubMenuOpened: (() -> Unit)? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val focusRequester = remember { FocusRequester() }
    val selectableIndices = remember(entries) {
        entries.indices.filter { entries[it].isSelectable() }
    }
    var activeIndex by remember(entries) {
        mutableIntStateOf(selectableIndices.firstOrNull() ?: -1)
    }

    fun move(delta: Int) {
        if (selectableIndices.isEmpty()) return
        val current = selectableIndices.indexOf(activeIndex)
        val next = if (current == -1) 0 else (current + delta).mod(selectableIndices.size)
        activeIndex = selectableIndices[next]
    }

    fun activate(index: Int) {
        when (val entry = entries.getOrNull(index)) {
            is JMenuItemModel.Action -> {
                entry.onClick()
                onDismiss()
            }

            is JMenuItemModel.CheckBox -> {
                entry.onClick()
                onDismiss()
            }

            is JMenuItemModel.Radio -> {
                entry.onClick()
                onDismiss()
            }

            else -> Unit
        }
    }

    LaunchedEffect(entries) {
        if (selectableIndices.isNotEmpty()) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    Column(
        Modifier
            .widthIn(min = minWidth)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) {
                    false
                } else {
                    when (event.key) {
                        Key.DirectionDown -> {
                            move(1)
                            true
                        }

                        Key.DirectionUp -> {
                            move(-1)
                            true
                        }

                        Key.Enter, Key.NumPadEnter, Key.Spacebar -> {
                            if (activeIndex >= 0) activate(activeIndex)
                            true
                        }

                        Key.Escape -> {
                            onDismiss()
                            true
                        }

                        else -> false
                    }
                }
            },
    ) {
        entries.forEachIndexed { index, entry ->
            if (entry is JMenuItemModel.Separator) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 3.dp, vertical = 4.dp)
                        .height(2.dp)
                        .drawBehind {
                            val stroke = 1.dp.toPx()
                            drawLine(
                                color = look.colors.controlDarkShadow,
                                start = Offset(0f, stroke / 2f),
                                end = Offset(size.width, stroke / 2f),
                                strokeWidth = stroke,
                            )
                            drawLine(
                                color = look.colors.controlHighlight,
                                start = Offset(0f, size.height - stroke / 2f),
                                end = Offset(size.width, size.height - stroke / 2f),
                                strokeWidth = stroke,
                            )
                        },
                )
            } else {
                MenuEntryRow(
                    entry = entry,
                    active = index == activeIndex,
                    onHover = { if (index in selectableIndices) activeIndex = index },
                    onActivate = { activate(index) },
                    onDismissRoot = onDismiss,
                )
            }
        }
    }
}

@Composable
private fun MenuEntryRow(
    entry: JMenuItemModel,
    active: Boolean,
    onHover: () -> Unit,
    onActivate: () -> Unit,
    onDismissRoot: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    LaunchedEffect(hovered) { if (hovered) onHover() }

    val selectable = entry.isSelectable()
    val highlighted = active && selectable
    val foreground = when {
        !selectable -> colors.disabledForeground
        highlighted -> colors.menuSelectionForeground
        else -> colors.menuForeground
    }
    val background = if (highlighted) colors.menuSelectionBackground else Color.Transparent
    val accelerator = when (entry) {
        is JMenuItemModel.Action -> entry.accelerator
        is JMenuItemModel.CheckBox -> entry.accelerator
        is JMenuItemModel.Radio -> entry.accelerator
        else -> null
    }
    val icon = when (entry) {
        is JMenuItemModel.Action -> entry.icon
        is JMenuItemModel.CheckBox -> entry.icon
        is JMenuItemModel.Radio -> entry.icon
        is JMenuItemModel.SubMenu -> entry.icon
        else -> null
    }
    val imageVector = entry.imageVector

    var submenuOpen by remember(entry) { mutableStateOf(false) }
    LaunchedEffect(hovered, selectable) {
        if (hovered && entry is JMenuItemModel.SubMenu && selectable) {
            delay(120)
            if (hovered) submenuOpen = true
        }
    }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(look.metrics.menuRowHeight)
                .background(background)
                .hoverable(interactionSource)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = selectable,
                    role = Role.Button,
                    onClick = {
                        when (entry) {
                            is JMenuItemModel.SubMenu -> submenuOpen = !submenuOpen
                            else -> onActivate()
                        }
                    },
                )
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(18.dp), contentAlignment = Alignment.Center) {
                when (entry) {
                    is JMenuItemModel.CheckBox -> if (look.flat) {
                        if (entry.checked) SwingGlyph(SwingGlyphKind.Check, foreground, size = 12.dp)
                    } else {
                        MenuCheckGlyph(checked = entry.checked, radio = false, color = colors.foreground)
                    }

                    is JMenuItemModel.Radio -> if (look.flat) {
                        if (entry.checked) SwingGlyph(SwingGlyphKind.Dot, foreground, size = 8.dp)
                    } else {
                        MenuCheckGlyph(checked = entry.checked, radio = true, color = colors.foreground)
                    }

                    else -> Unit
                }
                when {
                    icon != null -> Image(icon, null, Modifier.size(16.dp))
                    imageVector != null -> Icon(
                        imageVector = imageVector,
                        modifier = Modifier.size(16.dp),
                        tint = entry.iconTint ?: foreground,
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            SwingHtmlText(
                text = entry.text,
                modifier = Modifier.weight(1f, fill = false),
                color = foreground,
                fontWeight = look.metrics.fontWeight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (accelerator != null) {
                Spacer(Modifier.width(24.dp))
                SwingHtmlText(
                    text = accelerator,
                    color = if (highlighted) colors.menuSelectionForeground else colors.menuAcceleratorForeground,
                    fontSize = look.metrics.smallFontSize,
                    maxLines = 1,
                )
            }
            if (entry is JMenuItemModel.SubMenu) {
                Spacer(Modifier.width(10.dp))
                SwingGlyph(
                    kind = if (look.flat) SwingGlyphKind.ChevronRight else SwingGlyphKind.TriangleRight,
                    color = if (highlighted) colors.menuSelectionForeground else colors.icon,
                    size = if (look.flat) 10.dp else 7.dp,
                )
            }
        }
        if (entry is JMenuItemModel.SubMenu) {
            SwingPopup(
                expanded = submenuOpen,
                onDismissRequest = { submenuOpen = false },
                placement = SwingPopupPlacement.Right,
                offset = IntOffset(-4, -4),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp),
                focusable = true,
            ) {
                MenuEntries(
                    entries = entry.items,
                    onDismiss = {
                        submenuOpen = false
                        onDismissRoot()
                    },
                    minWidth = 140.dp,
                )
            }
        }
    }
}

@Composable
private fun MenuCheckGlyph(checked: Boolean, radio: Boolean, color: Color) {
    val colors = LocalSwingLookAndFeel.current.colors
    Box(
        modifier = Modifier
            .size(13.dp)
            .drawBehind {
                val stroke = 1.dp.toPx()
                if (radio) {
                    drawCircle(colors.fieldBackground)
                    drawCircle(colors.fieldBorder, style = Stroke(width = stroke))
                    if (checked) drawCircle(color, radius = size.minDimension * 0.28f)
                } else {
                    drawRect(colors.fieldBackground)
                    drawRect(colors.fieldBorder, style = Stroke(width = stroke))
                    drawLine(
                        colors.controlHighlight,
                        start = Offset(stroke, size.height - stroke),
                        end = Offset(size.width - stroke, size.height - stroke),
                        strokeWidth = stroke,
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        if (checked && !radio) {
            SwingGlyph(SwingGlyphKind.Check, color, size = 10.dp, strokeWidth = 1.6.dp)
        }
    }
}
