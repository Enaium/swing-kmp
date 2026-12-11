package cn.enaium.swing.internal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cn.enaium.swing.components.JButtonType
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.theme.darken
import cn.enaium.swing.theme.lighten
import cn.enaium.swing.theme.mix

internal data class SwingButtonColors(
    val brush: Brush,
    val border: Color,
    val content: Color,
    val borderWidth: Dp,
)

@Composable
internal fun swingButtonColors(
    enabled: Boolean,
    hovered: Boolean,
    pressed: Boolean,
    selected: Boolean,
    isDefault: Boolean,
): SwingButtonColors {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val filledDefault = isDefault && look.style.filledDefaultButtons
    val base = when {
        !enabled -> colors.buttonBackground
        selected -> colors.buttonPressedBackground
        pressed && isDefault -> colors.defaultButtonPressedBackground.takeOrElse {
            if (filledDefault) colors.defaultButtonBackground else colors.buttonPressedBackground
        }
        pressed -> colors.buttonPressedBackground
        hovered && isDefault -> colors.defaultButtonHoverBackground.takeOrElse {
            if (filledDefault) colors.defaultButtonBackground else colors.buttonHoverBackground
        }
        hovered -> colors.buttonHoverBackground
        filledDefault -> colors.defaultButtonBackground
        else -> colors.buttonBackground
    }
    val border = when {
        !enabled -> colors.border.mix(colors.buttonBackground, 0.45f)
        look.flat && isDefault -> colors.defaultButtonBorder
        hovered || pressed -> colors.buttonFocusedBorder
        else -> colors.buttonBorder
    }
    val content = when {
        !enabled -> colors.disabledForeground
        filledDefault -> colors.defaultButtonForeground
        selected -> colors.foreground
        else -> colors.foreground
    }
    val brush = if (!look.flat) {
        when {
            !enabled -> Brush.verticalGradient(
                0f to colors.buttonBackground.lighten(0.05f),
                0.35f to colors.buttonBackground.lighten(0.02f),
                1f to colors.buttonBackground.darken(0.03f),
            )

            pressed || selected -> Brush.verticalGradient(
                0f to colors.buttonPressedBackground.lighten(0.03f),
                1f to colors.buttonPressedBackground.darken(0.06f),
            )

            else -> {
                val hoverShift = if (hovered) 0.10f else 0f
                Brush.verticalGradient(
                    0f to colors.buttonGradientStart.lighten(hoverShift),
                    0.32f to colors.buttonGradientHighlight,
                    1f to colors.buttonGradientEnd.lighten(hoverShift),
                )
            }
        }
    } else {
        SolidColor(base)
    }
    val borderWidth = when {
        !look.flat -> 1.dp
        isDefault && !enabled -> 1.dp
        isDefault -> 1.dp
        hovered || pressed -> 1.dp
        else -> 1.dp
    }
    return SwingButtonColors(brush, border, content, borderWidth)
}

/**
 * Shared painting, focus, keyboard activation and click handling for
 * `JButton` and `JToggleButton`.
 */
@Composable
internal fun SwingButtonBase(
    enabled: Boolean,
    selected: Boolean = false,
    isDefault: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = LocalSwingLookAndFeel.current.metrics.buttonHeight,
    minWidth: Dp = 0.dp,
    horizontalPadding: Dp = LocalSwingLookAndFeel.current.metrics.buttonHorizontalPadding,
    contentAlignment: Alignment = Alignment.Center,
    type: JButtonType = JButtonType.Normal,
    content: @Composable BoxScope.() -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val visual = swingButtonColors(enabled, hovered, pressed, selected, isDefault)
    val shape = when (type) {
        JButtonType.Normal -> RoundedCornerShape(look.metrics.cornerRadius)
        JButtonType.Square -> RoundedCornerShape(0.dp)
        JButtonType.Round, JButtonType.Help -> CircleShape
    }
    val help = type == JButtonType.Help
    val helpSize = 22.dp + look.metrics.focusWidth * 2

    Box(
        modifier
            .height(if (help) helpSize else height)
            .widthIn(min = minWidth)
            .onKeyEvent { event ->
                if (!enabled) {
                    false
                } else if (
                    event.type == KeyEventType.KeyUp &&
                    (event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)
                ) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics {
                if (!enabled) disabled()
            }
            .then(if (help) {
                val focusBorder = if (enabled && focused && look.metrics.focusWidth > 0.dp) {
                    Modifier.border(look.metrics.focusWidth, look.colors.focusColor, shape)
                } else Modifier
                Modifier.wrapContentSize().size(helpSize).then(focusBorder).padding(look.metrics.focusWidth)
            } else Modifier)
            .background(visual.brush, shape)
            .border(visual.borderWidth, visual.border, shape)
            .drawBehind {
                if (!help && focused && enabled && look.metrics.focusWidth > 0.dp) {
                    val inset = 2.dp.toPx()
                    val stroke = look.metrics.focusWidth.toPx()
                    drawRoundRect(
                        color = look.colors.focusColor,
                        topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                        size = androidx.compose.ui.geometry.Size(
                            (size.width - inset * 2).coerceAtLeast(0f),
                            (size.height - inset * 2).coerceAtLeast(0f),
                        ),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                            (shape.topStart.toPx(size, this) - 1.dp.toPx()).coerceAtLeast(0f),
                        ),
                        style = Stroke(
                            width = stroke,
                            pathEffect = if (!look.flat) {
                                PathEffect.dashPathEffect(floatArrayOf(1.5f, 1.5f))
                            } else {
                                null
                            },
                        ),
                    )
                }
            }
            .then(if (help) Modifier else Modifier.padding(horizontal = horizontalPadding, vertical = 2.dp)),
        contentAlignment = if (help) Alignment.Center else contentAlignment,
        content = content,
    )
}
