package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.NotebookSettings
import com.example.graphics.HandDrawnPenEngine.drawBridgeCell
import com.example.graphics.HandDrawnPenEngine.drawDirectionalArrow
import com.example.graphics.HandDrawnPenEngine.drawFinishStar
import com.example.graphics.HandDrawnPenEngine.drawHandDrawnCircle
import com.example.graphics.HandDrawnPenEngine.drawScribbledWall
import com.example.model.Direction
import com.example.model.InkThickness
import com.example.ui.components.InkActionButton
import com.example.ui.components.InkCard
import com.example.ui.theme.LocalNotebookPalette

@Composable
fun RulesDialog(onDismiss: () -> Unit) {
    val palette = LocalNotebookPalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        InkCard(
            seed = 404,
            highlightBorder = true,
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.displayCutout.union(WindowInsets.captionBar))
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .testTag("rules_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Правила тетради",
                    style = MaterialTheme.typography.displayMedium,
                    color = palette.inkDeep
                )
                Text(
                    text = "Ведите палец по клеткам, чтобы нарисовать одну непрерывную линию от старта до звезды, закрасив все доступные клетки.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.inkPrimary
                )

                RuleRow(
                    title = "Старт и Финиш",
                    desc = "Начните с двойного кружка и закончите на пятиконечной звезде. Для отмены шага потяните ручку назад или нажмите на прошлую клетку."
                ) {
                    val c = Offset(size.width * 0.5f, size.height * 0.5f)
                    drawHandDrawnCircle(c, size.minDimension * 0.36f, palette.inkPrimary, palette.inkDeep, 2.dp.toPx(), 1, doubleLoop = true)
                    drawCircle(palette.inkPrimary, size.minDimension * 0.12f, c)
                }

                RuleRow(
                    title = "Звезда",
                    desc = "Конечная точка маршрута. Посетите все остальные клетки до того, как придёте сюда."
                ) {
                    drawFinishStar(Offset(size.width * 0.5f, size.height * 0.5f), size.minDimension * 0.38f, palette.inkPrimary, palette.inkDeep, false, 2)
                }

                RuleRow(
                    title = "Клякса",
                    desc = "Заштрихованная клетка-препятствие — через неё линия не проходит."
                ) {
                    drawScribbledWall(Offset.Zero, size.minDimension, palette.inkPrimary, palette.inkDeep, 3)
                }

                RuleRow(
                    title = "Узелки 1 → 2 → 3",
                    desc = "Цифры в кружках нужно посещать строго по возрастанию."
                ) {
                    drawHandDrawnCircle(Offset(size.width * 0.5f, size.height * 0.5f), size.minDimension * 0.36f, palette.inkPrimary, palette.inkDeep, 2.dp.toPx(), 4, doubleLoop = true)
                }

                RuleRow(
                    title = "Стрелка",
                    desc = "Попав в клетку со стрелкой, выйти из неё можно только по указанию стрелки."
                ) {
                    drawDirectionalArrow(Offset(size.width * 0.5f, size.height * 0.5f), size.minDimension, Direction.RIGHT, palette.inkPrimary, palette.inkDeep, false, 5)
                }

                RuleRow(
                    title = "Мост",
                    desc = "Мост пересекают дважды по прямой: один раз по горизонтали, другой — по вертикали. Поворачивать на мосту нельзя."
                ) {
                    drawBridgeCell(Offset.Zero, size.minDimension, palette.paperCard, palette.inkPrimary, palette.inkDeep, false, false, 6)
                }

                InkActionButton(
                    onClick = onDismiss,
                    filled = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("close_rules_button")
                ) {
                    Text(
                        text = "Понятно!",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun RuleRow(
    title: String,
    desc: String,
    iconDraw: DrawScope.() -> Unit
) {
    val palette = LocalNotebookPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(modifier = Modifier.size(40.dp)) {
            iconDraw()
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkDeep
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.pencil
            )
        }
    }
}

@Composable
fun SettingsDialog(
    settings: NotebookSettings,
    onToggleBlueprint: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onSelectThickness: (InkThickness) -> Unit,
    onResetProgress: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalNotebookPalette.current
    var confirmReset by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        InkCard(
            seed = 505,
            highlightBorder = true,
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.displayCutout.union(WindowInsets.captionBar))
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .testTag("settings_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Настройки тетради",
                    style = MaterialTheme.typography.displayMedium,
                    color = palette.inkDeep
                )

                // Blueprint night mode toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Режим «Синька» (ночной)",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkDeep
                        )
                        Text(
                            text = "Тёмно-синий чертёжный лист",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.pencil
                        )
                    }
                    Switch(
                        checked = settings.blueprintDarkMode,
                        onCheckedChange = onToggleBlueprint,
                        colors = SwitchDefaults.colors(checkedTrackColor = palette.inkPrimary),
                        modifier = Modifier.testTag("blueprint_switch")
                    )
                }

                // Haptics toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Тактильный отклик",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkDeep
                        )
                        Text(
                            text = "Лёгкая вибрация при рисовании",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.pencil
                        )
                    }
                    Switch(
                        checked = settings.hapticsEnabled,
                        onCheckedChange = onToggleHaptics,
                        colors = SwitchDefaults.colors(checkedTrackColor = palette.inkPrimary),
                        modifier = Modifier.testTag("haptics_switch")
                    )
                }

                // Pen thickness selector
                Column {
                    Text(
                        text = "Стержень ручки",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkDeep
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InkThickness.entries.forEach { thickness ->
                            val selected = settings.inkThickness == thickness
                            InkActionButton(
                                onClick = { onSelectThickness(thickness) },
                                filled = selected,
                                seed = 600 + thickness.ordinal,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("thickness_${thickness.name}")
                            ) {
                                Text(
                                    text = thickness.labelRu,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.White else palette.inkDeep
                                )
                            }
                        }
                    }
                }

                // Reset progress
                InkActionButton(
                    onClick = {
                        if (confirmReset) {
                            onResetProgress()
                            confirmReset = false
                        } else {
                            confirmReset = true
                        }
                    },
                    seed = 650,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_progress_button")
                ) {
                    Text(
                        text = if (confirmReset) "Нажмите ещё раз для сброса оценок" else "Сбросить оценки тетради",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.redPen
                    )
                }

                InkActionButton(
                    onClick = onDismiss,
                    filled = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("close_settings_button")
                ) {
                    Text(
                        text = "Готово",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}
