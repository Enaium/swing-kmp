package cn.enaium.swing.sample.desktop

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import cn.enaium.swing.sample.App

fun main() = application {
    val state = rememberWindowState(size = DpSize(1280.dp, 860.dp))
    Window(
        onCloseRequest = ::exitApplication,
        title = "Swing KMP — Using Swing Components Examples",
        state = state,
    ) {
        App(showWindowChrome = false)
    }
}
