package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GameAudioManager
import com.example.data.LevelCatalog
import com.example.data.NotebookPreferences
import com.example.data.NotebookSettings
import com.example.model.CellCoord
import com.example.model.CellType
import com.example.model.MoveValidationResult
import com.example.model.PuzzleLevel
import com.example.model.PuzzleRules
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Home : AppScreen
    data class Game(val levelId: Int) : AppScreen
}

data class ErrorFeedback(
    val id: Long,
    val message: String,
    val coord: CellCoord
)

data class ParticleEvent(
    val id: Long,
    val coord: CellCoord,
    val isVictory: Boolean
)

data class GameUiState(
    val screen: AppScreen = AppScreen.Home,
    val currentLevel: PuzzleLevel = LevelCatalog.levels.first(),
    val path: List<CellCoord> = listOf(LevelCatalog.levels.first().startCoord),
    val hintStepCount: Int = 0,
    val isCompleted: Boolean = false,
    val missingOnFinish: List<CellCoord> = emptyList(),
    val errorFeedback: ErrorFeedback? = null,
    val particleEvent: ParticleEvent? = null,
    val showRulesDialog: Boolean = false,
    val showSettingsDialog: Boolean = false,
    val settings: NotebookSettings = NotebookSettings()
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = NotebookPreferences(application.applicationContext)
    private val audio = GameAudioManager(application.applicationContext)
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var errorClearJob: Job? = null
    private var lastErrorMessageTime = 0L

    init {
        viewModelScope.launch {
            prefs.settingsFlow.collect { settings ->
                audio.updateSettings(settings.ambientEnabled, settings.sfxEnabled)
                _uiState.update { it.copy(settings = settings) }
            }
        }
    }

    fun setAppForeground(inForeground: Boolean) {
        audio.setForeground(inForeground)
    }

    fun openLevel(levelId: Int) {
        audio.playClick()
        val level = LevelCatalog.getById(levelId)
        viewModelScope.launch {
            prefs.setLastPlayedLevel(level.id)
        }
        _uiState.update {
            it.copy(
                screen = AppScreen.Game(level.id),
                currentLevel = level,
                path = listOf(level.startCoord),
                hintStepCount = 0,
                isCompleted = false,
                missingOnFinish = emptyList(),
                errorFeedback = null,
                particleEvent = null
            )
        }
    }

    fun goHome() {
        audio.playClick()
        _uiState.update {
            it.copy(
                screen = AppScreen.Home,
                errorFeedback = null
            )
        }
    }

    fun nextLevel() {
        val currentId = _uiState.value.currentLevel.id
        val next = LevelCatalog.levels.firstOrNull { it.id == currentId + 1 }
        if (next != null) {
            openLevel(next.id)
        } else {
            goHome()
        }
    }

    fun resetLevel() {
        audio.playClick()
        val level = _uiState.value.currentLevel
        _uiState.update {
            it.copy(
                path = listOf(level.startCoord),
                isCompleted = false,
                missingOnFinish = emptyList(),
                errorFeedback = null
            )
        }
    }

    fun undoStep() {
        val state = _uiState.value
        if (state.isCompleted || state.path.size <= 1) return
        audio.playPenBack()
        val newPath = state.path.dropLast(1)
        _uiState.update {
            it.copy(
                path = newPath,
                missingOnFinish = emptyList(),
                errorFeedback = null
            )
        }
    }

    fun showHint() {
        val state = _uiState.value
        if (state.isCompleted) return
        audio.playClick()
        val solution = state.currentLevel.solutionPath
        // Reveal next 4 steps beyond current divergence or current length
        val current = state.path
        var matchingPrefix = 0
        while (matchingPrefix < current.size &&
            matchingPrefix < solution.size &&
            current[matchingPrefix] == solution[matchingPrefix]
        ) {
            matchingPrefix++
        }
        val targetCount = (maxOf(state.hintStepCount, matchingPrefix) + 4)
            .coerceAtMost(solution.size)
        _uiState.update { it.copy(hintStepCount = targetCount) }
    }

    fun onDragEnteredCell(target: CellCoord): Boolean {
        val state = _uiState.value
        if (state.isCompleted) return false
        val level = state.currentLevel
        val currentPath = state.path
        if (currentPath.isEmpty()) return false
        val last = currentPath.last()
        if (target == last) return false

        // Direct orthogonal neighbor or backtrack
        if (target.isAdjacentTo(last)) {
            return applyStep(level, currentPath, target)
        }

        // Fast corner diagonal interpolation: if dragging diagonally 1x1 across an empty corner
        val dr = target.row - last.row
        val dc = target.col - last.col
        if (kotlin.math.abs(dr) == 1 && kotlin.math.abs(dc) == 1) {
            val viaRow = CellCoord(target.row, last.col)
            val viaCol = CellCoord(last.row, target.col)
            val validViaRow = canChain(level, currentPath, viaRow, target)
            val validViaCol = canChain(level, currentPath, viaCol, target)
            if (validViaRow && !validViaCol) {
                val p1 = currentPath + viaRow
                return applyStep(level, p1, target, intermediateAdded = viaRow)
            } else if (validViaCol && !validViaRow) {
                val p1 = currentPath + viaCol
                return applyStep(level, p1, target, intermediateAdded = viaCol)
            }
        }
        return false
    }

    fun onCellTapped(target: CellCoord): Boolean {
        val state = _uiState.value
        if (state.isCompleted) return false
        val level = state.currentLevel
        val currentPath = state.path
        if (currentPath.isEmpty()) return false

        if (target.isAdjacentTo(currentPath.last())) {
            return applyStep(level, currentPath, target)
        }

        // Single tap on an earlier non-bridge cell rewinds the ink line back to that cell
        val targetCell = level.grid.getOrNull(target.row)?.getOrNull(target.col)
        if (targetCell !is CellType.Bridge) {
            val idx = currentPath.indexOf(target)
            if (idx in 0 until currentPath.lastIndex) {
                audio.playPenBack()
                _uiState.update {
                    it.copy(
                        path = currentPath.subList(0, idx + 1),
                        missingOnFinish = emptyList(),
                        errorFeedback = null
                    )
                }
                return true
            }
        }
        return false
    }

    private fun canChain(
        level: PuzzleLevel,
        currentPath: List<CellCoord>,
        mid: CellCoord,
        target: CellCoord
    ): Boolean {
        if (PuzzleRules.validateNextStep(level, currentPath, mid) !is MoveValidationResult.Valid) {
            return false
        }
        return PuzzleRules.validateNextStep(level, currentPath + mid, target) is MoveValidationResult.Valid
    }

    private fun applyStep(
        level: PuzzleLevel,
        basePath: List<CellCoord>,
        target: CellCoord,
        intermediateAdded: CellCoord? = null
    ): Boolean {
        return when (val result = PuzzleRules.validateNextStep(level, basePath, target)) {
            is MoveValidationResult.Backtrack -> {
                audio.playPenBack()
                _uiState.update {
                    it.copy(
                        path = basePath.dropLast(1),
                        missingOnFinish = emptyList(),
                        errorFeedback = null
                    )
                }
                true
            }
            is MoveValidationResult.Valid -> {
                val newPath = basePath + target
                val solved = PuzzleRules.isLevelSolved(level, newPath)
                val targetCell = level.grid[target.row][target.col]
                val missing = if (!solved && targetCell is CellType.Finish) {
                    PuzzleRules.missingCoords(level, newPath)
                } else {
                    emptyList()
                }
                val burst = if (solved || targetCell is CellType.Waypoint) {
                    ParticleEvent(System.nanoTime(), target, isVictory = solved)
                } else {
                    null
                }

                when {
                    solved -> audio.playVictory()
                    missing.isNotEmpty() -> audio.playError()
                    targetCell is CellType.Waypoint -> audio.playWaypoint(targetCell.order)
                    targetCell is CellType.Bridge -> audio.playBridge()
                    else -> audio.playPenStep(newPath.size)
                }

                _uiState.update {
                    it.copy(
                        path = newPath,
                        isCompleted = solved,
                        missingOnFinish = missing,
                        errorFeedback = if (missing.isNotEmpty()) {
                            ErrorFeedback(
                                id = System.nanoTime(),
                                message = "Осталось клеток: ${missing.size}. Откатите шаг назад!",
                                coord = target
                            )
                        } else null,
                        particleEvent = burst ?: it.particleEvent
                    )
                }

                if (solved) {
                    viewModelScope.launch {
                        prefs.markLevelSolved(level.id)
                    }
                }
                true
            }
            is MoveValidationResult.Invalid -> {
                audio.playError()
                val now = System.currentTimeMillis()
                if (now - lastErrorMessageTime > 650L) {
                    lastErrorMessageTime = now
                    showError(result.reasonRu, target)
                }
                false
            }
        }
    }

    private fun showError(msg: String, coord: CellCoord) {
        val id = System.nanoTime()
        _uiState.update { it.copy(errorFeedback = ErrorFeedback(id, msg, coord)) }
        errorClearJob?.cancel()
        errorClearJob = viewModelScope.launch {
            delay(2300L)
            _uiState.update { state ->
                if (state.errorFeedback?.id == id) state.copy(errorFeedback = null) else state
            }
        }
    }

    fun setShowRules(show: Boolean) {
        audio.playClick()
        _uiState.update { it.copy(showRulesDialog = show) }
    }

    fun setShowSettings(show: Boolean) {
        audio.playClick()
        _uiState.update { it.copy(showSettingsDialog = show) }
    }

    fun toggleAmbient(enabled: Boolean) {
        audio.playClick()
        viewModelScope.launch { prefs.setAmbientEnabled(enabled) }
    }

    fun toggleSfx(enabled: Boolean) {
        if (enabled) audio.playClick()
        viewModelScope.launch { prefs.setSfxEnabled(enabled) }
    }

    fun toggleHaptics(enabled: Boolean) {
        audio.playClick()
        viewModelScope.launch { prefs.setHapticsEnabled(enabled) }
    }

    fun resetAllProgress() {
        audio.playClick()
        viewModelScope.launch { prefs.resetProgress() }
    }

    override fun onCleared() {
        audio.release()
        super.onCleared()
    }
}
