package cn.enaium.swing

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.dp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import kotlin.test.Test
import kotlin.test.assertFalse

@OptIn(ExperimentalTestApi::class)
class HoverEffectTest {
    @Test
    fun buttonAndCheckBoxChangeAppearanceOnHover() = runSkikoComposeUiTest(size = Size(420f, 220f)) {
        setContent {
            SwingTheme(MetalLookAndFeel) {
                Column(Modifier.padding(20.dp)) {
                    JButton("Hover me", onClick = {})
                    JCheckBox("Hover check", checked = false, onCheckedChange = {})
                }
            }
        }
        val buttonBefore = onNodeWithText("Hover me").captureToImage().toPixelMap()
        onNodeWithText("Hover me").performMouseInput { moveTo(center) }
        waitForIdle()
        val buttonAfter = onNodeWithText("Hover me").captureToImage().toPixelMap()
        assertFalse(
            buttonBefore.buffer.contentEquals(buttonAfter.buffer),
            "JButton did not change its pixels on hover",
        )

        val checkBefore = onNodeWithText("Hover check").captureToImage().toPixelMap()
        onNodeWithText("Hover check").performMouseInput { moveTo(center) }
        waitForIdle()
        val checkAfter = onNodeWithText("Hover check").captureToImage().toPixelMap()
        assertFalse(
            checkBefore.buffer.contentEquals(checkAfter.buffer),
            "JCheckBox did not change its pixels on hover",
        )
    }
}
