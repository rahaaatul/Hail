package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Coffee: ImageVector =
    ImageVector
        .Builder(
            name = "coffee",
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
                moveTo(x = 11f, y = 18f)
                quadTo(x1 = 8.08f, y1 = 18f, x2 = 6.04f, y2 = 15.96f)
                reflectiveQuadTo(x1 = 4f, y1 = 11f)
                verticalLineTo(y = 5f)
                quadTo(x1 = 4f, y1 = 4.17f, x2 = 4.59f, y2 = 3.59f)
                reflectiveQuadTo(x1 = 6f, y1 = 3f)
                horizontalLineTo(x = 18.5f)
                quadToRelative(dx1 = 1.45f, dy1 = 0f, dx2 = 2.48f, dy2 = 1.02f)
                reflectiveQuadTo(x1 = 22f, y1 = 6.5f)
                reflectiveQuadTo(x1 = 20.98f, y1 = 8.98f)
                reflectiveQuadTo(x1 = 18.5f, y1 = 10f)
                horizontalLineTo(x = 18f)
                verticalLineToRelative(dy = 1f)
                quadToRelative(dx1 = 0f, dy1 = 2.92f, dx2 = -2.04f, dy2 = 4.96f)
                reflectiveQuadTo(x1 = 11f, y1 = 18f)
                close()
                moveTo(x = 6f, y = 8f)
                horizontalLineTo(x = 16f)
                verticalLineTo(y = 5f)
                horizontalLineTo(x = 6f)
                verticalLineTo(y = 8f)
                close()
                moveTo(x = 18f, y = 8f)
                horizontalLineToRelative(dx = 0.5f)
                quadToRelative(dx1 = 0.63f, dy1 = 0f, dx2 = 1.06f, dy2 = -0.44f)
                reflectiveQuadTo(x1 = 20f, y1 = 6.5f)
                reflectiveQuadTo(x1 = 19.56f, y1 = 5.44f)
                reflectiveQuadTo(x1 = 18.5f, y1 = 5f)
                horizontalLineTo(x = 18f)
                verticalLineTo(y = 8f)
                close()
                moveTo(x = 5f, y = 21f)
                quadTo(x1 = 4.58f, y1 = 21f, x2 = 4.29f, y2 = 20.71f)
                quadTo(x1 = 4f, y1 = 20.43f, x2 = 4f, y2 = 20f)
                reflectiveQuadTo(x1 = 4.29f, y1 = 19.29f)
                reflectiveQuadTo(x1 = 5f, y1 = 19f)
                horizontalLineTo(x = 19f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 20f, y1 = 20f)
                reflectiveQuadToRelative(dx1 = -0.29f, dy1 = 0.71f)
                reflectiveQuadTo(x1 = 19f, y1 = 21f)
                horizontalLineTo(x = 5f)
                close()
            }
        }.build()
