package cn.enaium.swing.sample

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runSkikoComposeUiTest
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image

@OptIn(ExperimentalTestApi::class)
class GalleryScreenshotTest {

    @Test
    fun navigatesDemoGalleryAndCapturesThemes() = runSkikoComposeUiTest(size = Size(1280f, 860f)) {
        setContent { App() }
        waitForIdle()

        assertTrue(onAllNodesWithText("ButtonDemo").fetchSemanticsNodes().isNotEmpty())
        onNodeWithText("Using Swing Components").assertExists()
        capture("gallery-metal.png")

        onNodeWithText("TableDemo").performClick()
        waitForIdle()
        onNodeWithText("Product").assertExists()
        onNodeWithText("Editable cells").assertExists()
        capture("gallery-table.png")

        onNodeWithText("TreeDemo").performClick()
        waitForIdle()
        onNodeWithText("Swing Components").assertExists()
        capture("gallery-tree.png")

        onNodeWithText("TextSamplerDemo").performClick()
        waitForIdle()
        onNodeWithText("Name:").assertExists()
        capture("gallery-text.png")

        onNodeWithText("Look and Feel").performClick()
        waitForIdle()
        onNodeWithText("Metal Dark").performClick()
        waitForIdle()
        onNodeWithText("Theme: Metal Dark").assertExists()
        capture("gallery-dark.png")
    }

    @Test
    fun compactWindowKeepsNavigatorAndContentUsable() = runSkikoComposeUiTest(size = Size(900f, 700f)) {
        setContent { App() }
        waitForIdle()
        assertTrue(onAllNodesWithText("ButtonDemo").fetchSemanticsNodes().isNotEmpty())
        onNodeWithText("TableDemo").performClick()
        waitForIdle()
        onNodeWithText("Product").assertExists()
        capture("gallery-compact.png")
    }

    private fun ComposeUiTest.capture(name: String) {
        val bitmap = onRoot().captureToImage()
        val image = Image.makeFromBitmap(bitmap.asSkiaBitmap())
        val data = image.encodeToData(EncodedImageFormat.PNG) ?: error("PNG encoding failed")
        val directory = File("build/screenshots").apply { mkdirs() }
        File(directory, name).writeBytes(data.bytes)
    }
}

@OptIn(ExperimentalTestApi::class)
class GalleryMenuTest {

    @Test
    fun aboutDialogOpensFromHelpMenu() = runSkikoComposeUiTest(size = Size(1280f, 860f)) {
        setContent { App() }
        onNodeWithText("Help").performClick()
        waitForIdle()
        onNodeWithText("About Swing KMP").performClick()
        waitForIdle()
        onNodeWithText("OK").performClick()
        waitForIdle()
        onNodeWithText("Using Swing Components").assertExists()
    }

    @Test
    fun viewMenuTogglesToolbarAndStatusBar() = runSkikoComposeUiTest(size = Size(1280f, 860f)) {
        setContent { App() }
        onNodeWithText("View").performClick()
        waitForIdle()
        onNodeWithText("Show Toolbar").performClick()
        waitForIdle()
        assertTrue(onAllNodesWithText("Look and Feel:").fetchSemanticsNodes().isEmpty())
        onNodeWithText("View").performClick()
        waitForIdle()
        onNodeWithText("Show Toolbar").performClick()
        waitForIdle()
        onNodeWithText("Look and Feel:").assertExists()

        onNodeWithText("View").performClick()
        waitForIdle()
        onNodeWithText("Show Status Bar").performClick()
        waitForIdle()
        assertTrue(onAllNodesWithText("Theme: Metal").fetchSemanticsNodes().isEmpty())
        onNodeWithText("View").performClick()
        waitForIdle()
        onNodeWithText("Show Status Bar").performClick()
        waitForIdle()
        onNodeWithText("Theme: Metal").assertExists()
    }
}

@OptIn(ExperimentalTestApi::class)
class GalleryFileChooserTest {

    @Test
    fun opensFileChooserDemoAndApprovesAFile() = runSkikoComposeUiTest(size = Size(1280f, 860f)) {
        setContent { App() }
        onNodeWithText("File").performClick()
        waitForIdle()
        onNodeWithText("Open File Chooser Demo…").performClick()
        waitForIdle()
        onNodeWithText("Open…").performClick()
        waitForIdle()
        onNodeWithText("Projects").assertExists()
        onNodeWithText("README.md").performClick()
        waitForIdle()
        onNodeWithText("Open").performClick()
        waitForIdle()
        onNodeWithText("Opened: Documents/README.md", substring = true).assertExists()
    }
}
