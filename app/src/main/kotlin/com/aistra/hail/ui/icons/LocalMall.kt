package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val LocalMall: ImageVector =
    ImageVector
        .Builder(
            name = "local_mall",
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
                moveTo(x = 5f, y = 22f)
                quadTo(x1 = 4.18f, y1 = 22f, x2 = 3.59f, y2 = 21.41f)
                reflectiveQuadTo(x1 = 3f, y1 = 20f)
                verticalLineTo(y = 8f)
                quadTo(x1 = 3f, y1 = 7.18f, x2 = 3.59f, y2 = 6.59f)
                reflectiveQuadTo(x1 = 5f, y1 = 6f)
                horizontalLineTo(x = 7f)
                quadTo(x1 = 7f, y1 = 3.92f, x2 = 8.46f, y2 = 2.46f)
                reflectiveQuadTo(x1 = 12f, y1 = 1f)
                reflectiveQuadToRelative(dx1 = 3.54f, dy1 = 1.46f)
                reflectiveQuadTo(x1 = 17f, y1 = 6f)
                horizontalLineToRelative(dx = 2f)
                quadToRelative(dx1 = 0.83f, dy1 = 0f, dx2 = 1.41f, dy2 = 0.59f)
                quadTo(x1 = 21f, y1 = 7.18f, x2 = 21f, y2 = 8f)
                verticalLineTo(y = 20f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 19f, y1 = 22f)
                horizontalLineTo(x = 5f)
                close()
                moveTo(x = 9f, y = 6f)
                horizontalLineToRelative(dx = 6f)
                quadTo(x1 = 15f, y1 = 4.75f, x2 = 14.13f, y2 = 3.88f)
                reflectiveQuadTo(x1 = 12f, y1 = 3f)
                reflectiveQuadTo(x1 = 9.88f, y1 = 3.88f)
                reflectiveQuadTo(x1 = 9f, y1 = 6f)
                close()
                moveToRelative(dx = 2.98f, dy = 8f)
                quadToRelative(dx1 = 1.85f, dy1 = 0f, dx2 = 3.35f, dy2 = -1.23f)
                reflectiveQuadTo(x1 = 16.8f, y1 = 10.02f)
                quadTo(x1 = 16.8f, y1 = 9.6f, x2 = 16.53f, y2 = 9.3f)
                reflectiveQuadTo(x1 = 15.83f, y1 = 9f)
                quadTo(x1 = 15.48f, y1 = 9f, x2 = 15.2f, y2 = 9.23f)
                reflectiveQuadTo(x1 = 14.8f, y1 = 9.9f)
                quadToRelative(dx1 = -0.28f, dy1 = 0.95f, dx2 = -1.07f, dy2 = 1.53f)
                reflectiveQuadTo(x1 = 11.98f, y1 = 12f)
                reflectiveQuadTo(x1 = 10.21f, y1 = 11.43f)
                reflectiveQuadTo(x1 = 9.15f, y1 = 9.9f)
                quadTo(x1 = 9.03f, y1 = 9.42f, x2 = 8.78f, y2 = 9.21f)
                reflectiveQuadTo(x1 = 8.18f, y1 = 9f)
                quadTo(x1 = 7.75f, y1 = 9f, x2 = 7.46f, y2 = 9.3f)
                reflectiveQuadTo(x1 = 7.18f, y1 = 10.02f)
                quadToRelative(dx1 = 0f, dy1 = 1.53f, dx2 = 1.47f, dy2 = 2.75f)
                reflectiveQuadTo(x1 = 11.98f, y1 = 14f)
                close()
            }
        }.build()
