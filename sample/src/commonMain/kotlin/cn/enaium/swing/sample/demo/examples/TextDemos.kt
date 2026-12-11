package cn.enaium.swing.sample.demo.examples

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JEditorContentType
import cn.enaium.swing.components.JEditorPane
import cn.enaium.swing.components.JFormattedTextField
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JOptionPane
import cn.enaium.swing.components.JOptionPaneMessageType
import cn.enaium.swing.components.JOptionPaneOptionType
import cn.enaium.swing.components.JPasswordField
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JTextPane
import cn.enaium.swing.components.SwingMaskFormatter
import cn.enaium.swing.sample.gallery.DemoRow
import cn.enaium.swing.sample.gallery.DemoSection
import cn.enaium.swing.sample.gallery.HintText
import cn.enaium.swing.sample.gallery.LabeledRow
import cn.enaium.swing.sample.gallery.LocalGalleryStatus
import cn.enaium.swing.sample.gallery.OutputBox
import cn.enaium.swing.sample.gallery.ScrollableExample
import cn.enaium.swing.sample.gallery.toHexRgb
import cn.enaium.swing.theme.LocalSwingLookAndFeel

@Composable
fun TextFieldDemo() {
    val status = LocalGalleryStatus.current
    var text by remember { mutableStateOf("") }
    var echoes by remember { mutableIntStateOf(0) }
    var output by remember { mutableStateOf("Type something and press Echo.") }
    var placeholderValue by remember { mutableStateOf("") }

    ScrollableExample {
        DemoSection("JTextField") {
            LabeledRow("Editable:") {
                JTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f),
                    placeholder = "Type a message",
                    showClearButton = true,
                    toolTipText = "A regular editable JTextField",
                )
                JButton(
                    text = "Echo",
                    onClick = {
                        echoes++
                        output = if (text.isBlank()) {
                            "The field is empty. Nothing to echo."
                        } else {
                            "Echo $echoes: $text"
                        }
                        status.show("TextFieldDemo: echoed \"$text\"")
                    },
                )
            }
            LabeledRow("Placeholder:") {
                JTextField(
                    value = placeholderValue,
                    onValueChange = { placeholderValue = it },
                    modifier = Modifier.weight(1f),
                    placeholder = "Search…",
                    showClearButton = true,
                )
            }
            LabeledRow("Read only:") {
                JTextField(
                    value = "This value cannot be edited",
                    onValueChange = {},
                    modifier = Modifier.weight(1f),
                    editable = false,
                )
            }
            LabeledRow("Disabled:") {
                JTextField(
                    value = "Disabled field",
                    onValueChange = {},
                    modifier = Modifier.weight(1f),
                    enabled = false,
                )
            }
        }

        DemoSection("Output") {
            OutputBox(output, emphasis = true)
            JLabel("Characters entered: ${text.length}  ·  Echoes: $echoes")
            HintText("The Echo action copies the current field value into the output label and the status bar.")
        }
    }
}

@Composable
fun PasswordDemo() {
    val status = LocalGalleryStatus.current
    val colors = LocalSwingLookAndFeel.current.colors
    var password by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("Enter a password and choose Validate.") }

    fun validate() {
        checked = true
        result = when {
            password.isEmpty() -> "Password is empty. Type at least six characters."
            password.length < 6 -> "Too short: ${password.length} characters. Use at least six."
            password.any { it.isDigit() } -> "Accepted — ${password.length} characters and contains a digit."
            else -> "Accepted — ${password.length} characters. A digit would make it stronger."
        }
        status.show("PasswordDemo: ${if (password.length >= 6) "accepted" else "rejected"}")
    }

    ScrollableExample {
        DemoSection("JPasswordField") {
            LabeledRow("Password:") {
                JPasswordField(
                    value = password,
                    onValueChange = {
                        password = it
                        if (checked) checked = false
                    },
                    modifier = Modifier.weight(1f),
                    placeholder = "At least six characters",
                    showRevealButton = true,
                    toolTipText = "Use the eye button to reveal or hide the text",
                )
            }
            DemoRow {
                JButton("Validate", onClick = { validate() })
                JButton(
                    text = "Clear",
                    onClick = {
                        password = ""
                        checked = false
                        result = "Enter a password and choose Validate."
                        status.show("PasswordDemo: cleared")
                    },
                )
            }
            JLabel("Entered characters: ${password.length}")
        }

        DemoSection("Validation") {
            OutputBox(
                text = result,
                emphasis = checked,
            )
            if (checked) {
                JLabel(
                    text = if (password.length >= 6) "Validation passed" else "Validation failed",
                    color = if (password.length >= 6) colors.success else colors.error,
                )
            }
            HintText("The password value is always obscured unless the reveal affordance is active.")
        }
    }
}

@Composable
fun FormattedTextFieldDemo() {
    val status = LocalGalleryStatus.current
    val phoneFormatter = remember { SwingMaskFormatter("(###) ###-####") }
    val amountFormatter = remember { SwingMaskFormatter("\$###,###") }
    var phone by remember { mutableStateOf("5551234567") }
    var amount by remember { mutableStateOf("129900") }
    var note by remember { mutableStateOf("Literals are inserted automatically as you type.") }

    ScrollableExample {
        DemoSection("SwingMaskFormatter") {
            LabeledRow("Phone:") {
                JFormattedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    formatter = phoneFormatter,
                    modifier = Modifier.weight(1f),
                    placeholder = "(555) 123-4567",
                    toolTipText = "Mask: (###) ###-####",
                )
            }
            LabeledRow("Amount:") {
                JFormattedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    formatter = amountFormatter,
                    modifier = Modifier.weight(1f),
                    placeholder = "$129,900",
                    toolTipText = "Mask: \$###,###",
                )
            }
            DemoRow {
                JButton(
                    text = "Describe values",
                    onClick = {
                        note = "Raw phone payload: \"$phone\"  ·  formatted: ${phoneFormatter.format(phone)}"
                        status.show("FormattedTextFieldDemo: ${phoneFormatter.format(phone)} / ${amountFormatter.format(amount)}")
                    },
                )
                JButton(
                    text = "Reset",
                    onClick = {
                        phone = "5551234567"
                        amount = "129900"
                        note = "Literals are inserted automatically as you type."
                    },
                )
            }
        }

        DemoSection("Formatted result") {
            OutputBox(
                "Phone: ${phoneFormatter.format(phone).ifEmpty { "(empty)" }}\n" +
                    "Amount: ${amountFormatter.format(amount).ifEmpty { "(empty)" }}\n\n$note",
                emphasis = true,
            )
            HintText("The hoisted value contains the raw payload; only the field displays the mask.")
        }
    }
}

@Composable
fun TextAreaDemo() {
    val status = LocalGalleryStatus.current
    var text by remember {
        mutableStateOf(
            "JTextArea supports multiple lines, selection and scrolling.\n" +
                "Edit this text and watch the counts update.\n" +
                "Line wrap can be toggled below.",
        )
    }
    var lineWrap by remember { mutableStateOf(true) }
    var editable by remember { mutableStateOf(true) }

    val lines = if (text.isEmpty()) 0 else text.lines().size
    val words = text.split(Regex("\\s+")).count { it.isNotBlank() }
    val characters = text.length

    ScrollableExample {
        DemoSection("JTextArea") {
            JScrollPane(
                modifier = Modifier.fillMaxWidth().height(240.dp),
                content = {
                    JTextArea(
                        value = text,
                        onValueChange = { text = it },
                        modifier = Modifier.fillMaxWidth(),
                        editable = editable,
                        lineWrap = lineWrap,
                        rows = 8,
                        placeholder = "Type your notes here…",
                    )
                },
            )
            DemoRow {
                JCheckBox("Line wrap", lineWrap, { lineWrap = it })
                JCheckBox("Editable", editable, { editable = it })
                JButton(
                    text = "Append line",
                    onClick = {
                        text = text.trimEnd() + "\nAppended at ${words + 1} words."
                        status.show("TextAreaDemo: appended a line")
                    },
                    enabled = editable,
                )
            }
        }

        DemoSection("Live counts") {
            DemoRow(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(24.dp)) {
                JLabel("Lines: $lines")
                JLabel("Words: $words")
                JLabel("Characters: $characters")
            }
            HintText("Counts recompute from the hoisted text on every edit.")
        }
    }
}

@Composable
fun TextSamplerDemo() {
    val status = LocalGalleryStatus.current
    val colors = LocalSwingLookAndFeel.current.colors
    var name by remember { mutableStateOf("Swing developer") }
    var password by remember { mutableStateOf("kmp-swing") }
    var phone by remember { mutableStateOf("5559876543") }
    val phoneFormatter = remember { SwingMaskFormatter("(###) ###-####") }
    var notes by remember {
        mutableStateOf("The text sampler combines the text components from the Swing tutorial.")
    }
    var lastLink by remember { mutableStateOf("No link activated yet.") }
    val styledText = remember(colors.foreground, colors.info, colors.link) {
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.foreground)) {
                append("JTextPane · styled document\n")
            }
            withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = colors.info)) {
                append("Italic runs use the information colour.\n")
            }
            withStyle(SpanStyle(color = colors.link)) {
                append("A hyperlink-like blue run.\n")
            }
            append("Plain text inherits the active look and feel.")
        }
    }
    var showInfoPane by remember { mutableStateOf(false) }

    ScrollableExample {
        DemoSection("Text fields") {
            LabeledRow("Name:") {
                JTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.weight(1f),
                )
            }
            LabeledRow("Password:") {
                JPasswordField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.weight(1f),
                    showRevealButton = true,
                )
            }
            LabeledRow("Phone:") {
                JFormattedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    formatter = phoneFormatter,
                    modifier = Modifier.weight(1f),
                    placeholder = "(555) 123-4567",
                )
            }
            DemoRow {
                JButton(
                    text = "Show summary",
                    onClick = {
                        showInfoPane = true
                        status.show("TextSamplerDemo: summary opened")
                    },
                )
                HintText("Name: $name  ·  Phone: ${phoneFormatter.format(phone)}")
            }
        }

        DemoSection("JTextArea") {
            JScrollPane(
                modifier = Modifier.fillMaxWidth().height(105.dp),
                content = {
                    JTextArea(
                        value = notes,
                        onValueChange = { notes = it },
                        modifier = Modifier.fillMaxWidth(),
                        rows = 4,
                    )
                },
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)) {
            DemoSection("HTML JEditorPane", modifier = Modifier.weight(1f)) {
                JScrollPane(
                    modifier = Modifier.fillMaxWidth().height(145.dp),
                    content = {
                        JEditorPane(
                            text = """
                                <html><b>HTML editor pane</b><br>
                                Click <a href="https://docs.oracle.com/javase/tutorial/uiswing/">this link</a> to
                                open the Swing tutorial reference.<br>
                                Links are reported through the component callback.
                                </html>
                            """.trimIndent(),
                            contentType = JEditorContentType.Html,
                            onHyperlinkActivated = { link ->
                                lastLink = link
                                status.show("TextSamplerDemo: link $link")
                            },
                        )
                    },
                )
                HintText(lastLink)
            }
            DemoSection("JTextPane", modifier = Modifier.weight(1f)) {
                JScrollPane(
                    modifier = Modifier.fillMaxWidth().height(145.dp),
                    content = { JTextPane(text = styledText) },
                )
                HintText("Styled runs are described with AnnotatedString.")
            }
        }
    }

    JOptionPane(
        visible = showInfoPane,
        title = "Text sampler",
        message = "<html>Name: $name<br>Password: ${"•".repeat(password.length)}<br>Phone: ${phoneFormatter.format(phone)}</html>",
        messageType = JOptionPaneMessageType.Information,
        optionType = JOptionPaneOptionType.Ok,
        onResult = { _, _ -> showInfoPane = false },
    )
}

@Composable
fun HtmlDemo() {
    val status = LocalGalleryStatus.current
    val colors = LocalSwingLookAndFeel.current.colors
    var lastLink by remember { mutableStateOf("No link activated yet.") }
    var showHtmlPane by remember { mutableStateOf(false) }

    val editorHtml = remember(colors.link) {
        """
            <html><b>Using Swing Components</b><br>
            This editor pane renders the Swing HTML subset, including
            <i>italic</i>, <u>underline</u> and links.<br><br>
            Try the <a href="https://docs.oracle.com/javase/tutorial/uiswing/examples/components/">component examples</a>
            or the <a href="https://docs.oracle.com/javase/tutorial/uiswing/layout/">layout tutorial</a>.
            </html>
        """.trimIndent()
    }

    ScrollableExample {
        DemoSection("HTML labels and buttons") {
            JLabel(
                text = "<html><b>Bold</b> and <i>italic</i> in a JLabel<br>" +
                    "<u>Underlined text</u> with a line break</html>",
                maxLines = 4,
            )
            DemoRow {
                JButton(
                    text = "<html><b>HTML</b> <i>button</i></html>",
                    onClick = { status.show("HtmlDemo: HTML button pressed") },
                )
                JButton(
                    text = "Show HTML option pane",
                    onClick = { showHtmlPane = true },
                )
            }
        }

        DemoSection("HTML JEditorPane with links") {
            JScrollPane(
                modifier = Modifier.fillMaxWidth().height(190.dp),
                content = {
                    JEditorPane(
                        text = editorHtml,
                        contentType = JEditorContentType.Html,
                        onHyperlinkActivated = { link ->
                            lastLink = link
                            status.show("HtmlDemo: activated $link")
                        },
                    )
                },
            )
            OutputBox(lastLink, emphasis = true)
            HintText("Link anchors call onHyperlinkActivated. JOptionPane HTML is informational only.")
        }
    }

    JOptionPane(
        visible = showHtmlPane,
        title = "HTML Message",
        message = "<html><b>HTML in a JOptionPane</b><br>Labels and option panes share the HTML renderer.<br>" +
            "The interactive links live in the JEditorPane above.</html>",
        messageType = JOptionPaneMessageType.Information,
        optionType = JOptionPaneOptionType.Ok,
        onResult = { _, _ -> showHtmlPane = false },
    )
}
