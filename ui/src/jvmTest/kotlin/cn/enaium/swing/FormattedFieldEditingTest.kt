package cn.enaium.swing

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.text.TextRange
import cn.enaium.swing.components.JFormattedTextField
import cn.enaium.swing.components.SwingFormatter
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FormattedFieldEditingTest {
    @Test
    fun maskRestoresRejectedSelectionAndMapsAcceptedCaret() = runSkikoComposeUiTest {
        var value by mutableStateOf("1234")
        var accept = false
        val proposals = mutableListOf<String>()
        setContent {
            SwingTheme(MetalLookAndFeel) {
                JFormattedTextField(value, { raw ->
                    proposals += raw
                    if (accept) value = raw
                }, mask = "##-##")
            }
        }
        val field = onNode(hasSetTextAction())
        field.performTextInputSelection(TextRange(1, 4))
        field.performTextInput("8")
        field.assertTextEquals("12-34")
        assertEquals(TextRange(1, 4), field.fetchSemanticsNode().config[SemanticsProperties.TextSelectionRange])
        runOnIdle { accept = true }
        field.performTextInput("8")
        field.assertTextEquals("18-4")
        assertEquals(TextRange(2), field.fetchSemanticsNode().config[SemanticsProperties.TextSelectionRange])
        assertEquals(listOf("184", "184"), proposals)
    }

    @Test
    fun customFormatterFollowsUnchangedTransformedAndExternalValues() = runSkikoComposeUiTest {
        val formatter = object : SwingFormatter {
            override fun format(value: String) = "[$value]"
            override fun parse(text: String) = text.removeSurrounding("[", "]")
        }
        var value by mutableStateOf("A")
        val proposals = mutableListOf<String>()
        setContent {
            SwingTheme(MetalLookAndFeel) {
                JFormattedTextField(value, { raw ->
                    proposals += raw
                    value = raw.uppercase()
                }, formatter = formatter)
            }
        }
        val field = onNode(hasSetTextAction())
        field.performTextReplacement("[a]")
        field.assertTextEquals("[A]")
        field.performTextInputSelection(TextRange(1, 2))
        field.performTextInput("bc")
        field.assertTextEquals("[BC]")
        assertEquals(TextRange(3), field.fetchSemanticsNode().config[SemanticsProperties.TextSelectionRange])
        runOnIdle { value = "XYZ" }
        field.assertTextEquals("[XYZ]")
        assertEquals(listOf("a", "bc"), proposals)
    }
}
