package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Add: ImageVector =
    ImageVector
        .Builder(
            name = "add",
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
                pathFillType = PathFillType.Companion.NonZero,
            ) {
                moveTo(x = 11f, y = 13f)
                horizontalLineTo(x = 6f)
                quadTo(x1 = 5.58f, y1 = 13f, x2 = 5.29f, y2 = 12.71f)
                quadTo(x1 = 5f, y1 = 12.43f, x2 = 5f, y2 = 12f)
                reflectiveQuadTo(x1 = 5.29f, y1 = 11.29f)
                reflectiveQuadTo(x1 = 6f, y1 = 11f)
                horizontalLineToRelative(dx = 5f)
                verticalLineTo(y = 6f)
                quadTo(x1 = 11f, y1 = 5.57f, x2 = 11.29f, y2 = 5.29f)
                reflectiveQuadTo(x1 = 12f, y1 = 5f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = 0.29f)
                reflectiveQuadTo(x1 = 13f, y1 = 6f)
                verticalLineToRelative(dy = 5f)
                horizontalLineToRelative(dx = 5f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 19f, y1 = 12f)
                reflectiveQuadToRelative(dx1 = -0.29f, dy1 = 0.71f)
                reflectiveQuadTo(x1 = 18f, y1 = 13f)
                horizontalLineTo(x = 13f)
                verticalLineToRelative(dy = 5f)
                quadToRelative(dx1 = 0f, dy1 = 0.43f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 12f, y1 = 19f)
                reflectiveQuadTo(x1 = 11.29f, y1 = 18.71f)
                quadTo(x1 = 11f, y1 = 18.43f, x2 = 11f, y2 = 18f)
                verticalLineTo(y = 13f)
                close()
            }
        }.build()
