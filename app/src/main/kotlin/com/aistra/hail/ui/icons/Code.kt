package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Code: ImageVector =
    ImageVector
        .Builder(
            name = "code",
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
                moveTo(x = 4.83f, y = 12.02f)
                lineTo(x = 8.7f, y = 15.9f)
                quadToRelative(dx1 = 0.27f, dy1 = 0.28f, dx2 = 0.27f, dy2 = 0.7f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.27f, dy2 = 0.7f)
                reflectiveQuadTo(x1 = 8f, y1 = 17.58f)
                quadToRelative(dx1 = -0.42f, dy1 = 0f, dx2 = -0.7f, dy2 = -0.27f)
                lineTo(x = 2.7f, y = 12.7f)
                quadTo(x1 = 2.55f, y1 = 12.55f, x2 = 2.49f, y2 = 12.38f)
                reflectiveQuadTo(x1 = 2.43f, y1 = 12f)
                reflectiveQuadTo(x1 = 2.49f, y1 = 11.63f)
                reflectiveQuadTo(x1 = 2.7f, y1 = 11.3f)
                lineTo(x = 7.3f, y = 6.7f)
                quadTo(x1 = 7.6f, y1 = 6.4f, x2 = 8.01f, y2 = 6.4f)
                reflectiveQuadTo(x1 = 8.73f, y1 = 6.7f)
                quadTo(x1 = 9.03f, y1 = 7f, x2 = 9.03f, y2 = 7.41f)
                reflectiveQuadTo(x1 = 8.73f, y1 = 8.13f)
                lineToRelative(dx = -3.9f, dy = 3.9f)
                close()
                moveTo(x = 19.18f, y = 11.98f)
                lineTo(x = 15.3f, y = 8.1f)
                quadTo(x1 = 15.03f, y1 = 7.82f, x2 = 15.03f, y2 = 7.4f)
                reflectiveQuadTo(x1 = 15.3f, y1 = 6.7f)
                reflectiveQuadTo(x1 = 16f, y1 = 6.43f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.7f, dy2 = 0.27f)
                lineToRelative(dx = 4.6f, dy = 4.6f)
                quadToRelative(dx1 = 0.15f, dy1 = 0.15f, dx2 = 0.21f, dy2 = 0.33f)
                reflectiveQuadTo(x1 = 21.58f, y1 = 12f)
                reflectiveQuadToRelative(dx1 = -0.06f, dy1 = 0.38f)
                reflectiveQuadTo(x1 = 21.3f, y1 = 12.7f)
                lineToRelative(dx = -4.6f, dy = 4.6f)
                quadTo(x1 = 16.4f, y1 = 17.6f, x2 = 16f, y2 = 17.59f)
                quadTo(x1 = 15.6f, y1 = 17.58f, x2 = 15.3f, y2 = 17.27f)
                quadTo(x1 = 15f, y1 = 16.98f, x2 = 15f, y2 = 16.56f)
                reflectiveQuadToRelative(dx1 = 0.3f, dy1 = -0.71f)
                lineToRelative(dx = 3.88f, dy = -3.88f)
                close()
            }
        }.build()
