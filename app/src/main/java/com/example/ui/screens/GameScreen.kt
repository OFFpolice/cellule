package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LevelCatalog
import com.example.graphics.PuzzleBoardCanvas
import com.example.model.CellCoord
import com.example.ui.components.InkActionButton
import com.example.ui.components.InkCard
import com.example.ui.components.TeacherGradeStamp
import com.example.ui.theme.LocalNotebookPalette
import com.example.viewmodel.GameUiState

@Composable
fun GameScreen(
    uiState: GameUiState,
    onBackToHome: () -> Unit,
    onDragCell: (CellCoord) -> Boolean,
    onTapCell: (CellCoord) -> Boolean,
    onUndo: () -> Unit,
    onReset: () -> Unit,
    onHint: () -> Unit,
    onNextLevel: () -> Unit,
    onOpenRules: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToHome() }

    val palette = LocalNotebookPalette.current
    val haptics = LocalHapticFeedback.current
    val level = uiState.currentLevel
    val hasNextLevel = level.id < LevelCatalog.levels.size

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Top Notebook Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                InkActionButton(
                    onClick = onBackToHome,
                    seed = 201,
                    modifier = Modifier.testTag("back_to_home_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "К списку уровней",
                        tint = palette.inkPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "№ ${level.id} · ${level.title}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.inkDeep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Клеток: ${uiState.path.size} / ${level.requiredStepsCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkPrimary
                    )
                }

                InkActionButton(
                    onClick = onOpenRules,
                    seed = 205,
                    modifier = Modifier.testTag("game_rules_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "Правила",
                        tint = palette.inkPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Handwritten contextual instruction or error feedback banner
            val bannerText = uiState.errorFeedback?.message ?: level.subtitle
            val isError = uiState.errorFeedback != null
            Text(
                text = bannerText,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isError) palette.redPen else palette.inkPrimary.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .testTag("level_status_banner")
            )

            // Main Interactive Jetpack Compose Canvas Board
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                PuzzleBoardCanvas(
                    level = level,
                    path = uiState.path,
                    hintStepCount = uiState.hintStepCount,
                    inkThickness = uiState.settings.inkThickness,
                    isCompleted = uiState.isCompleted,
                    missingOnFinish = uiState.missingOnFinish,
                    errorFeedback = uiState.errorFeedback,
                    particleEvent = uiState.particleEvent,
                    onDragCell = onDragCell,
                    onTapCell = onTapCell,
                    onStepFeedback = {
                        if (uiState.settings.hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Bottom Notebook Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InkActionButton(
                    onClick = onUndo,
                    enabled = !uiState.isCompleted && uiState.path.size > 1,
                    seed = 310,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("undo_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = null,
                        tint = palette.inkPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Шаг назад",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.inkDeep,
                        maxLines = 1
                    )
                }

                InkActionButton(
                    onClick = onReset,
                    enabled = uiState.path.size > 1,
                    seed = 315,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = palette.inkPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Стереть",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.inkDeep,
                        maxLines = 1
                    )
                }

                InkActionButton(
                    onClick = onHint,
                    enabled = !uiState.isCompleted && uiState.hintStepCount < level.solutionPath.size,
                    seed = 320,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hint_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = palette.inkPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Подсказка",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.inkDeep,
                        maxLines = 1
                    )
                }
            }
        }

        // Victory Celebration Overlay (Hand-stamped "5+" slip)
        AnimatedVisibility(
            visible = uiState.isCompleted,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut() + scaleOut(targetScale = 0.9f),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.paperBg.copy(alpha = 0.70f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                InkCard(
                    seed = 909,
                    highlightBorder = true,
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth()
                        .testTag("victory_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TeacherGradeStamp(gradeText = "5+", sizeDp = 68)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (hasNextLevel) "Задача решена!" else "Вся тетрадь решена!",
                            style = MaterialTheme.typography.displayMedium,
                            color = palette.inkDeep,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "№ ${level.id} «${level.title}» пройдена одним росчерком.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.inkPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))

                        if (hasNextLevel) {
                            InkActionButton(
                                onClick = onNextLevel,
                                filled = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("next_level_button")
                            ) {
                                Text(
                                    text = "Следующая страница",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            InkActionButton(
                                onClick = onReset,
                                seed = 911,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("replay_button")
                            ) {
                                Text(
                                    text = "Заново",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.inkDeep
                                )
                            }
                            InkActionButton(
                                onClick = onBackToHome,
                                seed = 912,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("victory_home_button")
                            ) {
                                Text(
                                    text = "К уровням",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.inkDeep
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
