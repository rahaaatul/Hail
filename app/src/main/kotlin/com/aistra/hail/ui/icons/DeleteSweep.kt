package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val DeleteSweep: ImageVector =
    ImageVector
        .Builder(
            name = "delete_sweep",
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
                moveTo(x = 5f, y = 19f)
                quadTo(x1 = 4.18f, y1 = 19f, x2 = 3.59f, y2 = 18.41f)
                reflectiveQuadTo(x1 = 3f, y1 = 17f)
                verticalLineTo(y = 8f)
                quadTo(x1 = 2.58f, y1 = 8f, x2 = 2.29f, y2 = 7.71f)
                quadTo(x1 = 2f, y1 = 7.43f, x2 = 2f, y2 = 7f)
                reflectiveQuadTo(x1 = 2.29f, y1 = 6.29f)
                reflectiveQuadTo(x1 = 3f, y1 = 6f)
                horizontalLineTo(x = 6f)
                verticalLineTo(y = 5.5f)
                quadTo(x1 = 6f, y1 = 5.07f, x2 = 6.29f, y2 = 4.79f)
                reflectiveQuadTo(x1 = 7f, y1 = 4.5f)
                horizontalLineTo(x = 9f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 10f, y1 = 5.5f)
                verticalLineTo(y = 6f)
                horizontalLineToRelative(dx = 3f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 14f, y1 = 7f)
                reflectiveQuadTo(x1 = 13.71f, y1 = 7.71f)
                reflectiveQuadTo(x1 = 13f, y1 = 8f)
                verticalLineToRelative(dy = 9f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 11f, y1 = 19f)
                horizontalLineTo(x = 5f)
                close()
                moveTo(x = 16f, y = 18f)
                quadToRelative(dx1 = -0.42f, dy1 = 0f, dx2 = -0.71f, dy2 = -0.29f)
                quadTo(x1 = 15f, y1 = 17.43f, x2 = 15f, y2 = 17f)
                reflectiveQuadToRelative(dx1 = 0.29f, dy1 = -0.71f)
                reflectiveQuadTo(x1 = 16f, y1 = 16f)
                horizontalLineToRelative(dx = 2f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 19f, y1 = 17f)
                reflectiveQuadToRelative(dx1 = -0.29f, dy1 = 0.71f)
                reflectiveQuadTo(x1 = 18f, y1 = 18f)
                horizontalLineTo(x = 16f)
                close()
                moveToRelative(dx = 0f, dy = -4f)
                quadToRelative(dx1 = -0.42f, dy1 = 0f, dx2 = -0.71f, dy2 = -0.29f)
                quadTo(x1 = 15f, y1 = 13.43f, x2 = 15f, y2 = 13f)
                reflectiveQuadToRelative(dx1 = 0.29f, dy1 = -0.71f)
                reflectiveQuadTo(x1 = 16f, y1 = 12f)
                horizontalLineToRelative(dx = 4f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 21f, y1 = 13f)
                reflectiveQuadToRelative(dx1 = -0.29f, dy1 = 0.71f)
                reflectiveQuadTo(x1 = 20f, y1 = 14f)
                horizontalLineTo(x = 16f)
                close()
                moveToRelative(dx = 0f, dy = -4f)
                quadTo(x1 = 15.58f, y1 = 10f, x2 = 15.29f, y2 = 9.71f)
                reflectiveQuadTo(x1 = 15f, y1 = 9f)
                quadTo(x1 = 15f, y1 = 8.57f, x2 = 15.29f, y2 = 8.29f)
                reflectiveQuadTo(x1 = 16f, y1 = 8f)
                horizontalLineToRelative(dx = 5f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 22f, y1 = 9f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 21f, y1 = 10f)
                horizontalLineTo(x = 16f)
                close()
            }
        }.build()
