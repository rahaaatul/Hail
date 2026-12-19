package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val CleaningServices: ImageVector =
    ImageVector
        .Builder(
            name = "cleaning_services",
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
                moveTo(x = 5f, y = 23f)
                quadTo(x1 = 4.18f, y1 = 23f, x2 = 3.59f, y2 = 22.41f)
                reflectiveQuadTo(x1 = 3f, y1 = 21f)
                verticalLineTo(y = 16f)
                quadTo(x1 = 3f, y1 = 13.93f, x2 = 4.46f, y2 = 12.46f)
                reflectiveQuadTo(x1 = 8f, y1 = 11f)
                horizontalLineTo(x = 9f)
                verticalLineTo(y = 3f)
                quadTo(x1 = 9f, y1 = 2.17f, x2 = 9.59f, y2 = 1.59f)
                reflectiveQuadTo(x1 = 11f, y1 = 1f)
                horizontalLineToRelative(dx = 2f)
                quadToRelative(dx1 = 0.83f, dy1 = 0f, dx2 = 1.41f, dy2 = 0.59f)
                reflectiveQuadTo(x1 = 15f, y1 = 3f)
                verticalLineToRelative(dy = 8f)
                horizontalLineToRelative(dx = 1f)
                quadToRelative(dx1 = 2.07f, dy1 = 0f, dx2 = 3.54f, dy2 = 1.46f)
                quadTo(x1 = 21f, y1 = 13.93f, x2 = 21f, y2 = 16f)
                verticalLineToRelative(dy = 5f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 19f, y1 = 23f)
                horizontalLineTo(x = 5f)
                close()
                moveTo(x = 5f, y = 21f)
                horizontalLineTo(x = 7f)
                verticalLineTo(y = 18f)
                quadTo(x1 = 7f, y1 = 17.58f, x2 = 7.29f, y2 = 17.29f)
                reflectiveQuadTo(x1 = 8f, y1 = 17f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = 0.29f)
                reflectiveQuadTo(x1 = 9f, y1 = 18f)
                verticalLineToRelative(dy = 3f)
                horizontalLineToRelative(dx = 2f)
                verticalLineTo(y = 18f)
                quadToRelative(dx1 = 0f, dy1 = -0.43f, dx2 = 0.29f, dy2 = -0.71f)
                reflectiveQuadTo(x1 = 12f, y1 = 17f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = 0.29f)
                reflectiveQuadTo(x1 = 13f, y1 = 18f)
                verticalLineToRelative(dy = 3f)
                horizontalLineToRelative(dx = 2f)
                verticalLineTo(y = 18f)
                quadToRelative(dx1 = 0f, dy1 = -0.43f, dx2 = 0.29f, dy2 = -0.71f)
                reflectiveQuadTo(x1 = 16f, y1 = 17f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 17f, y1 = 18f)
                verticalLineToRelative(dy = 3f)
                horizontalLineToRelative(dx = 2f)
                verticalLineTo(y = 16f)
                quadToRelative(dx1 = 0f, dy1 = -1.25f, dx2 = -0.88f, dy2 = -2.13f)
                reflectiveQuadTo(x1 = 16f, y1 = 13f)
                horizontalLineTo(x = 8f)
                quadTo(x1 = 6.75f, y1 = 13f, x2 = 5.88f, y2 = 13.88f)
                reflectiveQuadTo(x1 = 5f, y1 = 16f)
                verticalLineToRelative(dy = 5f)
                close()
            }
        }.build()
