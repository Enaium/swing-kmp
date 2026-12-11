package cn.enaium.swing

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerKeyboardModifiers
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runSkikoComposeUiTest
import cn.enaium.swing.components.JFileChooser
import cn.enaium.swing.components.JFileEntry
import cn.enaium.swing.components.MemoryFileChooserFileSystem
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FileChooserEditingTest {
    private val a = JFileEntry("a.txt", "Documents/a.txt")
    private val b = JFileEntry("b.txt", "Documents/b.txt")

    private fun SkikoComposeUiTest.showChooser(multiSelection: Boolean, onApprove: (List<JFileEntry>) -> Unit) {
        val fs = MemoryFileChooserFileSystem(entries = listOf(a, b))
        setContent {
            SwingTheme(MetalLookAndFeel) {
                JFileChooser(true, fs, onDismissRequest = {}, onApprove = onApprove, multiSelection = multiSelection)
            }
        }
    }

    @Test
    fun typingAfterRowSelectionControlsOpenApproval() = runSkikoComposeUiTest {
        var approved = emptyList<JFileEntry>()
        showChooser(multiSelection = false) { approved = it }
        onNodeWithText(a.name).performMouseInput { click() }
        val name = onAllNodes(hasSetTextAction())[1]
        name.assertTextEquals(a.name)
        name.performTextReplacement("missing.txt")
        onNodeWithText("Open").assertIsNotEnabled()
        name.performTextReplacement(b.name)
        onNodeWithText("Open").assertIsEnabled().performClick()
        runOnIdle { assertEquals(listOf(b), approved) }
    }

    @OptIn(InternalComposeUiApi::class)
    @Test
    fun controlClickApprovesBothSelectedFiles() = runSkikoComposeUiTest {
        var approved = emptyList<JFileEntry>()
        showChooser(multiSelection = true) { approved = it }
        onNodeWithText(a.name).performMouseInput { click() }
        val position = onNodeWithText(b.name).fetchSemanticsNode().boundsInWindow.center
        runOnIdle {
            val ctrl = PointerKeyboardModifiers(isCtrlPressed = true)
            scene.sendPointerEvent(PointerEventType.Press, position, keyboardModifiers = ctrl, button = PointerButton.Primary)
            scene.sendPointerEvent(PointerEventType.Release, position, keyboardModifiers = ctrl, button = PointerButton.Primary)
        }
        onNodeWithText("Open").performClick()
        runOnIdle { assertEquals(listOf(a, b), approved) }
    }
}
