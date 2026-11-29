package com.example.model

import kotlin.math.abs

enum class Direction(val dRow: Int, val dCol: Int) {
    UP(-1, 0),
    RIGHT(0, 1),
    DOWN(1, 0),
    LEFT(0, -1);

    fun isHorizontal(): Boolean = this == LEFT || this == RIGHT
    fun isVertical(): Boolean = this == UP || this == DOWN

    companion object {
        fun between(from: CellCoord, to: CellCoord): Direction? {
            val dr = to.row - from.row
            val dc = to.col - from.col
            return entries.firstOrNull { it.dRow == dr && it.dCol == dc }
        }
    }
}

data class CellCoord(val row: Int, val col: Int) {
    fun isAdjacentTo(other: CellCoord): Boolean =
        abs(row - other.row) + abs(col - other.col) == 1
}

sealed class CellType {
    data object Empty : CellType()
    data object Wall : CellType()
    data object Start : CellType()
    data object Finish : CellType()
    data class Waypoint(val order: Int) : CellType()
    data class Arrow(val direction: Direction) : CellType()
    data object Bridge : CellType()
}

enum class InkThickness(val labelRu: String, val strokeDp: Float) {
    THIN("Тонкая 0.5", 3.4f),
    MEDIUM("Обычная 0.7", 4.8f),
    GEL("Гелевая 1.0", 6.4f)
}

data class PuzzleLevel(
    val id: Int,
    val chapter: Int,
    val chapterTitle: String,
    val title: String,
    val subtitle: String,
    val rows: Int,
    val cols: Int,
    val grid: List<List<CellType>>,
    val solutionPath: List<CellCoord>
) {
    val startCoord: CellCoord by lazy {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (grid[r][c] is CellType.Start) return@lazy CellCoord(r, c)
            }
        }
        error("Level $id missing Start cell")
    }

    val finishCoord: CellCoord by lazy {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (grid[r][c] is CellType.Finish) return@lazy CellCoord(r, c)
            }
        }
        error("Level $id missing Finish cell")
    }

    val requiredStepsCount: Int by lazy {
        var total = 0
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                total += when (grid[r][c]) {
                    is CellType.Wall -> 0
                    is CellType.Bridge -> 2 // Must be crossed both horizontally and vertically
                    else -> 1
                }
            }
        }
        total
    }
}

sealed class MoveValidationResult {
    data object Valid : MoveValidationResult()
    data object Backtrack : MoveValidationResult()
    data class Invalid(val reasonRu: String) : MoveValidationResult()
}

object PuzzleRules {
    fun validateNextStep(level: PuzzleLevel, currentPath: List<CellCoord>, target: CellCoord): MoveValidationResult {
        if (target.row !in 0 until level.rows || target.col !in 0 until level.cols) {
            return MoveValidationResult.Invalid("За пределами поля")
        }
        if (currentPath.isEmpty()) return MoveValidationResult.Invalid("Начните со старта")

        // Backtrack to previous cell
        if (currentPath.size >= 2 && currentPath[currentPath.size - 2] == target) {
            return MoveValidationResult.Backtrack
        }

        val last = currentPath.last()
        val moveDir = Direction.between(last, target)
            ?: return MoveValidationResult.Invalid("Линия идёт только по соседним клеткам")

        val targetCell = level.grid[target.row][target.col]
        if (targetCell is CellType.Wall) {
            return MoveValidationResult.Invalid("Через закрашенную клетку нельзя")
        }

        // Check exit constraint from current cell (Finish, Arrow, or Bridge)
        val lastCell = level.grid[last.row][last.col]
        if (lastCell is CellType.Finish) {
            return MoveValidationResult.Invalid("Финиш — конечная точка линии")
        }
        if (lastCell is CellType.Arrow && moveDir != lastCell.direction) {
            return MoveValidationResult.Invalid("Стрелка направляет ручку в другую сторону")
        }
        if (lastCell is CellType.Bridge && currentPath.size >= 2) {
            val prev = currentPath[currentPath.size - 2]
            val entryDir = Direction.between(prev, last)
            if (entryDir != null && moveDir != entryDir) {
                return MoveValidationResult.Invalid("По мосту идём только прямо")
            }
        }

        // Check visit limits on target
        val visits = currentPath.count { it == target }
        if (targetCell is CellType.Bridge) {
            if (visits >= 2) {
                return MoveValidationResult.Invalid("Обе дорожки моста уже заняты")
            }
            if (visits == 1) {
                val firstIdx = currentPath.indexOf(target)
                if (firstIdx > 0) {
                    val firstDir = Direction.between(currentPath[firstIdx - 1], target)
                    if (firstDir != null && firstDir.isHorizontal() == moveDir.isHorizontal()) {
                        return MoveValidationResult.Invalid("По этому направлению мост уже пройден")
                    }
                }
            }
        } else {
            if (visits >= 1) {
                return MoveValidationResult.Invalid("Линия не может пересекать сама себя")
            }
        }

        // Waypoint ordering check
        if (targetCell is CellType.Waypoint) {
            for (r in 0 until level.rows) {
                for (c in 0 until level.cols) {
                    val cell = level.grid[r][c]
                    if (cell is CellType.Waypoint && cell.order < targetCell.order) {
                        if (CellCoord(r, c) !in currentPath) {
                            return MoveValidationResult.Invalid("Сначала посетите узелок №${cell.order}")
                        }
                    }
                }
            }
        }

        return MoveValidationResult.Valid
    }

    fun isLevelSolved(level: PuzzleLevel, path: List<CellCoord>): Boolean {
        if (path.size != level.requiredStepsCount) return false
        if (path.firstOrNull() != level.startCoord) return false
        if (path.lastOrNull() != level.finishCoord) return false

        val counts = mutableMapOf<CellCoord, Int>()
        for (coord in path) {
            counts[coord] = (counts[coord] ?: 0) + 1
        }
        for (r in 0 until level.rows) {
            for (c in 0 until level.cols) {
                val coord = CellCoord(r, c)
                val expected = when (level.grid[r][c]) {
                    is CellType.Wall -> 0
                    is CellType.Bridge -> 2
                    else -> 1
                }
                if ((counts[coord] ?: 0) != expected) return false
            }
        }
        return true
    }

    fun missingCoords(level: PuzzleLevel, path: List<CellCoord>): List<CellCoord> {
        val counts = mutableMapOf<CellCoord, Int>()
        for (coord in path) {
            counts[coord] = (counts[coord] ?: 0) + 1
        }
        val missing = mutableListOf<CellCoord>()
        for (r in 0 until level.rows) {
            for (c in 0 until level.cols) {
                val coord = CellCoord(r, c)
                val expected = when (level.grid[r][c]) {
                    is CellType.Wall -> 0
                    is CellType.Bridge -> 2
                    else -> 1
                }
                if ((counts[coord] ?: 0) < expected) {
                    missing.add(coord)
                }
            }
        }
        return missing
    }
}
