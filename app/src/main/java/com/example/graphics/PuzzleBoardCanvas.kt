package com.example.graphics

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private class InkParticle(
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
    val layoutDirection = LocalLayoutDirection.current

    val caveatBoldTypeface = remember(context) {
        val base = ResourcesCompat.getFont(context, R.font.caveat) ?: Typeface.DEFAULT_BOLD
        Typeface.create(base, Typeface.BOLD)
    }

    // Reused Paint object (zero per-frame allocations)
    val digitPaint = remember(caveatBoldTypeface) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = caveatBoldTypeface
        }
    }

    var liveDragOffset by remember(level.id) { mutableStateOf<Offset?>(null) }
    var isDraggingFromHead by remember(level.id) { mutableStateOf(false) }

    // Pre-allocated particle pool + frame tick only when particles exist
    val particles = remember(level.id) { ArrayList<InkParticle>(32) }
    var particleTick by remember(level.id) { mutableLongStateOf(0L) }

    val latestPath by rememberUpdatedState(path)
    val latestCompleted by rememberUpdatedState(isCompleted)
    val latestOnDragCell by rememberUpdatedState(onDragCell)
    val latestOnTapCell by rememberUpdatedState(onTapCell)
    val latestOnStepFeedback by rememberUpdatedState(onStepFeedback)

    // Run pulse loop ONLY when missingOnFinish is non-empty (0 idle GPU/CPU cost!)
    val pulseAnim = remember { Animatable(0f) }
    LaunchedEffect(missingOnFinish.isNotEmpty()) {
        if (missingOnFinish.isEmpty()) {
            pulseAnim.snapTo(0f)
        } else {
            while (true) {
                pulseAnim.animateTo(1f, tween(700, easing = LinearEasing))
                pulseAnim.animateTo(0f, tween(700, easing = LinearEasing))
            }
        }
    }

    // Brief shake offset on invalid move
    val errorShake = remember { Animatable(0f) }
    LaunchedEffect(errorFeedback?.id) {
        if (errorFeedback != null) {
            errorShake.snapTo(0f)
            errorShake.animateTo(1f, tween(280))
            errorShake.snapTo(0f)
        }
    }

    var boardOrigin by remember { mutableStateOf(Offset.Zero) }
    var boardCellSize by remember { mutableStateOf(64f) }

    LaunchedEffect(particleEvent?.id) {
        val ev = particleEvent ?: return@LaunchedEffect
        val cx = boardOrigin.x + (ev.coord.col + 0.5f) * boardCellSize
        val cy = boardOrigin.y + (ev.coord.row + 0.5f) * boardCellSize
        val count = if (ev.isVictory) 24 else 8
        val rng = Random(ev.id)
        val wasEmpty = particles.isEmpty()
        repeat(count) { i ->
            val angle = rng.nextFloat() * 2f * PI.toFloat()
            val speed = (if (ev.isVictory) 110f else 60f) + rng.nextFloat() * 180f
            particles.add(
                InkParticle(
                    x = cx,
                    y = cy,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 40f,
                    radius = (3f + rng.nextFloat() * 4f),
                    alpha = 1f,
                    color = if (i % 4 == 0 && ev.isVictory) palette.redPen else palette.inkPrimary,
                    isStar = ev.isVictory && i % 3 == 0
                )
            )
        }
        if (wasEmpty && particles.isNotEmpty()) {
            var lastTime = withFrameNanos { it }
            while (particles.isNotEmpty()) {
                val now = withFrameNanos { it }
                val dt = ((now - lastTime) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastTime = now
                var idx = particles.size - 1
                while (idx >= 0) {
                    val p = particles[idx]
                    p.x += p.vx * dt
                    p.y += p.vy * dt
                    p.vy += 260f * dt
                    p.alpha -= 1.6f * dt
                    if (p.alpha <= 0f) {
                        particles.removeAt(idx)
                    }
                    idx--
                }
                particleTick = now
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

        // Bake ALL static hand-drawn grid lines, walls, arrows, digits, start circle once per level/size/theme!
        val staticBoardBitmap = remember(level.id, availWidthPx, availHeightPx, palette) {
            val bmpW = availWidthPx.roundToInt().coerceAtLeast(1)
            val bmpH = availHeightPx.roundToInt().coerceAtLeast(1)
            val bitmap = ImageBitmap(bmpW, bmpH, ImageBitmapConfig.Argb8888)
            val canvas = ComposeCanvas(bitmap)
            val offscreen = CanvasDrawScope()
            offscreen.draw(
                density = density,
                layoutDirection = layoutDirection,
                canvas = canvas,
                size = Size(availWidthPx, availHeightPx)
            ) {
                val gridStroke = 1.65.dp.toPx()
                for (r in 0 until level.rows) {
                    for (c in 0 until level.cols) {
                        val tl = Offset(originX + c * cellPx, originY + r * cellPx)
                        drawHandDrawnGridBox(
                            topLeft = tl,
                            cellSize = cellPx,
                            color = palette.inkPrimary.copy(alpha = 0.55f),
                            deepColor = palette.inkDeep,
                            strokeWidth = gridStroke,
                            seed = level.id * 1000 + r * 31 + c * 17
                        )
                    }
                }

                // Double-inked outer frame
                val framePad = 2.dp.toPx()
                val frameLeft = originX - framePad
                val frameTop = originY - framePad
                val frameRight = originX + gridW + framePad
                val frameBottom = originY + gridH + framePad
                val frameStroke = 2.4.dp.toPx()
                drawBallpointLine(Offset(frameLeft, frameTop), Offset(frameRight, frameTop), palette.inkPrimary, palette.inkDeep, frameStroke, level.id * 91 + 1)
                drawBallpointLine(Offset(frameRight, frameTop), Offset(frameRight, frameBottom), palette.inkPrimary, palette.inkDeep, frameStroke, level.id * 91 + 2)
                drawBallpointLine(Offset(frameRight, frameBottom), Offset(frameLeft, frameBottom), palette.inkPrimary, palette.inkDeep, frameStroke, level.id * 91 + 3)
                drawBallpointLine(Offset(frameLeft, frameBottom), Offset(frameLeft, frameTop), palette.inkPrimary, palette.inkDeep, frameStroke, level.id * 91 + 4)

                // Static cell symbols
                for (r in 0 until level.rows) {
                    for (c in 0 until level.cols) {
                        val tl = Offset(originX + c * cellPx, originY + r * cellPx)
                        val center = Offset(tl.x + cellPx * 0.5f, tl.y + cellPx * 0.5f)
                        val seed = level.id * 2000 + r * 43 + c * 29

                        when (val cell = level.grid[r][c]) {
                            is CellType.Wall -> drawScribbledWall(tl, cellPx, palette.inkPrimary, palette.inkDeep, seed)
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
                                drawCircle(palette.inkPrimary, cellPx * 0.10f, center)
                            }
                            is CellType.Waypoint -> {
                                drawHandDrawnCircle(
                                    center = center,
                                    radius = cellPx * 0.30f,
                                    color = palette.inkPrimary,
                                    deepColor = palette.inkDeep,
                                    strokeWidth = 2.2.dp.toPx(),
                                    seed = seed,
                                    doubleLoop = false,
                                    fillWash = palette.paperCard.copy(alpha = 0.85f)
                                )
                                drawHandwrittenDigitCached(cell.order.toString(), center, cellPx * 0.44f, palette.inkDeep, digitPaint)
                            }
                            is CellType.Arrow -> {
                                drawDirectionalArrow(center, cellPx, cell.direction, palette.inkPrimary, palette.inkDeep, isVisited = false, seed = seed)
                            }
                            is CellType.Empty -> {
                                drawCircle(palette.inkPrimary.copy(alpha = 0.16f), 1.9.dp.toPx(), center)
                            }
                            is CellType.Finish, is CellType.Bridge -> Unit
                        }
                    }
                }
            }
            bitmap
        }

        // Cached PathEffects & Strokes (zero allocations during 60fps drag)
        val cornerEffect = remember(cellPx) { PathEffect.cornerPathEffect(cellPx * 0.28f) }
        val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f) }

        val strokePx = with(density) { inkThickness.strokeDp.dp.toPx() }
        val auraStroke = remember(strokePx, cornerEffect) {
            Stroke(width = strokePx * 2.05f, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = cornerEffect)
        }
        val mainStroke = remember(strokePx, cornerEffect) {
            Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = cornerEffect)
        }
        val coreStroke = remember(strokePx, cornerEffect) {
            Stroke(width = strokePx * 0.40f, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = cornerEffect)
        }
        val hintStroke = remember(dashEffect) {
            Stroke(width = with(density) { 3.dp.toPx() }, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dashEffect)
        }

        fun cellCenter(coord: CellCoord): Offset = Offset(
            x = originX + (coord.col + 0.5f) * cellPx,
            y = originY + (coord.row + 0.5f) * cellPx
        )

        // Precompute player Path & visited set ONLY when `path` changes
        val playerPathObj = remember(path, cellPx, originX, originY) {
            if (path.size < 2) null
            else Path().apply {
                val p0 = cellCenter(path.first())
                moveTo(p0.x, p0.y)
                for (i in 1 until path.size) {
                    val pt = cellCenter(path[i])
                    lineTo(pt.x, pt.y)
                }
            }
        }

        val visitedSet = remember(path) { path.toHashSet() }
        val bridgeStatus = remember(path, level.id) {
            val hDone = HashSet<CellCoord>()
            val vDone = HashSet<CellCoord>()
            for (i in 1 until path.size) {
                val curr = path[i]
                if (level.grid[curr.row][curr.col] is CellType.Bridge) {
                    val dir = Direction.between(path[i - 1], curr)
                    if (dir != null) {
                        if (dir.isHorizontal()) hDone.add(curr) else vDone.add(curr)
                    }
                }
            }
            hDone to vDone
        }

        val hintPathObj = remember(level.id, hintStepCount, cellPx, originX, originY) {
            if (hintStepCount <= 1) null
            else Path().apply {
                val count = min(hintStepCount, level.solutionPath.size)
                val first = cellCenter(level.solutionPath.first())
                moveTo(first.x, first.y)
                for (i in 1 until count) {
                    val pt = cellCenter(level.solutionPath[i])
                    lineTo(pt.x, pt.y)
                }
            }
        }

        fun offsetToCoord(pos: Offset): CellCoord? {
            val col = floor((pos.x - originX) / cellPx).toInt()
            val row = floor((pos.y - originY) / cellPx).toInt()
            return if (row in 0 until level.rows && col in 0 until level.cols) {
                CellCoord(row, col)
            } else {
                null
            }
        }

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
                                    val center = cellCenter(coord)
                                    val dx = abs(pos.x - center.x)
                                    val dy = abs(pos.y - center.y)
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
            // Read particleTick inside DrawScope only when particles are active
            @Suppress("UNUSED_VARIABLE")
            val activeParticlesFrame = particleTick

            val shakeShift = if (errorShake.value > 0f) {
                sin(errorShake.value * 5f * PI.toFloat()) * 6.dp.toPx() * (1f - errorShake.value)
            } else {
                0f
            }

            // 1. Single GPU blit for the entire static hand-drawn board!
            drawImage(
                image = staticBoardBitmap,
                topLeft = Offset(shakeShift, 0f)
            )

            // 2. Dynamic cell overlays (visited washes, bridges, finish star, active waypoints)
            val (hDone, vDone) = bridgeStatus
            val cellSizeObj = Size(cellPx, cellPx)
            for (r in 0 until level.rows) {
                for (c in 0 until level.cols) {
                    val coord = CellCoord(r, c)
                    val tl = Offset(originX + c * cellPx + shakeShift, originY + r * cellPx)
                    val center = Offset(tl.x + cellPx * 0.5f, tl.y + cellPx * 0.5f)
                    val isVisited = coord in visitedSet

                    when (val cell = level.grid[r][c]) {
                        is CellType.Bridge -> {
                            drawBridgeCell(
                                topLeft = tl,
                                cellSize = cellPx,
                                paperColor = palette.paperBg,
                                color = palette.inkPrimary,
                                deepColor = palette.inkDeep,
                                hDone = coord in hDone,
                                vDone = coord in vDone,
                                seed = level.id * 2000 + r * 43 + c * 29
                            )
                        }
                        is CellType.Finish -> {
                            drawFinishStar(
                                center = center,
                                radius = cellPx * 0.31f,
                                color = if (isCompleted) palette.successPen else palette.inkPrimary,
                                deepColor = palette.inkDeep,
                                isReached = isVisited,
                                seed = level.id * 2000 + r * 43 + c * 29
                            )
                        }
                        is CellType.Waypoint -> {
                            if (isVisited) {
                                drawCircle(
                                    color = palette.inkPrimary.copy(alpha = 0.22f),
                                    radius = cellPx * 0.29f,
                                    center = center
                                )
                            }
                        }
                        else -> {
                            if (isVisited && cell !is CellType.Wall) {
                                drawRect(
                                    color = palette.inkWash.copy(alpha = 0.08f),
                                    topLeft = tl,
                                    size = cellSizeObj
                                )
                            }
                        }
                    }
                }
            }

            // 3. Pencil hint preview (cached Path + cached Stroke)
            if (hintPathObj != null && !isCompleted) {
                drawPath(path = hintPathObj, color = palette.pencil.copy(alpha = 0.65f), style = hintStroke)
            }

            // 4. Missed cells indicator if Finish reached early
            if (missingOnFinish.isNotEmpty()) {
                val ringRadius = cellPx * (0.24f + pulseAnim.value * 0.08f)
                val ringStroke = Stroke(width = 2.2.dp.toPx(), pathEffect = dashEffect)
                for (m in missingOnFinish) {
                    val center = cellCenter(m)
                    drawCircle(
                        color = palette.redPen.copy(alpha = 0.72f),
                        radius = ringRadius,
                        center = Offset(center.x + shakeShift, center.y),
                        style = ringStroke
                    )
                }
            }

            // 5. Player's continuous blue ballpoint ink path (cached Path + cached Strokes)
            val inkColor = if (isCompleted) palette.successPen else palette.inkPrimary
            if (playerPathObj != null) {
                drawPath(path = playerPathObj, color = inkColor.copy(alpha = if (isCompleted) 0.24f else 0.16f), style = auraStroke)
                drawPath(path = playerPathObj, color = inkColor, style = mainStroke)
                drawPath(path = playerPathObj, color = palette.inkDeep.copy(alpha = 0.50f), style = coreStroke)
            }

            // 6. Live nib / resting dot at head
            val headCoord = path.lastOrNull()
            if (headCoord != null && !isCompleted) {
                val last = cellCenter(headCoord)
                val lastShifted = Offset(last.x + shakeShift, last.y)
                val dragPt = liveDragOffset
                if (dragPt != null) {
                    val dx = dragPt.x + shakeShift - lastShifted.x
                    val dy = dragPt.y - lastShifted.y
                    val dist = hypot(dx, dy)
                    val maxStretch = cellPx * 0.43f
                    val clamped = if (dist > maxStretch && dist > 1f) {
                        Offset(lastShifted.x + (dx / dist) * maxStretch, lastShifted.y + (dy / dist) * maxStretch)
                    } else {
                        Offset(dragPt.x + shakeShift, dragPt.y)
                    }
                    drawLine(
                        color = inkColor.copy(alpha = 0.55f),
                        start = lastShifted,
                        end = clamped,
                        strokeWidth = strokePx * 0.8f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(color = inkColor.copy(alpha = 0.25f), radius = strokePx * 1.9f, center = clamped)
                    drawCircle(color = palette.inkDeep, radius = strokePx * 0.68f, center = clamped)
                } else {
                    drawCircle(color = inkColor.copy(alpha = 0.22f), radius = strokePx * 1.65f, center = lastShifted)
                    drawCircle(color = palette.inkDeep, radius = strokePx * 0.65f, center = lastShifted)
                }
            }

            // 7. Error cell ring
            if (errorFeedback != null && errorFeedback.coord !in missingOnFinish) {
                val ec = cellCenter(errorFeedback.coord)
                drawCircle(
                    color = palette.redPen.copy(alpha = 0.35f),
                    radius = cellPx * 0.34f,
                    center = Offset(ec.x + shakeShift, ec.y),
                    style = Stroke(width = 2.4.dp.toPx())
                )
            }

            // 8. Animated ink splatter particles
            for (i in 0 until particles.size) {
                val p = particles[i]
                val a = p.alpha.coerceIn(0f, 1f)
                if (p.isStar) {
                    drawHandDrawnDoodleStar(
                        center = Offset(p.x, p.y),
                        outerRadius = p.radius * 1.8f,
                        color = p.color.copy(alpha = a),
                        strokeWidth = 1.6.dp.toPx()
                    )
                } else {
                    drawCircle(color = p.color.copy(alpha = a), radius = p.radius, center = Offset(p.x, p.y))
                }
            }
        }
    }
}

private fun DrawScope.drawHandwrittenDigitCached(
    digit: String,
    center: Offset,
    textSizePx: Float,
    color: Color,
    paint: Paint
) {
    paint.color = color.toArgb()
    paint.textSize = textSizePx
    val metrics = paint.fontMetrics
    val baseline = center.y - (metrics.ascent + metrics.descent) * 0.5f
    drawContext.canvas.nativeCanvas.drawText(digit, center.x, baseline, paint)
}
