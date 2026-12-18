package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Save: ImageVector =
    ImageVector
        .Builder(
            name = "save",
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
                moveTo(x = 5f, y = 21f)
                quadTo(x1 = 4.18f, y1 = 21f, x2 = 3.59f, y2 = 20.41f)
                reflectiveQuadTo(x1 = 3f, y1 = 19f)
                verticalLineTo(y = 5f)
                quadTo(x1 = 3f, y1 = 4.17f, x2 = 3.59f, y2 = 3.59f)
                reflectiveQuadTo(x1 = 5f, y1 = 3f)
                horizontalLineTo(x = 16.18f)
                quadToRelative(dx1 = 0.4f, dy1 = 0f, dx2 = 0.76f, dy2 = 0.15f)
                reflectiveQuadToRelative(dx1 = 0.64f, dy1 = 0.43f)
                lineToRelative(dx = 2.85f, dy = 2.85f)
                quadTo(x1 = 20.7f, y1 = 6.7f, x2 = 20.85f, y2 = 7.06f)
                reflectiveQuadTo(x1 = 21f, y1 = 7.82f)
                verticalLineTo(y = 19f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 19f, y1 = 21f)
                horizontalLineTo(x = 5f)
                close()
                moveToRelative(dx = 9.13f, dy = -3.88f)
                quadTo(x1 = 15f, y1 = 16.25f, x2 = 15f, y2 = 15f)
                reflectiveQuadTo(x1 = 14.13f, y1 = 12.88f)
                reflectiveQuadTo(x1 = 12f, y1 = 12f)
                reflectiveQuadTo(x1 = 9.88f, y1 = 12.88f)
                reflectiveQuadTo(x1 = 9f, y1 = 15f)
                reflectiveQuadToRelative(dx1 = 0.88f, dy1 = 2.13f)
                reflectiveQuadTo(x1 = 12f, y1 = 18f)
                reflectiveQuadToRelative(dx1 = 2.13f, dy1 = -0.88f)
                close()
                moveTo(x = 7f, y = 10f)
                horizontalLineToRelative(dx = 7f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = -0.29f)
                reflectiveQuadTo(x1 = 15f, y1 = 9f)
                verticalLineTo(y = 7f)
                quadTo(x1 = 15f, y1 = 6.57f, x2 = 14.71f, y2 = 6.29f)
                reflectiveQuadTo(x1 = 14f, y1 = 6f)
                horizontalLineTo(x = 7f)
                quadTo(x1 = 6.58f, y1 = 6f, x2 = 6.29f, y2 = 6.29f)
                reflectiveQuadTo(x1 = 6f, y1 = 7f)
                verticalLineTo(y = 9f)
                quadTo(x1 = 6f, y1 = 9.42f, x2 = 6.29f, y2 = 9.71f)
                reflectiveQuadTo(x1 = 7f, y1 = 10f)
                close()
            }
        }.build()
