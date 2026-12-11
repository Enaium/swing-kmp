# Swing KMP

Swing KMP recreates familiar Java Swing controls such as `JButton`, `JTable` and `JTree` as Kotlin composables. Use the same UI on desktop (JVM), Android, iOS and the web (JS or Wasm). The default Metal/Ocean look has beveled buttons, square text fields and blue-gray selection highlights.

## Dependency

Add the Swing KMP library from Maven Central to your `commonMain` dependencies.

```kotlin
implementation("cn.enaium.swing:swing-kmp:1.0.1")
```

## Components

| Task | Controls and behavior |
| --- | --- |
| Collect input | Use buttons, checkboxes and radio buttons for actions and choices. `JComboBox` supports editable choices, `JSpinner` steps through numbers or a list, and `JSlider` selects a value along a range. |
| Edit and display text | Use `JTextField`, `JPasswordField` or `JFormattedTextField` for single-line input. `JTextArea` handles multiple lines, `JTextPane` displays styled text, and `JEditorPane` supports a subset of Swing HTML with clickable links. |
| Browse data | Select items in `JList`, edit cells in `JTable`, or expand branches in `JTree`. Place these controls in a `JScrollPane` to browse large data sets as rows come into view. |
| Organize a workspace | Use `JTabbedPane` to switch pages, `JSplitPane` for a draggable divider, and `JDesktopPane` with `JInternalFrame` for windows inside the application. Add commands through menus, toolbars and context menus. |
| Ask for a choice or show progress | `JOptionPane` returns a dialog choice through a callback. `JFileChooser` browses a file system supplied by your app, `JColorChooser` lets users pick a color, and `JProgressBar` shows progress with or without a known total. |

Buttons and labels accept a composable `text` slot. Place `Icon` next to `JLabel` in that slot to give a caption an icon. An `ImageVector` inherits the control’s text color. A `Painter` keeps its original colors. Set `tint` to choose a color for either one. [Button and icon examples](sample/src/commonMain/kotlin/cn/enaium/swing/sample/demo/examples/ButtonDemos.kt)

## Use a component

Keep the value in Compose state and update it in the control’s callback. In this ticket picker, the arrows change the quantity immediately. Typing a quantity and pressing Enter updates the same total.

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.theme.SwingTheme

@Composable
fun TicketPicker() {
    val quantity = remember { mutableIntStateOf(1) }
    SwingTheme {
        Column {
            JLabel("Tickets (€12 each)")
            JSpinner(
                value = quantity.intValue,
                onValueChange = { quantity.intValue = it },
                min = 1,
                max = 8,
            )
            JLabel("Total €${12 * quantity.intValue}")
        }
    }
}
```

## Choose a look and feel

Pass a preset such as `MetalDarkLookAndFeel` to `SwingTheme` to change all Swing controls inside it. `InstalledSwingLookAndFeels` includes Metal, Metal Dark, and light and dark styles for macOS, Windows and GTK. The optional **Swing KMP FlatLaf** package adds the FlatLaf theme collection.

## Explore the examples

The gallery includes 43 interactive demos based on Oracle’s Swing tutorials. Open `TableDemo` to edit cells and toggle grid lines, or `GridBagLayoutDemo` to explore how a form lays out controls. Use the gallery’s look-and-feel selector to compare the same screen across themes. [Kotlin examples](sample/src/commonMain/kotlin/cn/enaium/swing/sample/demo/examples) · [Oracle Swing examples](https://docs.oracle.com/javase/tutorial/uiswing/examples/components/index.html)

For focused examples of interactions such as keeping a table row selected while filtering, explore the companion **Swing KMP Tips** gallery.
