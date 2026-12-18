package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val LockClock: ImageVector =
    ImageVector
        .Builder(
            name = "lock_clock",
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
                moveTo(x = 9f, y = 8f)
                horizontalLineToRelative(dx = 6f)
                verticalLineTo(y = 6f)
                quadTo(x1 = 15f, y1 = 4.75f, x2 = 14.13f, y2 = 3.88f)
                reflectiveQuadTo(x1 = 12f, y1 = 3f)
                reflectiveQuadTo(x1 = 9.88f, y1 = 3.88f)
                reflectiveQuadTo(x1 = 9f, y1 = 6f)
                verticalLineTo(y = 8f)
                close()
                moveTo(x = 6f, y = 22f)
                quadTo(x1 = 5.18f, y1 = 22f, x2 = 4.59f, y2 = 21.41f)
                reflectiveQuadTo(x1 = 4f, y1 = 20f)
                verticalLineTo(y = 10f)
                quadTo(x1 = 4f, y1 = 9.17f, x2 = 4.59f, y2 = 8.59f)
                reflectiveQuadTo(x1 = 6f, y1 = 8f)
                horizontalLineTo(x = 7f)
                verticalLineTo(y = 6f)
                quadTo(x1 = 7f, y1 = 3.92f, x2 = 8.46f, y2 = 2.46f)
                reflectiveQuadTo(x1 = 12f, y1 = 1f)
                reflectiveQuadToRelative(dx1 = 3.54f, dy1 = 1.46f)
                reflectiveQuadTo(x1 = 17f, y1 = 6f)
                verticalLineTo(y = 8f)
                horizontalLineToRelative(dx = 1f)
                quadToRelative(dx1 = 0.82f, dy1 = 0f, dx2 = 1.41f, dy2 = 0.59f)
                reflectiveQuadTo(x1 = 20f, y1 = 10f)
                verticalLineToRelative(dy = 0.15f)
                quadToRelative(dx1 = 0f, dy1 = 0.43f, dx2 = -0.34f, dy2 = 0.7f)
                reflectiveQuadToRelative(dx1 = -0.79f, dy1 = 0.2f)
                quadToRelative(dx1 = -0.2f, dy1 = -0.03f, dx2 = -0.43f, dy2 = -0.04f)
                quadTo(x1 = 18.23f, y1 = 11f, x2 = 18f, y2 = 11f)
                quadToRelative(dx1 = -2.92f, dy1 = 0f, dx2 = -4.96f, dy2 = 2.04f)
                reflectiveQuadTo(x1 = 11f, y1 = 18f)
                quadToRelative(dx1 = 0f, dy1 = 0.73f, dx2 = 0.16f, dy2 = 1.44f)
                reflectiveQuadTo(x1 = 11.6f, y1 = 20.8f)
                quadToRelative(dx1 = 0.2f, dy1 = 0.43f, dx2 = -0.04f, dy2 = 0.81f)
                reflectiveQuadTo(x1 = 10.9f, y1 = 22f)
                horizontalLineTo(x = 6f)
                close()
                moveToRelative(dx = 8.46f, dy = -0.46f)
                quadTo(x1 = 13f, y1 = 20.08f, x2 = 13f, y2 = 18f)
                reflectiveQuadToRelative(dx1 = 1.46f, dy1 = -3.54f)
                reflectiveQuadTo(x1 = 18f, y1 = 13f)
                reflectiveQuadToRelative(dx1 = 3.54f, dy1 = 1.46f)
                reflectiveQuadTo(x1 = 23f, y1 = 18f)
                reflectiveQuadToRelative(dx1 = -1.46f, dy1 = 3.54f)
                reflectiveQuadTo(x1 = 18f, y1 = 23f)
                quadToRelative(dx1 = -2.07f, dy1 = 0f, dx2 = -3.54f, dy2 = -1.46f)
                close()
                moveTo(x = 18.5f, y = 17.8f)
                verticalLineTo(y = 15.5f)
                quadToRelative(dx1 = 0f, dy1 = -0.2f, dx2 = -0.15f, dy2 = -0.35f)
                reflectiveQuadTo(x1 = 18f, y1 = 15f)
                reflectiveQuadToRelative(dx1 = -0.35f, dy1 = 0.15f)
                reflectiveQuadTo(x1 = 17.5f, y1 = 15.5f)
                verticalLineToRelative(dy = 2.27f)
                quadToRelative(dx1 = 0f, dy1 = 0.2f, dx2 = 0.07f, dy2 = 0.39f)
                reflectiveQuadTo(x1 = 17.8f, y1 = 18.5f)
                lineTo(x = 19.3f, y = 20f)
                quadToRelative(dx1 = 0.15f, dy1 = 0.15f, dx2 = 0.35f, dy2 = 0.15f)
                reflectiveQuadTo(x1 = 20f, y1 = 20f)
                reflectiveQuadToRelative(dx1 = 0.15f, dy1 = -0.35f)
                reflectiveQuadTo(x1 = 20f, y1 = 19.3f)
                lineTo(x = 18.5f, y = 17.8f)
                close()
            }
        }.build()
