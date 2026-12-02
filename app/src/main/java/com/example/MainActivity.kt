package com.example

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.graphics.NotebookPaperSurface
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RulesDialog
import com.example.ui.screens.SettingsDialog
import com.example.ui.theme.KletochkaTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.Transparent.toArgb(),
                Color.Transparent.toArgb()
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color.Transparent.toArgb(),
                Color.Transparent.toArgb()
            )
        )
        applyImmersiveFullscreen()
        setContent {
            val viewModel: GameViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current

            DisposableEffect(lifecycleOwner, viewModel) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START -> viewModel.setAppForeground(true)
                        Lifecycle.Event.ON_STOP -> viewModel.setAppForeground(false)
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                    viewModel.setAppForeground(true)
                }
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    viewModel.setAppForeground(false)
                }
            }

            KletochkaTheme {
                KletochkaApp(
                    viewModel = viewModel,
                    onExitGame = { finishAffinity() }
                )
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyImmersiveFullscreen()
        }
    }

    private fun applyImmersiveFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }
}

@Composable
fun KletochkaApp(
    viewModel: GameViewModel,
    onExitGame: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NotebookPaperSurface(
        modifier = Modifier.fillMaxSize(),
        showMarginLine = true,
        showBinderHoles = true,
        showCornerDoodles = true
    ) {
        AnimatedContent(
            targetState = uiState.screen,
            transitionSpec = {
                if (targetState is AppScreen.Game) {
                    (slideInHorizontally(tween(260)) { it / 3 } + fadeIn(tween(240)))
                        .togetherWith(slideOutHorizontally(tween(220)) { -it / 4 } + fadeOut(tween(180)))
                } else {
                    (slideInHorizontally(tween(260)) { -it / 3 } + fadeIn(tween(240)))
                        .togetherWith(slideOutHorizontally(tween(220)) { it / 4 } + fadeOut(tween(180)))
                }
            },
            label = "notebook_page_transition"
        ) { screen ->
            when (screen) {
                is AppScreen.Home -> {
                    HomeScreen(
                        solvedIds = uiState.settings.solvedLevelIds,
                        lastPlayedLevelId = uiState.settings.lastPlayedLevelId,
                        onSelectLevel = viewModel::openLevel,
                        onOpenRules = { viewModel.setShowRules(true) },
                        onOpenSettings = { viewModel.setShowSettings(true) },
                        onExitGame = onExitGame
                    )
                }
                is AppScreen.Game -> {
                    GameScreen(
                        uiState = uiState,
                        onBackToHome = viewModel::goHome,
                        onDragCell = viewModel::onDragEnteredCell,
                        onTapCell = viewModel::onCellTapped,
                        onUndo = viewModel::undoStep,
                        onReset = viewModel::resetLevel,
                        onHint = viewModel::showHint,
                        onNextLevel = viewModel::nextLevel,
                        onOpenRules = { viewModel.setShowRules(true) }
                    )
                }
            }
        }

        if (uiState.showRulesDialog) {
            RulesDialog(onDismiss = { viewModel.setShowRules(false) })
        }

        if (uiState.showSettingsDialog) {
            SettingsDialog(
                settings = uiState.settings,
                onToggleAmbient = viewModel::toggleAmbient,
                onToggleSfx = viewModel::toggleSfx,
                onToggleHaptics = viewModel::toggleHaptics,
                onResetProgress = viewModel::resetAllProgress,
                onDismiss = { viewModel.setShowSettings(false) }
            )
        }
    }
}
