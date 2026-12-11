package cn.enaium.swing.sample.demo.examples

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JProgressBar
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.sample.gallery.DemoRow
import cn.enaium.swing.sample.gallery.DemoSection
import cn.enaium.swing.sample.gallery.HintText
import cn.enaium.swing.sample.gallery.LabeledRow
import cn.enaium.swing.sample.gallery.LocalGalleryStatus
import cn.enaium.swing.sample.gallery.OutputBox
import cn.enaium.swing.sample.gallery.ScrollableExample
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun SpinnerDemo() {
    val status = LocalGalleryStatus.current
    val months = remember { listOf("January", "February", "March", "April", "May", "June") }
    var number by remember { mutableIntStateOf(42) }
    var monthIndex by remember { mutableIntStateOf(2) }

    ScrollableExample {
        DemoSection("Numeric spinner") {
            LabeledRow("Quantity (0–100, step 5):") {
                JSpinner(
                    value = number,
                    onValueChange = {
                        number = it
                        status.show("SpinnerDemo: $it")
                    },
                    modifier = Modifier.width(110.dp),
                    min = 0,
                    max = 100,
                    step = 5,
                    toolTipText = "Use the arrows or type a number",
                )
                JLabel("Value: $number")
            }
        }

        DemoSection("List spinner") {
            LabeledRow("Month:") {
                JSpinner(
                    values = months,
                    selectedIndex = monthIndex,
                    onSelectedIndexChange = {
                        monthIndex = it
                        status.show("SpinnerDemo: ${months[it]}")
                    },
                    modifier = Modifier.width(180.dp),
                )
                JLabel("Selected: ${months[monthIndex]}")
            }
            DemoRow {
                JButton(
                    text = "Reset values",
                    onClick = {
                        number = 42
                        monthIndex = 2
                        status.show("SpinnerDemo: reset")
                    },
                )
            }
            OutputBox(
                "Number: $number\nMonth: ${months[monthIndex]} (index $monthIndex)",
                emphasis = true,
            )
        }
    }
}

@Composable
fun SliderDemo() {
    val status = LocalGalleryStatus.current
    var fps by remember { mutableIntStateOf(60) }
    var enabled by remember { mutableStateOf(true) }
    val delayMillis = (1000f / fps.coerceAtLeast(1)).roundToInt()

    ScrollableExample {
        DemoSection("Animation speed") {
            JSlider(
                value = fps,
                onValueChange = {
                    fps = it
                    status.show("SliderDemo: $it FPS")
                },
                modifier = Modifier.fillMaxWidth(),
                min = 1,
                max = 120,
                enabled = enabled,
                paintTicks = true,
                paintLabels = true,
                majorTickSpacing = 20,
                minorTickSpacing = 5,
                labelTable = mapOf(1 to "1", 30 to "30", 60 to "60", 90 to "90", 120 to "120"),
                toolTipText = "Drag to change the target frame rate",
            )
            DemoRow {
                JCheckBox("Slider enabled", enabled, { enabled = it })
                JButton(
                    text = "Reset to 60",
                    onClick = {
                        fps = 60
                        status.show("SliderDemo: reset to 60 FPS")
                    },
                )
            }
        }

        DemoSection("Live value") {
            OutputBox(
                "Target: $fps FPS\nFrame delay: $delayMillis ms\n" +
                    if (fps >= 100) "Smooth, high-refresh animation." else if (fps >= 40) "Smooth animation." else "Slow, deliberate animation.",
                emphasis = true,
            )
            HintText("Ticks are painted every 20 units with labels at 1, 30, 60, 90 and 120.")
        }
    }
}

@Composable
fun ProgressBarDemo() {
    val status = LocalGalleryStatus.current
    var progress by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var showIndeterminate by remember { mutableStateOf(true) }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        while (running && progress < 100) {
            delay(120)
            progress = (progress + 4).coerceAtMost(100)
        }
        if (progress >= 100) {
            running = false
            status.show("ProgressBarDemo: task complete")
        }
    }

    ScrollableExample {
        DemoSection("Determinate progress") {
            JProgressBar(
                value = progress,
                modifier = Modifier.fillMaxWidth(),
                min = 0,
                max = 100,
                stringPainted = true,
            )
            DemoRow {
                JButton(
                    text = if (running) "Stop" else "Start",
                    onClick = {
                        running = !running
                        if (running && progress >= 100) progress = 0
                        status.show("ProgressBarDemo: ${if (running) "started" else "paused"}")
                    },
                )
                JButton(
                    text = "Reset",
                    onClick = {
                        running = false
                        progress = 0
                        status.show("ProgressBarDemo: reset")
                    },
                )
                JLabel("State: ${if (running) "Running" else if (progress >= 100) "Complete" else "Paused"}")
            }
        }

        DemoSection("Indeterminate") {
            DemoRow {
                JCheckBox("Show indeterminate bar", showIndeterminate, { showIndeterminate = it })
            }
            if (showIndeterminate) {
                JProgressBar(
                    value = 0,
                    modifier = Modifier.fillMaxWidth(),
                    indeterminate = true,
                    stringPainted = true,
                    string = "Working…",
                    toolTipText = "An indeterminate progress bar for unknown duration",
                )
                HintText("The moving block runs continuously while the bar is composed.")
            }
        }

        DemoSection("Disabled variant") {
            JProgressBar(
                value = progress,
                modifier = Modifier.fillMaxWidth(),
                stringPainted = true,
                enabled = false,
            )
            HintText("Disabled progress bars keep their value but paint with muted colours.")
        }
    }
}
