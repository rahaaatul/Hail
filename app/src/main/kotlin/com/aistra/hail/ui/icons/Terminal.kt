package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Terminal: ImageVector =
    ImageVector
        .Builder(
            name = "terminal",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
                pathFillType = PathFillType.NonZero,
            ) {
                moveTo(x = 20f, y = 4f)
                lineTo(x = 4f, y = 4f)
                quadToRelative(dx1 = -1.11f, dy1 = 0f, dx2 = -2f, dy2 = 0.89f)
                lineTo(x = 2f, y = 6f)
                verticalLineTo(y = 18f)
                quadToRelative(dx1 = 0f, dy1 = 1.1f, dx2 = 0.89f, dy2 = 2f)
                lineTo(x = 20f, y = 20f)
                quadToRelative(dx1 = 1.1f, dy1 = 0f, dx2 = 2f, dy2 = -0.9f)
                lineTo(x = 22f, y = 6f)
                quadToRelative(dx1 = 0f, dy1 = -1.1f, dx2 = -0.89f, dy2 = -2f)
                lineTo(x = 20f, y = 4f)
                close()
                moveTo(x = 20f, y = 18f)
                lineTo(x = 4f, y = 18f)
                lineTo(x = 4f, y = 8f)
                lineTo(x = 20f, y = 8f)
                lineTo(x = 20f, y = 18f)
                close()
                moveTo(x = 18f, y = 17f)
                lineTo(x = 12f, y = 17f)
                lineTo(x = 12f, y = 15f)
                lineTo(x = 18f, y = 15f)
                lineTo(x = 18f, y = 17f)
                close()
                moveTo(x = 7.5f, y = 17f)
                lineToRelative(dx = -1.41f, dy = -1.41f)
                lineTo(x = 8.67f, y = 13f)
                lineToRelative(dx = -2.59f, dy = -2.59f)
                lineTo(x = 7.5f, y = 9f)
                lineToRelative(dx = 4f, dy = 4f)
                lineTo(x = 7.5f, y = 17f)
                close()
            }
        }.build()
