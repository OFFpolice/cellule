package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class NotebookPalette(
    val isBlueprintDark: Boolean,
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
    isBlueprintDark = false,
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

val DarkBlueprintPalette = NotebookPalette(
    isBlueprintDark = true,
    paperBg = BlueprintPaper,
    paperEdge = Color(0xFF0C1422),
    paperCard = BlueprintPaperCard,
    gridMinor = BlueprintGridMinor,
    gridMajor = BlueprintGridMajor,
    marginLine = BlueprintMargin,
    binderHoleShadow = Color(0xFF0A121E),
    inkPrimary = BlueprintInk,
    inkDeep = BlueprintDeepInk,
    inkSoft = BlueprintSoftInk,
    inkWash = BlueprintWash,
    redPen = BlueprintRed,
    redPenWash = Color(0x33FF7A7A),
    pencil = BlueprintPencil,
    pencilLight = Color(0x449FB2C9),
    successPen = Color(0xFF6BE09D)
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

private val BlueprintDarkColorScheme = darkColorScheme(
    primary = BlueprintInk,
    onPrimary = BlueprintPaper,
    primaryContainer = Color(0xFF1F3859),
    onPrimaryContainer = BlueprintDeepInk,
    secondary = BlueprintSoftInk,
    onSecondary = BlueprintPaper,
    tertiary = BlueprintRed,
    onTertiary = BlueprintPaper,
    background = BlueprintPaper,
    onBackground = BlueprintDeepInk,
    surface = BlueprintPaperCard,
    onSurface = BlueprintDeepInk,
    surfaceVariant = Color(0xFF1D2F4A),
    onSurfaceVariant = BlueprintPencil,
    outline = BlueprintGridMajor
)

@Composable
fun KletochkaTheme(
    blueprintDarkMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (blueprintDarkMode) DarkBlueprintPalette else LightNotebookPalette
    val colorScheme = if (blueprintDarkMode) BlueprintDarkColorScheme else NotebookLightColorScheme

    CompositionLocalProvider(LocalNotebookPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KletochkaTypography,
            content = content
        )
    }
}
