package cn.enaium.swing.sample.gallery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Small hand-drawn icons for the sample gallery.
 *
 * They are plain Compose [Painter]s so the sample needs no image resources and
 * no extra dependencies. Every stroke uses a colour supplied by the caller,
 * normally the active look and feel's icon token.
 */
enum class SampleIcon {
    Star,
    Check,
    Heart,
    Folder,
    Document,
    Gear,
    Info,
    ArrowLeft,
    ArrowRight,
    Home,
    Palette,
    Save,
    Search,
    Trash,
    Warning,
}

class SampleIconPainter(
    private val icon: SampleIcon,
    private val color: Color,
) : Painter() {
    override val intrinsicSize: Size = Size(16f, 16f)

    override fun DrawScope.onDraw() {
        val side = minOf(size.width, size.height)
        val stroke = (side * 0.11f).coerceAtLeast(1f)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = side * 0.36f
        when (icon) {
            SampleIcon.Star -> {
                val path = Path()
                repeat(10) { index ->
                    val angle = -PI / 2.0 + index * PI / 5.0
                    val radius = if (index % 2 == 0) r else r * 0.45f
                    val x = cx + (cos(angle) * radius).toFloat()
                    val y = cy + (sin(angle) * radius).toFloat()
                    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path, color)
            }

            SampleIcon.Check -> {
                val path = Path().apply {
                    moveTo(size.width * 0.2f, size.height * 0.52f)
                    lineTo(size.width * 0.43f, size.height * 0.75f)
                    lineTo(size.width * 0.82f, size.height * 0.26f)
                }
                drawPath(path, color, style = Stroke(stroke * 1.15f))
            }

            SampleIcon.Heart -> {
                val path = Path().apply {
                    moveTo(cx, size.height * 0.82f)
                    cubicTo(
                        size.width * 0.08f, size.height * 0.55f,
                        size.width * 0.16f, size.height * 0.18f,
                        cx, size.height * 0.34f,
                    )
                    cubicTo(
                        size.width * 0.84f, size.height * 0.18f,
                        size.width * 0.92f, size.height * 0.55f,
                        cx, size.height * 0.82f,
                    )
                    close()
                }
                drawPath(path, color)
            }

            SampleIcon.Folder -> {
                val path = Path().apply {
                    moveTo(size.width * 0.12f, size.height * 0.3f)
                    lineTo(size.width * 0.42f, size.height * 0.3f)
                    lineTo(size.width * 0.5f, size.height * 0.4f)
                    lineTo(size.width * 0.88f, size.height * 0.4f)
                    lineTo(size.width * 0.88f, size.height * 0.8f)
                    lineTo(size.width * 0.12f, size.height * 0.8f)
                    close()
                }
                drawPath(path, color, style = Stroke(stroke))
                drawPath(path, color.copy(alpha = 0.22f))
            }

            SampleIcon.Document -> {
                drawRect(
                    color = color,
                    topLeft = Offset(size.width * 0.22f, size.height * 0.12f),
                    size = Size(size.width * 0.56f, size.height * 0.76f),
                    style = Stroke(stroke),
                )
                repeat(3) { line ->
                    val y = size.height * (0.34f + line * 0.16f)
                    drawLine(
                        color = color,
                        start = Offset(size.width * 0.32f, y),
                        end = Offset(size.width * 0.68f, y),
                        strokeWidth = stroke * 0.7f,
                    )
                }
            }

            SampleIcon.Gear -> {
                drawCircle(color, radius = r * 0.5f, center = Offset(cx, cy), style = Stroke(stroke))
                drawCircle(color, radius = r * 0.16f, center = Offset(cx, cy))
                repeat(6) { spoke ->
                    val angle = spoke * PI / 3.0
                    val start = Offset(
                        cx + (cos(angle) * r * 0.58f).toFloat(),
                        cy + (sin(angle) * r * 0.58f).toFloat(),
                    )
                    val end = Offset(
                        cx + (cos(angle) * r).toFloat(),
                        cy + (sin(angle) * r).toFloat(),
                    )
                    drawLine(color, start, end, strokeWidth = stroke)
                }
            }

            SampleIcon.Info -> {
                drawCircle(color, radius = r, center = Offset(cx, cy), style = Stroke(stroke))
                drawCircle(color, radius = stroke * 1.1f, center = Offset(cx, cy - r * 0.42f))
                drawLine(
                    color,
                    Offset(cx, cy - r * 0.08f),
                    Offset(cx, cy + r * 0.48f),
                    strokeWidth = stroke * 1.1f,
                )
            }

            SampleIcon.ArrowLeft -> {
                drawLine(
                    color,
                    Offset(size.width * 0.8f, cy),
                    Offset(size.width * 0.2f, cy),
                    strokeWidth = stroke,
                )
                drawLine(
                    color,
                    Offset(size.width * 0.2f, cy),
                    Offset(size.width * 0.43f, cy - r * 0.52f),
                    strokeWidth = stroke,
                )
                drawLine(
                    color,
                    Offset(size.width * 0.2f, cy),
                    Offset(size.width * 0.43f, cy + r * 0.52f),
                    strokeWidth = stroke,
                )
            }

            SampleIcon.ArrowRight -> {
                drawLine(
                    color,
                    Offset(size.width * 0.2f, cy),
                    Offset(size.width * 0.8f, cy),
                    strokeWidth = stroke,
                )
                drawLine(
                    color,
                    Offset(size.width * 0.8f, cy),
                    Offset(size.width * 0.57f, cy - r * 0.52f),
                    strokeWidth = stroke,
                )
                drawLine(
                    color,
                    Offset(size.width * 0.8f, cy),
                    Offset(size.width * 0.57f, cy + r * 0.52f),
                    strokeWidth = stroke,
                )
            }

            SampleIcon.Home -> {
                val roof = Path().apply {
                    moveTo(size.width * 0.12f, size.height * 0.48f)
                    lineTo(cx, size.height * 0.16f)
                    lineTo(size.width * 0.88f, size.height * 0.48f)
                }
                drawPath(roof, color, style = Stroke(stroke))
                drawRect(
                    color = color,
                    topLeft = Offset(size.width * 0.24f, size.height * 0.46f),
                    size = Size(size.width * 0.52f, size.height * 0.36f),
                    style = Stroke(stroke),
                )
                drawRect(
                    color = color,
                    topLeft = Offset(size.width * 0.44f, size.height * 0.6f),
                    size = Size(size.width * 0.14f, size.height * 0.22f),
                )
            }

            SampleIcon.Palette -> {
                drawCircle(color, radius = r, center = Offset(cx, cy), style = Stroke(stroke))
                drawCircle(color, radius = side * 0.055f, center = Offset(cx - r * 0.45f, cy - r * 0.31f))
                drawCircle(color, radius = side * 0.055f, center = Offset(cx, cy - r * 0.55f))
                drawCircle(color, radius = side * 0.055f, center = Offset(cx + r * 0.48f, cy - r * 0.25f))
                drawCircle(color, radius = side * 0.055f, center = Offset(cx - r * 0.18f, cy + r * 0.52f))
            }

            SampleIcon.Save -> {
                drawRect(
                    color = color,
                    topLeft = Offset(size.width * 0.16f, size.height * 0.14f),
                    size = Size(size.width * 0.68f, size.height * 0.72f),
                    style = Stroke(stroke),
                )
                drawRect(
                    color = color,
                    topLeft = Offset(size.width * 0.32f, size.height * 0.16f),
                    size = Size(size.width * 0.36f, size.height * 0.24f),
                    style = Stroke(stroke),
                )
                drawRect(
                    color = color,
                    topLeft = Offset(size.width * 0.28f, size.height * 0.54f),
                    size = Size(size.width * 0.44f, size.height * 0.28f),
                    style = Stroke(stroke),
                )
            }

            SampleIcon.Search -> {
                drawCircle(
                    color,
                    radius = r * 0.7f,
                    center = Offset(cx - r * 0.18f, cy - r * 0.18f),
                    style = Stroke(stroke),
                )
                drawLine(
                    color,
                    Offset(cx + r * 0.35f, cy + r * 0.35f),
                    Offset(cx + r * 0.92f, cy + r * 0.92f),
                    strokeWidth = stroke * 1.2f,
                )
            }

            SampleIcon.Trash -> {
                drawRect(
                    color = color,
                    topLeft = Offset(size.width * 0.26f, size.height * 0.28f),
                    size = Size(size.width * 0.48f, size.height * 0.58f),
                    style = Stroke(stroke),
                )
                drawLine(
                    color,
                    Offset(size.width * 0.18f, size.height * 0.24f),
                    Offset(size.width * 0.82f, size.height * 0.24f),
                    strokeWidth = stroke,
                )
                drawRect(
                    color = color,
                    topLeft = Offset(size.width * 0.4f, size.height * 0.14f),
                    size = Size(size.width * 0.2f, size.height * 0.08f),
                    style = Stroke(stroke * 0.8f),
                )
                repeat(2) { index ->
                    val x = size.width * (0.4f + index * 0.2f)
                    drawLine(
                        color,
                        Offset(x, size.height * 0.38f),
                        Offset(x, size.height * 0.76f),
                        strokeWidth = stroke * 0.7f,
                    )
                }
            }

            SampleIcon.Warning -> {
                val path = Path().apply {
                    moveTo(cx, size.height * 0.12f)
                    lineTo(size.width * 0.9f, size.height * 0.84f)
                    lineTo(size.width * 0.1f, size.height * 0.84f)
                    close()
                }
                drawPath(path, color.copy(alpha = 0.18f))
                drawPath(path, color, style = Stroke(stroke))
                drawLine(
                    color,
                    Offset(cx, size.height * 0.38f),
                    Offset(cx, size.height * 0.62f),
                    strokeWidth = stroke,
                )
                drawCircle(color, radius = stroke * 0.9f, center = Offset(cx, size.height * 0.72f))
            }
        }
    }
}

/** Remembers a theme-coloured sample icon suitable for [Painter] parameters. */
@Composable
fun rememberSampleIcon(
    icon: SampleIcon,
    color: Color = LocalSwingLookAndFeel.current.colors.icon,
): Painter {
    val resolved = if (color == Color.Unspecified) LocalSwingLookAndFeel.current.colors.icon else color
    return remember(icon, resolved) { SampleIconPainter(icon, resolved) }
}
