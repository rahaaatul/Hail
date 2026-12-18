package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val FilterBAndW: ImageVector =
    ImageVector
        .Builder(
            name = "filter_b_and_w",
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
                moveTo(x = 19f, y = 21f)
                horizontalLineTo(x = 5f)
                quadTo(x1 = 4.18f, y1 = 21f, x2 = 3.59f, y2 = 20.41f)
                reflectiveQuadTo(x1 = 3f, y1 = 19f)
                verticalLineTo(y = 5f)
                quadTo(x1 = 3f, y1 = 4.17f, x2 = 3.59f, y2 = 3.59f)
                reflectiveQuadTo(x1 = 5f, y1 = 3f)
                horizontalLineTo(x = 19f)
                quadToRelative(dx1 = 0.83f, dy1 = 0f, dx2 = 1.41f, dy2 = 0.59f)
                reflectiveQuadTo(x1 = 21f, y1 = 5f)
                verticalLineTo(y = 19f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 19f, y1 = 21f)
                close()
                moveTo(x = 5f, y = 19f)
                horizontalLineToRelative(dx = 7f)
                verticalLineTo(y = 11f)
                lineToRelative(dx = 7f, dy = 8f)
                verticalLineTo(y = 5f)
                horizontalLineTo(x = 12f)
                verticalLineToRelative(dy = 6f)
                lineTo(x = 5f, y = 19f)
                close()
            }
        }.build()
