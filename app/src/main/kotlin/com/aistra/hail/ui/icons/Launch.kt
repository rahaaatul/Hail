package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Launch: ImageVector =
    ImageVector
        .Builder(
            name = "launch",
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
                horizontalLineToRelative(dx = 6f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 12f, y1 = 4f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 11f, y1 = 5f)
                horizontalLineTo(x = 5f)
                verticalLineTo(y = 19f)
                horizontalLineTo(x = 19f)
                verticalLineTo(y = 13f)
                quadToRelative(dx1 = 0f, dy1 = -0.43f, dx2 = 0.29f, dy2 = -0.71f)
                reflectiveQuadTo(x1 = 20f, y1 = 12f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 21f, y1 = 13f)
                verticalLineToRelative(dy = 6f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 19f, y1 = 21f)
                horizontalLineTo(x = 5f)
                close()
                moveTo(x = 19f, y = 6.4f)
                lineTo(x = 10.4f, y = 15f)
                quadToRelative(dx1 = -0.28f, dy1 = 0.28f, dx2 = -0.7f, dy2 = 0.28f)
                reflectiveQuadTo(x1 = 9f, y1 = 15f)
                reflectiveQuadTo(x1 = 8.73f, y1 = 14.3f)
                quadTo(x1 = 8.73f, y1 = 13.88f, x2 = 9f, y2 = 13.6f)
                lineTo(x = 17.6f, y = 5f)
                horizontalLineTo(x = 15f)
                quadTo(x1 = 14.58f, y1 = 5f, x2 = 14.29f, y2 = 4.71f)
                reflectiveQuadTo(x1 = 14f, y1 = 4f)
                quadTo(x1 = 14f, y1 = 3.57f, x2 = 14.29f, y2 = 3.29f)
                reflectiveQuadTo(x1 = 15f, y1 = 3f)
                horizontalLineToRelative(dx = 5f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 21f, y1 = 4f)
                verticalLineTo(y = 9f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 20f, y1 = 10f)
                reflectiveQuadTo(x1 = 19.29f, y1 = 9.71f)
                reflectiveQuadTo(x1 = 19f, y1 = 9f)
                verticalLineTo(y = 6.4f)
                close()
            }
        }.build()
