package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val MoreVert: ImageVector =
    ImageVector
        .Builder(
            name = "more_vert",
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
                moveTo(x = 12f, y = 20f)
                quadToRelative(dx1 = -0.82f, dy1 = 0f, dx2 = -1.41f, dy2 = -0.59f)
                reflectiveQuadTo(x1 = 10f, y1 = 18f)
                reflectiveQuadToRelative(dx1 = 0.59f, dy1 = -1.41f)
                reflectiveQuadTo(x1 = 12f, y1 = 16f)
                reflectiveQuadToRelative(dx1 = 1.41f, dy1 = 0.59f)
                quadTo(x1 = 14f, y1 = 17.18f, x2 = 14f, y2 = 18f)
                reflectiveQuadToRelative(dx1 = -0.59f, dy1 = 1.41f)
                reflectiveQuadTo(x1 = 12f, y1 = 20f)
                close()
                moveToRelative(dx = 0f, dy = -6f)
                quadToRelative(dx1 = -0.82f, dy1 = 0f, dx2 = -1.41f, dy2 = -0.59f)
                reflectiveQuadTo(x1 = 10f, y1 = 12f)
                reflectiveQuadToRelative(dx1 = 0.59f, dy1 = -1.41f)
                reflectiveQuadTo(x1 = 12f, y1 = 10f)
                reflectiveQuadToRelative(dx1 = 1.41f, dy1 = 0.59f)
                quadTo(x1 = 14f, y1 = 11.18f, x2 = 14f, y2 = 12f)
                reflectiveQuadToRelative(dx1 = -0.59f, dy1 = 1.41f)
                reflectiveQuadTo(x1 = 12f, y1 = 14f)
                close()
                moveTo(x = 12f, y = 8f)
                quadTo(x1 = 11.18f, y1 = 8f, x2 = 10.59f, y2 = 7.41f)
                reflectiveQuadTo(x1 = 10f, y1 = 6f)
                reflectiveQuadTo(x1 = 10.59f, y1 = 4.59f)
                reflectiveQuadTo(x1 = 12f, y1 = 4f)
                reflectiveQuadToRelative(dx1 = 1.41f, dy1 = 0.59f)
                quadTo(x1 = 14f, y1 = 5.18f, x2 = 14f, y2 = 6f)
                reflectiveQuadTo(x1 = 13.41f, y1 = 7.41f)
                reflectiveQuadTo(x1 = 12f, y1 = 8f)
                close()
            }
        }.build()
