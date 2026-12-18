package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Description: ImageVector =
    ImageVector
        .Builder(
            name = "description",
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
                moveTo(x = 9f, y = 18f)
                horizontalLineToRelative(dx = 6f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = -0.29f)
                quadTo(x1 = 16f, y1 = 17.43f, x2 = 16f, y2 = 17f)
                reflectiveQuadTo(x1 = 15.71f, y1 = 16.29f)
                reflectiveQuadTo(x1 = 15f, y1 = 16f)
                horizontalLineTo(x = 9f)
                quadTo(x1 = 8.58f, y1 = 16f, x2 = 8.29f, y2 = 16.29f)
                reflectiveQuadTo(x1 = 8f, y1 = 17f)
                reflectiveQuadToRelative(dx1 = 0.29f, dy1 = 0.71f)
                quadTo(x1 = 8.58f, y1 = 18f, x2 = 9f, y2 = 18f)
                close()
                moveTo(x = 9f, y = 14f)
                horizontalLineToRelative(dx = 6f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = -0.29f)
                quadTo(x1 = 16f, y1 = 13.43f, x2 = 16f, y2 = 13f)
                reflectiveQuadTo(x1 = 15.71f, y1 = 12.29f)
                reflectiveQuadTo(x1 = 15f, y1 = 12f)
                horizontalLineTo(x = 9f)
                quadTo(x1 = 8.58f, y1 = 12f, x2 = 8.29f, y2 = 12.29f)
                reflectiveQuadTo(x1 = 8f, y1 = 13f)
                reflectiveQuadToRelative(dx1 = 0.29f, dy1 = 0.71f)
                quadTo(x1 = 8.58f, y1 = 14f, x2 = 9f, y2 = 14f)
                close()
                moveTo(x = 6f, y = 22f)
                quadTo(x1 = 5.18f, y1 = 22f, x2 = 4.59f, y2 = 21.41f)
                reflectiveQuadTo(x1 = 4f, y1 = 20f)
                verticalLineTo(y = 4f)
                quadTo(x1 = 4f, y1 = 3.17f, x2 = 4.59f, y2 = 2.59f)
                reflectiveQuadTo(x1 = 6f, y1 = 2f)
                horizontalLineToRelative(dx = 7.18f)
                quadToRelative(dx1 = 0.4f, dy1 = 0f, dx2 = 0.76f, dy2 = 0.15f)
                reflectiveQuadToRelative(dx1 = 0.64f, dy1 = 0.43f)
                lineToRelative(dx = 4.85f, dy = 4.85f)
                quadTo(x1 = 19.7f, y1 = 7.7f, x2 = 19.85f, y2 = 8.06f)
                quadTo(x1 = 20f, y1 = 8.42f, x2 = 20f, y2 = 8.82f)
                verticalLineTo(y = 20f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 18f, y1 = 22f)
                horizontalLineTo(x = 6f)
                close()
                moveTo(x = 13f, y = 8f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = 0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 14f, y1 = 9f)
                horizontalLineToRelative(dx = 4f)
                lineTo(x = 13f, y = 4f)
                verticalLineTo(y = 8f)
                close()
            }
        }.build()
