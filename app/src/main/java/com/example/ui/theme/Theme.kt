package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class NotebookPalette(
    val paperBg: Color,
    val paperEdge: Color,
    val paperCard: Color,
    val gridMinor: Color,
    val gridMajor: Color,
    val marginLine: Color,
    val binderHoleShadow: Color,
    val inkPrimary: Color,
    val inkDeep: Color,
    val inkSoft: Color,
    val inkWash: Color,
    val redPen: Color,
    val redPenWash: Color,
    val pencil: Color,
    val pencilLight: Color,
    val successPen: Color
)

val LightNotebookPalette = NotebookPalette(
    paperBg = PaperCream,
    paperEdge = PaperAgedEdge,
    paperCard = PaperCard,
    gridMinor = GridLineMinor,
    gridMajor = GridLineMajor,
    marginLine = MarginRedLine,
    binderHoleShadow = BinderShadow,
    inkPrimary = BallpointBlue,
    inkDeep = BallpointDeep,
    inkSoft = BallpointSoft,
    inkWash = BallpointWash,
    redPen = TeacherRed,
    redPenWash = TeacherRedSoft,
    pencil = PencilGraphite,
    pencilLight = PencilLight,
    successPen = InkSuccess
)

val LocalNotebookPalette = staticCompositionLocalOf { LightNotebookPalette }

private val NotebookLightColorScheme = lightColorScheme(
    primary = BallpointBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE7FA),
    onPrimaryContainer = BallpointDeep,
    secondary = BallpointSoft,
    onSecondary = Color.White,
    tertiary = TeacherRed,
    onTertiary = Color.White,
    background = PaperCream,
    onBackground = BallpointDeep,
    surface = PaperCard,
    onSurface = BallpointDeep,
    surfaceVariant = PaperAgedEdge,
    onSurfaceVariant = PencilGraphite,
    outline = GridLineMajor
)

@Composable
fun KletochkaTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalNotebookPalette provides LightNotebookPalette) {
        MaterialTheme(
            colorScheme = NotebookLightColorScheme,
            typography = KletochkaTypography,
            content = content
        )
    }
}
