package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Search: ImageVector =
    ImageVector
        .Builder(
            name = "search",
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
                moveTo(x = 9.5f, y = 16f)
                quadTo(x1 = 6.78f, y1 = 16f, x2 = 4.89f, y2 = 14.11f)
                quadTo(x1 = 3f, y1 = 12.23f, x2 = 3f, y2 = 9.5f)
                quadTo(x1 = 3f, y1 = 6.77f, x2 = 4.89f, y2 = 4.89f)
                reflectiveQuadTo(x1 = 9.5f, y1 = 3f)
                reflectiveQuadToRelative(dx1 = 4.61f, dy1 = 1.89f)
                reflectiveQuadTo(x1 = 16f, y1 = 9.5f)
                quadToRelative(dx1 = 0f, dy1 = 1.1f, dx2 = -0.35f, dy2 = 2.07f)
                reflectiveQuadTo(x1 = 14.7f, y1 = 13.3f)
                lineToRelative(dx = 5.6f, dy = 5.6f)
                quadToRelative(dx1 = 0.28f, dy1 = 0.28f, dx2 = 0.28f, dy2 = 0.7f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.28f, dy2 = 0.7f)
                quadToRelative(dx1 = -0.27f, dy1 = 0.27f, dx2 = -0.7f, dy2 = 0.27f)
                reflectiveQuadTo(x1 = 18.9f, y1 = 20.3f)
                lineTo(x = 13.3f, y = 14.7f)
                quadToRelative(dx1 = -0.75f, dy1 = 0.6f, dx2 = -1.72f, dy2 = 0.95f)
                reflectiveQuadTo(x1 = 9.5f, y1 = 16f)
                close()
                moveToRelative(dx = 0f, dy = -2f)
                quadToRelative(dx1 = 1.88f, dy1 = 0f, dx2 = 3.19f, dy2 = -1.31f)
                reflectiveQuadTo(x1 = 14f, y1 = 9.5f)
                reflectiveQuadTo(x1 = 12.69f, y1 = 6.31f)
                reflectiveQuadTo(x1 = 9.5f, y1 = 5f)
                reflectiveQuadTo(x1 = 6.31f, y1 = 6.31f)
                reflectiveQuadTo(x1 = 5f, y1 = 9.5f)
                reflectiveQuadToRelative(dx1 = 1.31f, dy1 = 3.19f)
                reflectiveQuadTo(x1 = 9.5f, y1 = 14f)
                close()
            }
        }.build()
