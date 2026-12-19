package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val BrightnessLow: ImageVector =
    ImageVector
        .Builder(
            name = "brightness_low",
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
                moveTo(x = 8.65f, y = 20f)
                horizontalLineTo(x = 6f)
                quadTo(x1 = 5.18f, y1 = 20f, x2 = 4.59f, y2 = 19.41f)
                reflectiveQuadTo(x1 = 4f, y1 = 18f)
                verticalLineTo(y = 15.35f)
                lineTo(x = 2.08f, y = 13.4f)
                quadTo(x1 = 1.8f, y1 = 13.1f, x2 = 1.65f, y2 = 12.74f)
                quadTo(x1 = 1.5f, y1 = 12.38f, x2 = 1.5f, y2 = 12f)
                reflectiveQuadTo(x1 = 1.65f, y1 = 11.26f)
                reflectiveQuadTo(x1 = 2.08f, y1 = 10.6f)
                lineTo(x = 4f, y = 8.65f)
                verticalLineTo(y = 6f)
                quadTo(x1 = 4f, y1 = 5.18f, x2 = 4.59f, y2 = 4.59f)
                reflectiveQuadTo(x1 = 6f, y1 = 4f)
                horizontalLineTo(x = 8.65f)
                lineTo(x = 10.6f, y = 2.07f)
                quadTo(x1 = 10.9f, y1 = 1.8f, x2 = 11.26f, y2 = 1.65f)
                reflectiveQuadTo(x1 = 12f, y1 = 1.5f)
                reflectiveQuadToRelative(dx1 = 0.74f, dy1 = 0.15f)
                reflectiveQuadTo(x1 = 13.4f, y1 = 2.07f)
                lineTo(x = 15.35f, y = 4f)
                horizontalLineTo(x = 18f)
                quadToRelative(dx1 = 0.82f, dy1 = 0f, dx2 = 1.41f, dy2 = 0.59f)
                quadTo(x1 = 20f, y1 = 5.18f, x2 = 20f, y2 = 6f)
                verticalLineTo(y = 8.65f)
                lineToRelative(dx = 1.93f, dy = 1.95f)
                quadToRelative(dx1 = 0.28f, dy1 = 0.3f, dx2 = 0.43f, dy2 = 0.66f)
                reflectiveQuadTo(x1 = 22.5f, y1 = 12f)
                reflectiveQuadToRelative(dx1 = -0.15f, dy1 = 0.74f)
                reflectiveQuadTo(x1 = 21.93f, y1 = 13.4f)
                lineTo(x = 20f, y = 15.35f)
                verticalLineTo(y = 18f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 18f, y1 = 20f)
                horizontalLineTo(x = 15.35f)
                lineTo(x = 13.4f, y = 21.93f)
                quadToRelative(dx1 = -0.3f, dy1 = 0.27f, dx2 = -0.66f, dy2 = 0.43f)
                reflectiveQuadTo(x1 = 12f, y1 = 22.5f)
                reflectiveQuadTo(x1 = 11.26f, y1 = 22.35f)
                reflectiveQuadTo(x1 = 10.6f, y1 = 21.93f)
                lineTo(x = 8.65f, y = 20f)
                close()
                moveToRelative(dx = 6.89f, dy = -4.46f)
                quadTo(x1 = 17f, y1 = 14.08f, x2 = 17f, y2 = 12f)
                quadTo(x1 = 17f, y1 = 9.92f, x2 = 15.54f, y2 = 8.46f)
                reflectiveQuadTo(x1 = 12f, y1 = 7f)
                quadTo(x1 = 9.93f, y1 = 7f, x2 = 8.46f, y2 = 8.46f)
                reflectiveQuadTo(x1 = 7f, y1 = 12f)
                reflectiveQuadToRelative(dx1 = 1.46f, dy1 = 3.54f)
                reflectiveQuadTo(x1 = 12f, y1 = 17f)
                reflectiveQuadToRelative(dx1 = 3.54f, dy1 = -1.46f)
                close()
                moveTo(x = 9.5f, y = 18f)
                lineTo(x = 12f, y = 20.5f)
                lineTo(x = 14.5f, y = 18f)
                horizontalLineTo(x = 18f)
                verticalLineTo(y = 14.5f)
                lineTo(x = 20.5f, y = 12f)
                lineTo(x = 18f, y = 9.5f)
                verticalLineTo(y = 6f)
                horizontalLineTo(x = 14.5f)
                lineTo(x = 12f, y = 3.5f)
                lineTo(x = 9.5f, y = 6f)
                horizontalLineTo(x = 6f)
                verticalLineTo(y = 9.5f)
                lineTo(x = 3.5f, y = 12f)
                lineTo(x = 6f, y = 14.5f)
                verticalLineTo(y = 18f)
                horizontalLineTo(x = 9.5f)
                close()
            }
        }.build()
