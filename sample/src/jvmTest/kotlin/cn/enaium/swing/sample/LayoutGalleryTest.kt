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
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runSkikoComposeUiTest
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image

@OptIn(ExperimentalTestApi::class)
class LayoutGalleryTest {
    @Test
    fun everyLayoutManagerDemoComposes() = runSkikoComposeUiTest(size = Size(1280f, 860f)) {
        setContent { App() }
        val demos = listOf(
            "BorderLayoutDemo" to "NORTH",
            "BoxLayoutDemo" to "Insert glue",
            "CardLayoutDemo" to "Card 1",
            "FlowLayoutDemo" to "Alignment:",
            "GridLayoutDemo" to "Columns:",
            "GridBagLayoutDemo" to "Notes:",
            "GroupLayoutDemo" to "Find Next",
            "SpringLayoutDemo" to "Margin:",
            "OverlayLayoutDemo" to "Raise blue layer",
        )
        demos.forEachIndexed { index, (title, marker) ->
            onNodeWithText(title).performScrollTo().performClick()
            waitForIdle()
            onNodeWithText(marker, substring = true).assertExists()
            capture("gallery-layout-${title.removeSuffix("Demo").lowercase()}.png")
        }
    }

    @Test
    fun systemThemesAreSelectable() = runSkikoComposeUiTest(size = Size(1280f, 860f)) {
        setContent { App() }
        onNodeWithText("Look and Feel").performClick()
        waitForIdle()
        assertTrue(onAllNodesWithText("macOS Light").fetchSemanticsNodes().isNotEmpty())
        assertTrue(onAllNodesWithText("Windows Dark").fetchSemanticsNodes().isNotEmpty())
        assertTrue(onAllNodesWithText("GTK Dark").fetchSemanticsNodes().isNotEmpty())
        onNodeWithText("macOS Dark").performClick()
        waitForIdle()
        onNodeWithText("Theme: macOS Dark").assertExists()
        capture("gallery-macos-dark.png")
    }

    private fun ComposeUiTest.capture(name: String) {
        val bitmap = onRoot().captureToImage()
        val image = Image.makeFromBitmap(bitmap.asSkiaBitmap())
        val data = image.encodeToData(EncodedImageFormat.PNG) ?: error("PNG encoding failed")
        val directory = File("build/screenshots").apply { mkdirs() }
        File(directory, name).writeBytes(data.bytes)
    }
}
