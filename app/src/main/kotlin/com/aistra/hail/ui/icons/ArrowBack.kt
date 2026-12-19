package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val ArrowBack: ImageVector =
    ImageVector
        .Builder(
            name = "arrow_back",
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
                moveTo(x = 7.83f, y = 13f)
                lineToRelative(dx = 4.9f, dy = 4.9f)
                quadToRelative(dx1 = 0.3f, dy1 = 0.3f, dx2 = 0.29f, dy2 = 0.7f)
                reflectiveQuadTo(x1 = 12.7f, y1 = 19.3f)
                quadTo(x1 = 12.4f, y1 = 19.58f, x2 = 12f, y2 = 19.59f)
                reflectiveQuadTo(x1 = 11.3f, y1 = 19.3f)
                lineTo(x = 4.7f, y = 12.7f)
                quadTo(x1 = 4.55f, y1 = 12.55f, x2 = 4.49f, y2 = 12.38f)
                reflectiveQuadTo(x1 = 4.43f, y1 = 12f)
                reflectiveQuadTo(x1 = 4.49f, y1 = 11.63f)
                reflectiveQuadTo(x1 = 4.7f, y1 = 11.3f)
                lineTo(x = 11.3f, y = 4.7f)
                quadTo(x1 = 11.58f, y1 = 4.42f, x2 = 11.99f, y2 = 4.42f)
                reflectiveQuadTo(x1 = 12.7f, y1 = 4.7f)
                quadTo(x1 = 13f, y1 = 5f, x2 = 13f, y2 = 5.41f)
                reflectiveQuadTo(x1 = 12.7f, y1 = 6.13f)
                lineTo(x = 7.83f, y = 11f)
                horizontalLineTo(x = 19f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 20f, y1 = 12f)
                reflectiveQuadToRelative(dx1 = -0.29f, dy1 = 0.71f)
                reflectiveQuadTo(x1 = 19f, y1 = 13f)
                horizontalLineTo(x = 7.83f)
                close()
            }
        }.build()
