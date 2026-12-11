package cn.enaium.swing.sample

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runSkikoComposeUiTest
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class NavigatorScrollTest {
    @Test
    fun navigatorKeepsEveryCategoryListIntactWhileScrolling() = runSkikoComposeUiTest(size = Size(1280f, 860f)) {
        setContent { App() }
        onNodeWithText("OverlayLayoutDemo").performScrollTo().performClick()
        waitForIdle()
        // The navigator is a column of category JLists. Scrolling the outer
        // scroll pane must not virtualize those short lists against the outer
        // scroll offset, which previously made rows disappear in chunks.
        listOf(
            "ButtonDemo",
            "TextFieldDemo",
            "TableDemo",
            "SliderDemo",
            "BorderLayoutDemo",
            "OverlayLayoutDemo",
            "MenuDemo",
        ).forEach { title ->
            assertTrue(
                onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty(),
                "$title disappeared from the navigator while scrolling",
            )
        }
    }
}
