package cn.enaium.swing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JButtonType
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class JButtonTest {
    private val flat = MetalLookAndFeel.copy(
        style = MetalLookAndFeel.style.copy(flatSurfaces = true, filledDefaultButtons = true),
        colors = MetalLookAndFeel.colors.copy(
            buttonBackground = Color.White,
            buttonBorder = Color.White,
            buttonHoverBackground = Color.Yellow,
            buttonPressedBackground = Color.Green,
            defaultButtonBackground = Color.Blue,
            defaultButtonHoverBackground = Color.Magenta,
            defaultButtonPressedBackground = Color.Cyan,
        ),
        metrics = MetalLookAndFeel.metrics.copy(
            buttonHeight = 32.dp, cornerRadius = 6.dp, focusWidth = 2.dp,
            fontWeight = FontWeight.Normal, defaultButtonFontWeight = FontWeight.Bold,
        ),
    )

    @Test
    fun defaultButtonUsesStateColorsAndFallsBackAccordingToFillStyle() = runSkikoComposeUiTest(size = Size(320f, 320f)) {
        val unspecified = flat.colors.copy(
            defaultButtonHoverBackground = Color.Unspecified,
            defaultButtonPressedBackground = Color.Unspecified,
        )
        val themes = listOf(
            flat,
            flat.copy(colors = unspecified),
            flat.copy(colors = unspecified, style = flat.style.copy(filledDefaultButtons = false)),
            flat.copy(style = flat.style.copy(filledDefaultButtons = false)),
        )
        setContent {
            Column(Modifier.padding(8.dp)) {
                themes.forEachIndexed { index, theme ->
                    SwingTheme(theme) {
                        JButton("", {}, modifier = Modifier.testTag("default-$index"), isDefault = true, minWidth = 72.dp)
                    }
                }
            }
        }
        val expected = listOf(
            listOf(Color.Blue, Color.Magenta, Color.Cyan),
            listOf(Color.Blue, Color.Blue, Color.Blue),
            listOf(Color.White, Color.Yellow, Color.Green),
            listOf(Color.White, Color.Magenta, Color.Cyan),
        )
        for ((index, states) in expected.withIndex()) {
            val button = onNodeWithTag("default-$index")
            fun fill() = button.captureToImage().toPixelMap().let { it[it.width / 2, it.height / 2] }
            assertEquals(states[0], fill(), "Idle $index")
            button.performMouseInput { moveTo(center) }
            assertEquals(states[1], fill(), "Hovered $index")
            button.performMouseInput { press() }
            assertEquals(states[2], fill(), "Pressed $index")
            button.performMouseInput { release() }
        }
    }

    @Test
    fun squareAndRoundCornersOverrideTheThemeAndDefaultTextUsesItsOwnWeight() = runSkikoComposeUiTest(size = Size(320f, 320f)) {
        setContent {
            SwingTheme(flat) {
                Column(Modifier.background(Color.Black).padding(8.dp)) {
                    for (type in listOf(JButtonType.Normal, JButtonType.Square, JButtonType.Round)) {
                        JButton(type.name, {}, modifier = Modifier.testTag(type.name), type = type)
                    }
                    JButton("Default", {}, isDefault = true)
                }
            }
        }
        for (type in listOf(JButtonType.Normal, JButtonType.Square, JButtonType.Round)) {
            val pixels = onNodeWithTag(type.name).captureToImage().toPixelMap()
            val scale = pixels.height / 32f
            assertEquals(if (type == JButtonType.Square) Color.White else Color.Black, pixels[0, 0], type.name)
            val nearCorner = pixels[(4 * scale).roundToInt(), (2 * scale).roundToInt()]
            assertEquals(if (type == JButtonType.Round) Color.Black else Color.White, nearCorner, type.name)
        }
        for ((label, weight) in listOf("Normal" to FontWeight.Normal, "Default" to FontWeight.Bold)) {
            onNodeWithText(label, useUnmergedTree = true).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { get ->
                val layouts = mutableListOf<TextLayoutResult>()
                assertTrue(get(layouts))
                assertEquals(weight, layouts.single().layoutInput.style.fontWeight)
            }
        }
    }

    @Test
    fun helpButtonsHaveAccessibleNamesCompactGeometryAndOneActivationPerInput() = runSkikoComposeUiTest(size = Size(320f, 180f)) {
        var clicks = 0
        setContent {
            SwingTheme(flat) {
                Column(Modifier.padding(8.dp)) {
                    JButton("Context help", { clicks++ }, type = JButtonType.Help)
                    JButton(text = {}, onClick = { clicks++ }, enabled = false, type = JButtonType.Help, minWidth = 72.dp)
                }
            }
        }
        val help = onNodeWithContentDescription("Context help")
        help.assertHasClickAction().assertWidthIsEqualTo(26.dp).assertHeightIsEqualTo(26.dp)
        assertEquals(Role.Button, help.fetchSemanticsNode().config[SemanticsProperties.Role])
        help.performMouseInput { click() }
        help.performSemanticsAction(SemanticsActions.RequestFocus)
        help.assertIsFocused().performKeyInput {
            keyDown(Key.Spacebar)
            keyUp(Key.Spacebar)
            keyDown(Key.Enter)
            keyUp(Key.Enter)
        }
        val disabled = onNodeWithContentDescription("Help")
        disabled.assertIsNotEnabled().assertWidthIsEqualTo(72.dp).assertHeightIsEqualTo(26.dp)
        disabled.performMouseInput { click() }
        runOnIdle { assertEquals(3, clicks) }
    }
}
