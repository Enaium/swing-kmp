package cn.enaium.swing.components

import androidx.compose.foundation.background
import cn.enaium.swing.internal.SwingText
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.internal.SwingDialogShell
import cn.enaium.swing.internal.SwingGlyph
import cn.enaium.swing.internal.SwingGlyphKind
import cn.enaium.swing.internal.SwingHtmlText
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/** Icon/style of a Swing option pane. */
enum class JOptionPaneMessageType { Plain, Error, Information, Question, Warning }

/** Button set of a Swing option pane. */
enum class JOptionPaneOptionType { Default, YesNo, YesNoCancel, OkCancel, Ok }

/** The button that closed a Swing option pane. */
enum class JOptionPaneSelection { Ok, Yes, No, Cancel, Closed }

/**
 * A modal Swing option pane.
 *
 * The pane never blocks composition. The chosen button (or [JOptionPaneSelection.Closed]
 * when dismissed) and the current input text are delivered to [onResult].
 */
@Composable
fun JOptionPane(
    visible: Boolean,
    message: String,
    onResult: (selection: JOptionPaneSelection, input: String) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Message",
    messageType: JOptionPaneMessageType = JOptionPaneMessageType.Plain,
    optionType: JOptionPaneOptionType = JOptionPaneOptionType.Default,
    input: Boolean = false,
    initialValue: String = "",
) {
    if (!visible) return
    val look = LocalSwingLookAndFeel.current
    var inputValue by remember { mutableStateOf(initialValue) }
    LaunchedEffect(visible, initialValue) {
        if (visible) inputValue = initialValue
    }

    val options = when (optionType) {
        JOptionPaneOptionType.Default, JOptionPaneOptionType.Ok -> listOf(JOptionPaneSelection.Ok)
        JOptionPaneOptionType.OkCancel -> listOf(JOptionPaneSelection.Ok, JOptionPaneSelection.Cancel)
        JOptionPaneOptionType.YesNo -> listOf(JOptionPaneSelection.Yes, JOptionPaneSelection.No)
        JOptionPaneOptionType.YesNoCancel ->
            listOf(JOptionPaneSelection.Yes, JOptionPaneSelection.No, JOptionPaneSelection.Cancel)
    }

    fun finish(selection: JOptionPaneSelection) {
        onResult(selection, inputValue)
    }

    val defaultAction = {
        val default = when (optionType) {
            JOptionPaneOptionType.YesNo, JOptionPaneOptionType.YesNoCancel -> JOptionPaneSelection.Yes
            else -> JOptionPaneSelection.Ok
        }
        finish(default)
    }

    SwingDialogShell(
        visible = visible,
        onDismissRequest = { finish(JOptionPaneSelection.Closed) },
        title = title,
        width = 420.dp,
        modifier = modifier,
        onDefaultAction = defaultAction,
        actions = {
            options.forEach { selection ->
                JButton(
                    text = selection.label(),
                    onClick = { finish(selection) },
                    isDefault = selection == JOptionPaneSelection.Ok || selection == JOptionPaneSelection.Yes,
                    minWidth = 72.dp,
                )
            }
        },
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (messageType != JOptionPaneMessageType.Plain) {
                OptionPaneIcon(messageType)
            }
            androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                SwingHtmlText(
                    text = message,
                    color = look.colors.foreground,
                    modifier = Modifier.widthIn(min = 240.dp),
                )
                if (input) {
                    JTextField(
                        value = inputValue,
                        onValueChange = { inputValue = it },
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun OptionPaneIcon(type: JOptionPaneMessageType) {
    val look = LocalSwingLookAndFeel.current
    if (look.flat) {
        val color = when (type) {
            JOptionPaneMessageType.Error -> look.colors.error
            JOptionPaneMessageType.Warning -> look.colors.warning
            JOptionPaneMessageType.Information, JOptionPaneMessageType.Question -> look.colors.info
            JOptionPaneMessageType.Plain -> look.colors.icon
        }
        val glyph = when (type) {
            JOptionPaneMessageType.Error -> SwingGlyphKind.Error
            JOptionPaneMessageType.Warning -> SwingGlyphKind.Warning
            JOptionPaneMessageType.Information -> SwingGlyphKind.Info
            JOptionPaneMessageType.Question -> SwingGlyphKind.Question
            JOptionPaneMessageType.Plain -> SwingGlyphKind.Info
        }
        Box(
            Modifier
                .size(34.dp)
                .background(color.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            SwingGlyph(glyph, color, size = 24.dp, strokeWidth = 1.8.dp)
        }
        return
    }
    val shapeColor = when (type) {
        JOptionPaneMessageType.Error -> Color(0xFFF4B8B8)
        JOptionPaneMessageType.Warning -> Color(0xFFFFF3A6)
        JOptionPaneMessageType.Information, JOptionPaneMessageType.Question -> Color(0xFFB8CFE5)
        JOptionPaneMessageType.Plain -> look.colors.controlBackground
    }
    val borderColor = when (type) {
        JOptionPaneMessageType.Error -> Color(0xFFC94A4A)
        JOptionPaneMessageType.Warning -> Color(0xFFC8A000)
        JOptionPaneMessageType.Information, JOptionPaneMessageType.Question -> Color(0xFF6382BF)
        JOptionPaneMessageType.Plain -> look.colors.border
    }
    Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 2.dp.toPx()
            when (type) {
                JOptionPaneMessageType.Warning -> {
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width / 2f, 2.dp.toPx())
                        lineTo(size.width - 1.dp.toPx(), size.height - 2.dp.toPx())
                        lineTo(1.dp.toPx(), size.height - 2.dp.toPx())
                        close()
                    }
                    drawPath(path, shapeColor)
                    drawPath(path, borderColor, style = Stroke(stroke))
                }

                JOptionPaneMessageType.Plain -> Unit
                else -> {
                    drawCircle(shapeColor, radius = size.minDimension / 2f - stroke / 2f)
                    drawCircle(
                        borderColor,
                        radius = size.minDimension / 2f - stroke / 2f,
                        style = Stroke(stroke),
                    )
                }
            }
        }
        when (type) {
            JOptionPaneMessageType.Error -> SwingGlyph(
                kind = SwingGlyphKind.Cross,
                color = Color(0xFFA40000),
                size = 20.dp,
                strokeWidth = 3.dp,
            )

            JOptionPaneMessageType.Warning -> SwingText(
                text = "!",
                color = Color(0xFF6B4A00),
                fontSize = 20.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            )

            JOptionPaneMessageType.Information -> SwingText(
                text = "i",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            )

            JOptionPaneMessageType.Question -> SwingText(
                text = "?",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            )

            JOptionPaneMessageType.Plain -> Unit
        }
    }
}

private fun JOptionPaneSelection.label(): String = when (this) {
    JOptionPaneSelection.Ok -> "OK"
    JOptionPaneSelection.Yes -> "Yes"
    JOptionPaneSelection.No -> "No"
    JOptionPaneSelection.Cancel -> "Cancel"
    JOptionPaneSelection.Closed -> "Close"
}
