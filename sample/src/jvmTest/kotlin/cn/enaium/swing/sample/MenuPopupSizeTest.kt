package cn.enaium.swing.sample

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runSkikoComposeUiTest
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class MenuPopupSizeTest {
    @Test
    fun menuPopupUsesContentWidth() = runSkikoComposeUiTest(size = Size(1280f, 860f)) {
        setContent { App() }
        onNodeWithText("Look and Feel").performClick()
        waitForIdle()
        val width = onNodeWithText("Metal Dark").fetchSemanticsNode().boundsInWindow.width
        assertTrue(width in 1f..500f, "popup width was $width")
    }
}
