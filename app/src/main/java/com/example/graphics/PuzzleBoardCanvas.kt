package com.example.graphics

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.graphics.HandDrawnPenEngine.drawBallpointLine
import com.example.graphics.HandDrawnPenEngine.drawBridgeCell
import com.example.graphics.HandDrawnPenEngine.drawDirectionalArrow
import com.example.graphics.HandDrawnPenEngine.drawFinishStar
import com.example.graphics.HandDrawnPenEngine.drawHandDrawnCircle
import com.example.graphics.HandDrawnPenEngine.drawHandDrawnGridBox
import com.example.graphics.HandDrawnPenEngine.drawPlayerInkStroke
import com.example.graphics.HandDrawnPenEngine.drawScribbledWall
import com.example.model.CellCoord
import com.example.model.CellType
import com.example.model.Direction
import com.example.model.InkThickness
import com.example.model.PuzzleLevel
import com.example.ui.theme.LocalNotebookPalette
import com.example.viewmodel.ErrorFeedback
import com.example.viewmodel.ParticleEvent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private data class InkParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var radius: Float,
    var alpha: Float,
    val color: Color,
    val isStar: Boolean
)

@Composable
fun PuzzleBoardCanvas(
    level: PuzzleLevel,
    path: List<CellCoord>,
    hintStepCount: Int,
    inkThickness: InkThickness,
    isCompleted: Boolean,
    missingOnFinish: List<CellCoord>,
    errorFeedback: ErrorFeedback?,
    particleEvent: ParticleEvent?,
    onDragCell: (CellCoord) -> Boolean,
    onTapCell: (CellCoord) -> Boolean,
    onStepFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNotebookPalette.current
    val context = LocalContext.current
    val density = LocalDensity.current

    val caveatTypeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.caveat) ?: Typeface.DEFAULT_BOLD
    }

    var liveDragOffset by remember(level.id) { mutableStateOf<Offset?>(null) }
    var isDraggingFromHead by remember(level.id) { mutableStateOf(false) }

    val particles = remember(level.id) { mutableStateListOf<InkParticle>() }

    // Latest callbacks for pointerInput
    val latestPath by rememberUpdatedState(path)
    val latestCompleted by rememberUpdatedState(isCompleted)
    val latestOnDragCell by rememberUpdatedState(onDragCell)
    val latestOnTapCell by rememberUpdatedState(onTapCell)
    val latestOnStepFeedback by rememberUpdatedState(onStepFeedback)

    // Subtle pulsing animation for missed cells & active start/finish rings
    val infiniteTransition = rememberInfiniteTransition(label = "ink_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_value"
    )

    // Brief shake offset on invalid move
    val errorShake = remember { Animatable(0f) }
    LaunchedEffect(errorFeedback?.id) {
        if (errorFeedback != null) {
            errorShake.snapTo(0f)
            errorShake.animateTo(1f, tween(320))
            errorShake.snapTo(0f)
        }
    }

    // Track last board layout metrics for particle spawning
    var boardOrigin by remember { mutableStateOf(Offset.Zero) }
    var boardCellSize by remember { mutableStateOf(64f) }

    LaunchedEffect(particleEvent?.id) {
        val ev = particleEvent ?: return@LaunchedEffect
        val cx = boardOrigin.x + (ev.coord.col + 0.5f) * boardCellSize
        val cy = boardOrigin.y + (ev.coord.row + 0.5f) * boardCellSize
        val count = if (ev.isVictory) 28 else 10
        val rng = Random(ev.id)
        repeat(count) { i ->
            val angle = rng.nextFloat() * 2f * PI.toFloat()
            val speed = (if (ev.isVictory) 110f else 60f) + rng.nextFloat() * 190f
            particles.add(
                InkParticle(
                    x = cx,
                    y = cy,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 40f,
                    radius = (3f + rng.nextFloat() * 4.5f),
                    alpha = 1f,
                    color = if (i % 4 == 0 && ev.isVictory) palette.redPen else palette.inkPrimary,
                    isStar = ev.isVictory && i % 3 == 0
                )
            )
        }
    }

    LaunchedEffect(particles.isNotEmpty()) {
        if (particles.isEmpty()) return@LaunchedEffect
        var lastTime = withFrameNanos { it }
        while (particles.isNotEmpty()) {
            val now = withFrameNanos { it }
            val dt = ((now - lastTime) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastTime = now
            val iterator = particles.listIterator()
            while (iterator.hasNext()) {
                val p = iterator.next()
                p.x += p.vx * dt
                p.y += p.vy * dt
                p.vy += 260f * dt // gentle gravity
                p.alpha -= 1.45f * dt
                if (p.alpha <= 0f) {
                    iterator.remove()
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("puzzle_board_canvas")
            .semantics {
                contentDescription = "Игровое поле головоломки ${level.title}, ${level.rows} на ${level.cols}"
            }
    ) {
        val availWidthPx = with(density) { maxWidth.toPx() }
        val availHeightPx = with(density) { maxHeight.toPx() }

        val cellPx = remember(availWidthPx, availHeightPx, level.rows, level.cols) {
            min(availWidthPx / level.cols, availHeightPx / level.rows) * 0.92f
        }
        val gridW = cellPx * level.cols
        val gridH = cellPx * level.rows
        val originX = (availWidthPx - gridW) * 0.5f
        val originY = (availHeightPx - gridH) * 0.5f

        boardOrigin = Offset(originX, originY)
        boardCellSize = cellPx

        fun offsetToCoord(pos: Offset): CellCoord? {
            val col = floor((pos.x - originX) / cellPx).toInt()
            val row = floor((pos.y - originY) / cellPx).toInt()
            return if (row in 0 until level.rows && col in 0 until level.cols) {
                CellCoord(row, col)
            } else {
                null
            }
        }

        fun cellCenter(coord: CellCoord): Offset = Offset(
            x = originX + (coord.col + 0.5f) * cellPx,
            y = originY + (coord.row + 0.5f) * cellPx
        )

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(level.id, cellPx, originX, originY) {
                    detectTapGestures { tapOffset ->
                        if (latestCompleted) return@detectTapGestures
                        val coord = offsetToCoord(tapOffset) ?: return@detectTapGestures
                        if (latestOnTapCell(coord)) {
                            latestOnStepFeedback()
                        }
                    }
                }
                .pointerInput(level.id, cellPx, originX, originY) {
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            if (latestCompleted) return@detectDragGestures
                            val coord = offsetToCoord(startOffset)
                            val head = latestPath.lastOrNull()
                            if (coord != null && head != null) {
                                // Allow starting drag directly from head OR adjacent cell OR earlier cell
                                isDraggingFromHead = coord == head || coord.isAdjacentTo(head)
                                if (isDraggingFromHead) {
                                    liveDragOffset = startOffset
                                    if (coord != head && latestOnDragCell(coord)) {
                                        latestOnStepFeedback()
                                    }
                                } else if (latestOnTapCell(coord)) {
                                    isDraggingFromHead = true
                                    liveDragOffset = startOffset
                                    latestOnStepFeedback()
                                }
                            }
                        },
                        onDrag = { change, _ ->
                            if (latestCompleted) return@detectDragGestures
                            change.consume()
                            val pos = change.position
                            if (isDraggingFromHead) {
                                liveDragOffset = pos
                                val coord = offsetToCoord(pos)
                                if (coord != null && coord != latestPath.lastOrNull()) {
                                    // Require finger to be reasonably inside target cell to prevent edge jitter
                                    val center = cellCenter(coord)
                                    val dx = kotlin.math.abs(pos.x - center.x)
                                    val dy = kotlin.math.abs(pos.y - center.y)
                                    if (dx < cellPx * 0.44f && dy < cellPx * 0.44f) {
                                        if (latestOnDragCell(coord)) {
                                            latestOnStepFeedback()
                                        }
                                    }
                                }
                            }
                        },
                        onDragEnd = {
                            liveDragOffset = null
                            isDraggingFromHead = false
                        },
                        onDragCancel = {
                            liveDragOffset = null
                            isDraggingFromHead = false
                        }
                    )
                }
        ) {
            val shakeShift = if (errorShake.value > 0f) {
                sin(errorShake.value * 5f * PI.toFloat()) * 6.dp.toPx() * (1f - errorShake.value)
            } else {
                0f
            }

            // Compute bridge crossing status from current path
            val bridgeHorizontalDone = mutableSetOf<CellCoord>()
            val bridgeVerticalDone = mutableSetOf<CellCoord>()
            for (i in 1 until path.size) {
                val curr = path[i]
                if (level.grid[curr.row][curr.col] is CellType.Bridge) {
                    val dir = Direction.between(path[i - 1], curr)
                    if (dir != null) {
                        if (dir.isHorizontal()) bridgeHorizontalDone.add(curr)
                        else bridgeVerticalDone.add(curr)
                    }
                }
            }

            // 1. Hand-drawn outer border & subtle cell boxes
            val gridStroke = 1.65.dp.toPx()
            for (r in 0 until level.rows) {
                for (c in 0 until level.cols) {
                    val tl = Offset(originX + c * cellPx + shakeShift, originY + r * cellPx)
                    val coord = CellCoord(r, c)
                    val cell = level.grid[r][c]
                    val seed = level.id * 1000 + r * 31 + c * 17

                    // Soft wash on visited normal cells
                    val isVisited = coord in path
                    if (isVisited && cell !is CellType.Wall && cell !is CellType.Bridge) {
                        drawRect(
                            color = palette.inkWash.copy(alpha = 0.08f),
                            topLeft = tl,
                            size = androidx.compose.ui.geometry.Size(cellPx, cellPx)
                        )
                    }

                    // Hand-drawn square outline
                    drawHandDrawnGridBox(
                        topLeft = tl,
                        cellSize = cellPx,
                        color = palette.inkPrimary.copy(alpha = 0.55f),
                        deepColor = palette.inkDeep,
                        strokeWidth = gridStroke,
                        seed = seed
                    )
                }
            }

            // Bold double-inked outer frame of the puzzle board
            val framePad = 2.dp.toPx()
            val frameLeft = originX - framePad + shakeShift
            val frameTop = originY - framePad
            val frameRight = originX + gridW + framePad + shakeShift
            val frameBottom = originY + gridH + framePad
            val frameStroke = 2.4.dp.toPx()
            drawBallpointLine(Offset(frameLeft, frameTop), Offset(frameRight, frameTop), palette.inkPrimary, palette.inkDeep, frameStroke, level.id * 91 + 1)
            drawBallpointLine(Offset(frameRight, frameTop), Offset(frameRight, frameBottom), palette.inkPrimary, palette.inkDeep, frameStroke, level.id * 91 + 2)
            drawBallpointLine(Offset(frameRight, frameBottom), Offset(frameLeft, frameBottom), palette.inkPrimary, palette.inkDeep, frameStroke, level.id * 91 + 3)
            drawBallpointLine(Offset(frameLeft, frameBottom), Offset(frameLeft, frameTop), palette.inkPrimary, palette.inkDeep, frameStroke, level.id * 91 + 4)

            // 2. Draw cell mechanics (Walls, Bridges, Start, Finish, Waypoints, Arrows)
            for (r in 0 until level.rows) {
                for (c in 0 until level.cols) {
                    val coord = CellCoord(r, c)
                    val tl = Offset(originX + c * cellPx + shakeShift, originY + r * cellPx)
                    val center = Offset(tl.x + cellPx * 0.5f, tl.y + cellPx * 0.5f)
                    val seed = level.id * 2000 + r * 43 + c * 29
                    val isVisited = coord in path

                    when (val cell = level.grid[r][c]) {
                        is CellType.Wall -> {
                            drawScribbledWall(
                                topLeft = tl,
                                cellSize = cellPx,
                                color = palette.inkPrimary,
                                deepColor = palette.inkDeep,
                                seed = seed
                            )
                        }
                        is CellType.Bridge -> {
                            drawBridgeCell(
                                topLeft = tl,
                                cellSize = cellPx,
                                paperColor = palette.paperBg,
                                color = palette.inkPrimary,
                                deepColor = palette.inkDeep,
                                hDone = coord in bridgeHorizontalDone,
                                vDone = coord in bridgeVerticalDone,
                                seed = seed
                            )
                        }
                        is CellType.Start -> {
                            drawHandDrawnCircle(
                                center = center,
                                radius = cellPx * 0.30f,
                                color = palette.inkPrimary,
                                deepColor = palette.inkDeep,
                                strokeWidth = 2.4.dp.toPx(),
                                seed = seed,
                                doubleLoop = true,
                                fillWash = palette.inkPrimary.copy(alpha = 0.16f)
                            )
                            drawCircle(
                                color = palette.inkPrimary,
                                radius = cellPx * 0.10f,
                                center = center
                            )
                        }
                        is CellType.Finish -> {
                            drawFinishStar(
                                center = center,
                                radius = cellPx * 0.31f,
                                color = if (isCompleted) palette.successPen else palette.inkPrimary,
                                deepColor = palette.inkDeep,
                                isReached = isVisited,
                                seed = seed
                            )
                        }
                        is CellType.Waypoint -> {
                            drawHandDrawnCircle(
                                center = center,
                                radius = cellPx * 0.30f,
                                color = if (isVisited) palette.inkDeep else palette.inkPrimary,
                                deepColor = palette.inkDeep,
                                strokeWidth = 2.2.dp.toPx(),
                                seed = seed,
                                doubleLoop = isVisited,
                                fillWash = if (isVisited) palette.inkPrimary.copy(alpha = 0.22f) else palette.paperCard.copy(alpha = 0.85f)
                            )
                            drawHandwrittenDigit(
                                digit = cell.order.toString(),
                                center = center,
                                textSizePx = cellPx * 0.44f,
                                color = palette.inkDeep,
                                typeface = caveatTypeface
                            )
                        }
                        is CellType.Arrow -> {
                            drawDirectionalArrow(
                                center = center,
                                cellSize = cellPx,
                                direction = cell.direction,
                                color = palette.inkPrimary,
                                deepColor = palette.inkDeep,
                                isVisited = isVisited,
                                seed = seed
                            )
                        }
                        is CellType.Empty -> {
                            // Subtle center dot guide like pencil tick
                            if (!isVisited) {
                                drawCircle(
                                    color = palette.inkPrimary.copy(alpha = 0.16f),
                                    radius = 1.9.dp.toPx(),
                                    center = center
                                )
                            }
                        }
                    }
                }
            }

            // 3. Pencil hint preview if requested
            if (hintStepCount > 1 && !isCompleted) {
                val count = min(hintStepCount, level.solutionPath.size)
                val hintPath = Path().apply {
                    val first = cellCenter(level.solutionPath.first())
                    moveTo(first.x + shakeShift, first.y)
                    for (i in 1 until count) {
                        val pt = cellCenter(level.solutionPath[i])
                        lineTo(pt.x + shakeShift, pt.y)
                    }
                }
                drawPath(
                    path = hintPath,
                    color = palette.pencil.copy(alpha = 0.65f),
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    )
                )
            }

            // 4. Highlight missed cells if user reached Finish too early
            if (missingOnFinish.isNotEmpty()) {
                val ringRadius = cellPx * (0.24f + pulse * 0.08f)
                for (m in missingOnFinish) {
                    val center = cellCenter(m)
                    drawCircle(
                        color = palette.redPen.copy(alpha = 0.72f),
                        radius = ringRadius,
                        center = Offset(center.x + shakeShift, center.y),
                        style = Stroke(
                            width = 2.2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                        )
                    )
                }
            }

            // 5. Player's continuous blue ballpoint ink path
            val pathCenters = path.map {
                val c = cellCenter(it)
                Offset(c.x + shakeShift, c.y)
            }
            drawPlayerInkStroke(
                centers = pathCenters,
                inkColor = if (isCompleted) palette.successPen else palette.inkPrimary,
                deepColor = palette.inkDeep,
                strokeWidth = inkThickness.strokeDp.dp.toPx(),
                cornerRadius = cellPx * 0.28f,
                liveDragOffset = liveDragOffset?.let { Offset(it.x + shakeShift, it.y) },
                isComplete = isCompleted
            )

            // 6. Red pen highlight on invalid target cell
            if (errorFeedback != null && errorFeedback.coord !in missingOnFinish) {
                val ec = cellCenter(errorFeedback.coord)
                drawCircle(
                    color = palette.redPen.copy(alpha = 0.35f),
                    radius = cellPx * 0.34f,
                    center = Offset(ec.x + shakeShift, ec.y),
                    style = Stroke(width = 2.4.dp.toPx())
                )
            }

            // 7. Animated ink splatter & star particles
            for (p in particles) {
                if (p.isStar) {
                    drawHandDrawnDoodleStar(
                        center = Offset(p.x, p.y),
                        outerRadius = p.radius * 1.8f,
                        color = p.color.copy(alpha = p.alpha.coerceIn(0f, 1f)),
                        strokeWidth = 1.6.dp.toPx()
                    )
                } else {
                    drawCircle(
                        color = p.color.copy(alpha = p.alpha.coerceIn(0f, 1f)),
                        radius = p.radius,
                        center = Offset(p.x, p.y)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawHandwrittenDigit(
    digit: String,
    center: Offset,
    textSizePx: Float,
    color: Color,
    typeface: Typeface
) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color.toArgb()
        this.textSize = textSizePx
        this.textAlign = Paint.Align.CENTER
        this.typeface = Typeface.create(typeface, Typeface.BOLD)
    }
    val metrics = paint.fontMetrics
    val baseline = center.y - (metrics.ascent + metrics.descent) * 0.5f
    drawContext.canvas.nativeCanvas.drawText(digit, center.x, baseline, paint)
}
