package cn.enaium.swing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class JSliderTest {
    private val flat = MetalLookAndFeel.copy(
        colors = MetalLookAndFeel.colors.copy(
            sliderUnfilledTrack = Color.Blue,
            sliderTrack = Color.Green,
            sliderThumb = Color.Red,
            sliderThumbBorder = Color.Transparent,
        ),
        metrics = MetalLookAndFeel.metrics.copy(sliderTrackWidth = 2.dp, sliderThumbSize = 12.dp),
        style = MetalLookAndFeel.style.copy(flatSurfaces = true, raisedSliderThumb = false),
    )

    @Test
    fun unraisedThumbAndTrackPaintAtTheirLogicalSizes() = runSkikoComposeUiTest(size = Size(300f, 300f)) {
        var colors by mutableStateOf(flat.colors)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                SwingTheme(flat.copy(colors = colors)) {
                    Column {
                        for (orientation in SwingOrientation.entries) {
                            JSlider(50, {}, Modifier.background(Color.White).testTag(orientation.name), orientation = orientation)
                        }
                    }
                }
            }
        }
        for (orientation in SwingOrientation.entries) {
            val horizontal = orientation == SwingOrientation.Horizontal
            val node = onNodeWithTag(orientation.name)
            node.assertWidthIsEqualTo(if (horizontal) 160.dp else 20.dp)
                .assertHeightIsEqualTo(if (horizontal) 20.dp else 160.dp)
            val pixels = node.captureToImage().toPixelMap()
            fun pixel(along: Int, across: Int) = if (horizontal) pixels[along, across] else pixels[across, along]
            val filled = if (horizontal) 40 else 120
            val unfilled = if (horizontal) 120 else 40
            assertEquals(listOf(9, 10), (0 until 20).filter { pixel(filled, it) == Color.Green })
            assertEquals(listOf(9, 10), (0 until 20).filter { pixel(unfilled, it) == Color.Blue })
            assertEquals((4..15).toList(), (0 until 20).filter { pixel(80, it) != Color.White })
            assertEquals(Color.Red, pixel(80, 10))
        }

        runOnIdle { colors = flat.colors.copy(sliderUnfilledTrack = Color.Unspecified, sliderThumbBorder = Color.Black) }
        val pixels = onNodeWithTag(SwingOrientation.Horizontal.name).captureToImage().toPixelMap()
        assertEquals(flat.colors.progressTrack, pixels[120, 10])
        assertEquals((4..15).toList(), (0 until 20).filter { pixels[80, it] != Color.White })
    }

    @Test
    fun thumbGrabAndTrackClicksFollowTheActiveTheme() = runSkikoComposeUiTest(size = Size(300f, 300f)) {
        val thumbSize = mutableStateOf(12.dp)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                SwingTheme(flat.copy(metrics = flat.metrics.copy(sliderThumbSize = thumbSize.value))) {
                    Column {
                        for (orientation in SwingOrientation.entries) {
                            var value by remember { mutableStateOf(50) }
                            JSlider(value, { value = it }, Modifier.testTag(orientation.name), orientation = orientation)
                        }
                    }
                }
            }
        }
        for (orientation in SwingOrientation.entries) {
            val node = onNodeWithTag(orientation.name)
            fun position(along: Float) = if (orientation == SwingOrientation.Horizontal) Offset(along, 10f) else Offset(10f, 160f - along)
            node.performMouseInput {
                moveTo(position(89f)) // Inside the 4dp focus allowance surrounding the thumb.
                press()
            }
            assertEquals(50f, node.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current)
            node.performMouseInput {
                moveTo(position(103f))
                release()
            }
            assertEquals(60f, node.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current)
        }

        runOnIdle { thumbSize.value = 32.dp }
        for (orientation in SwingOrientation.entries) {
            val horizontal = orientation == SwingOrientation.Horizontal
            val node = onNodeWithTag(orientation.name)
            if (horizontal) node.assertHeightIsEqualTo(40.dp) else node.assertWidthIsEqualTo(40.dp)
            node.performMouseInput {
                // The 32dp thumb plus focus allowance leaves 120dp of travel, starting at 20dp.
                moveTo(if (horizontal) Offset(44f, 20f) else Offset(20f, 116f))
                press()
                release()
            }
            assertEquals(20f, node.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current)
        }
    }
}
