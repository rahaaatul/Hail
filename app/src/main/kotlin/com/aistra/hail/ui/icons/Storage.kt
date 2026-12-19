package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Storage: ImageVector =
    ImageVector
        .Builder(
            name = "storage",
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
                moveTo(x = 5f, y = 20f)
                quadTo(x1 = 4.18f, y1 = 20f, x2 = 3.59f, y2 = 19.41f)
                reflectiveQuadTo(x1 = 3f, y1 = 18f)
                reflectiveQuadTo(x1 = 3.59f, y1 = 16.59f)
                reflectiveQuadTo(x1 = 5f, y1 = 16f)
                horizontalLineTo(x = 19f)
                quadToRelative(dx1 = 0.83f, dy1 = 0f, dx2 = 1.41f, dy2 = 0.59f)
                quadTo(x1 = 21f, y1 = 17.18f, x2 = 21f, y2 = 18f)
                reflectiveQuadToRelative(dx1 = -0.59f, dy1 = 1.41f)
                reflectiveQuadTo(x1 = 19f, y1 = 20f)
                horizontalLineTo(x = 5f)
                close()
                moveTo(x = 5f, y = 8f)
                quadTo(x1 = 4.18f, y1 = 8f, x2 = 3.59f, y2 = 7.41f)
                reflectiveQuadTo(x1 = 3f, y1 = 6f)
                reflectiveQuadTo(x1 = 3.59f, y1 = 4.59f)
                reflectiveQuadTo(x1 = 5f, y1 = 4f)
                horizontalLineTo(x = 19f)
                quadToRelative(dx1 = 0.83f, dy1 = 0f, dx2 = 1.41f, dy2 = 0.59f)
                quadTo(x1 = 21f, y1 = 5.18f, x2 = 21f, y2 = 6f)
                reflectiveQuadTo(x1 = 20.41f, y1 = 7.41f)
                reflectiveQuadTo(x1 = 19f, y1 = 8f)
                horizontalLineTo(x = 5f)
                close()
                moveToRelative(dx = 0f, dy = 6f)
                quadTo(x1 = 4.18f, y1 = 14f, x2 = 3.59f, y2 = 13.41f)
                reflectiveQuadTo(x1 = 3f, y1 = 12f)
                reflectiveQuadTo(x1 = 3.59f, y1 = 10.59f)
                reflectiveQuadTo(x1 = 5f, y1 = 10f)
                horizontalLineTo(x = 19f)
                quadToRelative(dx1 = 0.83f, dy1 = 0f, dx2 = 1.41f, dy2 = 0.59f)
                quadTo(x1 = 21f, y1 = 11.18f, x2 = 21f, y2 = 12f)
                reflectiveQuadToRelative(dx1 = -0.59f, dy1 = 1.41f)
                reflectiveQuadTo(x1 = 19f, y1 = 14f)
                horizontalLineTo(x = 5f)
                close()
                moveTo(x = 6.71f, y = 6.71f)
                quadTo(x1 = 7f, y1 = 6.43f, x2 = 7f, y2 = 6f)
                reflectiveQuadTo(x1 = 6.71f, y1 = 5.29f)
                reflectiveQuadTo(x1 = 6f, y1 = 5f)
                quadTo(x1 = 5.58f, y1 = 5f, x2 = 5.29f, y2 = 5.29f)
                reflectiveQuadTo(x1 = 5f, y1 = 6f)
                reflectiveQuadTo(x1 = 5.29f, y1 = 6.71f)
                reflectiveQuadTo(x1 = 6f, y1 = 7f)
                reflectiveQuadTo(x1 = 6.71f, y1 = 6.71f)
                close()
                moveToRelative(dx = 0f, dy = 6f)
                quadTo(x1 = 7f, y1 = 12.43f, x2 = 7f, y2 = 12f)
                reflectiveQuadTo(x1 = 6.71f, y1 = 11.29f)
                reflectiveQuadTo(x1 = 6f, y1 = 11f)
                quadTo(x1 = 5.58f, y1 = 11f, x2 = 5.29f, y2 = 11.29f)
                reflectiveQuadTo(x1 = 5f, y1 = 12f)
                reflectiveQuadToRelative(dx1 = 0.29f, dy1 = 0.71f)
                reflectiveQuadTo(x1 = 6f, y1 = 13f)
                reflectiveQuadTo(x1 = 6.71f, y1 = 12.71f)
                close()
                moveToRelative(dx = 0f, dy = 6f)
                quadTo(x1 = 7f, y1 = 18.43f, x2 = 7f, y2 = 18f)
                reflectiveQuadTo(x1 = 6.71f, y1 = 17.29f)
                reflectiveQuadTo(x1 = 6f, y1 = 17f)
                quadTo(x1 = 5.58f, y1 = 17f, x2 = 5.29f, y2 = 17.29f)
                reflectiveQuadTo(x1 = 5f, y1 = 18f)
                reflectiveQuadToRelative(dx1 = 0.29f, dy1 = 0.71f)
                reflectiveQuadTo(x1 = 6f, y1 = 19f)
                reflectiveQuadTo(x1 = 6.71f, y1 = 18.71f)
                close()
            }
        }.build()
