package cn.enaium.swing

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.dp
import cn.enaium.swing.components.Icon
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ImageVectorIconTest {
    private val solidVector = ImageVector.Builder(
        name = "Solid",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(fill = SolidColor(Color.Black)) {
        moveTo(2f, 2f)
        lineTo(22f, 2f)
        lineTo(22f, 22f)
        lineTo(2f, 22f)
        close()
    }.build()

    @Test
    fun iconTintsVectorAndButtonAndLabelAcceptImages() = runSkikoComposeUiTest(size = Size(420f, 260f)) {
        setContent {
            SwingTheme(MetalLookAndFeel) {
                Column(Modifier.padding(20.dp)) {
                    Icon(
                        imageVector = solidVector,
                        contentDescription = "tinted icon",
                        modifier = Modifier.size(24.dp).testTag("icon"),
                        tint = Color.Red,
                    )
                    JButton(
                        text = {
                            Icon(
                                imageVector = solidVector,
                                modifier = Modifier.size(16.dp),
                                tint = Color.Red,
                            )
                        },
                        onClick = {},
                        modifier = Modifier.testTag("button"),
                    )
                    JLabel(
                        text = {
                            Icon(
                                imageVector = solidVector,
                                modifier = Modifier.size(16.dp),
                                tint = Color.Red,
                            )
                        },
                        modifier = Modifier.testTag("label"),
                    )
                    JButton(
                        text = {
                            Icon(imageVector = solidVector, modifier = Modifier.size(16.dp))
                        },
                        onClick = {},
                        modifier = Modifier.testTag("auto-button"),
                    )
                }
            }
        }
        waitForIdle()

        val icon = onNodeWithContentDescription("tinted icon").captureToImage().toPixelMap()
        assertEquals(Color.Red, icon[icon.width / 2, icon.height / 2])

        assertTrue(
            onNodeWithTag("button").captureToImage().toPixelMap().hasRedPixel(),
            "JButton did not render the ImageVector icon",
        )
        assertTrue(
            onNodeWithTag("label").captureToImage().toPixelMap().hasRedPixel(),
            "JLabel did not render the ImageVector icon",
        )
        assertTrue(
            onNodeWithTag("auto-button").captureToImage().toPixelMap()
                .hasColor(MetalLookAndFeel.colors.foreground),
            "button content did not inherit the button content color",
        )
    }

    private fun androidx.compose.ui.graphics.PixelMap.hasRedPixel(): Boolean = hasColor(Color.Red)

    private fun androidx.compose.ui.graphics.PixelMap.hasColor(color: Color): Boolean {
        for (y in 0 until height) {
            for (x in 0 until width) {
                if (this[x, y] == color) return true
            }
        }
        return false
    }
}
