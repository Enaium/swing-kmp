package cn.enaium.swing.sample.demo.examples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JColorChooser
import cn.enaium.swing.components.JColorChooserDialog
import cn.enaium.swing.components.JDialog
import cn.enaium.swing.components.JFileChooser
import cn.enaium.swing.components.JFileChooserMode
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JOptionPane
import cn.enaium.swing.components.JOptionPaneMessageType
import cn.enaium.swing.components.JOptionPaneOptionType
import cn.enaium.swing.components.JOptionPaneSelection
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JWindow
import cn.enaium.swing.sample.gallery.ColorSwatch
import cn.enaium.swing.sample.gallery.DemoRow
import cn.enaium.swing.sample.gallery.DemoSection
import cn.enaium.swing.sample.gallery.HintText
import cn.enaium.swing.sample.gallery.LabeledRow
import cn.enaium.swing.sample.gallery.LocalGalleryStatus
import cn.enaium.swing.sample.gallery.OutputBox
import cn.enaium.swing.sample.gallery.ScrollableExample
import cn.enaium.swing.sample.gallery.demoSampleFileSystem
import cn.enaium.swing.sample.gallery.toHexRgb
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import kotlin.math.roundToInt

private fun selectionLabel(selection: JOptionPaneSelection): String = when (selection) {
    JOptionPaneSelection.Ok -> "OK"
    JOptionPaneSelection.Yes -> "Yes"
    JOptionPaneSelection.No -> "No"
    JOptionPaneSelection.Cancel -> "Cancel"
    JOptionPaneSelection.Closed -> "Closed"
}

@Composable
fun OptionPaneDemo() {
    val status = LocalGalleryStatus.current
    var visible by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("Message") }
    var message by remember { mutableStateOf("") }
    var messageType by remember { mutableStateOf(JOptionPaneMessageType.Information) }
    var optionType by remember { mutableStateOf(JOptionPaneOptionType.Ok) }
    var input by remember { mutableStateOf(false) }
    var initialValue by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("No option pane has been closed yet.") }

    var customVisible by remember { mutableStateOf(false) }
    var customName by remember { mutableStateOf("Swing KMP") }

    fun open(
        newTitle: String,
        newMessage: String,
        type: JOptionPaneMessageType,
        options: JOptionPaneOptionType,
        wantsInput: Boolean = false,
        initial: String = "",
    ) {
        title = newTitle
        message = newMessage
        messageType = type
        optionType = options
        input = wantsInput
        initialValue = initial
        visible = true
    }

    ScrollableExample {
        DemoSection("Message types") {
            DemoRow {
                JButton(
                    text = "Information",
                    onClick = {
                        open(
                            "Information",
                            "This is an information message from JOptionPane.",
                            JOptionPaneMessageType.Information,
                            JOptionPaneOptionType.Ok,
                        )
                    },
                )
                JButton(
                    text = "Question",
                    onClick = {
                        open(
                            "Question",
                            "Do you want to continue with the Swing examples?",
                            JOptionPaneMessageType.Question,
                            JOptionPaneOptionType.YesNo,
                        )
                    },
                )
                JButton(
                    text = "Warning",
                    onClick = {
                        open(
                            "Warning",
                            "This action cannot be undone.",
                            JOptionPaneMessageType.Warning,
                            JOptionPaneOptionType.OkCancel,
                        )
                    },
                )
                JButton(
                    text = "Error",
                    onClick = {
                        open(
                            "Error",
                            "The file could not be read. Check the path and try again.",
                            JOptionPaneMessageType.Error,
                            JOptionPaneOptionType.Ok,
                        )
                    },
                )
            }
            DemoRow {
                JButton(
                    text = "Plain",
                    onClick = {
                        open(
                            "Plain message",
                            "An option pane with no message icon.",
                            JOptionPaneMessageType.Plain,
                            JOptionPaneOptionType.Default,
                        )
                    },
                )
                JButton(
                    text = "Yes / No",
                    onClick = {
                        open(
                            "Choose",
                            "Save the document before closing?",
                            JOptionPaneMessageType.Question,
                            JOptionPaneOptionType.YesNo,
                        )
                    },
                )
                JButton(
                    text = "OK / Cancel",
                    onClick = {
                        open(
                            "Confirm",
                            "Apply the new settings?",
                            JOptionPaneMessageType.Question,
                            JOptionPaneOptionType.OkCancel,
                        )
                    },
                )
                JButton(
                    text = "Input",
                    onClick = {
                        open(
                            "Input",
                            "Enter a project name:",
                            JOptionPaneMessageType.Question,
                            JOptionPaneOptionType.OkCancel,
                            wantsInput = true,
                            initial = "Swing KMP",
                        )
                    },
                )
            }
        }

        DemoSection("Custom JDialog") {
            DemoRow {
                JButton(
                    text = "Show custom dialog",
                    onClick = { customVisible = true },
                )
                HintText("A JDialog with ordinary Swing content and its own buttons.")
            }
        }

        DemoSection("Result") {
            OutputBox(result, emphasis = true)
        }
    }

    JOptionPane(
        visible = visible,
        title = title,
        message = message,
        messageType = messageType,
        optionType = optionType,
        input = input,
        initialValue = initialValue,
        onResult = { selection, inputValue ->
            visible = false
            result = buildString {
                append("Selection: ${selectionLabel(selection)}")
                if (input) append("  ·  Input: \"$inputValue\"")
                append("  ·  Option type: ${optionType.name}")
            }
            status.show("OptionPaneDemo: ${selectionLabel(selection)}")
        },
    )

    JDialog(
        visible = customVisible,
        onDismissRequest = { customVisible = false },
        title = "Custom Dialog",
        width = 430.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            JLabel("This content belongs to a JDialog, not JOptionPane.")
            JLabel("Enter a name for the gallery:")
            JTextField(
                value = customName,
                onValueChange = { customName = it },
                modifier = Modifier.fillMaxWidth(),
                showClearButton = true,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                JButton(
                    text = "Cancel",
                    onClick = { customVisible = false },
                )
                JButton(
                    text = "OK",
                    onClick = {
                        customVisible = false
                        result = "Custom dialog accepted: \"$customName\""
                        status.show("OptionPaneDemo: custom dialog accepted")
                    },
                    isDefault = true,
                )
            }
        }
    }
}

@Composable
fun DialogDemo() {
    val status = LocalGalleryStatus.current
    var dialogVisible by remember { mutableStateOf(false) }
    var windowVisible by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("Swing developer") }
    var result by remember { mutableStateOf("No dialog has been accepted yet.") }

    ScrollableExample {
        DemoSection("JDialog") {
            DemoRow {
                JButton("Show dialog", onClick = { dialogVisible = true })
                JButton(
                    text = "Show JWindow",
                    onClick = { windowVisible = true },
                )
            }
            HintText("JDialog paints a Swing title bar with a close affordance; JWindow has no decorations.")
            OutputBox(result, emphasis = true)
        }

        DemoSection("Dialog or window state") {
            JLabel("Dialog visible: $dialogVisible")
            JLabel("Window visible: $windowVisible")
        }
    }

    JDialog(
        visible = dialogVisible,
        onDismissRequest = { dialogVisible = false },
        title = "DialogDemo",
        width = 460.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            JLabel("This is a real JDialog with custom content.")
            LabeledRow("Name:") {
                JTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.weight(1f),
                )
            }
            JLabel("The dialog is resizable and scrolls if its content grows.")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                JButton("Cancel", onClick = { dialogVisible = false })
                JButton(
                    text = "OK",
                    onClick = {
                        dialogVisible = false
                        result = "Accepted from JDialog: \"$name\""
                        status.show("DialogDemo: accepted \"$name\"")
                    },
                    isDefault = true,
                )
            }
        }
    }

    JWindow(
        visible = windowVisible,
        onDismissRequest = { windowVisible = false },
        width = 380.dp,
    ) {
        JPanel(
            modifier = Modifier.fillMaxWidth(),
            background = LocalSwingLookAndFeel.current.colors.panelBackground,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                JLabel("JWindow", fontSize = 14.sp)
                JLabel("A lightweight window with content and no title bar.")
                JLabel("Dismiss it with the button below.")
                JButton(
                    text = "Dismiss",
                    onClick = {
                        windowVisible = false
                        result = "JWindow dismissed."
                        status.show("DialogDemo: window dismissed")
                    },
                )
            }
        }
    }
}

@Composable
fun ColorChooserDemo() {
    val status = LocalGalleryStatus.current
    val colors = LocalSwingLookAndFeel.current.colors
    var color by remember { mutableStateOf(colors.accent) }
    var dialogVisible by remember { mutableStateOf(false) }

    ScrollableExample {
        DemoSection("Embedded JColorChooser") {
            JColorChooser(
                color = color,
                onColorChange = { color = it },
                modifier = Modifier.fillMaxWidth().height(310.dp),
            )
        }

        DemoSection("Selected colour") {
            ColorSwatch(
                color = color,
                modifier = Modifier.fillMaxWidth().height(64.dp),
            )
            JLabel(
                "Hex: ${color.toHexRgb()}  ·  " +
                    "R ${(color.red * 255).roundToInt()}  " +
                    "G ${(color.green * 255).roundToInt()}  " +
                    "B ${(color.blue * 255).roundToInt()}",
            )
            DemoRow {
                JButton(
                    text = "Choose colour…",
                    onClick = { dialogVisible = true },
                )
                JButton(
                    text = "Reset",
                    onClick = {
                        color = colors.accent
                        status.show("ColorChooserDemo: reset to the theme accent")
                    },
                )
            }
            HintText("The embedded chooser and the dialog both report the selected Color.")
        }
    }

    JColorChooserDialog(
        visible = dialogVisible,
        initialColor = color,
        onDismissRequest = { dialogVisible = false },
        onColorSelected = {
            color = it
            dialogVisible = false
            status.show("ColorChooserDemo: selected ${it.toHexRgb()}")
        },
    )
}

@Composable
fun FileChooserDemo() {
    val status = LocalGalleryStatus.current
    val fileSystem = remember { demoSampleFileSystem() }
    var visible by remember { mutableStateOf(false) }
    var mode by remember { mutableStateOf(JFileChooserMode.Open) }
    var multiple by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("No file chooser has been used yet.") }
    var approved by remember { mutableStateOf(false) }

    fun show(newMode: JFileChooserMode) {
        mode = newMode
        visible = true
    }

    ScrollableExample {
        DemoSection("MemoryFileChooserFileSystem") {
            DemoRow {
                JButton("Open…", onClick = { show(JFileChooserMode.Open) })
                JButton("Save…", onClick = { show(JFileChooserMode.Save) })
                JButton("Select Folder…", onClick = { show(JFileChooserMode.SelectDirectory) })
            }
            JCheckBox(
                text = "Allow multiple files when opening",
                checked = multiple,
                onCheckedChange = { multiple = it },
            )
            HintText(
                "The chooser traverses an in-memory tree: Documents, Projects, Images and Notes. " +
                    "Directories open on activation and files are selected before approval.",
            )
        }

        DemoSection("Result") {
            OutputBox(result, emphasis = true)
            JLabel("Last mode: ${mode.name}")
        }
    }

    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = {
            visible = false
            if (!approved) result = "File chooser dismissed."
            approved = false
        },
        onApprove = { files ->
            approved = true
            visible = false
            val verb = when (mode) {
                JFileChooserMode.Open -> "Opened"
                JFileChooserMode.Save -> "Saved"
                JFileChooserMode.SelectDirectory -> "Selected folder"
            }
            result = "$verb: ${files.joinToString(", ") { it.path }}"
            status.show("FileChooserDemo: $verb ${files.size} item(s)")
        },
        title = when (mode) {
            JFileChooserMode.Open -> "Open File"
            JFileChooserMode.Save -> "Save File"
            JFileChooserMode.SelectDirectory -> "Select Folder"
        },
        mode = mode,
        multiSelection = multiple && mode == JFileChooserMode.Open,
        initialDirectory = fileSystem.homePath,
        initialFileName = if (mode == JFileChooserMode.Save) "gallery-report.txt" else "",
    )
}
