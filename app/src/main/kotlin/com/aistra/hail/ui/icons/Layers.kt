package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Layers: ImageVector =
    ImageVector
        .Builder(
            name = "layers",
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
                moveTo(x = 4.03f, y = 14.85f)
                quadTo(x1 = 3.63f, y1 = 14.55f, x2 = 3.64f, y2 = 14.06f)
                reflectiveQuadTo(x1 = 4.05f, y1 = 13.27f)
                quadToRelative(dx1 = 0.28f, dy1 = -0.2f, dx2 = 0.6f, dy2 = -0.2f)
                reflectiveQuadToRelative(dx1 = 0.6f, dy1 = 0.2f)
                lineTo(x = 12f, y = 18.5f)
                lineToRelative(dx = 6.75f, dy = -5.23f)
                quadToRelative(dx1 = 0.28f, dy1 = -0.2f, dx2 = 0.6f, dy2 = -0.2f)
                reflectiveQuadToRelative(dx1 = 0.6f, dy1 = 0.2f)
                quadToRelative(dx1 = 0.4f, dy1 = 0.3f, dx2 = 0.41f, dy2 = 0.79f)
                reflectiveQuadToRelative(dx1 = -0.39f, dy1 = 0.79f)
                lineTo(x = 13.23f, y = 20.1f)
                quadTo(x1 = 12.68f, y1 = 20.53f, x2 = 12f, y2 = 20.53f)
                reflectiveQuadTo(x1 = 10.78f, y1 = 20.1f)
                lineTo(x = 4.03f, y = 14.85f)
                close()
                moveToRelative(dx = 6.75f, dy = 0.2f)
                lineTo(x = 5.03f, y = 10.58f)
                quadTo(x1 = 4.25f, y1 = 9.98f, x2 = 4.25f, y2 = 9f)
                quadToRelative(dx1 = 0f, dy1 = -0.98f, dx2 = 0.78f, dy2 = -1.57f)
                lineTo(x = 10.78f, y = 2.95f)
                quadTo(x1 = 11.33f, y1 = 2.52f, x2 = 12f, y2 = 2.52f)
                reflectiveQuadToRelative(dx1 = 1.23f, dy1 = 0.43f)
                lineToRelative(dx = 5.75f, dy = 4.48f)
                quadTo(x1 = 19.75f, y1 = 8.02f, x2 = 19.75f, y2 = 9f)
                reflectiveQuadToRelative(dx1 = -0.77f, dy1 = 1.57f)
                lineToRelative(dx = -5.75f, dy = 4.47f)
                quadTo(x1 = 12.68f, y1 = 15.48f, x2 = 12f, y2 = 15.48f)
                reflectiveQuadTo(x1 = 10.78f, y1 = 15.05f)
                close()
            }
        }.build()
