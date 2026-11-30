package com.example

import com.example.data.LevelCatalog
import com.example.model.MoveValidationResult
import com.example.model.PuzzleRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelCatalogTest {

    @Test
    fun all100LevelsAcross10ChaptersHaveValidUniqueIdsAndSolvablePaths() {
        val levels = LevelCatalog.levels
        assertEquals(100, levels.size)
        assertEquals((1..100).toList(), levels.map { it.id })

        val byChapter = levels.groupBy { it.chapter }
        assertEquals(10, byChapter.size)
        for (ch in 1..10) {
            assertEquals("Chapter $ch must have 10 levels", 10, byChapter[ch]?.size)
        }

        for (level in levels) {
            val path = level.solutionPath
            assertTrue("Level ${level.id} solution empty", path.isNotEmpty())
            assertEquals("Level ${level.id} must start at Start", level.startCoord, path.first())
            assertEquals("Level ${level.id} must end at Finish", level.finishCoord, path.last())

            val partial = mutableListOf(path.first())
            for (i in 1 until path.size) {
                val target = path[i]
                val res = PuzzleRules.validateNextStep(level, partial, target)
                assertTrue(
                    "Level ${level.id} step $i -> $target failed with $res",
                    res is MoveValidationResult.Valid
                )
                partial.add(target)
            }

            assertTrue(
                "Level ${level.id} (${level.title}) not solved by its solutionPath! Missing: ${PuzzleRules.missingCoords(level, partial)}",
                PuzzleRules.isLevelSolved(level, partial)
            )
        }
    }
}
