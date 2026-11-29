package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LevelCatalog
import com.example.model.PuzzleLevel
import com.example.ui.components.InkActionButton
import com.example.ui.components.InkCard
import com.example.ui.components.InkTitleSquiggle
import com.example.ui.components.MiniLevelPreview
import com.example.ui.components.TeacherGradeStamp
import com.example.ui.theme.LocalNotebookPalette

@Composable
fun HomeScreen(
    solvedIds: Set<Int>,
    lastPlayedLevelId: Int,
    onSelectLevel: (Int) -> Unit,
    onOpenRules: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNotebookPalette.current
    val levelsByChapter = remember { LevelCatalog.levels.groupBy { it.chapter } }
    val resumeLevel = remember(solvedIds, lastPlayedLevelId) {
        LevelCatalog.levels.firstOrNull { it.id !in solvedIds }
            ?: LevelCatalog.getById(lastPlayedLevelId)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentAlignment = Alignment.TopCenter
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
        ) {
            val columns = when {
                maxWidth >= 700.dp -> 3
                else -> 2
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.navigationBars),
                contentPadding = PaddingValues(
                    start = 24.dp,
                    end = 18.dp,
                    top = 12.dp,
                    bottom = 28.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Notebook Cover / Title Header
                item(span = { GridItemSpan(columns) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = palette.inkPrimary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Клеточки",
                                        style = MaterialTheme.typography.displayLarge,
                                        color = palette.inkDeep
                                    )
                                }
                                InkTitleSquiggle(
                                    modifier = Modifier
                                        .width(168.dp)
                                        .height(10.dp)
                                        .padding(start = 36.dp)
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                InkActionButton(
                                    onClick = onOpenRules,
                                    seed = 12,
                                    modifier = Modifier.testTag("rules_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                        contentDescription = "Правила игры",
                                        tint = palette.inkPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                InkActionButton(
                                    onClick = onOpenSettings,
                                    seed = 19,
                                    modifier = Modifier.testTag("settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = "Настройки тетради",
                                        tint = palette.inkPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Summary & Continue Notebook Card
                        InkCard(
                            seed = 303,
                            highlightBorder = true,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Решено ${solvedIds.size} из ${LevelCatalog.levels.size}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.inkDeep
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Следующая: №${resumeLevel.id} «${resumeLevel.title}»",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.pencil,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                InkActionButton(
                                    onClick = { onSelectLevel(resumeLevel.id) },
                                    filled = true,
                                    modifier = Modifier.testTag("continue_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Играть",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // Chapter sections + Level Grid Cards
                levelsByChapter.forEach { (chapter, chapterLevels) ->
                    val chapterTitle = chapterLevels.first().chapterTitle
                    val solvedInChapter = chapterLevels.count { it.id in solvedIds }

                    item(span = { GridItemSpan(columns) }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = chapterTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.inkDeep
                            )
                            Text(
                                text = "$solvedInChapter / ${chapterLevels.size}",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary
                            )
                        }
                    }

                    items(
                        items = chapterLevels,
                        key = { it.id }
                    ) { level ->
                        LevelPageCard(
                            level = level,
                            isSolved = level.id in solvedIds,
                            isNextRecommended = level.id == resumeLevel.id,
                            onClick = { onSelectLevel(level.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelPageCard(
    level: PuzzleLevel,
    isSolved: Boolean,
    isNextRecommended: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalNotebookPalette.current
    InkCard(
        seed = level.id * 41,
        highlightBorder = isNextRecommended && !isSolved,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("level_card_${level.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "№ ${level.id}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.inkPrimary
                    )
                    MiniLevelPreview(level = level, isSolved = isSolved)
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = level.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${level.rows}×${level.cols} клеток",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.pencil
                )
            }

            if (isSolved) {
                TeacherGradeStamp(
                    gradeText = "5+",
                    sizeDp = 34,
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
        }
    }
}
