package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Send: ImageVector =
    ImageVector
        .Builder(
            name = "send",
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
                moveTo(x = 4.4f, y = 19.43f)
                quadTo(x1 = 3.9f, y1 = 19.63f, x2 = 3.45f, y2 = 19.34f)
                reflectiveQuadTo(x1 = 3f, y1 = 18.5f)
                verticalLineTo(y = 14f)
                lineToRelative(dx = 8f, dy = -2f)
                lineTo(x = 3f, y = 10f)
                verticalLineTo(y = 5.5f)
                quadTo(x1 = 3f, y1 = 4.95f, x2 = 3.45f, y2 = 4.66f)
                quadTo(x1 = 3.9f, y1 = 4.38f, x2 = 4.4f, y2 = 4.57f)
                lineToRelative(dx = 15.4f, dy = 6.5f)
                quadToRelative(dx1 = 0.63f, dy1 = 0.28f, dx2 = 0.63f, dy2 = 0.93f)
                reflectiveQuadTo(x1 = 19.8f, y1 = 12.93f)
                lineTo(x = 4.4f, y = 19.43f)
                close()
            }
        }.build()
