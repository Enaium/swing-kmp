package cn.enaium.swing.sample

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runSkikoComposeUiTest
import cn.enaium.swing.sample.demo.examples.ProgressBarDemo
import cn.enaium.swing.sample.gallery.demoEntries
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Exercises composition of every gallery page.
 *
 * The two navigation sweeps meet either side of ProgressBarDemo: its
 * indeterminate progress bar runs an infinite animation, which is covered by
 * its own test with the test clock paused.
 */
@OptIn(ExperimentalTestApi::class)
class GallerySmokeTest {

    @Test
    fun firstHalfOfTheGalleryComposes() = runSkikoComposeUiTest(size = Size(1280f, 860f)) {
        setContent { App() }
        val sliderIndex = demoEntries.indexOfFirst { it.title == "SliderDemo" }
        repeat(sliderIndex) {
            onNodeWithText("Next").performClick()
            waitForIdle()
        }
        assertTrue(onAllNodesWithText("SliderDemo").fetchSemanticsNodes().isNotEmpty())
        onNodeWithText("Slider enabled").assertExists()
    }

    @Test
    fun secondHalfOfTheGalleryComposes() = runSkikoComposeUiTest(size = Size(1280f, 860f)) {
        setContent { App() }
        onNodeWithText("File").performClick()
        waitForIdle()
        onNodeWithText("Open File Chooser Demo…").performClick()
        waitForIdle()
        repeat(2) {
            onNodeWithText("Next").performClick()
            waitForIdle()
        }
        assertTrue(onAllNodesWithText("GlassPaneDemo").fetchSemanticsNodes().isNotEmpty())
        onNodeWithText("Root pane content").assertExists()
        val stepsBack = demoEntries.indexOfFirst { it.title == "GlassPaneDemo" } -
            demoEntries.indexOfFirst { it.title == "TabbedPaneDemo" }
        repeat(stepsBack) {
            onAllNodesWithText("Previous")[0].performClick()
            waitForIdle()
        }
        assertTrue(onAllNodesWithText("TabbedPaneDemo").fetchSemanticsNodes().isNotEmpty())
        onNodeWithText("Placement:").assertExists()
    }

    @Test
    fun progressBarDemoComposes() = runSkikoComposeUiTest(size = Size(980f, 820f)) {
        mainClock.autoAdvance = false
        setContent {
            SwingTheme(MetalLookAndFeel) {
                Box(Modifier.fillMaxSize()) { ProgressBarDemo() }
            }
        }
        mainClock.advanceTimeByFrame()
        onNodeWithText("State: Paused").assertExists()
        onNodeWithText("Show indeterminate bar").assertExists()
        onNodeWithText("Disabled progress bars keep their value", substring = true).assertExists()
    }
}
