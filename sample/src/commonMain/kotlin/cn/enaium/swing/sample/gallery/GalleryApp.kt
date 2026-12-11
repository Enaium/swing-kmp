package cn.enaium.swing.sample.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.SwingSelectionMode
import cn.enaium.swing.components.Icon
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JFileChooser
import cn.enaium.swing.components.JFileChooserMode
import cn.enaium.swing.components.JFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JMenuBar
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JMenuModel
import cn.enaium.swing.components.JOptionPane
import cn.enaium.swing.components.JOptionPaneMessageType
import cn.enaium.swing.components.JOptionPaneOptionType
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSeparator
import cn.enaium.swing.components.JToolBar
import cn.enaium.swing.components.JToolBarSeparator
import cn.enaium.swing.theme.InstalledSwingLookAndFeels
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.theme.MetalDarkLookAndFeel
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingLookAndFeel

/**
 * The desktop-style shell around the Oracle examples gallery.
 *
 * The frame owns a menu bar, a tool bar, a grouped navigator, the selected
 * example and a status bar. The selected look and feel is hoisted to [App],
 * so both the menu and the tool bar combo drive the same state.
 */
@Composable
fun GalleryApp(
    lookAndFeel: SwingLookAndFeel,
    onLookAndFeelChange: (SwingLookAndFeel) -> Unit,
    showWindowChrome: Boolean = true,
) {
    val colors = LocalSwingLookAndFeel.current.colors
    var selectedIndex by remember { mutableIntStateOf(0) }
    var showToolBar by remember { mutableStateOf(true) }
    var showStatusBar by remember { mutableStateOf(true) }
    var statusMessage by remember {
        mutableStateOf("Ready — choose an example from the navigator.")
    }
    val galleryStatus = remember { GalleryStatus { statusMessage = it } }
    var aboutVisible by remember { mutableStateOf(false) }
    var lookAndFeelInfoVisible by remember { mutableStateOf(false) }
    var examplesInfoVisible by remember { mutableStateOf(false) }
    var saveVisible by remember { mutableStateOf(false) }
    var saveApproved by remember { mutableStateOf(false) }
    val shellFileSystem = remember { demoSampleFileSystem() }
    val selectedDemo = demoEntries[selectedIndex]

    fun select(index: Int) {
        val bounded = index.coerceIn(demoEntries.indices)
        selectedIndex = bounded
        statusMessage = "${demoEntries[bounded].title} selected."
    }

    fun selectById(id: String) {
        val index = demoEntries.indexOfFirst { it.id == id }
        if (index >= 0) select(index)
    }

    val themeItems = InstalledSwingLookAndFeels.map { theme ->
        JMenuItemModel.Radio(
            text = if (theme.id == "metal") "${theme.name} (default)" else theme.name,
            checked = theme.id == lookAndFeel.id,
            onClick = {
                onLookAndFeelChange(theme)
                statusMessage = "Look and feel changed to ${theme.name}."
            },
        )
    }

    val menus = listOf(
        JMenuModel(
            title = "File",
            items = listOf(
                JMenuItemModel.Action("Open File Chooser Demo…", { selectById("file-chooser") }),
                JMenuItemModel.Action("Save Report…", { saveVisible = true }, accelerator = "Ctrl+S"),
                JMenuItemModel.Separator,
                JMenuItemModel.Action("Reset Gallery", {
                    select(0)
                    showToolBar = true
                    showStatusBar = true
                    statusMessage = "Gallery reset."
                }),
            ),
        ),
        JMenuModel(
            title = "View",
            items = listOf(
                JMenuItemModel.CheckBox(
                    text = "Show Toolbar",
                    checked = showToolBar,
                    onClick = {
                        showToolBar = !showToolBar
                        statusMessage = "Toolbar ${if (showToolBar) "shown" else "hidden"}."
                    },
                ),
                JMenuItemModel.CheckBox(
                    text = "Show Status Bar",
                    checked = showStatusBar,
                    onClick = {
                        showStatusBar = !showStatusBar
                        statusMessage = "Status bar ${if (showStatusBar) "shown" else "hidden"}."
                    },
                ),
                JMenuItemModel.Separator,
                JMenuItemModel.Action(
                    "Previous Example",
                    { select(selectedIndex - 1) },
                    enabled = selectedIndex > 0,
                    accelerator = "Alt+Left",
                ),
                JMenuItemModel.Action(
                    "Next Example",
                    { select(selectedIndex + 1) },
                    enabled = selectedIndex < demoEntries.lastIndex,
                    accelerator = "Alt+Right",
                ),
                JMenuItemModel.Action("First Example", { select(0) }),
            ),
        ),
        JMenuModel(
            title = "Look and Feel",
            items = themeItems + listOf(
                JMenuItemModel.Separator,
                JMenuItemModel.Action(
                    "Look and Feel Details…",
                    { lookAndFeelInfoVisible = true },
                ),
            ),
        ),
        JMenuModel(
            title = "Help",
            items = listOf(
                JMenuItemModel.Action(
                    "About Swing KMP",
                    { aboutVisible = true },
                    accelerator = "F1",
                ),
                JMenuItemModel.Action(
                    "Swing Components Examples",
                    { examplesInfoVisible = true },
                ),
            ),
        ),
    )

    JFrame(
        modifier = Modifier.fillMaxSize(),
        title = "Swing KMP — Using Swing Components Examples",
        menuBar = { JMenuBar(menus = menus) },
        decorated = showWindowChrome,
        closable = false,
    ) {
        Column(Modifier.fillMaxSize().background(colors.background)) {
            if (showToolBar) {
                GalleryToolBar(
                    lookAndFeel = lookAndFeel,
                    selectedIndex = selectedIndex,
                    canGoBack = selectedIndex > 0,
                    canGoForward = selectedIndex < demoEntries.lastIndex,
                    onLookAndFeelChange = {
                        onLookAndFeelChange(it)
                        statusMessage = "Look and feel changed to ${it.name}."
                    },
                    onPrevious = { select(selectedIndex - 1) },
                    onNext = { select(selectedIndex + 1) },
                    onHome = { select(0) },
                    onAbout = { aboutVisible = true },
                )
            }

            Row(Modifier.fillMaxWidth().weight(1f)) {
                GalleryNavigator(
                    selectedIndex = selectedIndex,
                    onSelect = { select(it) },
                )
                JSeparator(
                    modifier = Modifier.fillMaxHeight(),
                    orientation = SwingOrientation.Vertical,
                )
                Column(Modifier.weight(1f).fillMaxHeight().background(colors.panelBackground)) {
                    GalleryHeader(selectedDemo, selectedIndex)
                    JSeparator()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    ) {
                        CompositionLocalProvider(LocalGalleryStatus provides galleryStatus) {
                            key(selectedDemo.id) {
                                selectedDemo.content()
                            }
                        }
                    }
                }
            }

            if (showStatusBar) {
                GalleryStatusBar(
                    demoTitle = selectedDemo.title,
                    themeName = lookAndFeel.name,
                    message = statusMessage,
                )
            }
        }
    }

    JOptionPane(
        visible = aboutVisible,
        title = "About Swing KMP",
        message = "Swing KMP — Using Swing Components\n\n" +
            "A Compose Multiplatform recreation of Oracle's Swing component examples.\n" +
            "The sample uses the native Metal theme set plus macOS, Windows and GTK system themes.",
        messageType = JOptionPaneMessageType.Information,
        optionType = JOptionPaneOptionType.Ok,
        onResult = { _, _ -> aboutVisible = false },
    )

    JOptionPane(
        visible = lookAndFeelInfoVisible,
        title = "Look and Feel",
        message = "Metal is the default native Swing look and feel.\n" +
            "Metal Dark is the native dark variant.\n" +
            "macOS, Windows and GTK each provide light and dark system themes.\n\n" +
            "All presets are provided by cn.enaium.swing.theme; " +
            "third-party FlatLaf themes live in a separate module.",
        messageType = JOptionPaneMessageType.Plain,
        optionType = JOptionPaneOptionType.Ok,
        onResult = { _, _ -> lookAndFeelInfoVisible = false },
    )

    JOptionPane(
        visible = examplesInfoVisible,
        title = "Swing Components Examples",
        message = "The examples are inspired by Oracle's Using Swing Components gallery:\n" +
            "https://docs.oracle.com/javase/tutorial/uiswing/examples/components/index.html\n\n" +
            "Each panel is interactive and named after the corresponding example.",
        messageType = JOptionPaneMessageType.Information,
        optionType = JOptionPaneOptionType.Ok,
        onResult = { _, _ -> examplesInfoVisible = false },
    )

    JFileChooser(
        visible = saveVisible,
        fileSystem = shellFileSystem,
        onDismissRequest = {
            saveVisible = false
            if (!saveApproved) statusMessage = "Save report cancelled."
            saveApproved = false
        },
        onApprove = { files ->
            saveApproved = true
            saveVisible = false
            statusMessage = "Report saved to ${files.firstOrNull()?.path ?: "Documents"}."
        },
        title = "Save Gallery Report",
        mode = JFileChooserMode.Save,
        initialDirectory = shellFileSystem.homePath,
        initialFileName = "gallery-report.txt",
    )
}

@Composable
private fun GalleryToolBar(
    lookAndFeel: SwingLookAndFeel,
    selectedIndex: Int,
    canGoBack: Boolean,
    canGoForward: Boolean,
    onLookAndFeelChange: (SwingLookAndFeel) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onHome: () -> Unit,
    onAbout: () -> Unit,
) {
    val colors = LocalSwingLookAndFeel.current.colors
    val themeIndex = InstalledSwingLookAndFeels.indexOfFirst { it.id == lookAndFeel.id }.coerceAtLeast(0)
    val arrowLeft = rememberSampleIcon(SampleIcon.ArrowLeft)
    val arrowRight = rememberSampleIcon(SampleIcon.ArrowRight)
    val home = rememberSampleIcon(SampleIcon.Home)
    val info = rememberSampleIcon(SampleIcon.Info, colors.info)

    JToolBar {
        JButton(
            text = {
                Icon(painter = arrowLeft, modifier = Modifier.size(16.dp))
                JLabel("Previous")
            },
            onClick = onPrevious,
            enabled = canGoBack,
            toolTipText = "Show the previous example",
        )
        JButton(
            text = {
                Icon(painter = arrowRight, modifier = Modifier.size(16.dp))
                JLabel("Next")
            },
            onClick = onNext,
            enabled = canGoForward,
            toolTipText = "Show the next example",
        )
        JButton(
            text = {
                Icon(painter = home, modifier = Modifier.size(16.dp))
                JLabel("Home")
            },
            onClick = onHome,
            toolTipText = "Return to ButtonDemo",
        )
        JToolBarSeparator()
        JLabel(
            text = "Look and Feel:",
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        JComboBox(
            items = InstalledSwingLookAndFeels.map { it.name },
            selectedIndex = themeIndex,
            onSelectedIndexChange = {
                InstalledSwingLookAndFeels.getOrNull(it)?.let(onLookAndFeelChange)
            },
            modifier = Modifier.width(150.dp),
            toolTipText = "Switch between the native Metal themes",
        )
        JToolBarSeparator()
        JLabel(
            text = "${selectedIndex + 1} / ${demoEntries.size}",
            modifier = Modifier.padding(horizontal = 6.dp),
            color = colors.disabledForeground,
        )
        JButton(
            text = {
                Icon(painter = info, modifier = Modifier.size(16.dp))
                JLabel("About")
            },
            onClick = onAbout,
            toolTipText = "About this gallery",
        )
    }
}

@Composable
private fun GalleryNavigator(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val colors = LocalSwingLookAndFeel.current.colors

    Column(
        modifier = Modifier
            .width(258.dp)
            .fillMaxHeight()
            .background(colors.controlBackground),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            JLabel("Using Swing Components", fontSize = 11.sp, color = colors.disabledForeground)
            JLabel("Examples", fontSize = 18.sp)
            JLabel(
                text = "An interactive tour of Oracle's Swing component gallery, rebuilt with Swing KMP.",
                fontSize = 11.sp,
                color = colors.disabledForeground,
                fontWeight = null,
                maxLines = 3,
            )
        }
        JSeparator()
        JScrollPane(
            modifier = Modifier.fillMaxWidth().weight(1f),
            border = SwingBorder.None,
            content = {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    DemoCategory.entries.forEach { category ->
                        val globalIndices = demoEntries.indices.filter {
                            demoEntries[it].category == category
                        }
                        val categoryDemos = globalIndices.map { demoEntries[it] }
                        val localSelected = globalIndices.indexOf(selectedIndex)
                        JLabel(
                            text = category.heading.uppercase(),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            fontSize = 10.sp,
                            color = colors.disabledForeground,
                            fontWeight = null,
                        )
                        JList(
                            items = categoryDemos,
                            selectedIndices = if (localSelected >= 0) setOf(localSelected) else emptySet(),
                            onSelectionChange = { indices ->
                                indices.firstOrNull()?.let { onSelect(globalIndices[it]) }
                            },
                            selectionMode = SwingSelectionMode.Single,
                            cell = { index, entry ->
                                JLabel(
                                    text = entry.title,
                                    modifier = Modifier.fillMaxWidth(),
                                    color = if (index == localSelected) {
                                        colors.selectionForeground
                                    } else {
                                        colors.foreground
                                    },
                                    fontWeight = LocalSwingLookAndFeel.current.metrics.fontWeight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                        )
                    }
                }
            },
        )
        JSeparator()
        JLabel(
            text = "${demoEntries.size} interactive examples",
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            fontSize = 10.sp,
            color = colors.disabledForeground,
            fontWeight = null,
        )
    }
}

@Composable
private fun GalleryHeader(demo: DemoEntry, index: Int) {
    val colors = LocalSwingLookAndFeel.current.colors
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            JLabel(
                text = demo.category.heading.uppercase(),
                fontSize = 10.sp,
                color = colors.accent,
                fontWeight = null,
            )
            JLabel(
                text = demo.title,
                fontSize = 20.sp,
                color = colors.foreground,
            )
            JLabel(
                text = demo.description,
                color = colors.disabledForeground,
                fontWeight = null,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        JLabel(
            text = "${index + 1} / ${demoEntries.size}",
            color = colors.disabledForeground,
            fontWeight = null,
            fontSize = 11.sp,
        )
    }
}

@Composable
private fun GalleryStatusBar(
    demoTitle: String,
    themeName: String,
    message: String,
) {
    val colors = LocalSwingLookAndFeel.current.colors
    JPanel(
        modifier = Modifier.fillMaxWidth(),
        background = colors.controlBackground,
        border = SwingBorder.Empty(top = 1.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(24.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            JLabel(
                text = "Demo: $demoTitle",
                fontSize = 11.sp,
                fontWeight = null,
            )
            JSeparator(
                modifier = Modifier.height(14.dp),
                orientation = SwingOrientation.Vertical,
            )
            JLabel(
                text = "Theme: $themeName",
                fontSize = 11.sp,
                fontWeight = null,
            )
            JSeparator(
                modifier = Modifier.height(14.dp),
                orientation = SwingOrientation.Vertical,
            )
            JLabel(
                text = message,
                modifier = Modifier.weight(1f),
                fontSize = 11.sp,
                color = colors.disabledForeground,
                fontWeight = null,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Start,
            )
            Spacer(Modifier.width(4.dp))
            JLabel(
                text = "Oracle examples",
                fontSize = 10.sp,
                color = colors.disabledForeground,
                fontWeight = null,
            )
        }
    }
}
