package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val ExpandLess: ImageVector =
    ImageVector
        .Builder(
            name = "expand_less",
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
                moveTo(x = 12f, y = 10.77f)
                lineToRelative(dx = -3.9f, dy = 3.9f)
                quadTo(x1 = 7.83f, y1 = 14.95f, x2 = 7.4f, y2 = 14.95f)
                reflectiveQuadTo(x1 = 6.7f, y1 = 14.68f)
                reflectiveQuadTo(x1 = 6.43f, y1 = 13.98f)
                reflectiveQuadTo(x1 = 6.7f, y1 = 13.27f)
                lineToRelative(dx = 4.6f, dy = -4.6f)
                quadTo(x1 = 11.45f, y1 = 8.52f, x2 = 11.63f, y2 = 8.46f)
                reflectiveQuadTo(x1 = 12f, y1 = 8.4f)
                reflectiveQuadToRelative(dx1 = 0.38f, dy1 = 0.06f)
                reflectiveQuadTo(x1 = 12.7f, y1 = 8.67f)
                lineToRelative(dx = 4.6f, dy = 4.6f)
                quadToRelative(dx1 = 0.27f, dy1 = 0.28f, dx2 = 0.27f, dy2 = 0.7f)
                reflectiveQuadToRelative(dx1 = -0.27f, dy1 = 0.7f)
                reflectiveQuadToRelative(dx1 = -0.7f, dy1 = 0.28f)
                reflectiveQuadTo(x1 = 15.9f, y1 = 14.68f)
                lineTo(x = 12f, y = 10.77f)
                close()
            }
        }.build()
