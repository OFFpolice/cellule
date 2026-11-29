package com.example.graphics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalNotebookPalette
import com.example.ui.theme.NotebookPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun NotebookPaperSurface(
    modifier: Modifier = Modifier,
    showMarginLine: Boolean = true,
    showBinderHoles: Boolean = true,
    showCornerDoodles: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalNotebookPalette.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.paperBg)
            .drawWithCache {
                val w = size.width.roundToInt().coerceAtLeast(1)
                val h = size.height.roundToInt().coerceAtLeast(1)
                val cachedBitmap = ImageBitmap(w, h, ImageBitmapConfig.Argb8888)
                val canvas = Canvas(cachedBitmap)
                val offscreenScope = CanvasDrawScope()
                offscreenScope.draw(
                    density = this,
                    layoutDirection = layoutDirection,
                    canvas = canvas,
                    size = size
                ) {
                    drawNotebookSheet(
                        palette = palette,
                        showMarginLine = showMarginLine,
                        showBinderHoles = showBinderHoles,
                        showCornerDoodles = showCornerDoodles
                    )
                }
                onDrawBehind {
                    drawImage(cachedBitmap)
                }
            }
    ) {
        content()
    }
}

private fun DrawScope.drawNotebookSheet(
    palette: NotebookPalette,
    showMarginLine: Boolean,
    showBinderHoles: Boolean,
    showCornerDoodles: Boolean
) {
    // Subtle paper vignette / edge warmth
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(palette.paperBg, palette.paperEdge),
            center = Offset(size.width * 0.52f, size.height * 0.45f),
            radius = maxOf(size.width, size.height) * 0.85f
        ),
        size = size
    )

    // Subtle paper fiber speckles (deterministic)
    val grainRng = Random(4207)
    val speckleColor = if (palette.isBlueprintDark) {
        Color.White.copy(alpha = 0.025f)
    } else {
        Color(0xFF8C7D65).copy(alpha = 0.045f)
    }
    repeat(120) {
        val rx = grainRng.nextFloat() * size.width
        val ry = grainRng.nextFloat() * size.height
        val rr = (0.6f + grainRng.nextFloat() * 1.1f).dp.toPx()
        drawCircle(color = speckleColor, radius = rr, center = Offset(rx, ry))
    }

    // Batch 5mm squared grid into two Paths (minor & major)
    val cellPx = 24.dp.toPx()
    val minorPath = Path()
    val majorPath = Path()

    var colIdx = 0
    var x = 0f
    while (x <= size.width) {
        val target = if (colIdx % 5 == 0) majorPath else minorPath
        target.moveTo(x, 0f)
        target.lineTo(x, size.height)
        x += cellPx
        colIdx++
    }

    var rowIdx = 0
    var y = 0f
    while (y <= size.height) {
        val target = if (rowIdx % 5 == 0) majorPath else minorPath
        target.moveTo(0f, y)
        target.lineTo(size.width, y)
        y += cellPx
        rowIdx++
    }

    drawPath(minorPath, color = palette.gridMinor, style = Stroke(width = 0.85.dp.toPx()))
    drawPath(majorPath, color = palette.gridMajor, style = Stroke(width = 1.25.dp.toPx()))

    // Classic Russian school notebook red vertical margin line
    if (showMarginLine) {
        val marginX = (cellPx * 1.85f).coerceAtMost(size.width * 0.14f)
        drawLine(
            color = palette.marginLine.copy(alpha = 0.72f),
            start = Offset(marginX, 0f),
            end = Offset(marginX, size.height),
            strokeWidth = 1.6.dp.toPx()
        )
        drawLine(
            color = palette.marginLine.copy(alpha = 0.25f),
            start = Offset(marginX + 2.dp.toPx(), 0f),
            end = Offset(marginX + 2.dp.toPx(), size.height),
            strokeWidth = 0.8.dp.toPx()
        )
    }

    // Left notebook binder punch holes
    if (showBinderHoles && size.width > 300.dp.toPx()) {
        val holeX = 16.dp.toPx()
        val holeRadius = 7.dp.toPx()
        val holeYs = listOf(size.height * 0.2f, size.height * 0.5f, size.height * 0.8f)
        for (hy in holeYs) {
            drawCircle(
                color = palette.binderHoleShadow.copy(alpha = 0.55f),
                radius = holeRadius + 1.2.dp.toPx(),
                center = Offset(holeX + 1.dp.toPx(), hy + 1.dp.toPx())
            )
            drawCircle(
                color = palette.paperEdge,
                radius = holeRadius,
                center = Offset(holeX, hy)
            )
            drawCircle(
                color = palette.binderHoleShadow.copy(alpha = 0.65f),
                radius = holeRadius,
                center = Offset(holeX, hy),
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }

    // Faint blue ballpoint doodles in the corners
    if (showCornerDoodles) {
        val doodleColor = palette.inkPrimary.copy(alpha = 0.13f)
        drawMarginCubeDoodle(
            center = Offset(size.width - 36.dp.toPx(), size.height - 54.dp.toPx()),
            boxSize = 22.dp.toPx(),
            color = doodleColor
        )
        drawMarginPaperPlaneDoodle(
            origin = Offset(size.width - 54.dp.toPx(), 96.dp.toPx()),
            scale = 20.dp.toPx(),
            color = doodleColor
        )
    }
}

private fun DrawScope.drawMarginCubeDoodle(
    center: Offset,
    boxSize: Float,
    color: Color
) {
    val half = boxSize * 0.5f
    val shift = boxSize * 0.34f
    val path = Path().apply {
        addRect(androidx.compose.ui.geometry.Rect(center.x - half, center.y - half, center.x + half, center.y + half))
        addRect(androidx.compose.ui.geometry.Rect(center.x - half + shift, center.y - half - shift, center.x + half + shift, center.y + half - shift))
        moveTo(center.x - half, center.y - half); lineTo(center.x - half + shift, center.y - half - shift)
        moveTo(center.x + half, center.y - half); lineTo(center.x + half + shift, center.y - half - shift)
        moveTo(center.x + half, center.y + half); lineTo(center.x + half + shift, center.y + half - shift)
        moveTo(center.x - half, center.y + half); lineTo(center.x - half + shift, center.y + half - shift)
    }
    drawPath(path, color = color, style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawMarginPaperPlaneDoodle(
    origin: Offset,
    scale: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(origin.x, origin.y)
        lineTo(origin.x + scale * 1.4f, origin.y - scale * 0.55f)
        lineTo(origin.x + scale * 0.55f, origin.y + scale * 0.55f)
        close()
        moveTo(origin.x + scale * 1.4f, origin.y - scale * 0.55f)
        lineTo(origin.x + scale * 0.3f, origin.y + scale * 0.22f)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    for (i in 1..4) {
        val t = i.toFloat()
        val x = origin.x - t * scale * 0.36f
        val y = origin.y + sin(t * 1.1f) * scale * 0.14f + t * scale * 0.08f
        drawCircle(color = color, radius = 1.2.dp.toPx(), center = Offset(x, y))
    }
}

fun DrawScope.drawHandDrawnDoodleStar(
    center: Offset,
    outerRadius: Float,
    color: Color,
    strokeWidth: Float
) {
    val innerRadius = outerRadius * 0.44f
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val px = center.x + (cos(angle) * r).toFloat()
        val py = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}
