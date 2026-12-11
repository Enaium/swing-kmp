package cn.enaium.swing.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import cn.enaium.swing.sample.gallery.GalleryApp
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingTheme

/**
 * Sample entry point.
 *
 * The default look and feel is stock Metal, matching plain Swing. The gallery
 * can switch to the native Metal Dark variant from its Look and Feel menu or
 * from the tool bar combo.
 */
@Composable
fun App(showWindowChrome: Boolean = true) {
    var lookAndFeel by remember { mutableStateOf(MetalLookAndFeel) }
    SwingTheme(lookAndFeel) {
        Box(
            Modifier
                .fillMaxSize()
                .background(LocalSwingLookAndFeel.current.colors.background)
                .safeDrawingPadding(),
        ) {
            GalleryApp(
                lookAndFeel = lookAndFeel,
                onLookAndFeelChange = { lookAndFeel = it },
                showWindowChrome = showWindowChrome,
            )
        }
    }
}
