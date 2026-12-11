package cn.enaium.swing.internal

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Built-in glyphs used by Swing controls. Drawn with Canvas on every platform. */
internal enum class SwingGlyphKind {
    Check,
    Cross,
    ArrowUp,
    ArrowDown,
    ArrowLeft,
    ArrowRight,
    ChevronDown,
    ChevronRight,
    ChevronUp,
    ChevronLeft,
    Folder,
    FolderOpen,
    File,
    Eye,
    EyeOff,
    Search,
    Plus,
    Minus,
    Menu,
    Dot,
    TriangleDown,
    TriangleUp,
    TriangleLeft,
    TriangleRight,
    Info,
    Question,
    Warning,
    Error,
}

@Composable
internal fun SwingGlyph(
    kind: SwingGlyphKind,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    strokeWidth: Dp = 1.4.dp,
) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sx = w / 16f
        val sy = h / 16f
        val stroke = Stroke(
            width = strokeWidth.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        fun path(block: Path.() -> Unit) = Path().apply(block)

        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(color, Offset(x1 * sx, y1 * sy), Offset(x2 * sx, y2 * sy), strokeWidth.toPx(), StrokeCap.Round)
        }

        when (kind) {
            SwingGlyphKind.Check -> {
                drawPath(
                    Path().apply {
                        moveTo(3f * sx, 8.3f * sy)
                        lineTo(6.5f * sx, 11.6f * sy)
                        lineTo(13f * sx, 4.5f * sy)
                    },
                    color,
                    style = stroke,
                )
            }

            SwingGlyphKind.Cross -> {
                line(4f, 4f, 12f, 12f)
                line(12f, 4f, 4f, 12f)
            }

            SwingGlyphKind.ArrowUp -> {
                line(8f, 13f, 8f, 3.5f)
                line(8f, 3.5f, 4.5f, 7f)
                line(8f, 3.5f, 11.5f, 7f)
            }

            SwingGlyphKind.ArrowDown -> {
                line(8f, 3f, 8f, 12.5f)
                line(8f, 12.5f, 4.5f, 9f)
                line(8f, 12.5f, 11.5f, 9f)
            }

            SwingGlyphKind.ArrowLeft -> {
                line(13f, 8f, 3.5f, 8f)
                line(3.5f, 8f, 7f, 4.5f)
                line(3.5f, 8f, 7f, 11.5f)
            }

            SwingGlyphKind.ArrowRight -> {
                line(3f, 8f, 12.5f, 8f)
                line(12.5f, 8f, 9f, 4.5f)
                line(12.5f, 8f, 9f, 11.5f)
            }

            SwingGlyphKind.ChevronDown -> {
                line(4f, 6.5f, 8f, 10.5f)
                line(8f, 10.5f, 12f, 6.5f)
            }

            SwingGlyphKind.ChevronRight -> {
                line(6.5f, 4f, 10.5f, 8f)
                line(10.5f, 8f, 6.5f, 12f)
            }

            SwingGlyphKind.ChevronUp -> {
                line(4f, 9.5f, 8f, 5.5f)
                line(8f, 5.5f, 12f, 9.5f)
            }

            SwingGlyphKind.ChevronLeft -> {
                line(9.5f, 4f, 5.5f, 8f)
                line(5.5f, 8f, 9.5f, 12f)
            }

            SwingGlyphKind.Folder -> {
                drawPath(
                    path {
                        moveTo(1.5f * sx, 4f * sy)
                        lineTo(6f * sx, 4f * sy)
                        lineTo(7.5f * sx, 6f * sy)
                        lineTo(14.5f * sx, 6f * sy)
                        lineTo(14.5f * sx, 13f * sy)
                        lineTo(1.5f * sx, 13f * sy)
                        close()
                    },
                    color = color.copy(alpha = 0.18f),
                )
                drawPath(
                    path {
                        moveTo(1.5f * sx, 4f * sy)
                        lineTo(6f * sx, 4f * sy)
                        lineTo(7.5f * sx, 6f * sy)
                        lineTo(14.5f * sx, 6f * sy)
                        lineTo(14.5f * sx, 13f * sy)
                        lineTo(1.5f * sx, 13f * sy)
                        close()
                    },
                    color = color,
                    style = stroke,
                )
            }

            SwingGlyphKind.FolderOpen -> {
                drawPath(
                    path {
                        moveTo(1.5f * sx, 4f * sy)
                        lineTo(6f * sx, 4f * sy)
                        lineTo(7.5f * sx, 6f * sy)
                        lineTo(14.5f * sx, 6f * sy)
                        lineTo(14.5f * sx, 7.5f * sy)
                        moveTo(1.5f * sx, 4f * sy)
                        lineTo(1.5f * sx, 12.5f * sy)
                    },
                    color = color,
                    style = stroke,
                )
                drawPath(
                    path {
                        moveTo(1.5f * sx, 12.5f * sy)
                        lineTo(4f * sx, 7.5f * sy)
                        lineTo(15f * sx, 7.5f * sy)
                        lineTo(12.5f * sx, 12.5f * sy)
                        close()
                    },
                    color = color,
                    style = stroke,
                )
            }

            SwingGlyphKind.File -> {
                drawPath(
                    path {
                        moveTo(3.5f * sx, 1.5f * sy)
                        lineTo(9.5f * sx, 1.5f * sy)
                        lineTo(12.5f * sx, 4.5f * sy)
                        lineTo(12.5f * sx, 14.5f * sy)
                        lineTo(3.5f * sx, 14.5f * sy)
                        close()
                    },
                    color = color,
                    style = stroke,
                )
                drawPath(
                    path {
                        moveTo(9.5f * sx, 1.5f * sy)
                        lineTo(9.5f * sx, 4.5f * sy)
                        lineTo(12.5f * sx, 4.5f * sy)
                    },
                    color = color,
                    style = stroke,
                )
            }

            SwingGlyphKind.Eye -> {
                drawPath(
                    path {
                        moveTo(1.5f * sx, 8f * sy)
                        cubicTo(4f * sx, 3.5f * sy, 12f * sx, 3.5f * sy, 14.5f * sx, 8f * sy)
                        cubicTo(12f * sx, 12.5f * sy, 4f * sx, 12.5f * sy, 1.5f * sx, 8f * sy)
                        close()
                    },
                    color = color,
                    style = stroke,
                )
                drawCircle(color, radius = 2.2f * sx, center = Offset(8f * sx, 8f * sy), style = stroke)
            }

            SwingGlyphKind.EyeOff -> {
                drawPath(
                    path {
                        moveTo(1.5f * sx, 8f * sy)
                        cubicTo(4f * sx, 3.5f * sy, 12f * sx, 3.5f * sy, 14.5f * sx, 8f * sy)
                        cubicTo(12f * sx, 12.5f * sy, 4f * sx, 12.5f * sy, 1.5f * sx, 8f * sy)
                        close()
                    },
                    color = color.copy(alpha = 0.55f),
                    style = stroke,
                )
                line(2f, 14f, 14f, 2f)
            }

            SwingGlyphKind.Search -> {
                drawCircle(color, radius = 4.5f * sx, center = Offset(7f * sx, 7f * sy), style = stroke)
                line(10.5f, 10.5f, 14f, 14f)
            }

            SwingGlyphKind.Plus -> {
                line(8f, 3f, 8f, 13f)
                line(3f, 8f, 13f, 8f)
            }

            SwingGlyphKind.Minus -> {
                line(3f, 8f, 13f, 8f)
            }

            SwingGlyphKind.Menu -> {
                line(3f, 4.5f, 13f, 4.5f)
                line(3f, 8f, 13f, 8f)
                line(3f, 11.5f, 13f, 11.5f)
            }

            SwingGlyphKind.Dot -> {
                drawCircle(color, radius = 2f * sx, center = Offset(8f * sx, 8f * sy))
            }

            SwingGlyphKind.TriangleDown -> {
                drawPath(
                    Path().apply {
                        moveTo(3.5f * sx, 5.5f * sy)
                        lineTo(12.5f * sx, 5.5f * sy)
                        lineTo(8f * sx, 11f * sy)
                        close()
                    },
                    color = color,
                )
            }

            SwingGlyphKind.TriangleUp -> {
                drawPath(
                    Path().apply {
                        moveTo(3.5f * sx, 10.5f * sy)
                        lineTo(12.5f * sx, 10.5f * sy)
                        lineTo(8f * sx, 5f * sy)
                        close()
                    },
                    color = color,
                )
            }

            SwingGlyphKind.TriangleLeft -> {
                drawPath(
                    Path().apply {
                        moveTo(10.5f * sx, 3.5f * sy)
                        lineTo(10.5f * sx, 12.5f * sy)
                        lineTo(5f * sx, 8f * sy)
                        close()
                    },
                    color = color,
                )
            }

            SwingGlyphKind.TriangleRight -> {
                drawPath(
                    Path().apply {
                        moveTo(5.5f * sx, 3.5f * sy)
                        lineTo(5.5f * sx, 12.5f * sy)
                        lineTo(11f * sx, 8f * sy)
                        close()
                    },
                    color = color,
                )
            }

            SwingGlyphKind.Info -> {
                drawCircle(color, radius = 6.5f * sx, center = Offset(8f * sx, 8f * sy), style = stroke)
                drawCircle(color, radius = 1f * sx, center = Offset(8f * sx, 4.8f * sy))
                line(8f, 7.2f, 8f, 11.5f)
            }

            SwingGlyphKind.Question -> {
                drawCircle(color, radius = 6.5f * sx, center = Offset(8f * sx, 8f * sy), style = stroke)
                drawArc(
                    color = color,
                    startAngle = 200f,
                    sweepAngle = 250f,
                    useCenter = false,
                    topLeft = Offset(5.2f * sx, 3.6f * sy),
                    size = Size(5.6f * sx, 5.6f * sy),
                    style = stroke,
                )
                line(8f, 9.8f, 8f, 11.4f)
                drawCircle(color, radius = 0.9f * sx, center = Offset(8f * sx, 13.2f * sy))
            }

            SwingGlyphKind.Warning -> {
                drawPath(
                    path {
                        moveTo(8f * sx, 1.8f * sy)
                        lineTo(15f * sx, 14f * sy)
                        lineTo(1f * sx, 14f * sy)
                        close()
                    },
                    color = color,
                    style = stroke,
                )
                line(8f, 6f, 8f, 9.8f)
                drawCircle(color, radius = 0.9f * sx, center = Offset(8f * sx, 12f * sy))
            }

            SwingGlyphKind.Error -> {
                drawCircle(color, radius = 6.5f * sx, center = Offset(8f * sx, 8f * sy), style = stroke)
                line(5.5f, 5.5f, 10.5f, 10.5f)
                line(10.5f, 5.5f, 5.5f, 10.5f)
            }
        }
    }
}

/** A 16px chevron used by combo boxes and scroll bars. */
@Composable
internal fun SwingArrow(
    down: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 9.dp,
) {
    SwingGlyph(
        kind = if (down) SwingGlyphKind.ChevronDown else SwingGlyphKind.ChevronUp,
        color = color,
        modifier = modifier,
        size = size,
        strokeWidth = 1.2.dp,
    )
}
