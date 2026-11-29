package com.example.data

import com.example.model.CellCoord
import com.example.model.CellType
import com.example.model.Direction
import com.example.model.PuzzleLevel

object LevelCatalog {

    private fun buildLevel(
        id: Int,
        chapter: Int,
        chapterTitle: String,
        title: String,
        subtitle: String,
        rows: Int,
        cols: Int,
        walls: Set<Pair<Int, Int>> = emptySet(),
        waypoints: Map<Pair<Int, Int>, Int> = emptyMap(),
        arrows: Map<Pair<Int, Int>, Direction> = emptyMap(),
        bridges: Set<Pair<Int, Int>> = emptySet(),
        path: List<Pair<Int, Int>>
    ): PuzzleLevel {
        val start = path.first()
        val finish = path.last()
        val grid = List(rows) { r ->
            List(cols) { c ->
                val p = r to c
                when {
                    p == start -> CellType.Start
                    p == finish -> CellType.Finish
                    p in walls -> CellType.Wall
                    p in bridges -> CellType.Bridge
                    p in waypoints -> CellType.Waypoint(waypoints.getValue(p))
                    p in arrows -> CellType.Arrow(arrows.getValue(p))
                    else -> CellType.Empty
                }
            }
        }
        return PuzzleLevel(
            id = id,
            chapter = chapter,
            chapterTitle = chapterTitle,
            title = title,
            subtitle = subtitle,
            rows = rows,
            cols = cols,
            grid = grid,
            solutionPath = path.map { CellCoord(it.first, it.second) }
        )
    }

    val levels: List<PuzzleLevel> = listOf(
        // ==================== CHAPTER 1: ПЕРВЫЕ ЛИНИИ ====================
        buildLevel(
            id = 1,
            chapter = 1,
            chapterTitle = "Раздел I · Первые линии",
            title = "Разминка",
            subtitle = "Проведите синюю линию через все клетки до звезды",
            rows = 3,
            cols = 3,
            path = listOf(
                0 to 0, 0 to 1, 0 to 2,
                1 to 2, 1 to 1, 1 to 0,
                2 to 0, 2 to 1, 2 to 2
            )
        ),
        buildLevel(
            id = 2,
            chapter = 1,
            chapterTitle = "Раздел I · Первые линии",
            title = "Срезанный угол",
            subtitle = "Заштрихованные клетки-кляксы нужно обходить",
            rows = 4,
            cols = 3,
            walls = setOf(0 to 2),
            path = listOf(
                0 to 1, 0 to 0, 1 to 0, 2 to 0, 3 to 0,
                3 to 1, 3 to 2, 2 to 2, 1 to 2, 1 to 1, 2 to 1
            )
        ),
        buildLevel(
            id = 3,
            chapter = 1,
            chapterTitle = "Раздел I · Первые линии",
            title = "Школьный двор",
            subtitle = "Обойдите кляксу в центре одним росчерком",
            rows = 4,
            cols = 4,
            walls = setOf(1 to 1, 1 to 2),
            path = listOf(
                0 to 0, 1 to 0, 2 to 0, 3 to 0,
                3 to 1, 2 to 1, 2 to 2, 3 to 2,
                3 to 3, 2 to 3, 1 to 3, 0 to 3,
                0 to 2, 0 to 1
            )
        ),
        buildLevel(
            id = 4,
            chapter = 1,
            chapterTitle = "Раздел I · Первые линии",
            title = "Змейка на перемене",
            subtitle = "Не оставляйте пустых уголков позади",
            rows = 4,
            cols = 4,
            walls = setOf(0 to 2, 2 to 1),
            path = listOf(
                0 to 3, 1 to 3, 2 to 3, 3 to 3,
                3 to 2, 2 to 2, 1 to 2, 1 to 1,
                0 to 1, 0 to 0, 1 to 0, 2 to 0,
                3 to 0, 3 to 1
            )
        ),
        buildLevel(
            id = 5,
            chapter = 1,
            chapterTitle = "Раздел I · Первые линии",
            title = "Классная доска",
            subtitle = "Продумайте разворот у нижней кромки листа",
            rows = 5,
            cols = 4,
            walls = setOf(1 to 1, 3 to 2),
            path = listOf(
                0 to 1, 0 to 0, 1 to 0, 2 to 0, 3 to 0, 4 to 0,
                4 to 1, 4 to 2, 4 to 3, 3 to 3, 2 to 3, 1 to 3,
                0 to 3, 0 to 2, 1 to 2, 2 to 2, 2 to 1, 3 to 1
            )
        ),
        buildLevel(
            id = 6,
            chapter = 1,
            chapterTitle = "Раздел I · Первые линии",
            title = "Завиток на полях",
            subtitle = "Тетрадный лабиринт 5×5 без отрыва ручки",
            rows = 5,
            cols = 5,
            walls = setOf(1 to 1, 2 to 3, 3 to 3),
            path = listOf(
                0 to 1, 0 to 0, 1 to 0, 2 to 0, 3 to 0, 4 to 0,
                4 to 1, 3 to 1, 2 to 1, 2 to 2, 3 to 2, 4 to 2,
                4 to 3, 4 to 4, 3 to 4, 2 to 4, 1 to 4, 0 to 4,
                0 to 3, 0 to 2, 1 to 2, 1 to 3
            )
        ),

        // ==================== CHAPTER 2: УЗЕЛКИ И СТРЕЛКИ ====================
        buildLevel(
            id = 7,
            chapter = 2,
            chapterTitle = "Раздел II · Узелки и стрелки",
            title = "По порядку",
            subtitle = "Посещайте обведённые цифры строго по возрастанию",
            rows = 4,
            cols = 4,
            walls = setOf(1 to 1, 2 to 1),
            waypoints = mapOf((2 to 2) to 1, (3 to 0) to 2),
            path = listOf(
                0 to 0, 0 to 1, 0 to 2, 0 to 3,
                1 to 3, 1 to 2, 2 to 2, 2 to 3,
                3 to 3, 3 to 2, 3 to 1, 3 to 0,
                2 to 0, 1 to 0
            )
        ),
        buildLevel(
            id = 8,
            chapter = 2,
            chapterTitle = "Раздел II · Узелки и стрелки",
            title = "Указатель",
            subtitle = "Стрелка задаёт направление выхода из клетки",
            rows = 4,
            cols = 4,
            walls = setOf(0 to 2, 2 to 1),
            arrows = mapOf(
                (1 to 3) to Direction.DOWN,
                (3 to 2) to Direction.UP,
                (1 to 1) to Direction.UP,
                (1 to 0) to Direction.DOWN
            ),
            path = listOf(
                0 to 3, 1 to 3, 2 to 3, 3 to 3,
                3 to 2, 2 to 2, 1 to 2, 1 to 1,
                0 to 1, 0 to 0, 1 to 0, 2 to 0,
                3 to 0, 3 to 1
            )
        ),
        buildLevel(
            id = 9,
            chapter = 2,
            chapterTitle = "Раздел II · Узелки и стрелки",
            title = "Три узелка",
            subtitle = "Соедините точки 1 → 2 → 3 по пути к звезде",
            rows = 5,
            cols = 4,
            walls = setOf(2 to 1, 2 to 2),
            waypoints = mapOf((2 to 0) to 1, (3 to 1) to 2, (3 to 3) to 3),
            path = listOf(
                0 to 0, 0 to 1, 0 to 2, 0 to 3,
                1 to 3, 1 to 2, 1 to 1, 1 to 0,
                2 to 0, 3 to 0, 4 to 0, 4 to 1,
                3 to 1, 3 to 2, 4 to 2, 4 to 3,
                3 to 3, 2 to 3
            )
        ),
        buildLevel(
            id = 10,
            chapter = 2,
            chapterTitle = "Раздел II · Узелки и стрелки",
            title = "Одностороннее движение",
            subtitle = "Сверьте маршрут со стрелками заранее",
            rows = 5,
            cols = 5,
            walls = setOf(1 to 2, 3 to 1),
            waypoints = mapOf((3 to 2) to 1),
            arrows = mapOf(
                (0 to 1) to Direction.RIGHT,
                (1 to 3) to Direction.DOWN,
                (3 to 0) to Direction.UP
            ),
            path = listOf(
                0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4,
                1 to 4, 1 to 3, 2 to 3, 2 to 4, 3 to 4,
                4 to 4, 4 to 3, 3 to 3, 3 to 2, 4 to 2,
                4 to 1, 4 to 0, 3 to 0, 2 to 0, 1 to 0,
                1 to 1, 2 to 1, 2 to 2
            )
        ),
        buildLevel(
            id = 11,
            chapter = 2,
            chapterTitle = "Раздел II · Узелки и стрелки",
            title = "Спираль в тетради",
            subtitle = "Закрутите чернильный след вокруг центра",
            rows = 5,
            cols = 5,
            walls = setOf(2 to 2),
            waypoints = mapOf((3 to 4) to 1, (2 to 1) to 2, (1 to 3) to 3),
            arrows = mapOf(
                (0 to 1) to Direction.RIGHT,
                (3 to 3) to Direction.UP
            ),
            path = listOf(
                0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4,
                1 to 4, 2 to 4, 3 to 4, 4 to 4, 4 to 3,
                4 to 2, 4 to 1, 4 to 0, 3 to 0, 2 to 0,
                1 to 0, 1 to 1, 2 to 1, 3 to 1, 3 to 2,
                3 to 3, 2 to 3, 1 to 3, 1 to 2
            )
        ),
        buildLevel(
            id = 12,
            chapter = 2,
            chapterTitle = "Раздел II · Узелки и стрелки",
            title = "Контрольная работа",
            subtitle = "Большое поле 6×5 с тремя узелками и стрелками",
            rows = 6,
            cols = 5,
            walls = setOf(1 to 1, 1 to 2, 4 to 2, 4 to 3),
            waypoints = mapOf((1 to 3) to 1, (5 to 2) to 2, (2 to 2) to 3),
            arrows = mapOf(
                (0 to 2) to Direction.RIGHT,
                (4 to 1) to Direction.UP
            ),
            path = listOf(
                1 to 0, 0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4,
                1 to 4, 1 to 3, 2 to 3, 2 to 4, 3 to 4, 4 to 4,
                5 to 4, 5 to 3, 5 to 2, 5 to 1, 5 to 0, 4 to 0,
                4 to 1, 3 to 1, 3 to 0, 2 to 0, 2 to 1, 2 to 2,
                3 to 2, 3 to 3
            )
        ),

        // ==================== CHAPTER 3: ТЕТРАДНЫЕ МОСТЫ ====================
        buildLevel(
            id = 13,
            chapter = 3,
            chapterTitle = "Раздел III · Тетрадные мосты",
            title = "Первый мост",
            subtitle = "Мост пересекают дважды по прямой: вдоль и поперёк",
            rows = 4,
            cols = 4,
            bridges = setOf(1 to 1),
            path = listOf(
                0 to 0, 1 to 0, 1 to 1, 1 to 2, 1 to 3,
                0 to 3, 0 to 2, 0 to 1, 1 to 1, 2 to 1,
                2 to 0, 3 to 0, 3 to 1, 3 to 2, 2 to 2,
                2 to 3, 3 to 3
            )
        ),
        buildLevel(
            id = 14,
            chapter = 3,
            chapterTitle = "Раздел III · Тетрадные мосты",
            title = "Развязка",
            subtitle = "Не поворачивайте на мосту — держите курс прямо",
            rows = 5,
            cols = 5,
            walls = setOf(3 to 3),
            bridges = setOf(2 to 2),
            waypoints = mapOf((4 to 2) to 1),
            path = listOf(
                0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4,
                1 to 4, 2 to 4, 3 to 4, 4 to 4, 4 to 3,
                4 to 2, 4 to 1, 4 to 0, 3 to 0, 2 to 0,
                1 to 0, 1 to 1, 1 to 2, 2 to 2, 3 to 2,
                3 to 1, 2 to 1, 2 to 2, 2 to 3, 1 to 3
            )
        ),
        buildLevel(
            id = 15,
            chapter = 3,
            chapterTitle = "Раздел III · Тетрадные мосты",
            title = "Два моста",
            subtitle = "Пройдите оба перекрёстка вертикально и горизонтально",
            rows = 5,
            cols = 5,
            walls = setOf(4 to 0, 4 to 1, 2 to 1),
            bridges = setOf(1 to 2, 3 to 2),
            path = listOf(
                0 to 0, 0 to 1, 0 to 2, 1 to 2, 2 to 2,
                3 to 2, 4 to 2, 4 to 3, 4 to 4, 3 to 4,
                3 to 3, 3 to 2, 3 to 1, 3 to 0, 2 to 0,
                1 to 0, 1 to 1, 1 to 2, 1 to 3, 0 to 3,
                0 to 4, 1 to 4, 2 to 4, 2 to 3
            )
        ),
        buildLevel(
            id = 16,
            chapter = 3,
            chapterTitle = "Раздел III · Тетрадные мосты",
            title = "Перекрёсток со стрелками",
            subtitle = "Сочетайте мост, узелки и указатели",
            rows = 5,
            cols = 5,
            walls = setOf(0 to 4, 1 to 4, 4 to 4),
            bridges = setOf(2 to 1),
            waypoints = mapOf((4 to 2) to 1, (2 to 3) to 2),
            arrows = mapOf(
                (4 to 1) to Direction.LEFT,
                (3 to 3) to Direction.RIGHT,
                (0 to 3) to Direction.LEFT
            ),
            path = listOf(
                1 to 0, 0 to 0, 0 to 1, 1 to 1, 2 to 1,
                3 to 1, 4 to 1, 4 to 0, 3 to 0, 2 to 0,
                2 to 1, 2 to 2, 3 to 2, 4 to 2, 4 to 3,
                3 to 3, 3 to 4, 2 to 4, 2 to 3, 1 to 3,
                0 to 3, 0 to 2, 1 to 2
            )
        ),
        buildLevel(
            id = 17,
            chapter = 3,
            chapterTitle = "Раздел III · Тетрадные мосты",
            title = "Паутина чернил",
            subtitle = "Два моста на листе 6×5",
            rows = 6,
            cols = 5,
            walls = setOf(1 to 0, 4 to 2, 5 to 0),
            bridges = setOf(2 to 1, 3 to 3),
            waypoints = mapOf((4 to 0) to 1, (0 to 4) to 2),
            path = listOf(
                0 to 0, 0 to 1, 1 to 1, 2 to 1, 3 to 1,
                4 to 1, 4 to 0, 3 to 0, 2 to 0, 2 to 1,
                2 to 2, 3 to 2, 3 to 3, 3 to 4, 2 to 4,
                1 to 4, 0 to 4, 0 to 3, 0 to 2, 1 to 2,
                1 to 3, 2 to 3, 3 to 3, 4 to 3, 4 to 4,
                5 to 4, 5 to 3, 5 to 2, 5 to 1
            )
        ),
        buildLevel(
            id = 18,
            chapter = 3,
            chapterTitle = "Раздел III · Тетрадные мосты",
            title = "Экзамен на 5+",
            subtitle = "Финальная задача со всеми правилами тетради",
            rows = 6,
            cols = 6,
            walls = setOf(2 to 3, 3 to 2),
            bridges = setOf(1 to 2, 4 to 3),
            waypoints = mapOf((2 to 0) to 1, (3 to 5) to 2, (5 to 0) to 3),
            arrows = mapOf(
                (1 to 1) to Direction.RIGHT,
                (3 to 3) to Direction.DOWN,
                (4 to 4) to Direction.LEFT
            ),
            path = listOf(
                0 to 0, 0 to 1, 0 to 2, 1 to 2, 2 to 2,
                2 to 1, 2 to 0, 1 to 0, 1 to 1, 1 to 2,
                1 to 3, 0 to 3, 0 to 4, 0 to 5, 1 to 5,
                1 to 4, 2 to 4, 2 to 5, 3 to 5, 3 to 4,
                3 to 3, 4 to 3, 5 to 3, 5 to 4, 5 to 5,
                4 to 5, 4 to 4, 4 to 3, 4 to 2, 5 to 2,
                5 to 1, 5 to 0, 4 to 0, 3 to 0, 3 to 1,
                4 to 1
            )
        )
    )

    fun getById(id: Int): PuzzleLevel = levels.firstOrNull { it.id == id } ?: levels.first()
}
