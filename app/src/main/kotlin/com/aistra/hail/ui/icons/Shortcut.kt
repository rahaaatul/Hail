package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Shortcut: ImageVector =
    ImageVector
        .Builder(
            name = "shortcut",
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
                moveTo(x = 19.18f, y = 11f)
                lineTo(x = 15.3f, y = 7.13f)
                quadTo(x1 = 15f, y1 = 6.82f, x2 = 15f, y2 = 6.41f)
                reflectiveQuadTo(x1 = 15.3f, y1 = 5.7f)
                quadTo(x1 = 15.6f, y1 = 5.43f, x2 = 16.01f, y2 = 5.43f)
                quadToRelative(dx1 = 0.41f, dy1 = 0f, dx2 = 0.69f, dy2 = 0.27f)
                lineToRelative(dx = 4.6f, dy = 4.6f)
                quadToRelative(dx1 = 0.15f, dy1 = 0.15f, dx2 = 0.21f, dy2 = 0.33f)
                reflectiveQuadTo(x1 = 21.58f, y1 = 11f)
                reflectiveQuadToRelative(dx1 = -0.06f, dy1 = 0.38f)
                reflectiveQuadTo(x1 = 21.3f, y1 = 11.7f)
                lineToRelative(dx = -4.6f, dy = 4.6f)
                quadTo(x1 = 16.4f, y1 = 16.6f, x2 = 16f, y2 = 16.59f)
                quadTo(x1 = 15.6f, y1 = 16.58f, x2 = 15.3f, y2 = 16.3f)
                quadTo(x1 = 15f, y1 = 16f, x2 = 14.99f, y2 = 15.6f)
                reflectiveQuadToRelative(dx1 = 0.29f, dy1 = -0.7f)
                lineTo(x = 19.18f, y = 11f)
                close()
                moveToRelative(dx = -6f, dy = 1f)
                horizontalLineTo(x = 7f)
                quadTo(x1 = 5.75f, y1 = 12f, x2 = 4.88f, y2 = 12.88f)
                reflectiveQuadTo(x1 = 4f, y1 = 15f)
                verticalLineToRelative(dy = 3f)
                quadToRelative(dx1 = 0f, dy1 = 0.43f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 3f, y1 = 19f)
                reflectiveQuadTo(x1 = 2.29f, y1 = 18.71f)
                quadTo(x1 = 2f, y1 = 18.43f, x2 = 2f, y2 = 18f)
                verticalLineTo(y = 15f)
                quadTo(x1 = 2f, y1 = 12.93f, x2 = 3.46f, y2 = 11.46f)
                reflectiveQuadTo(x1 = 7f, y1 = 10f)
                horizontalLineToRelative(dx = 6.18f)
                lineTo(x = 10.3f, y = 7.13f)
                quadTo(x1 = 10f, y1 = 6.82f, x2 = 10f, y2 = 6.41f)
                reflectiveQuadTo(x1 = 10.3f, y1 = 5.7f)
                quadTo(x1 = 10.6f, y1 = 5.43f, x2 = 11.01f, y2 = 5.43f)
                reflectiveQuadTo(x1 = 11.7f, y1 = 5.7f)
                lineToRelative(dx = 4.6f, dy = 4.6f)
                quadToRelative(dx1 = 0.15f, dy1 = 0.15f, dx2 = 0.21f, dy2 = 0.33f)
                reflectiveQuadTo(x1 = 16.58f, y1 = 11f)
                reflectiveQuadToRelative(dx1 = -0.06f, dy1 = 0.38f)
                reflectiveQuadTo(x1 = 16.3f, y1 = 11.7f)
                lineToRelative(dx = -4.6f, dy = 4.6f)
                quadTo(x1 = 11.4f, y1 = 16.6f, x2 = 11f, y2 = 16.59f)
                quadTo(x1 = 10.6f, y1 = 16.58f, x2 = 10.3f, y2 = 16.3f)
                quadTo(x1 = 10f, y1 = 16f, x2 = 9.99f, y2 = 15.6f)
                reflectiveQuadToRelative(dx1 = 0.29f, dy1 = -0.7f)
                lineTo(x = 13.18f, y = 12f)
                close()
            }
        }.build()
