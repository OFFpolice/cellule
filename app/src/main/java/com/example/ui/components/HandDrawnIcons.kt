package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object HandDrawnIcons {

    private val strokeBrush = SolidColor(Color.Black)

    val Help: ImageVector by lazy {
        ImageVector.Builder(
            name = "HandHelp",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.2f, 9f)
                curveTo(9.5f, 7.2f, 10.8f, 6.2f, 12.2f, 6.2f)
                curveTo(13.9f, 6.2f, 15f, 7.3f, 15f, 8.8f)
                curveTo(15f, 10.4f, 13.5f, 11.1f, 12.4f, 12f)
                curveTo(11.9f, 12.4f, 11.8f, 13.1f, 11.8f, 14f)
                moveTo(11.9f, 17.5f)
                lineTo(12.1f, 17.7f)
            }
        }.build()
    }

    val Tune: ImageVector by lazy {
        ImageVector.Builder(
            name = "HandTune",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f)
                lineTo(14f, 7f)
                moveTo(18f, 7f)
                lineTo(20f, 7f)
                moveTo(16f, 5f)
                lineTo(16f, 9f)
                moveTo(4f, 12f)
                lineTo(7f, 12f)
                moveTo(11f, 12f)
                lineTo(20f, 12f)
                moveTo(9f, 10f)
                lineTo(9f, 14f)
                moveTo(4f, 17f)
                lineTo(13f, 17f)
                moveTo(17f, 17f)
                lineTo(20f, 17f)
                moveTo(15f, 15f)
                lineTo(15f, 19f)
            }
        }.build()
    }

    val Play: ImageVector by lazy {
        ImageVector.Builder(
            name = "HandPlay",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                stroke = strokeBrush,
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 5.5f)
                lineTo(18.5f, 12f)
                lineTo(7f, 18.5f)
                close()
            }
        }.build()
    }

    val Back: ImageVector by lazy {
        ImageVector.Builder(
            name = "HandBack",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19f, 12f)
                lineTo(5f, 12f)
                moveTo(11f, 6f)
                lineTo(5f, 12f)
                lineTo(11f, 18f)
            }
        }.build()
    }

    val Forward: ImageVector by lazy {
        ImageVector.Builder(
            name = "HandForward",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12f)
                lineTo(19f, 12f)
                moveTo(13f, 6f)
                lineTo(19f, 12f)
                lineTo(13f, 18f)
            }
        }.build()
    }

    val Undo: ImageVector by lazy {
        ImageVector.Builder(
            name = "HandUndo",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 8f)
                lineTo(4.5f, 11.5f)
                lineTo(9f, 15f)
                moveTo(5f, 11.5f)
                lineTo(14.5f, 11.5f)
                curveTo(17.5f, 11.5f, 19.5f, 13.5f, 19.5f, 16f)
                curveTo(19.5f, 17.8f, 18f, 19f, 16f, 19f)
            }
        }.build()
    }

    val Refresh: ImageVector by lazy {
        ImageVector.Builder(
            name = "HandRefresh",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19f, 8.5f)
                curveTo(17.5f, 6f, 14.8f, 4.8f, 12f, 5f)
                curveTo(8f, 5.2f, 5f, 8.4f, 5f, 12.2f)
                curveTo(5f, 16f, 8.2f, 19f, 12.2f, 19f)
                curveTo(15.3f, 19f, 17.8f, 17.1f, 18.8f, 14.5f)
                moveTo(19.5f, 4.5f)
                lineTo(19.2f, 9f)
                lineTo(14.8f, 8.8f)
            }
        }.build()
    }

    val Lightbulb: ImageVector by lazy {
        ImageVector.Builder(
            name = "HandLightbulb",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 18f)
                lineTo(15f, 18f)
                moveTo(10f, 21f)
                lineTo(14f, 21f)
                moveTo(9.5f, 15f)
                curveTo(8f, 13.7f, 7f, 11.8f, 7f, 9.8f)
                curveTo(7f, 6.9f, 9.2f, 4.8f, 12f, 4.8f)
                curveTo(14.8f, 4.8f, 17f, 6.9f, 17f, 9.8f)
                curveTo(17f, 11.8f, 16f, 13.7f, 14.5f, 15f)
            }
        }.build()
    }

    val Exit: ImageVector by lazy {
        ImageVector.Builder(
            name = "HandExit",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(13f, 5f)
                lineTo(6.5f, 5f)
                curveTo(5.5f, 5f, 5f, 5.5f, 5f, 6.5f)
                lineTo(5f, 17.5f)
                curveTo(5f, 18.5f, 5.5f, 19f, 6.5f, 19f)
                lineTo(13f, 19f)
                moveTo(10f, 12f)
                lineTo(20f, 12f)
                moveTo(16.5f, 8.5f)
                lineTo(20f, 12f)
                lineTo(16.5f, 15.5f)
            }
        }.build()
    }
}
