package cn.enaium.swing.sample.demo.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JMenuBar
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JMenuModel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JRootPane
import cn.enaium.swing.sample.gallery.DemoRow
import cn.enaium.swing.sample.gallery.DemoSection
import cn.enaium.swing.sample.gallery.HintText
import cn.enaium.swing.sample.gallery.LocalGalleryStatus
import cn.enaium.swing.sample.gallery.OutputBox
import cn.enaium.swing.sample.gallery.ScrollableExample
import cn.enaium.swing.theme.LocalSwingLookAndFeel

@Composable
fun FrameDemo() {
    val status = LocalGalleryStatus.current
    val colors = LocalSwingLookAndFeel.current.colors
    var frameClosed by remember { mutableStateOf(false) }
    var frameCheck by remember { mutableStateOf(true) }
    var output by remember { mutableStateOf("Use the menu bar or the button inside the frame.") }

    fun say(message: String) {
        output = message
        status.show("FrameDemo: $message")
    }

    val menus = listOf(
        JMenuModel(
            title = "File",
            items = listOf(
                JMenuItemModel.Action("Say hello", { say("Hello from the frame") }, accelerator = "Ctrl+H"),
                JMenuItemModel.Action("Clear output", { say("Output cleared") }),
                JMenuItemModel.Separator,
                JMenuItemModel.Action("Close frame", { frameClosed = true }),
            ),
        ),
        JMenuModel(
            title = "Help",
            items = listOf(
                JMenuItemModel.Action("About this frame", { say("This is an embedded JFrame") }),
            ),
        ),
    )

    ScrollableExample {
        DemoSection("JFrame") {
            if (frameClosed) {
                JPanel(
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    background = colors.fieldBackground,
                    border = SwingBorder.Line(colors.fieldBorder),
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        JLabel("The frame was closed through its title-bar close button.")
                        JButton(
                            text = "Reopen frame",
                            onClick = {
                                frameClosed = false
                                output = "Frame reopened."
                                status.show("FrameDemo: frame reopened")
                            },
                        )
                    }
                }
            } else {
                JFrame(
                    modifier = Modifier.fillMaxWidth().height(430.dp),
                    title = "FrameDemo",
                    decorated = true,
                    closable = true,
                    onCloseRequest = {
                        frameClosed = true
                        status.show("FrameDemo: close requested")
                    },
                    menuBar = { JMenuBar(menus = menus) },
                ) {
                    JPanel(
                        modifier = Modifier.fillMaxSize(),
                        background = colors.background,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            JLabel("A JFrame surface with a decorated title bar", fontSize = 14.sp)
                            JLabel(
                                "This frame is embedded in the gallery page. It has a real menu bar " +
                                    "and its close button is provided by the frame chrome.",
                            )
                            JButton(
                                text = "Say hello",
                                onClick = { say("Hello from the frame content") },
                            )
                            JCheckBox(
                                text = "A check box inside the frame",
                                checked = frameCheck,
                                onCheckedChange = {
                                    frameCheck = it
                                    say("Check box changed to $it")
                                },
                            )
                            OutputBox(output, emphasis = true)
                            HintText("Close the frame with the title-bar close button, then reopen it.")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassPaneOverlay(onDismiss: () -> Unit) {
    val look = LocalSwingLookAndFeel.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(look.colors.accent.copy(alpha = 0.28f))
            .pointerInput(Unit) {
                detectTapGestures { }
            },
        contentAlignment = Alignment.Center,
    ) {
        JPanel(
            modifier = Modifier.fillMaxWidth(0.62f),
            background = look.colors.panelBackground,
            border = SwingBorder.Titled("Glass Pane"),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                JLabel("The glass pane is visible.", fontSize = 14.sp)
                JLabel("It covers the root pane content and intercepts pointer input.")
                JLabel("Only this button remains usable while the glass pane is installed.")
                JButton(
                    text = "Remove glass pane",
                    onClick = onDismiss,
                    isDefault = true,
                )
            }
        }
    }
}

@Composable
fun RootPaneDemo() {
    val status = LocalGalleryStatus.current
    val colors = LocalSwingLookAndFeel.current.colors
    var glassVisible by remember { mutableStateOf(false) }
    var contentCheck by remember { mutableStateOf(true) }
    var output by remember { mutableStateOf("Root pane content is interactive.") }

    fun report(message: String) {
        output = message
        status.show("GlassPaneDemo: $message")
    }

    val menus = listOf(
        JMenuModel(
            title = "View",
            items = listOf(
                JMenuItemModel.CheckBox(
                    text = "Glass pane visible",
                    checked = glassVisible,
                    onClick = { glassVisible = !glassVisible },
                ),
                JMenuItemModel.Action("Reset content", { report("Root pane reset") }),
            ),
        ),
        JMenuModel(
            title = "Help",
            items = listOf(
                JMenuItemModel.Action("What is a glass pane?", {
                    report("A glass pane is the topmost component of a JRootPane")
                }),
            ),
        ),
    )

    ScrollableExample {
        DemoSection("JRootPane") {
            JRootPane(
                modifier = Modifier.fillMaxWidth().height(430.dp),
                menuBar = { JMenuBar(menus = menus) },
                glassPane = if (glassVisible) {
                    { GlassPaneOverlay(onDismiss = { glassVisible = false }) }
                } else {
                    null
                },
            ) {
                JPanel(
                    modifier = Modifier.fillMaxSize(),
                    background = colors.panelBackground,
                    border = SwingBorder.Line(colors.border),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        JLabel("Root pane content", fontSize = 15.sp)
                        JLabel(
                            "The menu bar and this content live inside a JRootPane. " +
                                "A glass pane can be installed above both of them.",
                        )
                        DemoRow {
                            JButton(
                                text = "Content button",
                                onClick = { report("Content button pressed") },
                            )
                            JCheckBox(
                                text = "Content check box",
                                checked = contentCheck,
                                onCheckedChange = {
                                    contentCheck = it
                                    report("Content check box changed to $it")
                                },
                            )
                        }
                        OutputBox(output, emphasis = true)
                        JButton(
                            text = if (glassVisible) "Hide glass pane" else "Show glass pane",
                            onClick = {
                                glassVisible = !glassVisible
                                status.show("GlassPaneDemo: glass pane ${if (glassVisible) "shown" else "hidden"}")
                            },
                        )
                        HintText(
                            "While the glass pane is visible it covers the menu bar and content; " +
                                "only the button inside the overlay responds.",
                        )
                    }
                }
            }
        }
    }
}
