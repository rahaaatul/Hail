package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Check: ImageVector =
    ImageVector
        .Builder(
            name = "check",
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
                moveTo(x = 9.55f, y = 15.15f)
                lineTo(x = 18.03f, y = 6.68f)
                quadToRelative(dx1 = 0.3f, dy1 = -0.3f, dx2 = 0.7f, dy2 = -0.3f)
                reflectiveQuadToRelative(dx1 = 0.7f, dy1 = 0.3f)
                quadToRelative(dx1 = 0.3f, dy1 = 0.3f, dx2 = 0.3f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 19.43f, y1 = 8.1f)
                lineToRelative(dx = -9.18f, dy = 9.2f)
                quadToRelative(dx1 = -0.3f, dy1 = 0.3f, dx2 = -0.7f, dy2 = 0.3f)
                reflectiveQuadTo(x1 = 8.85f, y1 = 17.3f)
                lineTo(x = 4.55f, y = 13f)
                quadTo(x1 = 4.25f, y1 = 12.7f, x2 = 4.26f, y2 = 12.29f)
                reflectiveQuadTo(x1 = 4.58f, y1 = 11.58f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = -0.3f)
                reflectiveQuadTo(x1 = 6f, y1 = 11.58f)
                lineToRelative(dx = 3.55f, dy = 3.58f)
                close()
            }
        }.build()
