package com.example

import com.example.data.LevelCatalog
import com.example.model.CellCoord
import com.example.model.MoveValidationResult
import com.example.model.PuzzleRules
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleRulesTest {

    @Test
    fun waypointOrderAndBacktrackValidation() {
        val level7 = LevelCatalog.getById(7)
        // Jumping straight onto Waypoint 2 before Waypoint 1 should fail
        val pathNearWp2 = listOf(
            CellCoord(0, 0),
            CellCoord(1, 0),
            CellCoord(2, 0)
        )
        val res = PuzzleRules.validateNextStep(level7, pathNearWp2, CellCoord(3, 0))
        assertTrue(res is MoveValidationResult.Invalid)

        // Stepping back to previous cell should return Backtrack
        val backtrackRes = PuzzleRules.validateNextStep(level7, pathNearWp2, CellCoord(1, 0))
        assertTrue(backtrackRes is MoveValidationResult.Backtrack)
    }

    @Test
    fun bridgeRequiresStraightTraversal() {
        val level13 = LevelCatalog.getById(13)
        // Enter bridge (1,1) horizontally from (1,0), then try turning UP to (0,1) -> Invalid
        val pathOnBridge = listOf(
            CellCoord(0, 0),
            CellCoord(1, 0),
            CellCoord(1, 1)
        )
        val turnRes = PuzzleRules.validateNextStep(level13, pathOnBridge, CellCoord(0, 1))
        assertTrue(turnRes is MoveValidationResult.Invalid)

        val straightRes = PuzzleRules.validateNextStep(level13, pathOnBridge, CellCoord(1, 2))
        assertTrue(straightRes is MoveValidationResult.Valid)
    }

    @Test
    fun arrowEnforcesExitDirection() {
        val level8 = LevelCatalog.getById(8)
        // Start (0,3) -> (1,3) which has Arrow.DOWN -> trying to go LEFT (1,2) must fail
        val pathOnArrow = listOf(
            CellCoord(0, 3),
            CellCoord(1, 3)
        )
        val wrongExit = PuzzleRules.validateNextStep(level8, pathOnArrow, CellCoord(1, 2))
        assertTrue(wrongExit is MoveValidationResult.Invalid)

        val rightExit = PuzzleRules.validateNextStep(level8, pathOnArrow, CellCoord(2, 3))
        assertTrue(rightExit is MoveValidationResult.Valid)
    }
}
