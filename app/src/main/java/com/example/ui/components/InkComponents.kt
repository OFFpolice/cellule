package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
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
import com.example.graphics.HandDrawnPenEngine.drawBallpointLine
import com.example.graphics.HandDrawnPenEngine.drawHandDrawnCircle
import com.example.model.CellType
import com.example.model.PuzzleLevel
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.LocalNotebookPalette
import kotlin.math.min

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
    val shape = RoundedCornerShape(10.dp)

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
            .drawBehind {
                // Soft paper drop shadow offset
                drawRoundRect(
                    color = palette.inkPrimary.copy(alpha = 0.08f),
                    topLeft = Offset(3.dp.toPx(), 4.dp.toPx()),
                    size = Size(size.width - 3.dp.toPx(), size.height - 4.dp.toPx()),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )
                // Hand-drawn pen border
                val borderColor = if (highlightBorder) palette.inkDeep else palette.inkPrimary.copy(alpha = 0.72f)
                val sw = if (highlightBorder) 2.3.dp.toPx() else 1.7.dp.toPx()
                val pad = 2.dp.toPx()
                val r = size.width - pad
                val b = size.height - pad
                drawBallpointLine(Offset(pad, pad), Offset(r, pad), borderColor, palette.inkDeep, sw, seed + 1, 1.0f)
                drawBallpointLine(Offset(r, pad), Offset(r, b), borderColor, palette.inkDeep, sw, seed + 2, 1.0f)
                drawBallpointLine(Offset(r, b), Offset(pad, b), borderColor, palette.inkDeep, sw, seed + 3, 1.0f)
                drawBallpointLine(Offset(pad, b), Offset(pad, pad), borderColor, palette.inkDeep, sw, seed + 4, 1.0f)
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
    val shape = RoundedCornerShape(10.dp)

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
            .drawBehind {
                if (!filled) {
                    val pad = 2.dp.toPx()
                    val r = size.width - pad
                    val b = size.height - pad
                    val sw = 1.7.dp.toPx()
                    drawBallpointLine(Offset(pad, pad), Offset(r, pad), strokeColor, palette.inkDeep, sw, seed + 1, 0.8f)
                    drawBallpointLine(Offset(r, pad), Offset(r, b), strokeColor, palette.inkDeep, sw, seed + 2, 0.8f)
                    drawBallpointLine(Offset(r, b), Offset(pad, b), strokeColor, palette.inkDeep, sw, seed + 3, 0.8f)
                    drawBallpointLine(Offset(pad, b), Offset(pad, pad), strokeColor, palette.inkDeep, sw, seed + 4, 0.8f)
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
            .drawBehind {
                rotate(-11f) {
                    drawHandDrawnCircle(
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = size.minDimension * 0.43f,
                        color = palette.redPen,
                        deepColor = palette.redPen,
                        strokeWidth = 2.2.dp.toPx(),
                        seed = 777,
                        doubleLoop = true,
                        fillWash = palette.redPenWash
                    )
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
    Canvas(modifier = modifier.size(48.dp)) {
        val cellPx = min(size.width / level.cols, size.height / level.rows) * 0.88f
        val ox = (size.width - cellPx * level.cols) * 0.5f
        val oy = (size.height - cellPx * level.rows) * 0.5f
        val inkColor = if (isSolved) palette.successPen else palette.inkPrimary

        // Outer border
        drawRect(
            color = inkColor.copy(alpha = 0.65f),
            topLeft = Offset(ox, oy),
            size = Size(cellPx * level.cols, cellPx * level.rows),
            style = Stroke(width = 1.3.dp.toPx())
        )

        for (r in 0 until level.rows) {
            for (c in 0 until level.cols) {
                val tl = Offset(ox + c * cellPx, oy + r * cellPx)
                val center = Offset(tl.x + cellPx * 0.5f, tl.y + cellPx * 0.5f)
                when (level.grid[r][c]) {
                    is CellType.Wall -> {
                        drawRect(
                            color = inkColor.copy(alpha = 0.28f),
                            topLeft = tl,
                            size = Size(cellPx, cellPx)
                        )
                        drawLine(
                            color = inkColor.copy(alpha = 0.7f),
                            start = tl,
                            end = Offset(tl.x + cellPx, tl.y + cellPx),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    is CellType.Start -> {
                        drawCircle(color = inkColor, radius = cellPx * 0.25f, center = center)
                    }
                    is CellType.Finish -> {
                        drawCircle(
                            color = inkColor,
                            radius = cellPx * 0.26f,
                            center = center,
                            style = Stroke(width = 1.4.dp.toPx())
                        )
                    }
                    is CellType.Bridge -> {
                        drawLine(
                            color = inkColor,
                            start = Offset(tl.x + cellPx * 0.15f, center.y),
                            end = Offset(tl.x + cellPx * 0.85f, center.y),
                            strokeWidth = 1.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = inkColor,
                            start = Offset(center.x, tl.y + cellPx * 0.15f),
                            end = Offset(center.x, tl.y + cellPx * 0.85f),
                            strokeWidth = 1.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    is CellType.Waypoint, is CellType.Arrow -> {
                        drawCircle(
                            color = inkColor.copy(alpha = 0.5f),
                            radius = cellPx * 0.16f,
                            center = center
                        )
                    }
                    is CellType.Empty -> Unit
                }
            }
        }

        // If solved, draw miniature solved path preview
        if (isSolved && level.solutionPath.size >= 2) {
            val path = Path().apply {
                val p0 = level.solutionPath.first()
                moveTo(ox + (p0.col + 0.5f) * cellPx, oy + (p0.row + 0.5f) * cellPx)
                for (i in 1 until level.solutionPath.size) {
                    val p = level.solutionPath[i]
                    lineTo(ox + (p.col + 0.5f) * cellPx, oy + (p.row + 0.5f) * cellPx)
                }
            }
            drawPath(
                path = path,
                color = palette.inkPrimary.copy(alpha = 0.55f),
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
fun InkTitleSquiggle(modifier: Modifier = Modifier) {
    val palette = LocalNotebookPalette.current
    Canvas(modifier = modifier) {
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
        drawPath(
            path = path,
            color = palette.inkPrimary,
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
