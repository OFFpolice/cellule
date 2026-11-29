package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CellType
import com.example.model.PuzzleLevel
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.LocalNotebookPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private fun buildSketchBorderPath(width: Float, height: Float, pad: Float, seed: Int): Path {
    val rng = Random(seed)
    val r = width - pad
    val b = height - pad
    val pts = arrayOf(
        Offset(pad, pad), Offset(r, pad),
        Offset(r, b), Offset(pad, b)
    )
    return Path().apply {
        for (side in 0 until 4) {
            val s = pts[side]
            val e = pts[(side + 1) % 4]
            val dx = e.x - s.x
            val dy = e.y - s.y
            val len = hypot(dx, dy).coerceAtLeast(1f)
            val nx = -dy / len
            val ny = dx / len
            moveTo(s.x, s.y)
            val ctrlWobble = (rng.nextFloat() - 0.5f) * 2.2f
            quadraticTo(s.x + dx * 0.5f + nx * ctrlWobble, s.y + dy * 0.5f + ny * ctrlWobble, e.x, e.y)
        }
    }
}

@Composable
fun InkCard(
    modifier: Modifier = Modifier,
    seed: Int = 101,
    highlightBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalNotebookPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = remember { RoundedCornerShape(10.dp) }

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = palette.inkPrimary.copy(alpha = 0.22f)),
            role = Role.Button,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(palette.paperCard.copy(alpha = 0.94f))
            .then(clickModifier)
            .drawWithCache {
                val pad = 2.dp.toPx()
                val shadowOffset = Offset(3.dp.toPx(), 4.dp.toPx())
                val shadowSize = Size((size.width - shadowOffset.x).coerceAtLeast(0f), (size.height - shadowOffset.y).coerceAtLeast(0f))
                val corner = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                val shadowColor = palette.inkPrimary.copy(alpha = 0.08f)
                val borderColor = if (highlightBorder) palette.inkDeep else palette.inkPrimary.copy(alpha = 0.72f)
                val stroke = Stroke(width = if (highlightBorder) 2.3.dp.toPx() else 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val borderPath = buildSketchBorderPath(size.width, size.height, pad, seed)

                onDrawBehind {
                    drawRoundRect(color = shadowColor, topLeft = shadowOffset, size = shadowSize, cornerRadius = corner)
                    drawPath(path = borderPath, color = borderColor, style = stroke)
                }
            },
        content = content
    )
}

@Composable
fun InkActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    enabled: Boolean = true,
    seed: Int = 55,
    content: @Composable RowScope.() -> Unit
) {
    val palette = LocalNotebookPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = remember { RoundedCornerShape(10.dp) }

    val bgColor = when {
        !enabled -> palette.paperEdge.copy(alpha = 0.5f)
        filled -> palette.inkPrimary
        else -> palette.paperCard.copy(alpha = 0.92f)
    }
    val strokeColor = if (enabled) palette.inkPrimary else palette.pencil.copy(alpha = 0.4f)

    Row(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(shape)
            .background(bgColor)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(
                    color = if (filled) Color.White.copy(alpha = 0.3f) else palette.inkPrimary.copy(alpha = 0.2f)
                ),
                role = Role.Button,
                onClick = onClick
            )
            .drawWithCache {
                if (filled) {
                    onDrawBehind {}
                } else {
                    val pad = 2.dp.toPx()
                    val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val borderPath = buildSketchBorderPath(size.width, size.height, pad, seed)
                    onDrawBehind {
                        drawPath(path = borderPath, color = strokeColor, style = stroke)
                    }
                }
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        content = content
    )
}

@Composable
fun TeacherGradeStamp(
    gradeText: String = "5+",
    modifier: Modifier = Modifier,
    sizeDp: Int = 44
) {
    val palette = LocalNotebookPalette.current
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .drawWithCache {
                val center = Offset(size.width * 0.5f, size.height * 0.5f)
                val radius = size.minDimension * 0.43f
                val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val loopPath = Path().apply {
                    val rng = Random(777)
                    val steps = 14
                    for (loop in 0 until 2) {
                        val pts = List(steps + 1) { idx ->
                            val a = (idx.toFloat() / steps) * (2f * PI.toFloat()) + loop * 0.45f
                            val r = radius * (1f + (rng.nextFloat() - 0.5f) * 0.10f)
                            Offset(center.x + cos(a) * r, center.y + sin(a) * r)
                        }
                        moveTo(pts.first().x, pts.first().y)
                        for (i in 1 until pts.size) {
                            val prev = pts[i - 1]
                            val curr = pts[i]
                            quadraticTo(prev.x, prev.y, (prev.x + curr.x) * 0.5f, (prev.y + curr.y) * 0.5f)
                        }
                        lineTo(pts.last().x, pts.last().y)
                    }
                }
                onDrawBehind {
                    rotate(-11f) {
                        drawCircle(color = palette.redPenWash, radius = radius * 0.96f, center = center)
                        drawPath(path = loopPath, color = palette.redPen, style = stroke)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = gradeText,
            fontFamily = CaveatFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (sizeDp * 0.48f).sp,
            color = palette.redPen
        )
    }
}

@Composable
fun MiniLevelPreview(
    level: PuzzleLevel,
    isSolved: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalNotebookPalette.current
    Spacer(
        modifier = modifier
            .size(48.dp)
            .drawWithCache {
                val cellPx = min(size.width / level.cols, size.height / level.rows) * 0.88f
                val ox = (size.width - cellPx * level.cols) * 0.5f
                val oy = (size.height - cellPx * level.rows) * 0.5f
                val inkColor = if (isSolved) palette.successPen else palette.inkPrimary

                val frameRect = Rect(ox, oy, ox + cellPx * level.cols, oy + cellPx * level.rows)
                val frameStroke = Stroke(width = 1.3.dp.toPx())
                val wallFillPath = Path()
                val detailPath = Path()
                var startCenter: Offset? = null
                var finishCenter: Offset? = null
                val smallDots = ArrayList<Offset>(6)

                for (r in 0 until level.rows) {
                    for (c in 0 until level.cols) {
                        val tlX = ox + c * cellPx
                        val tlY = oy + r * cellPx
                        val cx = tlX + cellPx * 0.5f
                        val cy = tlY + cellPx * 0.5f
                        when (level.grid[r][c]) {
                            is CellType.Wall -> {
                                wallFillPath.addRect(Rect(tlX, tlY, tlX + cellPx, tlY + cellPx))
                                detailPath.moveTo(tlX, tlY)
                                detailPath.lineTo(tlX + cellPx, tlY + cellPx)
                            }
                            is CellType.Start -> startCenter = Offset(cx, cy)
                            is CellType.Finish -> finishCenter = Offset(cx, cy)
                            is CellType.Bridge -> {
                                detailPath.moveTo(tlX + cellPx * 0.15f, cy)
                                detailPath.lineTo(tlX + cellPx * 0.85f, cy)
                                detailPath.moveTo(cx, tlY + cellPx * 0.15f)
                                detailPath.lineTo(cx, tlY + cellPx * 0.85f)
                            }
                            is CellType.Waypoint, is CellType.Arrow -> smallDots.add(Offset(cx, cy))
                            is CellType.Empty -> Unit
                        }
                    }
                }

                val solvedPath = if (isSolved && level.solutionPath.size >= 2) {
                    Path().apply {
                        val p0 = level.solutionPath.first()
                        moveTo(ox + (p0.col + 0.5f) * cellPx, oy + (p0.row + 0.5f) * cellPx)
                        for (i in 1 until level.solutionPath.size) {
                            val p = level.solutionPath[i]
                            lineTo(ox + (p.col + 0.5f) * cellPx, oy + (p.row + 0.5f) * cellPx)
                        }
                    }
                } else null

                val lineStroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val solvedColor = palette.inkPrimary.copy(alpha = 0.55f)

                onDrawBehind {
                    drawRect(
                        color = inkColor.copy(alpha = 0.65f),
                        topLeft = frameRect.topLeft,
                        size = frameRect.size,
                        style = frameStroke
                    )
                    drawPath(wallFillPath, color = inkColor.copy(alpha = 0.28f))
                    drawPath(detailPath, color = inkColor.copy(alpha = 0.7f), style = lineStroke)
                    startCenter?.let { drawCircle(inkColor, cellPx * 0.25f, it) }
                    finishCenter?.let { drawCircle(inkColor, cellPx * 0.26f, it, style = frameStroke) }
                    for (d in smallDots) {
                        drawCircle(inkColor.copy(alpha = 0.5f), cellPx * 0.16f, d)
                    }
                    solvedPath?.let { drawPath(it, color = solvedColor, style = lineStroke) }
                }
            }
    )
}

@Composable
fun InkTitleSquiggle(modifier: Modifier = Modifier) {
    val palette = LocalNotebookPalette.current
    Spacer(
        modifier = modifier.drawWithCache {
            val path = Path().apply {
                moveTo(0f, size.height * 0.55f)
                val waves = 6
                val seg = size.width / waves
                for (i in 0 until waves) {
                    val x1 = i * seg + seg * 0.5f
                    val y1 = if (i % 2 == 0) 0f else size.height
                    val x2 = (i + 1) * seg
                    val y2 = size.height * 0.55f
                    quadraticTo(x1, y1, x2, y2)
                }
            }
            val stroke = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            onDrawBehind {
                drawPath(path = path, color = palette.inkPrimary, style = stroke)
            }
        }
    )
}
