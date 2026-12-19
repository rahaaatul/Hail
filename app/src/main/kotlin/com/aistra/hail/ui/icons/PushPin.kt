package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val PushPin: ImageVector =
    ImageVector
        .Builder(
            name = "push_pin",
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
                moveTo(x = 16f, y = 5f)
                verticalLineToRelative(dy = 7f)
                lineToRelative(dx = 1.7f, dy = 1.7f)
                quadToRelative(dx1 = 0.15f, dy1 = 0.15f, dx2 = 0.23f, dy2 = 0.34f)
                reflectiveQuadTo(x1 = 18f, y1 = 14.43f)
                verticalLineTo(y = 15f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 17f, y1 = 16f)
                horizontalLineTo(x = 13f)
                verticalLineToRelative(dy = 5.85f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 12f, y1 = 22.85f)
                reflectiveQuadTo(x1 = 11.29f, y1 = 22.56f)
                reflectiveQuadTo(x1 = 11f, y1 = 21.85f)
                verticalLineTo(y = 16f)
                horizontalLineTo(x = 7f)
                quadTo(x1 = 6.58f, y1 = 16f, x2 = 6.29f, y2 = 15.71f)
                reflectiveQuadTo(x1 = 6f, y1 = 15f)
                verticalLineTo(y = 14.43f)
                quadToRelative(dx1 = 0f, dy1 = -0.2f, dx2 = 0.08f, dy2 = -0.39f)
                reflectiveQuadTo(x1 = 6.3f, y1 = 13.7f)
                lineTo(x = 8f, y = 12f)
                verticalLineTo(y = 5f)
                quadTo(x1 = 7.58f, y1 = 5f, x2 = 7.29f, y2 = 4.71f)
                reflectiveQuadTo(x1 = 7f, y1 = 4f)
                quadTo(x1 = 7f, y1 = 3.57f, x2 = 7.29f, y2 = 3.29f)
                reflectiveQuadTo(x1 = 8f, y1 = 3f)
                horizontalLineToRelative(dx = 8f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 17f, y1 = 4f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 16f, y1 = 5f)
                close()
            }
        }.build()
