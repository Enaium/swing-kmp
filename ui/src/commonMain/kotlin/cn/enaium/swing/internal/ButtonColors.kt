package cn.enaium.swing.internal

import androidx.compose.runtime.Composable
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/** Foreground used by button labels, taking default-button themes into account. */
@Composable
internal fun buttonContentColor(isDefault: Boolean): androidx.compose.ui.graphics.Color {
    val look = LocalSwingLookAndFeel.current
    return if (isDefault && look.style.filledDefaultButtons) {
        look.colors.defaultButtonForeground
    } else {
        look.colors.foreground
    }
}
