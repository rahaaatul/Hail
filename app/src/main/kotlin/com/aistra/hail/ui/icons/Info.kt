package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Info: ImageVector =
    ImageVector
        .Builder(
            name = "info",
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
                moveTo(x = 12.71f, y = 16.71f)
                quadTo(x1 = 13f, y1 = 16.43f, x2 = 13f, y2 = 16f)
                verticalLineTo(y = 12f)
                quadToRelative(dx1 = 0f, dy1 = -0.43f, dx2 = -0.29f, dy2 = -0.71f)
                reflectiveQuadTo(x1 = 12f, y1 = 11f)
                reflectiveQuadToRelative(dx1 = -0.71f, dy1 = 0.29f)
                reflectiveQuadTo(x1 = 11f, y1 = 12f)
                verticalLineToRelative(dy = 4f)
                quadToRelative(dx1 = 0f, dy1 = 0.43f, dx2 = 0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 12f, y1 = 17f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = -0.29f)
                close()
                moveToRelative(dx = 0f, dy = -8f)
                quadTo(x1 = 13f, y1 = 8.42f, x2 = 13f, y2 = 8f)
                quadTo(x1 = 13f, y1 = 7.57f, x2 = 12.71f, y2 = 7.29f)
                reflectiveQuadTo(x1 = 12f, y1 = 7f)
                reflectiveQuadTo(x1 = 11.29f, y1 = 7.29f)
                reflectiveQuadTo(x1 = 11f, y1 = 8f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = 0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 12f, y1 = 9f)
                reflectiveQuadTo(x1 = 12.71f, y1 = 8.71f)
                close()
                moveTo(x = 12f, y = 22f)
                quadTo(x1 = 9.93f, y1 = 22f, x2 = 8.1f, y2 = 21.21f)
                quadTo(x1 = 6.28f, y1 = 20.43f, x2 = 4.93f, y2 = 19.08f)
                quadTo(x1 = 3.58f, y1 = 17.73f, x2 = 2.79f, y2 = 15.9f)
                reflectiveQuadTo(x1 = 2f, y1 = 12f)
                quadTo(x1 = 2f, y1 = 9.92f, x2 = 2.79f, y2 = 8.1f)
                quadTo(x1 = 3.58f, y1 = 6.27f, x2 = 4.93f, y2 = 4.93f)
                quadTo(x1 = 6.28f, y1 = 3.57f, x2 = 8.1f, y2 = 2.79f)
                quadTo(x1 = 9.93f, y1 = 2f, x2 = 12f, y2 = 2f)
                reflectiveQuadToRelative(dx1 = 3.9f, dy1 = 0.79f)
                reflectiveQuadToRelative(dx1 = 3.17f, dy1 = 2.14f)
                quadToRelative(dx1 = 1.35f, dy1 = 1.35f, dx2 = 2.14f, dy2 = 3.17f)
                quadTo(x1 = 22f, y1 = 9.92f, x2 = 22f, y2 = 12f)
                reflectiveQuadToRelative(dx1 = -0.79f, dy1 = 3.9f)
                reflectiveQuadToRelative(dx1 = -2.14f, dy1 = 3.17f)
                quadToRelative(dx1 = -1.35f, dy1 = 1.35f, dx2 = -3.17f, dy2 = 2.14f)
                reflectiveQuadTo(x1 = 12f, y1 = 22f)
                close()
            }
        }.build()
