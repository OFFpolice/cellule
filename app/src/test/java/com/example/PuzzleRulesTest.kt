package com.example

import com.example.data.LevelCatalog
import com.example.model.CellCoord
import com.example.model.CellType
import com.example.model.Direction
import com.example.model.MoveValidationResult
import com.example.model.PuzzleLevel
import com.example.model.PuzzleRules
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleRulesTest {

    @Test
    fun waypointOrderAndBacktrackValidation() {
        val level = PuzzleLevel(
            id = 901,
            chapter = 3,
            chapterTitle = "Test",
            title = "Waypoints",
            subtitle = "",
            rows = 1,
            cols = 4,
            grid = listOf(
                listOf(
                    CellType.Start,
                    CellType.Waypoint(1),
                    CellType.Waypoint(2),
                    CellType.Finish
                )
            ),
            solutionPath = listOf(
                CellCoord(0, 0),
                CellCoord(0, 1),
                CellCoord(0, 2),
                CellCoord(0, 3)
            )
        )

        // Cannot visit Waypoint 2 without Waypoint 1
        val skipTestLevel = PuzzleLevel(
            id = 902,
            chapter = 3,
            chapterTitle = "Test",
            title = "Waypoints 2x2",
            subtitle = "",
            rows = 2,
            cols = 2,
            grid = listOf(
                listOf(CellType.Start, CellType.Waypoint(2)),
                listOf(CellType.Waypoint(1), CellType.Finish)
            ),
            solutionPath = listOf(
                CellCoord(0, 0),
                CellCoord(1, 0),
                CellCoord(1, 1),
                CellCoord(0, 1)
            )
        )

        val invalidRes = PuzzleRules.validateNextStep(
            skipTestLevel,
            listOf(CellCoord(0, 0)),
            CellCoord(0, 1)
        )
        assertTrue(invalidRes is MoveValidationResult.Invalid)

        val validRes = PuzzleRules.validateNextStep(
            level,
            listOf(CellCoord(0, 0)),
            CellCoord(0, 1)
        )
        assertTrue(validRes is MoveValidationResult.Valid)

        // Stepping back to previous cell should return Backtrack
        val backtrackRes = PuzzleRules.validateNextStep(
            level,
            listOf(CellCoord(0, 0), CellCoord(0, 1)),
            CellCoord(0, 0)
        )
        assertTrue(backtrackRes is MoveValidationResult.Backtrack)
    }

    @Test
    fun bridgeRequiresStraightTraversal() {
        val bridgeLevel = PuzzleLevel(
            id = 903,
            chapter = 6,
            chapterTitle = "Test",
            title = "Bridge",
            subtitle = "",
            rows = 3,
            cols = 3,
            grid = listOf(
                listOf(CellType.Start, CellType.Empty, CellType.Empty),
                listOf(CellType.Empty, CellType.Bridge, CellType.Empty),
                listOf(CellType.Empty, CellType.Empty, CellType.Finish)
            ),
            solutionPath = listOf(CellCoord(0, 0))
        )

        // Enter bridge (1,1) horizontally from (1,0), then try turning UP to (0,1) -> Invalid
        val pathOnBridge = listOf(
            CellCoord(0, 0),
            CellCoord(1, 0),
            CellCoord(1, 1)
        )
        val turnRes = PuzzleRules.validateNextStep(bridgeLevel, pathOnBridge, CellCoord(0, 1))
        assertTrue(turnRes is MoveValidationResult.Invalid)

        val straightRes = PuzzleRules.validateNextStep(bridgeLevel, pathOnBridge, CellCoord(1, 2))
        assertTrue(straightRes is MoveValidationResult.Valid)
    }

    @Test
    fun arrowEnforcesExitDirection() {
        val arrowLevel = PuzzleLevel(
            id = 904,
            chapter = 4,
            chapterTitle = "Test",
            title = "Arrow",
            subtitle = "",
            rows = 3,
            cols = 2,
            grid = listOf(
                listOf(CellType.Empty, CellType.Start),
                listOf(CellType.Empty, CellType.Arrow(Direction.DOWN)),
                listOf(CellType.Empty, CellType.Finish)
            ),
            solutionPath = listOf(CellCoord(0, 1), CellCoord(1, 1), CellCoord(2, 1))
        )

        val pathOnArrow = listOf(CellCoord(0, 1), CellCoord(1, 1))
        val wrongExit = PuzzleRules.validateNextStep(arrowLevel, pathOnArrow, CellCoord(1, 0))
        assertTrue(wrongExit is MoveValidationResult.Invalid)

        val rightExit = PuzzleRules.validateNextStep(arrowLevel, pathOnArrow, CellCoord(2, 1))
        assertTrue(rightExit is MoveValidationResult.Valid)
    }

    @Test
    fun catalogContainsAllCoreMechanics() {
        val allCells = LevelCatalog.levels.flatMap { lvl -> lvl.grid.flatten() }
        assertTrue(allCells.any { it is CellType.Wall })
        assertTrue(allCells.any { it is CellType.Waypoint })
        assertTrue(allCells.any { it is CellType.Arrow })
        assertTrue(allCells.any { it is CellType.Bridge })
    }
}
