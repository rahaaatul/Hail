package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val FilterList: ImageVector =
    ImageVector
        .Builder(
            name = "filter_list",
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
                moveTo(x = 11f, y = 18f)
                quadToRelative(dx1 = -0.42f, dy1 = 0f, dx2 = -0.71f, dy2 = -0.29f)
                quadTo(x1 = 10f, y1 = 17.43f, x2 = 10f, y2 = 17f)
                reflectiveQuadToRelative(dx1 = 0.29f, dy1 = -0.71f)
                reflectiveQuadTo(x1 = 11f, y1 = 16f)
                horizontalLineToRelative(dx = 2f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 14f, y1 = 17f)
                reflectiveQuadToRelative(dx1 = -0.29f, dy1 = 0.71f)
                reflectiveQuadTo(x1 = 13f, y1 = 18f)
                horizontalLineTo(x = 11f)
                close()
                moveTo(x = 7f, y = 13f)
                quadTo(x1 = 6.58f, y1 = 13f, x2 = 6.29f, y2 = 12.71f)
                quadTo(x1 = 6f, y1 = 12.43f, x2 = 6f, y2 = 12f)
                reflectiveQuadTo(x1 = 6.29f, y1 = 11.29f)
                reflectiveQuadTo(x1 = 7f, y1 = 11f)
                horizontalLineTo(x = 17f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 18f, y1 = 12f)
                reflectiveQuadToRelative(dx1 = -0.29f, dy1 = 0.71f)
                reflectiveQuadTo(x1 = 17f, y1 = 13f)
                horizontalLineTo(x = 7f)
                close()
                moveTo(x = 4f, y = 8f)
                quadTo(x1 = 3.58f, y1 = 8f, x2 = 3.29f, y2 = 7.71f)
                quadTo(x1 = 3f, y1 = 7.43f, x2 = 3f, y2 = 7f)
                reflectiveQuadTo(x1 = 3.29f, y1 = 6.29f)
                reflectiveQuadTo(x1 = 4f, y1 = 6f)
                horizontalLineTo(x = 20f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 21f, y1 = 7f)
                reflectiveQuadTo(x1 = 20.71f, y1 = 7.71f)
                reflectiveQuadTo(x1 = 20f, y1 = 8f)
                horizontalLineTo(x = 4f)
                close()
            }
        }.build()
