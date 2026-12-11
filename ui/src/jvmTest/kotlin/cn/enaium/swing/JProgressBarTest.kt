package cn.enaium.swing

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JProgressBar
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import cn.enaium.swing.theme.mix
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class JProgressBarTest {
    private val flat = MetalLookAndFeel.copy(
        colors = MetalLookAndFeel.colors.copy(
            progressBar = Color(0xff173367), progressTrack = Color(0xffe0d8c8), foreground = Color(0xff282327),
        ),
        metrics = MetalLookAndFeel.metrics.copy(fontFamily = FontFamily.Monospace, fontSize = 20.sp),
        style = MetalLookAndFeel.style.copy(flatSurfaces = true),
    )
    private val orientations = listOf(SwingOrientation.Horizontal, SwingOrientation.Vertical)

    private fun barSize(orientation: SwingOrientation): Modifier = if (orientation == SwingOrientation.Horizontal) {
        Modifier.size(224.dp, 32.dp)
    } else {
        Modifier.size(32.dp, 224.dp)
    }

    @Test
    fun preferredLengthAndThicknessFollowTheOrientation() = runSkikoComposeUiTest {
        val style = flat.copy(metrics = flat.metrics.copy(progressLength = 146.dp, progressHeight = 4.dp))
        setContent {
            SwingTheme(style) {
                Column {
                    for (orientation in orientations) {
                        JProgressBar(42, orientation = orientation, modifier = Modifier.testTag(orientation.name))
                    }
                }
            }
        }
        onNodeWithTag(SwingOrientation.Horizontal.name).assertWidthIsEqualTo(146.dp).assertHeightIsEqualTo(4.dp)
        onNodeWithTag(SwingOrientation.Vertical.name).assertWidthIsEqualTo(4.dp).assertHeightIsEqualTo(146.dp)
    }

    @Test
    fun indeterminateBlockTurnsAndReturnsInBothOrientationsAndStyles() = runSkikoComposeUiTest(size = Size(640f, 360f)) {
        val styles = listOf(MetalLookAndFeel, flat.copy(metrics = flat.metrics.copy(progressCycleMillis = 4000)))
        mainClock.autoAdvance = false
        setContent {
            Row {
                styles.forEachIndexed { index, style ->
                    SwingTheme(style) {
                        Column {
                            for (orientation in orientations) {
                                JProgressBar(
                                    value = 0, indeterminate = true, orientation = orientation,
                                    modifier = barSize(orientation).testTag("$index-$orientation"),
                                )
                            }
                        }
                    }
                }
            }
        }

        fun checkFrame(metalTravel: Float, flatTravel: Float, checkCorners: Boolean = false) {
            styles.forEachIndexed { index, style ->
                val travel = if (style.flat) flatTravel else metalTravel
                for (orientation in orientations) {
                    val tag = "$index-$orientation"
                    val node = onNodeWithTag(tag)
                    assertEquals(ProgressBarRangeInfo.Indeterminate, node.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo])
                    val pixels = node.captureToImage().toPixelMap()
                    val horizontal = orientation == SwingOrientation.Horizontal
                    val length = if (horizontal) pixels.width else pixels.height
                    val thickness = if (horizontal) pixels.height else pixels.width
                    fun pixel(along: Int, across: Int) = if (horizontal) pixels[along, across] else pixels[across, along]
                    val filled = (0 until length).filter { pixel(it, thickness / 2) == style.colors.progressBar }
                    assertTrue(filled.isNotEmpty(), "Missing block on $tag at $travel")
                    val block = (if (style.flat) 0.30 else 0.28) * length
                    assertEquals(block, filled.size.toDouble(), 3.0, "Block length on $tag at $travel")
                    // The test samples on frame boundaries, up to one frame either side of the target time.
                    assertEquals((length - block) * travel, filled.first().toDouble(), length * 0.04, "Block start on $tag at $travel")
                    if (checkCorners) {
                        val edge = (thickness * 0.08f).roundToInt()
                        assertEquals(style.colors.progressTrack, pixel(filled.first() + edge, edge), "Leading corner on $tag")
                    }
                }
            }
        }

        mainClock.advanceTimeByFrame()
        checkFrame(0f, 0f)
        mainClock.advanceTimeBy(608)
        checkFrame(1f, 0.304f)
        mainClock.advanceTimeBy(144)
        checkFrame(0.75f, 0.376f, checkCorners = true)
        mainClock.advanceTimeBy(448)
        checkFrame(0f, 0.6f)
        mainClock.advanceTimeBy(800)
        checkFrame(2f / 3f, 1f)
        mainClock.advanceTimeBy(2000)
        checkFrame(2f / 3f, 0f)
    }

    @Test
    fun flatLabelUsesTrackAndFillForegroundsAcrossTheMovingPill() = runSkikoComposeUiTest(size = Size(980f, 520f)) {
        val lightFill = flat.copy(colors = flat.colors.copy(
            foreground = Color(0xffeeeeee), progressTrack = Color(0xff303449), progressBar = Color(0xffeed170),
        ))
        val styles = listOf(flat, lightFill, flat)
        mainClock.autoAdvance = false
        setContent {
            Row {
                styles.forEachIndexed { index, style ->
                    SwingTheme(style) {
                        for (orientation in orientations) {
                            Column {
                                for (painted in listOf(false, true)) {
                                    JProgressBar(
                                        value = 0, indeterminate = true, orientation = orientation,
                                        stringPainted = painted, string = "HHHHHHHHHHHH", enabled = index != 2,
                                        modifier = barSize(orientation).testTag("$index-$orientation-$painted"),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        fun checkFrame() {
            styles.forEachIndexed { index, style ->
                val colors = style.colors
                val enabled = index != 2
                val track = if (enabled) colors.progressTrack else colors.progressTrack.mix(colors.controlBackground, 0.45f)
                val fill = if (enabled) colors.progressBar else colors.progressBar.mix(colors.controlBackground, 0.55f)
                val onTrack = if (enabled) colors.foreground else colors.disabledForeground
                val onFill = when (index) {
                    0 -> Color.White
                    1 -> Color.Black
                    else -> colors.disabledForeground
                }
                for (orientation in orientations) {
                    val tag = "$index-$orientation"
                    val labeled = onNodeWithTag("$tag-true")
                    if (!enabled) labeled.assertIsNotEnabled()
                    val background = onNodeWithTag("$tag-false").captureToImage().toPixelMap()
                    val text = labeled.captureToImage().toPixelMap()
                    assertLabelColors(background, text, track, fill, onTrack, onFill, tag)
                }
            }
        }

        mainClock.advanceTimeByFrame()
        checkFrame()
        mainClock.advanceTimeBy(304)
        checkFrame()
        mainClock.advanceTimeBy(304)
        checkFrame()
    }

    private fun assertLabelColors(
        background: PixelMap, labeled: PixelMap, track: Color, fill: Color, onTrack: Color, onFill: Color, tag: String,
    ) {
        var trackGlyphs = 0
        var fillGlyphs = 0
        for (y in 1 until labeled.height - 1) {
            for (x in 1 until labeled.width - 1) {
                val surface = background[x, y]
                if (surface != track && surface != fill) continue
                // Exclude the antialiased boundary of the moving pill.
                if (surface != background[x - 1, y] || surface != background[x + 1, y] ||
                    surface != background[x, y - 1] || surface != background[x, y + 1]
                ) continue
                val ink = labeled[x, y]
                if (ink != onTrack && ink != onFill) continue
                if (surface == fill) {
                    assertEquals(onFill, ink, "Text on fill at ($x, $y) on $tag")
                    fillGlyphs++
                } else {
                    assertEquals(onTrack, ink, "Text on track at ($x, $y) on $tag")
                    trackGlyphs++
                }
            }
        }
        assertTrue(trackGlyphs > 0 && fillGlyphs > 0, "Missing text on track ($trackGlyphs) or fill ($fillGlyphs) on $tag")
    }

    @Test
    fun fullIntRangeAndCollapsedBoundsPaintAndExposeTheirProgress() = runSkikoComposeUiTest(size = Size(540f, 240f)) {
        data class Case(val min: Int, val max: Int, val value: Int, val percent: Int, val semantics: ProgressBarRangeInfo)
        val range = Int.MIN_VALUE.toFloat()..Int.MAX_VALUE.toFloat()
        val cases = listOf(
            Case(Int.MIN_VALUE, Int.MAX_VALUE, Int.MIN_VALUE, 0, ProgressBarRangeInfo(Int.MIN_VALUE.toFloat(), range)),
            Case(Int.MAX_VALUE, Int.MIN_VALUE, 0, 50, ProgressBarRangeInfo(0f, range)),
            Case(Int.MIN_VALUE, Int.MAX_VALUE, Int.MAX_VALUE, 100, ProgressBarRangeInfo(Int.MAX_VALUE.toFloat(), range)),
            Case(Int.MAX_VALUE, Int.MAX_VALUE, 0, 0, ProgressBarRangeInfo(0f, 0f..1f)),
            Case(Int.MAX_VALUE - 2, Int.MAX_VALUE, Int.MAX_VALUE - 1, 50, ProgressBarRangeInfo(0.5f, 0f..1f)),
        )
        val reference = mutableStateOf(false)
        setContent {
            SwingTheme(flat) {
                Column {
                    cases.forEachIndexed { index, case ->
                        val expected = reference.value
                        JProgressBar(
                            value = if (expected) case.percent else case.value,
                            min = if (expected) 0 else case.min,
                            max = if (expected) 100 else case.max,
                            modifier = barSize(SwingOrientation.Horizontal).testTag("bar-$index"),
                            stringPainted = true,
                            string = if (expected) "${case.percent}%" else null,
                        )
                    }
                }
            }
        }
        val rendered = cases.mapIndexed { index, case ->
            val node = onNodeWithTag("bar-$index")
            assertEquals(case.semantics, node.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo])
            val image = node.captureToImage()
            IntArray(image.width * image.height).also { image.readPixels(it) }
        }
        // Use the same device coordinates for the reference, including antialiased glyph edges.
        runOnIdle { reference.value = true }
        cases.forEachIndexed { index, case ->
            val image = onNodeWithTag("bar-$index").captureToImage()
            val expected = IntArray(image.width * image.height).also { image.readPixels(it) }
            assertTrue(expected.contentEquals(rendered[index]), "Expected ${case.percent}% fill and label for $case")
        }
    }
}
