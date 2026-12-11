package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingGlyph
import cn.enaium.swing.internal.SwingGlyphKind
import cn.enaium.swing.internal.SwingHtmlText
import cn.enaium.swing.internal.SwingPopup
import cn.enaium.swing.internal.SwingPopupPlacement
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A Swing popup menu.
 *
 * Put it in the same `Box` as the component that owns the menu, set [visible]
 * and pass the click position (in pixels, relative to that `Box`) as [offset].
 */
@Composable
fun JPopupMenu(
    entries: List<JMenuItemModel>,
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: IntOffset = IntOffset.Zero,
    minWidth: Dp = 140.dp,
) {
    SwingPopup(
        expanded = visible,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        placement = SwingPopupPlacement.AtOffset,
        offset = offset,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp),
    ) {
        PopupMenuEntries(
            entries = entries,
            onDismiss = onDismissRequest,
            minWidth = minWidth,
        )
    }
}

/** A standalone Swing menu item renderer (usable outside a popup). */
@Composable
fun JMenuItem(
    item: JMenuItemModel,
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit = {},
) {
    if (item is JMenuItemModel.Separator) {
        val look = LocalSwingLookAndFeel.current
        Box(
            modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 3.dp)
                .height(1.dp)
                .background(look.colors.border),
        )
    } else {
        MenuItemRowStandalone(item, modifier, onDismissRequest)
    }
}

@Composable
private fun MenuItemRowStandalone(
    item: JMenuItemModel,
    modifier: Modifier,
    onDismissRequest: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val enabled = item.enabled
    val foreground = if (enabled) colors.menuForeground else colors.disabledForeground
    val background = if (hovered && enabled) colors.menuSelectionBackground else Color.Transparent
    val accelerator = when (item) {
        is JMenuItemModel.Action -> item.accelerator
        is JMenuItemModel.CheckBox -> item.accelerator
        is JMenuItemModel.Radio -> item.accelerator
        else -> null
    }
    val icon = when (item) {
        is JMenuItemModel.Action -> item.icon
        is JMenuItemModel.CheckBox -> item.icon
        is JMenuItemModel.Radio -> item.icon
        is JMenuItemModel.SubMenu -> item.icon
        else -> null
    }
    val imageVector = item.imageVector
    var submenuOpen by remember(item) { mutableStateOf(false) }

    Box {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(look.metrics.menuRowHeight)
                .hoverable(interactionSource)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = {
                        when (item) {
                            is JMenuItemModel.Action -> {
                                item.onClick()
                                onDismissRequest()
                            }

                            is JMenuItemModel.CheckBox -> {
                                item.onClick()
                                onDismissRequest()
                            }

                            is JMenuItemModel.Radio -> {
                                item.onClick()
                                onDismissRequest()
                            }

                            is JMenuItemModel.SubMenu -> submenuOpen = !submenuOpen
                            else -> Unit
                        }
                    },
                )
                .background(background)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(18.dp), contentAlignment = Alignment.Center) {
                when (item) {
                    is JMenuItemModel.CheckBox -> if (item.checked) {
                        SwingGlyph(
                            SwingGlyphKind.Check,
                            if (hovered && enabled) colors.menuSelectionForeground else foreground,
                            size = 12.dp,
                        )
                    }

                    is JMenuItemModel.Radio -> if (item.checked) {
                        SwingGlyph(
                            SwingGlyphKind.Dot,
                            if (hovered && enabled) colors.menuSelectionForeground else foreground,
                            size = 8.dp,
                        )
                    }

                    else -> Unit
                }
                when {
                    icon != null -> androidx.compose.foundation.Image(icon, null, Modifier.size(16.dp))
                    imageVector != null -> Icon(
                        imageVector = imageVector,
                        modifier = Modifier.size(16.dp),
                        tint = item.iconTint ?: if (hovered && enabled) {
                            colors.menuSelectionForeground
                        } else {
                            foreground
                        },
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            SwingHtmlText(
                text = item.text,
                modifier = Modifier.weight(1f, fill = false),
                color = if (hovered && enabled) colors.menuSelectionForeground else foreground,
                fontWeight = look.metrics.fontWeight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (accelerator != null) {
                Spacer(Modifier.width(24.dp))
                SwingHtmlText(
                    text = accelerator,
                    color = if (hovered && enabled) colors.menuSelectionForeground else colors.menuAcceleratorForeground,
                    fontSize = look.metrics.smallFontSize,
                    maxLines = 1,
                )
            }
            if (item is JMenuItemModel.SubMenu) {
                Spacer(Modifier.width(10.dp))
                SwingGlyph(
                    if (look.flat) SwingGlyphKind.ChevronRight else SwingGlyphKind.TriangleRight,
                    if (hovered && enabled) colors.menuSelectionForeground else colors.icon,
                    size = if (look.flat) 10.dp else 7.dp,
                )
            }
        }
        if (item is JMenuItemModel.SubMenu) {
            SwingPopup(
                expanded = submenuOpen,
                onDismissRequest = { submenuOpen = false },
                placement = SwingPopupPlacement.Right,
                offset = IntOffset(-4, -4),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp),
            ) {
                PopupMenuEntries(
                    entries = item.items,
                    onDismiss = {
                        submenuOpen = false
                        onDismissRequest()
                    },
                    minWidth = 140.dp,
                )
            }
        }
    }
}

@Composable
private fun PopupMenuEntries(
    entries: List<JMenuItemModel>,
    onDismiss: () -> Unit,
    minWidth: Dp,
) {
    val look = LocalSwingLookAndFeel.current
    Column(Modifier.widthIn(min = minWidth)) {
        entries.forEach { entry ->
            if (entry is JMenuItemModel.Separator) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 3.dp, vertical = 4.dp)
                        .height(2.dp)
                        .drawBehind {
                            val stroke = 1.dp.toPx()
                            drawLine(
                                look.colors.controlDarkShadow,
                                Offset(0f, stroke / 2f),
                                Offset(size.width, stroke / 2f),
                                stroke,
                            )
                            drawLine(
                                look.colors.controlHighlight,
                                Offset(0f, size.height - stroke / 2f),
                                Offset(size.width, size.height - stroke / 2f),
                                stroke,
                            )
                        },
                )
            } else {
                MenuItemRowStandalone(
                    item = entry,
                    modifier = Modifier,
                    onDismissRequest = onDismiss,
                )
            }
        }
    }
}

/** A checkbox menu item usable outside a popup. */
@Composable
fun JCheckBoxMenuItem(
    text: String,
    checked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onDismissRequest: () -> Unit = {},
) {
    JMenuItem(
        item = JMenuItemModel.CheckBox(text = text, checked = checked, onClick = onClick, enabled = enabled),
        modifier = modifier,
        onDismissRequest = onDismissRequest,
    )
}

/** A radio button menu item usable outside a popup. */
@Composable
fun JRadioButtonMenuItem(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onDismissRequest: () -> Unit = {},
) {
    JMenuItem(
        item = JMenuItemModel.Radio(text = text, checked = selected, onClick = onClick, enabled = enabled),
        modifier = modifier,
        onDismissRequest = onDismissRequest,
    )
}
