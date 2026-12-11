package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingArrow
import cn.enaium.swing.internal.SwingGlyph
import cn.enaium.swing.internal.SwingGlyphKind
import cn.enaium.swing.internal.SwingPopup
import cn.enaium.swing.internal.SwingPopupPlacement
import cn.enaium.swing.internal.SwingText
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.internal.swingDataFieldChrome
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.theme.SwingComboButtonStyle
import cn.enaium.swing.theme.darken
import cn.enaium.swing.theme.lighten

/**
 * A Swing combo box with a themed drop-down list.
 *
 * The popup matches the control width, scrolls after [maxVisibleRows] rows, and
 * is controlled through [selectedIndex]. When [editable] the closed side is a
 * [BasicTextField] bound to [text]/[onTextChange].
 */
@Composable
fun JComboBox(
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    editable: Boolean = false,
    text: String = items.getOrNull(selectedIndex).orEmpty(),
    onTextChange: (String) -> Unit = {},
    maxVisibleRows: Int = 8,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val metrics = look.metrics
    val density = LocalDensity.current
    val style = look.style.comboButtonStyle
    val arrowInteraction = remember { MutableInteractionSource() }
    val shape = if (look.flat) RoundedCornerShape(metrics.fieldCornerRadius) else RectangleShape
    val focusRequester = remember { FocusRequester() }
    val popupFocusRequester = remember { FocusRequester() }
    var expanded by remember { mutableStateOf(false) }
    var controlFocused by remember { mutableStateOf(false) }
    var textFieldFocused by remember { mutableStateOf(false) }
    var controlWidth by remember { mutableStateOf<Dp?>(null) }
    var wasExpanded by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    val displayText = if (editable) {
        text
    } else {
        items.getOrNull(selectedIndex) ?: text
    }
    val focused = controlFocused || textFieldFocused || expanded
    val contentColor = if (enabled) colors.fieldForeground else colors.disabledForeground

    fun openPopup() {
        if (!enabled || items.isEmpty()) return
        expanded = true
    }

    fun togglePopup() {
        focusRequester.requestFocus()
        if (expanded) expanded = false else openPopup()
    }

    fun moveSelection(delta: Int) {
        if (items.isEmpty()) return
        val next = (selectedIndex + delta).coerceIn(items.indices)
        if (next != selectedIndex) onSelectedIndexChange(next)
    }

    fun handleClosedKey(event: KeyEvent, editing: Boolean): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        if (expanded) {
            if (event.key == Key.Escape) {
                expanded = false
                return true
            }
            return false
        }
        return when (event.key) {
            Key.Enter, Key.NumPadEnter -> {
                if (items.isEmpty()) {
                    false
                } else {
                    openPopup()
                    true
                }
            }

            Key.Spacebar -> {
                if (editing || items.isEmpty()) {
                    false
                } else {
                    openPopup()
                    true
                }
            }

            Key.DirectionDown, Key.NumPadDirectionDown -> {
                if (items.isEmpty()) {
                    false
                } else if (event.isAltPressed) {
                    openPopup()
                    true
                } else {
                    moveSelection(1)
                    true
                }
            }

            Key.DirectionUp, Key.NumPadDirectionUp -> {
                if (items.isEmpty()) {
                    false
                } else {
                    moveSelection(-1)
                    true
                }
            }

            else -> false
        }
    }

    LaunchedEffect(expanded) {
        if (expanded) {
            wasExpanded = true
        } else if (wasExpanded) {
            wasExpanded = false
            focusRequester.requestFocus()
        }
    }

    SwingTooltipArea(text = toolTipText, modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    controlWidth = with(density) { coordinates.size.width.toDp() }
                }
                .height(metrics.comboBoxHeight)
                .clip(shape)
                .background(if (look.flat) colors.fieldBackground else colors.controlBackground, shape)
                .swingDataFieldChrome(focused = focused, enabled = enabled)
                .then(if (editable) Modifier else Modifier.focusRequester(focusRequester))
                .onFocusChanged { controlFocused = it.isFocused }
                .onKeyEvent { event -> !editable && handleClosedKey(event, editing = false) }
                .focusable(enabled = enabled && !editable),
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (editable) {
                        BasicTextField(
                            value = text,
                            onValueChange = onTextChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp)
                                .focusRequester(focusRequester)
                                .onFocusChanged { textFieldFocused = it.isFocused }
                                .onKeyEvent { event -> handleClosedKey(event, editing = true) },
                            enabled = enabled,
                            textStyle = TextStyle(
                                color = contentColor,
                                fontSize = metrics.fontSize,
                                fontFamily = metrics.fontFamily,
                                fontWeight = metrics.fontWeight,
                            ),
                            singleLine = true,
                            cursorBrush = SolidColor(contentColor),
                        )
                    } else {
                        val activation = if (style == SwingComboButtonStyle.Classic) {
                            Modifier.clickable(enabled = enabled, onClick = ::togglePopup)
                        } else {
                            Modifier.clickable(
                                interactionSource = arrowInteraction, indication = null,
                                enabled = enabled, onClick = ::togglePopup,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(activation)
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            SwingText(
                                text = displayText,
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

                if (style == SwingComboButtonStyle.Classic || (editable && style != SwingComboButtonStyle.PairedChevrons)) {
                    Box(
                        modifier = Modifier
                            .width(if (look.flat) 1.dp else metrics.borderWidth)
                            .fillMaxHeight()
                            .background(if (look.flat) colors.fieldBorder else colors.controlShadow),
                    )
                }

                ComboArrowButton(
                    enabled = enabled,
                    editable = editable,
                    expanded = expanded,
                    interactionSource = arrowInteraction,
                    onClick = ::togglePopup,
                )
            }
        }

        val visibleRows = items.size.coerceAtLeast(1).coerceAtMost(maxVisibleRows.coerceAtLeast(1))
        val popupHeight = metrics.listRowHeight * visibleRows
        SwingPopup(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            placement = SwingPopupPlacement.Below,
            width = controlWidth,
            focusable = true,
            contentPadding = PaddingValues(2.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(popupHeight)
                    .background(if (look.flat) colors.popupBackground else colors.fieldBackground)
                    .verticalScroll(scrollState)
                    .focusRequester(popupFocusRequester)
                    .onKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                        when (event.key) {
                            Key.Escape -> {
                                expanded = false
                                true
                            }

                            Key.DirectionDown, Key.NumPadDirectionDown -> {
                                moveSelection(1)
                                true
                            }

                            Key.DirectionUp, Key.NumPadDirectionUp -> {
                                moveSelection(-1)
                                true
                            }

                            Key.Enter, Key.NumPadEnter -> {
                                expanded = false
                                true
                            }

                            else -> false
                        }
                    }
                    .focusable(),
            ) {
                LaunchedEffect(Unit) {
                    popupFocusRequester.requestFocus()
                }
                items.forEachIndexed { index, item ->
                    ComboItem(
                        text = item,
                        selected = index == selectedIndex,
                        enabled = enabled,
                        onClick = {
                            onSelectedIndexChange(index)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ComboItem(
    text: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val metrics = look.metrics
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val background = when {
        selected -> colors.selectionBackground
        hovered -> colors.menuHoverBackground
        else -> null
    }
    var modifier = Modifier
        .fillMaxWidth()
        .height(metrics.listRowHeight)
    if (background != null) {
        modifier = modifier.background(background)
    }
    Box(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        SwingText(
            text = text,
            modifier = Modifier.fillMaxWidth(),
            color = if (selected) colors.selectionForeground else colors.foreground,
            fontSize = metrics.fontSize,
            fontWeight = metrics.fontWeight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            softWrap = false,
        )
    }
}

@Composable
private fun ComboArrowButton(
    enabled: Boolean,
    editable: Boolean,
    expanded: Boolean,
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val metrics = look.metrics
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val style = look.style.comboButtonStyle
    val classic = style == SwingComboButtonStyle.Classic
    val paired = style == SwingComboButtonStyle.PairedChevrons
    val background = when {
        !classic -> SolidColor(if (editable && !paired && enabled) colors.fieldBackground.darken(0.02f) else Color.Transparent)
        look.flat -> SolidColor(
            when {
                enabled && pressed -> colors.buttonPressedBackground
                enabled && hovered -> colors.buttonHoverBackground
                else -> colors.controlBackground
            },
        )
        !enabled -> Brush.verticalGradient(
            listOf(colors.buttonBackground.lighten(0.04f), colors.buttonBackground.darken(0.03f)),
        )
        pressed -> Brush.verticalGradient(
            listOf(colors.buttonPressedBackground.lighten(0.03f), colors.buttonPressedBackground.darken(0.06f)),
        )
        hovered -> Brush.verticalGradient(
            0f to colors.buttonGradientStart.lighten(0.10f),
            0.32f to colors.buttonGradientHighlight,
            1f to colors.buttonGradientEnd.lighten(0.10f),
        )
        else -> Brush.verticalGradient(
            0f to colors.buttonGradientStart,
            0.32f to colors.buttonGradientHighlight,
            1f to colors.buttonGradientEnd,
        )
    }
    val arrowColor = when {
        !enabled -> colors.disabledForeground
        paired && pressed -> colors.selectionForeground.darken(0.25f)
        paired && hovered -> colors.selectionForeground.darken(0.15f)
        paired -> colors.selectionForeground
        !classic && !hovered && !pressed -> colors.icon
        else -> colors.foreground
    }
    Box(
        modifier = Modifier
            .width(if (classic) metrics.scrollBarWidth else metrics.comboBoxHeight)
            .fillMaxHeight()
            .background(background)
            .then(
                if (!classic || look.flat) Modifier else Modifier.drawBehind {
                    val stroke = 1.dp.toPx()
                    drawLine(colors.controlDarkShadow, Offset(0f, 0f), Offset(0f, size.height), stroke)
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        when (style) {
            SwingComboButtonStyle.PairedChevrons -> {
                Box(
                    Modifier.fillMaxSize().padding(3.dp)
                        .background(if (enabled) colors.accent else Color.Transparent, RoundedCornerShape(metrics.fieldCornerRadius)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (!editable) {
                        SwingGlyph(SwingGlyphKind.ChevronUp, arrowColor, Modifier.offset(y = (-3).dp), 12.dp, 1.5.dp)
                    }
                    SwingGlyph(
                        SwingGlyphKind.ChevronDown, arrowColor,
                        modifier = if (editable) Modifier else Modifier.offset(y = 3.dp),
                        size = 12.dp, strokeWidth = 1.5.dp,
                    )
                }
            }
            SwingComboButtonStyle.Chevron -> SwingArrow(down = true, color = arrowColor, size = 16.dp)
            SwingComboButtonStyle.Triangle -> SwingGlyph(SwingGlyphKind.TriangleDown, arrowColor, size = 16.dp)
            SwingComboButtonStyle.Classic -> if (look.flat) {
                SwingArrow(down = !expanded, color = arrowColor, size = 10.dp)
            } else {
                SwingGlyph(
                    kind = if (expanded) SwingGlyphKind.TriangleUp else SwingGlyphKind.TriangleDown,
                    color = arrowColor,
                    size = 8.dp,
                )
            }
        }
    }
}
