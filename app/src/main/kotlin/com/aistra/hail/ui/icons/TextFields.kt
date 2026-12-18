package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val TextFields: ImageVector =
    ImageVector
        .Builder(
            name = "text_fields",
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
                moveTo(x = 7.44f, y = 19.56f)
                quadTo(x1 = 7f, y1 = 19.13f, x2 = 7f, y2 = 18.5f)
                verticalLineTo(y = 7f)
                horizontalLineTo(x = 3.5f)
                quadTo(x1 = 2.88f, y1 = 7f, x2 = 2.44f, y2 = 6.56f)
                reflectiveQuadTo(x1 = 2f, y1 = 5.5f)
                reflectiveQuadTo(x1 = 2.44f, y1 = 4.44f)
                reflectiveQuadTo(x1 = 3.5f, y1 = 4f)
                horizontalLineToRelative(dx = 10f)
                quadToRelative(dx1 = 0.63f, dy1 = 0f, dx2 = 1.06f, dy2 = 0.44f)
                reflectiveQuadTo(x1 = 15f, y1 = 5.5f)
                reflectiveQuadTo(x1 = 14.56f, y1 = 6.56f)
                reflectiveQuadTo(x1 = 13.5f, y1 = 7f)
                horizontalLineTo(x = 10f)
                verticalLineTo(y = 18.5f)
                quadToRelative(dx1 = 0f, dy1 = 0.63f, dx2 = -0.44f, dy2 = 1.06f)
                reflectiveQuadTo(x1 = 8.5f, y1 = 20f)
                reflectiveQuadTo(x1 = 7.44f, y1 = 19.56f)
                close()
                moveToRelative(dx = 9f, dy = 0f)
                quadTo(x1 = 16f, y1 = 19.13f, x2 = 16f, y2 = 18.5f)
                verticalLineTo(y = 12f)
                horizontalLineTo(x = 14.5f)
                quadToRelative(dx1 = -0.63f, dy1 = 0f, dx2 = -1.06f, dy2 = -0.44f)
                reflectiveQuadTo(x1 = 13f, y1 = 10.5f)
                reflectiveQuadTo(x1 = 13.44f, y1 = 9.44f)
                reflectiveQuadTo(x1 = 14.5f, y1 = 9f)
                horizontalLineToRelative(dx = 6f)
                quadToRelative(dx1 = 0.63f, dy1 = 0f, dx2 = 1.06f, dy2 = 0.44f)
                reflectiveQuadTo(x1 = 22f, y1 = 10.5f)
                reflectiveQuadToRelative(dx1 = -0.44f, dy1 = 1.06f)
                reflectiveQuadTo(x1 = 20.5f, y1 = 12f)
                horizontalLineTo(x = 19f)
                verticalLineToRelative(dy = 6.5f)
                quadToRelative(dx1 = 0f, dy1 = 0.63f, dx2 = -0.44f, dy2 = 1.06f)
                reflectiveQuadTo(x1 = 17.5f, y1 = 20f)
                reflectiveQuadTo(x1 = 16.44f, y1 = 19.56f)
                close()
            }
        }.build()
