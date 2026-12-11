package cn.enaium.swing.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingFieldFrame
import cn.enaium.swing.internal.SwingGlyph
import cn.enaium.swing.internal.SwingGlyphKind
import cn.enaium.swing.internal.SwingPasswordVisualTransformation
import cn.enaium.swing.internal.SwingSingleLineInput
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.internal.swingFieldTextStyle
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A Swing-compatible password field.
 *
 * The value stays in plain text in the hoisted state; only the rendering is
 * masked. [echoChar] controls the mask character and [showRevealButton] adds
 * the Swing eye toggle.
 */
@Composable
fun JPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    editable: Boolean = true,
    placeholder: String? = null,
    echoChar: Char = '•',
    showRevealButton: Boolean = false,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    var focused by remember { mutableStateOf(false) }
    var revealed by remember { mutableStateOf(false) }
    val textStyle = swingFieldTextStyle(enabled)
    val transformation = remember(echoChar, revealed) {
        if (revealed) {
            VisualTransformation.None
        } else {
            SwingPasswordVisualTransformation(echoChar)
        }
    }

    SwingTooltipArea(toolTipText, modifier) {
        SwingFieldFrame(
            enabled = enabled,
            focused = focused,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SwingSingleLineInput(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.weight(1f),
                    enabled = enabled,
                    editable = editable,
                    placeholder = placeholder,
                    textStyle = textStyle,
                    visualTransformation = transformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    onFocusChanged = { focused = it },
                )
                if (showRevealButton) {
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .then(
                                if (enabled) {
                                    Modifier.pointerInput(Unit) {
                                        detectTapGestures { revealed = !revealed }
                                    }
                                } else {
                                    Modifier
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        SwingGlyph(
                            kind = if (revealed) SwingGlyphKind.EyeOff else SwingGlyphKind.Eye,
                            color = if (enabled) colors.foreground else colors.disabledForeground,
                            size = 14.dp,
                        )
                    }
                }
            }
        }
    }
}
