package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val RemoveOwner: ImageVector =
    ImageVector
        .Builder(
            name = "remove_owner",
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
                moveTo(x = 14f, y = 8f)
                quadToRelative(dx1 = 0f, dy1 = -2.21f, dx2 = -1.79f, dy2 = -4f)
                lineTo(x = 8.21f, y = 4f)
                quadToRelative(dx1 = -1.79f, dy1 = 0f, dx2 = -2.21f, dy2 = 1.79f)
                lineTo(x = 6f, y = 8f)
                quadToRelative(dx1 = 0f, dy1 = 2.21f, dx2 = 1.79f, dy2 = 4f)
                lineTo(x = 12.21f, y = 12f)
                quadToRelative(dx1 = 1.79f, dy1 = 0f, dx2 = 2.21f, dy2 = -1.79f)
                lineTo(x = 14f, y = 8f)
                close()
                moveTo(x = 12f, y = 8f)
                quadToRelative(dx1 = 0f, dy1 = 1.1f, dx2 = -0.9f, dy2 = 2f)
                lineTo(x = 9.1f, y = 10f)
                quadToRelative(dx1 = -1.1f, dy1 = 0f, dx2 = -0.9f, dy2 = -0.9f)
                lineTo(x = 8.2f, y = 8f)
                quadToRelative(dx1 = 0.9f, dy1 = -1.1f, dx2 = 2f, dy2 = -1.1f)
                lineTo(x = 11.1f, y = 6f)
                quadToRelative(dx1 = 1.1f, dy1 = 0f, dx2 = 1.1f, dy2 = 0.9f)
                lineTo(x = 12f, y = 8f)
                close()
                moveTo(x = 17f, y = 10f)
                lineToRelative(dx = 6f, dy = 0f)
                lineToRelative(dx = 0f, dy = 2f)
                lineToRelative(dx = -6f, dy = 0f)
                lineTo(x = 17f, y = 10f)
                close()
                moveTo(x = 2f, y = 18f)
                lineToRelative(dx = 0f, dy = 2f)
                lineTo(x = 18f, y = 20f)
                lineToRelative(dx = 0f, dy = -2f)
                quadToRelative(dx1 = 0f, dy1 = -2.66f, dx2 = -5.33f, dy2 = -4f)
                lineTo(x = 8.67f, y = 14f)
                quadToRelative(dx1 = -5.33f, dy1 = 0f, dx2 = -6.67f, dy2 = 1.34f)
                lineTo(x = 2f, y = 18f)
                close()
                moveTo(x = 4f, y = 18f)
                quadToRelative(dx1 = 0.2f, dy1 = -0.71f, dx2 = 3.3f, dy2 = -2f)
                lineTo(x = 7.2f, y = 16f)
                quadToRelative(dx1 = 2.69f, dy1 = 0f, dx2 = 5.77f, dy2 = 1.28f)
                lineTo(x = 13f, y = 18f)
                lineTo(x = 4f, y = 18f)
                close()
            }
        }.build()
