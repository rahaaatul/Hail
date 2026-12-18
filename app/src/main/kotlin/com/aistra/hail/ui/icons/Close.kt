package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Close: ImageVector =
    ImageVector
        .Builder(
            name = "close",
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
                moveTo(x = 12f, y = 13.4f)
                lineTo(x = 7.1f, y = 18.3f)
                quadTo(x1 = 6.83f, y1 = 18.58f, x2 = 6.4f, y2 = 18.58f)
                reflectiveQuadTo(x1 = 5.7f, y1 = 18.3f)
                quadTo(x1 = 5.43f, y1 = 18.02f, x2 = 5.43f, y2 = 17.6f)
                reflectiveQuadTo(x1 = 5.7f, y1 = 16.9f)
                lineTo(x = 10.6f, y = 12f)
                lineTo(x = 5.7f, y = 7.1f)
                quadTo(x1 = 5.43f, y1 = 6.82f, x2 = 5.43f, y2 = 6.4f)
                reflectiveQuadTo(x1 = 5.7f, y1 = 5.7f)
                reflectiveQuadTo(x1 = 6.4f, y1 = 5.43f)
                reflectiveQuadTo(x1 = 7.1f, y1 = 5.7f)
                lineTo(x = 12f, y = 10.6f)
                lineTo(x = 16.9f, y = 5.7f)
                quadTo(x1 = 17.18f, y1 = 5.43f, x2 = 17.6f, y2 = 5.43f)
                reflectiveQuadTo(x1 = 18.3f, y1 = 5.7f)
                reflectiveQuadToRelative(dx1 = 0.27f, dy1 = 0.7f)
                reflectiveQuadTo(x1 = 18.3f, y1 = 7.1f)
                lineTo(x = 13.4f, y = 12f)
                lineToRelative(dx = 4.9f, dy = 4.9f)
                quadToRelative(dx1 = 0.27f, dy1 = 0.28f, dx2 = 0.27f, dy2 = 0.7f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.27f, dy2 = 0.7f)
                reflectiveQuadToRelative(dx1 = -0.7f, dy1 = 0.27f)
                reflectiveQuadTo(x1 = 16.9f, y1 = 18.3f)
                lineTo(x = 12f, y = 13.4f)
                close()
            }
        }.build()
