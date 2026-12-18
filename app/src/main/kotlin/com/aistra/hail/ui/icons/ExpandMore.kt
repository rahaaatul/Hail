package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val ExpandMore: ImageVector =
    ImageVector
        .Builder(
            name = "expand_more",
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
                moveTo(x = 11.63f, y = 14.89f)
                quadTo(x1 = 11.45f, y1 = 14.83f, x2 = 11.3f, y2 = 14.68f)
                lineTo(x = 6.7f, y = 10.07f)
                quadTo(x1 = 6.43f, y1 = 9.8f, x2 = 6.43f, y2 = 9.38f)
                reflectiveQuadTo(x1 = 6.7f, y1 = 8.67f)
                reflectiveQuadTo(x1 = 7.4f, y1 = 8.4f)
                reflectiveQuadTo(x1 = 8.1f, y1 = 8.67f)
                lineToRelative(dx = 3.9f, dy = 3.9f)
                lineToRelative(dx = 3.9f, dy = -3.9f)
                quadTo(x1 = 16.18f, y1 = 8.4f, x2 = 16.6f, y2 = 8.4f)
                reflectiveQuadToRelative(dx1 = 0.7f, dy1 = 0.28f)
                reflectiveQuadToRelative(dx1 = 0.27f, dy1 = 0.7f)
                reflectiveQuadToRelative(dx1 = -0.27f, dy1 = 0.7f)
                lineToRelative(dx = -4.6f, dy = 4.6f)
                quadToRelative(dx1 = -0.15f, dy1 = 0.15f, dx2 = -0.33f, dy2 = 0.21f)
                reflectiveQuadTo(x1 = 12f, y1 = 14.95f)
                reflectiveQuadTo(x1 = 11.63f, y1 = 14.89f)
                close()
            }
        }.build()
