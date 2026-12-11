package cn.enaium.swing.sample.demo.examples

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.components.Icon
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.sample.gallery.DemoRow
import cn.enaium.swing.sample.gallery.DemoSection
import cn.enaium.swing.sample.gallery.HintText
import cn.enaium.swing.sample.gallery.LocalGalleryStatus
import cn.enaium.swing.sample.gallery.OutputBox
import cn.enaium.swing.sample.gallery.SampleIcon
import cn.enaium.swing.sample.gallery.ScrollableExample
import cn.enaium.swing.sample.gallery.rememberSampleIcon
import cn.enaium.swing.theme.LocalSwingLookAndFeel


private val VectorStar: ImageVector = ImageVector.Builder(
    name = "VectorStar",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).path(fill = SolidColor(Color.Black)) {
    moveTo(12f, 2f)
    lineTo(15f, 8.5f)
    lineTo(22f, 9.5f)
    lineTo(17f, 14.3f)
    lineTo(18.3f, 21.5f)
    lineTo(12f, 18.1f)
    lineTo(5.7f, 21.5f)
    lineTo(7f, 14.3f)
    lineTo(2f, 9.5f)
    lineTo(9f, 8.5f)
    close()
}.build()

@Composable
fun ButtonDemo() {
    val status = LocalGalleryStatus.current
    val colors = LocalSwingLookAndFeel.current.colors
    val star = rememberSampleIcon(SampleIcon.Star)
    val check = rememberSampleIcon(SampleIcon.Check, colors.success)
    val heart = rememberSampleIcon(SampleIcon.Heart, colors.error)

    var leftClicks by remember { mutableIntStateOf(0) }
    var middleClicks by remember { mutableIntStateOf(0) }
    var rightClicks by remember { mutableIntStateOf(0) }
    var middleEnabled by remember { mutableStateOf(true) }
    var rightDefault by remember { mutableStateOf(true) }
    var lastAction by remember { mutableStateOf("No button has been pressed yet.") }

    fun press(name: String) {
        when (name) {
            "Left" -> leftClicks++
            "Middle" -> middleClicks++
            "Right" -> rightClicks++
        }
        lastAction = "$name button pressed. This is the Oracle ButtonDemo layout."
        status.show("ButtonDemo: $name pressed")
    }

    ScrollableExample {
        DemoSection("Buttons") {
            DemoRow {
                JButton(
                    text = {
                        Icon(painter = star, modifier = Modifier.size(16.dp))
                        JLabel("Left")
                    },
                    onClick = { press("Left") },
                    toolTipText = "Left button with a star icon",
                )
                JButton(
                    text = {
                        Icon(painter = check, modifier = Modifier.size(16.dp))
                        JLabel("Middle")
                    },
                    onClick = { press("Middle") },
                    enabled = middleEnabled,
                    toolTipText = if (middleEnabled) "The middle button is enabled" else "The middle button is disabled",
                )
                JButton(
                    text = {
                        Icon(painter = heart, modifier = Modifier.size(16.dp))
                        JLabel("Right")
                    },
                    onClick = { press("Right") },
                    isDefault = rightDefault,
                    toolTipText = "The default button follows the Enter key",
                )
            }
            DemoRow {
                JCheckBox(
                    text = "Middle button enabled",
                    checked = middleEnabled,
                    onCheckedChange = {
                        middleEnabled = it
                        status.show("ButtonDemo: middle button ${if (it) "enabled" else "disabled"}")
                    },
                )
                JCheckBox(
                    text = "Right is the default button",
                    checked = rightDefault,
                    onCheckedChange = { rightDefault = it },
                    toolTipText = "Default buttons are highlighted with a stronger border",
                )
                JButton(
                    text = "Reset",
                    onClick = {
                        leftClicks = 0
                        middleClicks = 0
                        rightClicks = 0
                        lastAction = "Counters reset."
                        status.show("ButtonDemo: counters reset")
                    },
                )
            }
            OutputBox(lastAction)
        }

        DemoSection("Click counts") {
            DemoRow(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                JLabel("Left: $leftClicks")
                JLabel("Middle: $middleClicks")
                JLabel("Right: $rightClicks")
            }
            HintText("Disable the middle button with the check box above; disabled buttons ignore clicks.")
        }
    }
}

@Composable
fun CheckBoxDemo() {
    val status = LocalGalleryStatus.current
    var chin by remember { mutableStateOf(false) }
    var glasses by remember { mutableStateOf(true) }
    var hair by remember { mutableStateOf(false) }
    var teeth by remember { mutableStateOf(true) }
    var disabled by remember { mutableStateOf(true) }

    val selected = buildList {
        if (chin) add("Chin")
        if (glasses) add("Glasses")
        if (hair) add("Hair")
        if (teeth) add("Teeth")
    }

    ScrollableExample {
        DemoSection("Check boxes are independent") {
            JCheckBox("Chin", chin, {
                chin = it
                status.show("CheckBoxDemo: Chin ${if (it) "checked" else "cleared"}")
            })
            JCheckBox("Glasses", glasses, {
                glasses = it
                status.show("CheckBoxDemo: Glasses ${if (it) "checked" else "cleared"}")
            })
            JCheckBox("Hair", hair, {
                hair = it
                status.show("CheckBoxDemo: Hair ${if (it) "checked" else "cleared"}")
            })
            JCheckBox("Teeth", teeth, {
                teeth = it
                status.show("CheckBoxDemo: Teeth ${if (it) "checked" else "cleared"}")
            })
            JCheckBox("Disabled (but checked)", disabled, { disabled = it }, enabled = false)
        }

        DemoSection("Selection summary") {
            OutputBox(
                if (selected.isEmpty()) {
                    "Nothing is selected. Check any box to update this summary."
                } else {
                    "Selected ${selected.size} of 4: ${selected.joinToString(", ")}."
                },
                emphasis = true,
            )
            HintText("Each check box keeps its own boolean state; there is no group behaviour.")
        }
    }
}

@Composable
fun RadioButtonDemo() {
    val status = LocalGalleryStatus.current
    val pets = remember { listOf("Bird", "Cat", "Dog", "Rabbit", "Pig") }
    val details = remember {
        mapOf(
            "Bird" to "Birds are social and enjoy a predictable routine.",
            "Cat" to "Cats are independent companions with a soft purr.",
            "Dog" to "Dogs are loyal, energetic and eager to please.",
            "Rabbit" to "Rabbits need room to hop and something safe to chew.",
            "Pig" to "Pigs are intelligent and surprisingly tidy.",
        )
    }
    var selected by remember { mutableIntStateOf(1) }

    ScrollableExample {
        DemoSection("Choose a pet") {
            DemoRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                pets.forEachIndexed { index, pet ->
                    JRadioButton(
                        text = pet,
                        selected = selected == index,
                        onSelectedChange = {
                            if (it) {
                                selected = index
                                status.show("RadioButtonDemo: selected $pet")
                            }
                        },
                    )
                }
            }
            JRadioButton(
                text = "Fish (disabled)",
                selected = false,
                onSelectedChange = {},
                enabled = false,
            )
        }

        DemoSection("Pet detail") {
            OutputBox(
                "I have a pet ${pets[selected]}.\n${details.getValue(pets[selected])}",
                emphasis = true,
            )
            HintText("Only one radio button in the group can be selected at a time.")
        }
    }
}

@Composable
fun LabelDemo() {
    val colors = LocalSwingLookAndFeel.current.colors
    val star = rememberSampleIcon(SampleIcon.Star)

    ScrollableExample {
        DemoSection("Alignment") {
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                background = colors.fieldBackground,
                border = SwingBorder.Line(colors.fieldBorder),
            ) {
                Column(Modifier.fillMaxWidth().padding(8.dp)) {
                    JLabel("Start-aligned", Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start)
                    JLabel("Center-aligned", Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally)
                    JLabel("End-aligned", Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End)
                }
            }
        }

        DemoSection("Icons and text position") {
            DemoRow(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                JLabel(text = {
                    JLabel("Icon on the right")
                    Icon(painter = star, modifier = Modifier.size(20.dp))
                })
                JLabel(text = {
                    Icon(painter = star, modifier = Modifier.size(20.dp))
                    JLabel("Icon on the left")
                })
                JLabel(text = {
                    JLabel("Larger icon")
                    Icon(painter = star, modifier = Modifier.size(28.dp))
                })
            }
            JLabel("Disabled label", enabled = false)
        }

        DemoSection("HTML and custom colour") {
            JLabel(
                text = "<html><b>HTML label</b><br><i>with</i> <u>markup</u>, a line break<br>and a second line.</html>",
                maxLines = 4,
            )
            JLabel(
                text = "Custom size and colour",
                color = colors.link,
                fontSize = 15.sp,
            )
        }
    }
}

@Composable
fun IconDemo() {
    val status = LocalGalleryStatus.current
    val colors = LocalSwingLookAndFeel.current.colors
    val entries = SampleIcon.entries

    ScrollableExample {
        DemoSection("Painter-drawn icons") {
            entries.chunked(4).forEach { rowIcons ->
                DemoRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    rowIcons.forEach { icon ->
                        Column(
                            modifier = Modifier.width(118.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Image(
                                painter = rememberSampleIcon(icon),
                                contentDescription = icon.name,
                                modifier = Modifier.size(28.dp),
                            )
                            JLabel(icon.name, fontSize = 11.sp, fontWeight = null)
                        }
                    }
                }
            }
            HintText("Icons are local Compose Painter implementations; no image resources or libraries are used.")
        }

        DemoSection("ImageVector icons") {
            DemoRow {
                Icon(
                    imageVector = VectorStar,
                    contentDescription = "Vector star",
                    modifier = Modifier.size(28.dp),
                    tint = colors.accent,
                )
                JLabel(text = {
                    JLabel("Label with a vector icon")
                    Icon(
                        imageVector = VectorStar,
                        modifier = Modifier.size(20.dp),
                        tint = colors.accent,
                    )
                })
                JButton(
                    text = {
                        Icon(
                            imageVector = VectorStar,
                            modifier = Modifier.size(16.dp),
                            tint = colors.accent,
                        )
                        JLabel("Vector")
                    },
                    onClick = { status.show("IconDemo: Vector pressed") },
                )
            }
            HintText("Icons and labels compose inside the text slot; the slot inherits the control's content color.")
        }

        DemoSection("Icons in labels and buttons") {
            JLabel(text = {
                Icon(
                    painter = rememberSampleIcon(SampleIcon.Folder),
                    modifier = Modifier.size(20.dp),
                )
                JLabel("Label with a folder icon")
            })
            DemoRow {
                JButton(
                    text = {
                        Icon(
                            painter = rememberSampleIcon(SampleIcon.Save, colors.success),
                            modifier = Modifier.size(16.dp),
                        )
                        JLabel("Save")
                    },
                    onClick = { status.show("IconDemo: Save pressed") },
                    toolTipText = "A button using the local Save icon",
                )
                JButton(
                    text = {
                        Icon(
                            painter = rememberSampleIcon(SampleIcon.Search, colors.info),
                            modifier = Modifier.size(16.dp),
                        )
                        JLabel("Search")
                    },
                    onClick = { status.show("IconDemo: Search pressed") },
                )
                JButton(
                    text = {
                        Icon(
                            painter = rememberSampleIcon(SampleIcon.Trash, colors.error),
                            modifier = Modifier.size(16.dp),
                        )
                        JLabel("Delete")
                    },
                    onClick = { status.show("IconDemo: Delete pressed") },
                )
            }
        }
    }
}
