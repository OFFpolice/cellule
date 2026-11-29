package com.example.graphics

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.Direction
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Hand-drawn blue ballpoint pen drawing primitives on Compose Canvas.
 * Uses deterministic seeded micro-jitter so ink strokes feel organic and steady.
 */
object HandDrawnPenEngine {

    fun DrawScope.drawBallpointLine(
        start: Offset,
        end: Offset,
        color: Color,
        deepColor: Color,
        strokeWidth: Float,
        seed: Int,
        jitterPx: Float = 1.2f,
        alpha: Float = 1f
    ) {
        val rng = Random(seed)
        val dx = end.x - start.x
        val dy = end.y - start.y
        val len = hypot(dx, dy).coerceAtLeast(1f)
        val nx = -dy / len
        val ny = dx / len

        val segments = 3
        val path = Path().apply {
            moveTo(start.x, start.y)
            for (i in 1..segments) {
                val t = i.toFloat() / segments
                val midT = (i - 0.5f) / segments
                val wobble = if (i == segments) 0f else (rng.nextFloat() - 0.5f) * 2f * jitterPx
                val ctrlWobble = (rng.nextFloat() - 0.5f) * 2f * jitterPx
                val cx = start.x + dx * midT + nx * ctrlWobble
                val cy = start.y + dy * midT + ny * ctrlWobble
                val ex = start.x + dx * t + nx * wobble
                val ey = start.y + dy * t + ny * wobble
                quadraticTo(cx, cy, ex, ey)
            }
        }

        // Faint ink bleed halo
        drawPath(
            path = path,
            color = color.copy(alpha = 0.14f * alpha),
            style = Stroke(width = strokeWidth * 1.7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Main ballpoint stroke
        drawPath(
            path = path,
            color = color.copy(alpha = 0.92f * alpha),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Fine nib pressure core
        drawPath(
            path = path,
            color = deepColor.copy(alpha = 0.40f * alpha),
            style = Stroke(width = strokeWidth * 0.42f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }

    fun DrawScope.drawHandDrawnGridBox(
        topLeft: Offset,
        cellSize: Float,
        color: Color,
        deepColor: Color,
        strokeWidth: Float,
        seed: Int
    ) {
        val overshoot = 1.6.dp.toPx()
        val jitter = 0.85.dp.toPx()
        // Top
        drawBallpointLine(
            Offset(topLeft.x - overshoot, topLeft.y),
            Offset(topLeft.x + cellSize + overshoot, topLeft.y),
            color, deepColor, strokeWidth, seed + 1, jitter, alpha = 0.68f
        )
        // Bottom
        drawBallpointLine(
            Offset(topLeft.x - overshoot, topLeft.y + cellSize),
            Offset(topLeft.x + cellSize + overshoot, topLeft.y + cellSize),
            color, deepColor, strokeWidth, seed + 2, jitter, alpha = 0.68f
        )
        // Left
        drawBallpointLine(
            Offset(topLeft.x, topLeft.y - overshoot),
            Offset(topLeft.x, topLeft.y + cellSize + overshoot),
            color, deepColor, strokeWidth, seed + 3, jitter, alpha = 0.68f
        )
        // Right
        drawBallpointLine(
            Offset(topLeft.x + cellSize, topLeft.y - overshoot),
            Offset(topLeft.x + cellSize, topLeft.y + cellSize + overshoot),
            color, deepColor, strokeWidth, seed + 4, jitter, alpha = 0.68f
        )
    }

    fun DrawScope.drawHandDrawnCircle(
        center: Offset,
        radius: Float,
        color: Color,
        deepColor: Color,
        strokeWidth: Float,
        seed: Int,
        doubleLoop: Boolean = false,
        fillWash: Color? = null
    ) {
        if (fillWash != null) {
            drawCircle(color = fillWash, radius = radius * 0.96f, center = center)
        }

        val loops = if (doubleLoop) 2 else 1
        for (loop in 0 until loops) {
            val rng = Random(seed + loop * 97)
            val steps = 14
            val path = Path()
            val points = List(steps + 1) { idx ->
                val angle = (idx.toFloat() / steps) * (2f * PI.toFloat()) + loop * 0.45f
                val rJitter = radius * (1f + (rng.nextFloat() - 0.5f) * 0.11f)
                Offset(
                    x = center.x + cos(angle) * rJitter,
                    y = center.y + sin(angle) * rJitter
                )
            }
            path.moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
                val prev = points[i - 1]
                val curr = points[i]
                val mid = Offset((prev.x + curr.x) * 0.5f, (prev.y + curr.y) * 0.5f)
                path.quadraticTo(prev.x, prev.y, mid.x, mid.y)
            }
            path.lineTo(points.last().x, points.last().y)

            val alpha = if (loop == 0) 0.94f else 0.65f
            drawPath(
                path = path,
                color = color.copy(alpha = alpha),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            if (loop == 0) {
                drawPath(
                    path = path,
                    color = deepColor.copy(alpha = 0.35f),
                    style = Stroke(width = strokeWidth * 0.45f, cap = StrokeCap.Round)
                )
            }
        }
    }

    fun DrawScope.drawScribbledWall(
        topLeft: Offset,
        cellSize: Float,
        color: Color,
        deepColor: Color,
        seed: Int
    ) {
        val pad = cellSize * 0.08f
        val x0 = topLeft.x + pad
        val y0 = topLeft.y + pad
        val w = cellSize - pad * 2f

        // Light ink tint behind scribble
        drawRoundRect(
            color = color.copy(alpha = 0.09f),
            topLeft = Offset(x0, y0),
            size = Size(w, w),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )

        val rng = Random(seed)
        val stroke = 2.0.dp.toPx()
        // Diagonal pen hatching strokes (///)
        val linesCount = 5
        for (i in 0 until linesCount) {
            val frac = (i + 0.5f) / linesCount
            val p1 = if (frac < 0.5f) {
                Offset(x0 + w * frac * 2f, y0)
            } else {
                Offset(x0 + w, y0 + w * (frac - 0.5f) * 2f)
            }
            val p2 = if (frac < 0.5f) {
                Offset(x0, y0 + w * frac * 2f)
            } else {
                Offset(x0 + w * (frac - 0.5f) * 2f, y0 + w)
            }
            drawBallpointLine(
                p1, p2, color, deepColor, stroke,
                seed = seed + i * 19,
                jitterPx = 1.6f,
                alpha = 0.78f + rng.nextFloat() * 0.14f
            )
        }
        // Reverse diagonal cross-hatch (\\\) for dense pen scribble
        for (i in 1..3) {
            val frac = i / 4f
            val p1 = Offset(x0 + w * (1f - frac), y0 + pad * 0.5f)
            val p2 = Offset(x0 + w - pad * 0.5f, y0 + w * frac)
            drawBallpointLine(
                p1, p2, color, deepColor, stroke * 0.85f,
                seed = seed + 120 + i * 23,
                jitterPx = 1.5f,
                alpha = 0.52f
            )
        }
    }

    fun DrawScope.drawFinishStar(
        center: Offset,
        radius: Float,
        color: Color,
        deepColor: Color,
        isReached: Boolean,
        seed: Int
    ) {
        val innerR = radius * 0.44f
        val rng = Random(seed)
        val starPath = Path()
        for (i in 0 until 10) {
            val r = (if (i % 2 == 0) radius else innerR) * (0.96f + rng.nextFloat() * 0.08f)
            val angle = (-90.0 + i * 36.0) * PI / 180.0
            val px = center.x + (cos(angle) * r).toFloat()
            val py = center.y + (sin(angle) * r).toFloat()
            if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
        }
        starPath.close()

        drawPath(
            path = starPath,
            color = if (isReached) color.copy(alpha = 0.34f) else color.copy(alpha = 0.14f)
        )
        drawPath(
            path = starPath,
            color = color,
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = starPath,
            color = deepColor.copy(alpha = 0.4f),
            style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }

    fun DrawScope.drawDirectionalArrow(
        center: Offset,
        cellSize: Float,
        direction: Direction,
        color: Color,
        deepColor: Color,
        isVisited: Boolean,
        seed: Int
    ) {
        val len = cellSize * 0.28f
        val head = cellSize * 0.14f
        val strokeW = 2.6.dp.toPx()

        val (start, tip, wing1, wing2) = when (direction) {
            Direction.RIGHT -> listOf(
                Offset(center.x - len, center.y),
                Offset(center.x + len, center.y),
                Offset(center.x + len - head, center.y - head),
                Offset(center.x + len - head, center.y + head)
            )
            Direction.LEFT -> listOf(
                Offset(center.x + len, center.y),
                Offset(center.x - len, center.y),
                Offset(center.x - len + head, center.y - head),
                Offset(center.x - len + head, center.y + head)
            )
            Direction.DOWN -> listOf(
                Offset(center.x, center.y - len),
                Offset(center.x, center.y + len),
                Offset(center.x - head, center.y + len - head),
                Offset(center.x + head, center.y + len - head)
            )
            Direction.UP -> listOf(
                Offset(center.x, center.y + len),
                Offset(center.x, center.y - len),
                Offset(center.x - head, center.y - len + head),
                Offset(center.x + head, center.y - len + head)
            )
        }

        drawCircle(
            color = if (isVisited) color.copy(alpha = 0.14f) else color.copy(alpha = 0.06f),
            radius = cellSize * 0.34f,
            center = center
        )
        drawBallpointLine(start, tip, color, deepColor, strokeW, seed + 1, 0.9f)
        drawBallpointLine(wing1, tip, color, deepColor, strokeW, seed + 2, 0.9f)
        drawBallpointLine(wing2, tip, color, deepColor, strokeW, seed + 3, 0.9f)
    }

    fun DrawScope.drawBridgeCell(
        topLeft: Offset,
        cellSize: Float,
        paperColor: Color,
        color: Color,
        deepColor: Color,
        hDone: Boolean,
        vDone: Boolean,
        seed: Int
    ) {
        val cx = topLeft.x + cellSize * 0.5f
        val cy = topLeft.y + cellSize * 0.5f
        val railOffset = cellSize * 0.18f
        val pad = cellSize * 0.08f
        val strokeW = 2.0.dp.toPx()

        // Vertical underpass guide rails (interrupted under horizontal overpass)
        val vColor = if (vDone) color else color.copy(alpha = 0.55f)
        val gap = railOffset * 1.15f
        // Top vertical rails
        drawBallpointLine(
            Offset(cx - railOffset * 0.72f, topLeft.y + pad),
            Offset(cx - railOffset * 0.72f, cy - gap),
            vColor, deepColor, strokeW * 0.85f, seed + 10, 0.7f
        )
        drawBallpointLine(
            Offset(cx + railOffset * 0.72f, topLeft.y + pad),
            Offset(cx + railOffset * 0.72f, cy - gap),
            vColor, deepColor, strokeW * 0.85f, seed + 11, 0.7f
        )
        // Bottom vertical rails
        drawBallpointLine(
            Offset(cx - railOffset * 0.72f, cy + gap),
            Offset(cx - railOffset * 0.72f, topLeft.y + cellSize - pad),
            vColor, deepColor, strokeW * 0.85f, seed + 12, 0.7f
        )
        drawBallpointLine(
            Offset(cx + railOffset * 0.72f, cy + gap),
            Offset(cx + railOffset * 0.72f, topLeft.y + cellSize - pad),
            vColor, deepColor, strokeW * 0.85f, seed + 13, 0.7f
        )

        // Mask center before drawing horizontal overpass deck
        drawRect(
            color = paperColor.copy(alpha = 0.85f),
            topLeft = Offset(topLeft.x + pad, cy - railOffset),
            size = Size(cellSize - pad * 2f, railOffset * 2f)
        )

        // Horizontal overpass deck rails
        val hColor = if (hDone) color else color.copy(alpha = 0.75f)
        drawBallpointLine(
            Offset(topLeft.x + pad, cy - railOffset),
            Offset(topLeft.x + cellSize - pad, cy - railOffset),
            hColor, deepColor, strokeW, seed + 20, 0.8f
        )
        drawBallpointLine(
            Offset(topLeft.x + pad, cy + railOffset),
            Offset(topLeft.x + cellSize - pad, cy + railOffset),
            hColor, deepColor, strokeW, seed + 21, 0.8f
        )

        // Tiny bridge status dots on edges if incomplete
        if (!hDone || !vDone) {
            val dotR = 2.2.dp.toPx()
            if (!hDone) {
                drawCircle(color.copy(alpha = 0.45f), dotR, Offset(topLeft.x + pad * 1.7f, cy))
                drawCircle(color.copy(alpha = 0.45f), dotR, Offset(topLeft.x + cellSize - pad * 1.7f, cy))
            }
            if (!vDone) {
                drawCircle(color.copy(alpha = 0.45f), dotR, Offset(cx, topLeft.y + pad * 1.7f))
                drawCircle(color.copy(alpha = 0.45f), dotR, Offset(cx, topLeft.y + cellSize - pad * 1.7f))
            }
        }
    }

    fun DrawScope.drawPlayerInkStroke(
        centers: List<Offset>,
        inkColor: Color,
        deepColor: Color,
        strokeWidth: Float,
        cornerRadius: Float,
        liveDragOffset: Offset? = null,
        isComplete: Boolean = false
    ) {
        if (centers.isEmpty()) return

        if (centers.size >= 2) {
            val inkPath = Path().apply {
                moveTo(centers.first().x, centers.first().y)
                for (i in 1 until centers.size) {
                    lineTo(centers[i].x, centers[i].y)
                }
            }

            val cornerEffect = PathEffect.cornerPathEffect(cornerRadius)

            // Soft ballpoint ink bleed aura
            drawPath(
                path = inkPath,
                color = inkColor.copy(alpha = if (isComplete) 0.24f else 0.16f),
                style = Stroke(
                    width = strokeWidth * 2.05f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = cornerEffect
                )
            )
            // Main royal blue ink stroke
            drawPath(
                path = inkPath,
                color = inkColor,
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = cornerEffect
                )
            )
            // Inner darker nib pressure line
            drawPath(
                path = inkPath,
                color = deepColor.copy(alpha = 0.50f),
                style = Stroke(
                    width = strokeWidth * 0.40f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = cornerEffect
                )
            )
        }

        // Live finger nib stretch from last cell center toward finger
        val last = centers.last()
        if (liveDragOffset != null && !isComplete) {
            val dx = liveDragOffset.x - last.x
            val dy = liveDragOffset.y - last.y
            val dist = hypot(dx, dy)
            val maxStretch = cornerRadius * 1.55f
            val clamped = if (dist > maxStretch && dist > 1f) {
                Offset(
                    last.x + (dx / dist) * maxStretch,
                    last.y + (dy / dist) * maxStretch
                )
            } else {
                liveDragOffset
            }
            drawLine(
                color = inkColor.copy(alpha = 0.55f),
                start = last,
                end = clamped,
                strokeWidth = strokeWidth * 0.8f,
                cap = StrokeCap.Round
            )
            // Ballpoint nib tip glow
            drawCircle(
                color = inkColor.copy(alpha = 0.25f),
                radius = strokeWidth * 1.9f,
                center = clamped
            )
            drawCircle(
                color = deepColor,
                radius = strokeWidth * 0.68f,
                center = clamped
            )
        } else if (!isComplete) {
            // Pen resting dot at current end of stroke
            drawCircle(
                color = inkColor.copy(alpha = 0.22f),
                radius = strokeWidth * 1.65f,
                center = last
            )
            drawCircle(
                color = deepColor,
                radius = strokeWidth * 0.65f,
                center = last
            )
        }
    }
}
