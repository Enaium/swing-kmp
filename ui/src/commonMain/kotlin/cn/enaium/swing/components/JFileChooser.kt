package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingDialogShell
import cn.enaium.swing.internal.SwingGlyph
import cn.enaium.swing.internal.SwingGlyphKind
import cn.enaium.swing.internal.SwingText
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.internal.swingDataClick
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/** A file-system entry shown by [JFileChooser]. Paths use `/` as separator. */
data class JFileEntry(
    val name: String,
    val path: String,
    val isDirectory: Boolean = false,
    val size: Long = 0L,
)

/**
 * File-system abstraction used by [JFileChooser]. Implement it with platform
 * APIs (java.io.File, NSFileManager, ...) or with [MemoryFileChooserFileSystem].
 */
interface JFileChooserFileSystem {
    val homePath: String
    suspend fun list(path: String): List<JFileEntry>
    fun parentOf(path: String): String?
    fun resolve(directory: String, name: String): String
}

/**
 * A cross-platform in-memory file system. Useful for demos and embedded
 * documents where no native directory browser exists (e.g. browsers).
 */
class MemoryFileChooserFileSystem(
    override val homePath: String = "Documents",
    entries: List<JFileEntry> = emptyList(),
) : JFileChooserFileSystem {
    private val entries = entries.toList()

    override suspend fun list(path: String): List<JFileEntry> {
        val normalized = path.trimEnd('/')
        return entries.filter { entry ->
            val parent = entry.path.trimEnd('/').substringBeforeLast('/', missingDelimiterValue = "")
            parent == normalized || (normalized.isEmpty() && !entry.path.contains('/'))
        }
    }

    override fun parentOf(path: String): String? {
        val normalized = path.trimEnd('/')
        if (!normalized.contains('/')) return null
        return normalized.substringBeforeLast('/').ifBlank { null }
    }

    override fun resolve(directory: String, name: String): String {
        return directory.trimEnd('/') + "/" + name
    }
}

/** File chooser mode. */
enum class JFileChooserMode { Open, Save, SelectDirectory }

/**
 * A Swing file chooser dialog with directory navigation, file selection,
 * multi-selection, save-file names and directory selection.
 */
@Composable
fun JFileChooser(
    visible: Boolean,
    fileSystem: JFileChooserFileSystem,
    onDismissRequest: () -> Unit,
    onApprove: (List<JFileEntry>) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    mode: JFileChooserMode = JFileChooserMode.Open,
    multiSelection: Boolean = false,
    initialDirectory: String = fileSystem.homePath,
    initialFileName: String = "",
    showHiddenFiles: Boolean = false,
) {
    if (!visible) return
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    var currentDirectory by remember(visible, initialDirectory) { mutableStateOf(initialDirectory) }
    var entries by remember { mutableStateOf<List<JFileEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var selectedPaths by remember(visible) { mutableStateOf<Set<String>>(emptySet()) }
    var fileName by remember(visible, initialFileName) { mutableStateOf(initialFileName) }
    var pathText by remember(currentDirectory) { mutableStateOf(currentDirectory) }
    var refreshKey by remember { mutableStateOf(0) }

    LaunchedEffect(visible, currentDirectory, fileSystem, refreshKey) {
        if (!visible) return@LaunchedEffect
        loading = true
        error = null
        try {
            val listed = fileSystem.list(currentDirectory)
                .filter { showHiddenFiles || !it.name.startsWith(".") }
                .sortedWith(compareByDescending<JFileEntry> { it.isDirectory }.thenBy { it.name.lowercase() })
            entries = listed
        } catch (cancellation: kotlinx.coroutines.CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            entries = emptyList()
            error = throwable.message ?: "Unable to list directory"
        } finally {
            loading = false
        }
    }

    fun navigate(directory: String) {
        if (directory.isBlank()) return
        currentDirectory = directory
        selectedPaths = emptySet()
        fileName = ""
        pathText = directory
    }

    fun entryForApprove(): List<JFileEntry> {
        if (mode == JFileChooserMode.Save) {
            val name = fileName.ifBlank { "Untitled" }
            return listOf(
                JFileEntry(
                    name = name,
                    path = fileSystem.resolve(currentDirectory, name),
                    isDirectory = false,
                ),
            )
        }
        if (mode == JFileChooserMode.SelectDirectory) {
            val selected = entries.firstOrNull { it.path in selectedPaths && it.isDirectory }
            if (selected != null) return listOf(selected)
            val name = currentDirectory.trimEnd('/').substringAfterLast('/').ifBlank { currentDirectory }
            return listOf(JFileEntry(name, currentDirectory, isDirectory = true))
        }
        val selected = if (multiSelection) {
            entries.filter { it.path in selectedPaths && !it.isDirectory }
        } else {
            entries.filter { it.path in selectedPaths && !it.isDirectory }.take(1)
        }
        if (selected.isNotEmpty()) return selected
        val named = entries.firstOrNull { !it.isDirectory && it.name == fileName }
        return if (named != null) listOf(named) else emptyList()
    }

    val approveLabel = when (mode) {
        JFileChooserMode.Open -> "Open"
        JFileChooserMode.Save -> "Save"
        JFileChooserMode.SelectDirectory -> "Select"
    }
    val canApprove = when (mode) {
        JFileChooserMode.SelectDirectory -> true
        JFileChooserMode.Save -> fileName.isNotBlank()
        JFileChooserMode.Open -> entryForApprove().isNotEmpty()
    }

    fun approve() {
        val files = entryForApprove()
        if (files.isEmpty()) return
        onApprove(files)
        onDismissRequest()
    }

    SwingDialogShell(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = title ?: when (mode) {
            JFileChooserMode.Open -> "Open File"
            JFileChooserMode.Save -> "Save File"
            JFileChooserMode.SelectDirectory -> "Select Folder"
        },
        width = 660.dp,
        modifier = modifier,
        onDefaultAction = { if (canApprove) approve() },
        actions = {
            JButton(text = "Cancel", onClick = onDismissRequest, minWidth = 76.dp)
            JButton(text = approveLabel, onClick = { approve() }, enabled = canApprove, isDefault = true, minWidth = 76.dp)
        },
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            JButton(
                text = "Up",
                onClick = {
                    fileSystem.parentOf(currentDirectory)?.let { navigate(it) }
                },
                enabled = fileSystem.parentOf(currentDirectory) != null,
                minWidth = 52.dp,
            )
            JButton(
                text = "Home",
                onClick = { navigate(fileSystem.homePath) },
                enabled = currentDirectory != fileSystem.homePath,
                minWidth = 60.dp,
            )
            JButton(
                text = "Refresh",
                onClick = { refreshKey++ },
                minWidth = 70.dp,
            )
        }
        Spacer(Modifier.height(8.dp))
        JTextField(
            value = pathText,
            onValueChange = { pathText = it },
            modifier = Modifier
                .fillMaxWidth()
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && (event.key == Key.Enter || event.key == Key.NumPadEnter)) {
                        navigate(pathText)
                        true
                    } else {
                        false
                    }
                },
            leadingIcon = null,
        )
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 260.dp, max = 380.dp)
                .background(colors.fieldBackground),
        ) {
            when {
                loading -> SwingText(
                    text = "Loading…",
                    modifier = Modifier.align(Alignment.Center),
                    color = colors.disabledForeground,
                )

                error != null -> SwingText(
                    text = error.orEmpty(),
                    modifier = Modifier.align(Alignment.Center).padding(16.dp),
                    color = colors.error,
                )

                entries.isEmpty() -> SwingText(
                    text = "Folder is empty",
                    modifier = Modifier.align(Alignment.Center),
                    color = colors.disabledForeground,
                )

                else -> Column(
                    Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                ) {
                    entries.forEach { entry ->
                        FileRow(
                            entry = entry,
                            selected = entry.path in selectedPaths,
                            onSelect = { ctrl ->
                                selectedPaths = when {
                                    !multiSelection -> setOf(entry.path)
                                    ctrl -> if (entry.path in selectedPaths) {
                                        selectedPaths - entry.path
                                    } else {
                                        selectedPaths + entry.path
                                    }

                                    else -> setOf(entry.path)
                                }
                                if (mode == JFileChooserMode.Open && entry.path !in selectedPaths) {
                                    fileName = entries.firstOrNull { it.path in selectedPaths && !it.isDirectory }?.name.orEmpty()
                                } else if (!entry.isDirectory) {
                                    fileName = entry.name
                                } else if (mode != JFileChooserMode.SelectDirectory) {
                                    fileName = ""
                                }
                            },
                            onOpen = {
                                if (entry.isDirectory) {
                                    navigate(entry.path)
                                } else if (mode == JFileChooserMode.Open) {
                                    selectedPaths = setOf(entry.path)
                                    fileName = entry.name
                                    approve()
                                } else {
                                    selectedPaths = setOf(entry.path)
                                    fileName = entry.name
                                }
                            },
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SwingText(text = "File name:", color = colors.foreground)
            JTextField(
                value = fileName,
                onValueChange = {
                    fileName = it
                    if (mode == JFileChooserMode.Open) selectedPaths = emptySet()
                },
                modifier = Modifier.weight(1f),
                enabled = mode != JFileChooserMode.SelectDirectory,
            )
        }
    }
}

@Composable
private fun FileRow(
    entry: JFileEntry,
    selected: Boolean,
    onSelect: (ctrl: Boolean) -> Unit,
    onOpen: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val background = when {
        selected -> colors.selectionBackground
        hovered -> colors.menuHoverBackground
        else -> Color.Transparent
    }
    val foreground = if (selected) colors.selectionForeground else colors.foreground
    SwingTooltipArea(if (entry.isDirectory) entry.path else "${entry.path} (${formatFileSize(entry.size)})") {
        Row(
            Modifier
                .fillMaxWidth()
                .height(look.metrics.listRowHeight + 6.dp)
                .hoverable(interactionSource)
                .background(background)
                .swingDataClick(
                    onClick = { ctrl, _ -> onSelect(ctrl) },
                    onDoubleClick = onOpen,
                )
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SwingGlyph(
                kind = if (entry.isDirectory) SwingGlyphKind.Folder else SwingGlyphKind.File,
                color = if (selected) foreground else if (entry.isDirectory) colors.warning else colors.icon,
                size = 16.dp,
            )
            SwingText(
                text = entry.name,
                modifier = Modifier.weight(1f),
                color = foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            SwingText(
                text = if (entry.isDirectory) "Folder" else formatFileSize(entry.size),
                color = if (selected) foreground else colors.disabledForeground,
                fontSize = look.metrics.smallFontSize,
            )
        }
    }
}

private fun formatFileSize(size: Long): String {
    if (size < 1024) return "$size B"
    val units = listOf("KB", "MB", "GB", "TB")
    var value = size.toDouble() / 1024
    var index = 0
    while (value >= 1024 && index < units.lastIndex) {
        value /= 1024
        index++
    }
    return if (value >= 100) {
        "${value.toInt()} ${units[index]}"
    } else {
        "${(value * 10).toInt() / 10.0} ${units[index]}"
    }
}
