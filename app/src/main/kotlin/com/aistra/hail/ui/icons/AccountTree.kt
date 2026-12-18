package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val AccountTree: ImageVector =
    ImageVector
        .Builder(
            name = "account_tree",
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
                moveTo(x = 15f, y = 19f)
                verticalLineTo(y = 18f)
                horizontalLineTo(x = 13f)
                quadToRelative(dx1 = -0.82f, dy1 = 0f, dx2 = -1.41f, dy2 = -0.59f)
                reflectiveQuadTo(x1 = 11f, y1 = 16f)
                verticalLineTo(y = 8f)
                horizontalLineTo(x = 9f)
                verticalLineTo(y = 9f)
                quadTo(x1 = 9f, y1 = 9.82f, x2 = 8.41f, y2 = 10.41f)
                quadTo(x1 = 7.83f, y1 = 11f, x2 = 7f, y2 = 11f)
                horizontalLineTo(x = 4f)
                quadTo(x1 = 3.18f, y1 = 11f, x2 = 2.59f, y2 = 10.41f)
                reflectiveQuadTo(x1 = 2f, y1 = 9f)
                verticalLineTo(y = 5f)
                quadTo(x1 = 2f, y1 = 4.17f, x2 = 2.59f, y2 = 3.59f)
                reflectiveQuadTo(x1 = 4f, y1 = 3f)
                horizontalLineTo(x = 7f)
                quadTo(x1 = 7.83f, y1 = 3f, x2 = 8.41f, y2 = 3.59f)
                reflectiveQuadTo(x1 = 9f, y1 = 5f)
                verticalLineTo(y = 6f)
                horizontalLineToRelative(dx = 6f)
                verticalLineTo(y = 5f)
                quadTo(x1 = 15f, y1 = 4.17f, x2 = 15.59f, y2 = 3.59f)
                reflectiveQuadTo(x1 = 17f, y1 = 3f)
                horizontalLineToRelative(dx = 3f)
                quadToRelative(dx1 = 0.83f, dy1 = 0f, dx2 = 1.41f, dy2 = 0.59f)
                reflectiveQuadTo(x1 = 22f, y1 = 5f)
                verticalLineTo(y = 9f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 20f, y1 = 11f)
                horizontalLineTo(x = 17f)
                quadToRelative(dx1 = -0.82f, dy1 = 0f, dx2 = -1.41f, dy2 = -0.59f)
                reflectiveQuadTo(x1 = 15f, y1 = 9f)
                verticalLineTo(y = 8f)
                horizontalLineTo(x = 13f)
                verticalLineToRelative(dy = 8f)
                horizontalLineToRelative(dx = 2f)
                verticalLineTo(y = 15f)
                quadToRelative(dx1 = 0f, dy1 = -0.83f, dx2 = 0.59f, dy2 = -1.41f)
                reflectiveQuadTo(x1 = 17f, y1 = 13f)
                horizontalLineToRelative(dx = 3f)
                quadToRelative(dx1 = 0.83f, dy1 = 0f, dx2 = 1.41f, dy2 = 0.59f)
                quadTo(x1 = 22f, y1 = 14.18f, x2 = 22f, y2 = 15f)
                verticalLineToRelative(dy = 4f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 20f, y1 = 21f)
                horizontalLineTo(x = 17f)
                quadToRelative(dx1 = -0.82f, dy1 = 0f, dx2 = -1.41f, dy2 = -0.59f)
                reflectiveQuadTo(x1 = 15f, y1 = 19f)
                close()
            }
        }.build()
