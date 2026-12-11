package cn.enaium.swing.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cn.enaium.swing.internal.SwingText
import cn.enaium.swing.internal.SwingTooltipArea
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A standalone Swing table header. `JTable` renders its own header, but this
 * component can be used above custom table views.
 */
@Composable
fun JTableHeader(
    columns: List<JTableColumn>,
    modifier: Modifier = Modifier,
    toolTipText: String? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val metrics = look.metrics
    SwingTooltipArea(toolTipText, modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(metrics.tableHeaderHeight)
                .background(colors.tableHeaderBackground)
                .drawBehind {
                    val stroke = 1.dp.toPx()
                    drawLine(
                        color = colors.tableHeaderBorder,
                        start = Offset(0f, size.height - stroke / 2f),
                        end = Offset(size.width, size.height - stroke / 2f),
                        strokeWidth = stroke,
                    )
                    if (!look.flat) {
                        drawLine(
                            colors.controlHighlight,
                            Offset(0f, stroke / 2f),
                            Offset(size.width, stroke / 2f),
                            stroke,
                        )
                        drawLine(
                            colors.controlHighlight,
                            Offset(stroke / 2f, 0f),
                            Offset(stroke / 2f, size.height),
                            stroke,
                        )
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            columns.forEachIndexed { index, column ->
                val widthModifier = if (column.width != null) {
                    Modifier.width(column.width)
                } else {
                    Modifier.weight(1f)
                }
                Box(
                    modifier = widthModifier
                        .height(metrics.tableHeaderHeight)
                        .drawBehind {
                            val stroke = 1.dp.toPx()
                            if (index < columns.lastIndex) {
                                drawLine(
                                    color = colors.tableGrid,
                                    start = Offset(size.width - stroke / 2f, 0f),
                                    end = Offset(size.width - stroke / 2f, size.height),
                                    strokeWidth = stroke,
                                )
                            }
                            if (!look.flat) {
                                drawLine(
                                    colors.controlDarkShadow,
                                    Offset(0f, size.height - stroke / 2f),
                                    Offset(size.width, size.height - stroke / 2f),
                                    stroke,
                                )
                            }
                        },
                    contentAlignment = when (column.horizontalAlignment) {
                        Alignment.CenterHorizontally -> Alignment.Center
                        Alignment.End -> Alignment.CenterEnd
                        else -> Alignment.CenterStart
                    },
                ) {
                    SwingText(
                        text = column.title,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                        color = colors.tableHeaderForeground,
                        fontSize = metrics.fontSize,
                        fontWeight = if (look.flat) FontWeight.SemiBold else look.metrics.inputFontWeight,
                        textAlign = when (column.horizontalAlignment) {
                            Alignment.CenterHorizontally -> TextAlign.Center
                            Alignment.End -> TextAlign.End
                            else -> TextAlign.Start
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
