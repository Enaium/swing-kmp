package cn.enaium.swing.sample

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runSkikoComposeUiTest
import java.io.File
import kotlin.test.Test
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image

@OptIn(ExperimentalTestApi::class)
class TreeDemoTest {
    @Test
    fun expandedRowsSelectTheirOwnNode() = runSkikoComposeUiTest(size = Size(1280f, 860f)) {
        setContent { App() }
        onNodeWithText("TreeDemo").performClick()
        waitForIdle()
        onNodeWithText("Expand all").performClick()
        waitForIdle()

        onNodeWithText("JPanel").performClick()
        waitForIdle()
        onNodeWithText("JPanel  ·  no children").assertExists()

        onNodeWithText("JScrollPane").performClick()
        waitForIdle()
        onNodeWithText("JScrollPane  ·  no children").assertExists()

        capture("gallery-tree-expanded.png")
    }

    private fun ComposeUiTest.capture(name: String) {
        val bitmap = onRoot().captureToImage()
        val image = Image.makeFromBitmap(bitmap.asSkiaBitmap())
        val data = image.encodeToData(EncodedImageFormat.PNG) ?: error("PNG encoding failed")
        val directory = File("build/screenshots").apply { mkdirs() }
        File(directory, name).writeBytes(data.bytes)
    }
}
