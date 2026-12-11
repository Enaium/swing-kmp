package cn.enaium.swing.sample.gallery

import androidx.compose.runtime.Composable
import cn.enaium.swing.sample.demo.examples.BorderDemo
import cn.enaium.swing.sample.demo.examples.ButtonDemo
import cn.enaium.swing.sample.demo.examples.CheckBoxDemo
import cn.enaium.swing.sample.demo.examples.ColorChooserDemo
import cn.enaium.swing.sample.demo.examples.ComboBoxDemo
import cn.enaium.swing.sample.demo.examples.DialogDemo
import cn.enaium.swing.sample.demo.examples.FileChooserDemo
import cn.enaium.swing.sample.demo.examples.FormattedTextFieldDemo
import cn.enaium.swing.sample.demo.examples.FrameDemo
import cn.enaium.swing.sample.demo.examples.HtmlDemo
import cn.enaium.swing.sample.demo.examples.IconDemo
import cn.enaium.swing.sample.demo.examples.InternalFrameDemo
import cn.enaium.swing.sample.demo.examples.LabelDemo
import cn.enaium.swing.sample.demo.examples.BorderLayoutDemo
import cn.enaium.swing.sample.demo.examples.BoxLayoutDemo
import cn.enaium.swing.sample.demo.examples.CardLayoutDemo
import cn.enaium.swing.sample.demo.examples.FlowLayoutDemo
import cn.enaium.swing.sample.demo.examples.GridBagLayoutDemo
import cn.enaium.swing.sample.demo.examples.GridLayoutDemo
import cn.enaium.swing.sample.demo.examples.GroupLayoutDemo
import cn.enaium.swing.sample.demo.examples.LayeredPaneDemo
import cn.enaium.swing.sample.demo.examples.OverlayLayoutDemo
import cn.enaium.swing.sample.demo.examples.SpringLayoutDemo
import cn.enaium.swing.sample.demo.examples.ListDemo
import cn.enaium.swing.sample.demo.examples.MenuDemo
import cn.enaium.swing.sample.demo.examples.OptionPaneDemo
import cn.enaium.swing.sample.demo.examples.PasswordDemo
import cn.enaium.swing.sample.demo.examples.PopupMenuDemo
import cn.enaium.swing.sample.demo.examples.ProgressBarDemo
import cn.enaium.swing.sample.demo.examples.RadioButtonDemo
import cn.enaium.swing.sample.demo.examples.RootPaneDemo
import cn.enaium.swing.sample.demo.examples.ScrollPaneDemo
import cn.enaium.swing.sample.demo.examples.SliderDemo
import cn.enaium.swing.sample.demo.examples.SplitPaneDemo
import cn.enaium.swing.sample.demo.examples.SpinnerDemo
import cn.enaium.swing.sample.demo.examples.TabbedPaneDemo
import cn.enaium.swing.sample.demo.examples.TableDemo
import cn.enaium.swing.sample.demo.examples.TextAreaDemo
import cn.enaium.swing.sample.demo.examples.TextFieldDemo
import cn.enaium.swing.sample.demo.examples.TextSamplerDemo
import cn.enaium.swing.sample.demo.examples.ToolBarDemo
import cn.enaium.swing.sample.demo.examples.ToolTipDemo
import cn.enaium.swing.sample.demo.examples.TreeDemo

/** Navigator group headings, mirroring the sections of Oracle's example index. */
enum class DemoCategory(val heading: String) {
    Buttons("Buttons & Labels"),
    Text("Text Components"),
    Data("Lists, Tables & Trees"),
    Values("Values & Progress"),
    Containers("Containers"),
    Layouts("Layout Managers"),
    Menus("Menus, Popups & Borders"),
    Dialogs("Dialogs & Choosers"),
    Frames("Frames & Windows"),
}

/** One entry in the gallery navigator and its content composable. */
data class DemoEntry(
    val id: String,
    val title: String,
    val category: DemoCategory,
    val description: String,
    val content: @Composable () -> Unit,
)

/**
 * The complete gallery, in navigator order.
 *
 * Every name matches the corresponding Oracle "Using Swing Components"
 * example; the panels are interactive recreations built with Swing KMP.
 */
val demoEntries: List<DemoEntry> = listOf(
    DemoEntry(
        id = "button",
        title = "ButtonDemo",
        category = DemoCategory.Buttons,
        description = "Icon-enabled buttons, a default button, enabled/disabled states and click feedback.",
    ) { ButtonDemo() },
    DemoEntry(
        id = "check-box",
        title = "CheckBoxDemo",
        category = DemoCategory.Buttons,
        description = "Independent check boxes with a live selection summary.",
    ) { CheckBoxDemo() },
    DemoEntry(
        id = "radio-button",
        title = "RadioButtonDemo",
        category = DemoCategory.Buttons,
        description = "A button group driven radio selection and a live detail panel.",
    ) { RadioButtonDemo() },
    DemoEntry(
        id = "label",
        title = "LabelDemo",
        category = DemoCategory.Buttons,
        description = "Label alignment, icon placement, HTML text and disabled labels.",
    ) { LabelDemo() },
    DemoEntry(
        id = "icon",
        title = "IconDemo",
        category = DemoCategory.Buttons,
        description = "Painter-drawn icons used in labels and buttons without image assets.",
    ) { IconDemo() },
    DemoEntry(
        id = "text-field",
        title = "TextFieldDemo",
        category = DemoCategory.Text,
        description = "Editable, placeholder, read-only and disabled text fields.",
    ) { TextFieldDemo() },
    DemoEntry(
        id = "password",
        title = "PasswordDemo",
        category = DemoCategory.Text,
        description = "A password field with reveal affordance and validation feedback.",
    ) { PasswordDemo() },
    DemoEntry(
        id = "formatted-text-field",
        title = "FormattedTextFieldDemo",
        category = DemoCategory.Text,
        description = "SwingMaskFormatter phone and amount fields with a formatted result.",
    ) { FormattedTextFieldDemo() },
    DemoEntry(
        id = "text-area",
        title = "TextAreaDemo",
        category = DemoCategory.Text,
        description = "An editable multi-line text area with live word and line counts.",
    ) { TextAreaDemo() },
    DemoEntry(
        id = "text-sampler",
        title = "TextSamplerDemo",
        category = DemoCategory.Text,
        description = "Text field, password, formatted field, text area, HTML editor and styled text pane together.",
    ) { TextSamplerDemo() },
    DemoEntry(
        id = "html",
        title = "HtmlDemo",
        category = DemoCategory.Text,
        description = "HTML in labels, buttons, editor panes and option panes with link activation.",
    ) { HtmlDemo() },
    DemoEntry(
        id = "combo-box",
        title = "ComboBoxDemo",
        category = DemoCategory.Data,
        description = "Read-only and editable combo boxes with dependent detail text.",
    ) { ComboBoxDemo() },
    DemoEntry(
        id = "list",
        title = "ListDemo",
        category = DemoCategory.Data,
        description = "Single and multiple selection lists with alternating row styling.",
    ) { ListDemo() },
    DemoEntry(
        id = "table",
        title = "TableDemo",
        category = DemoCategory.Data,
        description = "An editable table with selection, headers, grid lines and alternating rows.",
    ) { TableDemo() },
    DemoEntry(
        id = "tree",
        title = "TreeDemo",
        category = DemoCategory.Data,
        description = "An expandable tree with controlled expansion and selection summaries.",
    ) { TreeDemo() },
    DemoEntry(
        id = "spinner",
        title = "SpinnerDemo",
        category = DemoCategory.Values,
        description = "Numeric and list spinners with live values.",
    ) { SpinnerDemo() },
    DemoEntry(
        id = "slider",
        title = "SliderDemo",
        category = DemoCategory.Values,
        description = "A ticked, labelled slider showing a live FPS value and delay.",
    ) { SliderDemo() },
    DemoEntry(
        id = "progress-bar",
        title = "ProgressBarDemo",
        category = DemoCategory.Values,
        description = "Animated determinate progress, an indeterminate bar and a disabled variant.",
    ) { ProgressBarDemo() },
    DemoEntry(
        id = "tabbed-pane",
        title = "TabbedPaneDemo",
        category = DemoCategory.Containers,
        description = "Tab placement, closable tabs and adding or closing tabs.",
    ) { TabbedPaneDemo() },
    DemoEntry(
        id = "split-pane",
        title = "SplitPaneDemo",
        category = DemoCategory.Containers,
        description = "Horizontal and vertical split panes with draggable dividers.",
    ) { SplitPaneDemo() },
    DemoEntry(
        id = "scroll-pane",
        title = "ScrollPaneDemo",
        category = DemoCategory.Containers,
        description = "A large surface demonstrating scroll bar policies and viewport scrolling.",
    ) { ScrollPaneDemo() },
    DemoEntry(
        id = "tool-bar",
        title = "ToolBarDemo",
        category = DemoCategory.Containers,
        description = "Horizontal and vertical tool bars with tooltips and separators.",
    ) { ToolBarDemo() },
    DemoEntry(
        id = "internal-frame",
        title = "InternalFrameDemo",
        category = DemoCategory.Containers,
        description = "A desktop pane with movable, resizable internal frames that close and reopen.",
    ) { InternalFrameDemo() },
    DemoEntry(
        id = "layered-pane",
        title = "LayeredPaneDemo",
        category = DemoCategory.Containers,
        description = "Overlapping layers with ordering controls and a JLayer overlay.",
    ) { LayeredPaneDemo() },
    DemoEntry(
        id = "border-layout",
        title = "BorderLayoutDemo",
        category = DemoCategory.Layouts,
        description = "North, South, East, West and Center regions with a live gap control.",
    ) { BorderLayoutDemo() },
    DemoEntry(
        id = "box-layout",
        title = "BoxLayoutDemo",
        category = DemoCategory.Layouts,
        description = "Horizontal and vertical box axes, cross-axis alignment, add/remove and glue.",
    ) { BoxLayoutDemo() },
    DemoEntry(
        id = "card-layout",
        title = "CardLayoutDemo",
        category = DemoCategory.Layouts,
        description = "One card at a time with first/previous/next/last and direct selection.",
    ) { CardLayoutDemo() },
    DemoEntry(
        id = "flow-layout",
        title = "FlowLayoutDemo",
        category = DemoCategory.Layouts,
        description = "Wrapping rows with alignment and gap controls.",
    ) { FlowLayoutDemo() },
    DemoEntry(
        id = "grid-layout",
        title = "GridLayoutDemo",
        category = DemoCategory.Layouts,
        description = "A configurable rows × columns grid of equal cells.",
    ) { GridLayoutDemo() },
    DemoEntry(
        id = "grid-bag-layout",
        title = "GridBagLayoutDemo",
        category = DemoCategory.Layouts,
        description = "A form using grid coordinates, column spans and a two-row notes area.",
    ) { GridBagLayoutDemo() },
    DemoEntry(
        id = "group-layout",
        title = "GroupLayoutDemo",
        category = DemoCategory.Layouts,
        description = "Sequential label/field groups and a parallel group of equal-width buttons.",
    ) { GroupLayoutDemo() },
    DemoEntry(
        id = "spring-layout",
        title = "SpringLayoutDemo",
        category = DemoCategory.Layouts,
        description = "Edge-relative spring placement with an adjustable margin.",
    ) { SpringLayoutDemo() },
    DemoEntry(
        id = "overlay-layout",
        title = "OverlayLayoutDemo",
        category = DemoCategory.Layouts,
        description = "Stacked, aligned layers with z-order controls.",
    ) { OverlayLayoutDemo() },
    DemoEntry(
        id = "menu",
        title = "MenuDemo",
        category = DemoCategory.Menus,
        description = "Menus, submenus, check-box and radio items with accelerators.",
    ) { MenuDemo() },
    DemoEntry(
        id = "popup-menu",
        title = "PopupMenuDemo",
        category = DemoCategory.Menus,
        description = "Context popup menus at a pointer position and a tool bar popup.",
    ) { PopupMenuDemo() },
    DemoEntry(
        id = "tool-tip",
        title = "ToolTipDemo",
        category = DemoCategory.Menus,
        description = "Hover tooltips on controls plus a static JToolTip and delay explanation.",
    ) { ToolTipDemo() },
    DemoEntry(
        id = "border",
        title = "BorderDemo",
        category = DemoCategory.Menus,
        description = "Line, bevel, etched, titled, compound and matte Swing borders.",
    ) { BorderDemo() },
    DemoEntry(
        id = "option-pane",
        title = "OptionPaneDemo",
        category = DemoCategory.Dialogs,
        description = "Information, question, warning, error, plain and input option panes.",
    ) { OptionPaneDemo() },
    DemoEntry(
        id = "dialog",
        title = "DialogDemo",
        category = DemoCategory.Dialogs,
        description = "A custom JDialog form and a lightweight JWindow.",
    ) { DialogDemo() },
    DemoEntry(
        id = "color-chooser",
        title = "ColorChooserDemo",
        category = DemoCategory.Dialogs,
        description = "An embedded JColorChooser and dialog-based colour selection with preview.",
    ) { ColorChooserDemo() },
    DemoEntry(
        id = "file-chooser",
        title = "FileChooserDemo",
        category = DemoCategory.Dialogs,
        description = "Open, save and folder selection over an in-memory file system.",
    ) { FileChooserDemo() },
    DemoEntry(
        id = "frame",
        title = "FrameDemo",
        category = DemoCategory.Frames,
        description = "An in-app JFrame with a decorated title bar, menu bar and close button.",
    ) { FrameDemo() },
    DemoEntry(
        id = "glass-pane",
        title = "GlassPaneDemo",
        category = DemoCategory.Frames,
        description = "A JRootPane whose toggleable glass pane covers and intercepts the content.",
    ) { RootPaneDemo() },
)
