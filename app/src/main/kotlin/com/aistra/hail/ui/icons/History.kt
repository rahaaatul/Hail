package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val History: ImageVector =
    ImageVector
        .Builder(
            name = "history",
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
                moveTo(x = 12f, y = 21f)
                quadTo(x1 = 8.85f, y1 = 21f, x2 = 6.43f, y2 = 19.09f)
                quadTo(x1 = 4f, y1 = 17.18f, x2 = 3.28f, y2 = 14.2f)
                quadTo(x1 = 3.18f, y1 = 13.83f, x2 = 3.43f, y2 = 13.51f)
                reflectiveQuadTo(x1 = 4.1f, y1 = 13.15f)
                quadTo(x1 = 4.5f, y1 = 13.1f, x2 = 4.83f, y2 = 13.3f)
                reflectiveQuadToRelative(dx1 = 0.45f, dy1 = 0.6f)
                quadToRelative(dx1 = 0.6f, dy1 = 2.25f, dx2 = 2.47f, dy2 = 3.68f)
                reflectiveQuadTo(x1 = 12f, y1 = 19f)
                quadToRelative(dx1 = 2.93f, dy1 = 0f, dx2 = 4.96f, dy2 = -2.04f)
                quadTo(x1 = 19f, y1 = 14.93f, x2 = 19f, y2 = 12f)
                quadTo(x1 = 19f, y1 = 9.07f, x2 = 16.96f, y2 = 7.04f)
                reflectiveQuadTo(x1 = 12f, y1 = 5f)
                quadTo(x1 = 10.28f, y1 = 5f, x2 = 8.78f, y2 = 5.8f)
                reflectiveQuadTo(x1 = 6.25f, y1 = 8f)
                horizontalLineTo(x = 8f)
                quadTo(x1 = 8.43f, y1 = 8f, x2 = 8.71f, y2 = 8.29f)
                reflectiveQuadTo(x1 = 9f, y1 = 9f)
                quadTo(x1 = 9f, y1 = 9.42f, x2 = 8.71f, y2 = 9.71f)
                reflectiveQuadTo(x1 = 8f, y1 = 10f)
                horizontalLineTo(x = 4f)
                quadTo(x1 = 3.58f, y1 = 10f, x2 = 3.29f, y2 = 9.71f)
                reflectiveQuadTo(x1 = 3f, y1 = 9f)
                verticalLineTo(y = 5f)
                quadTo(x1 = 3f, y1 = 4.57f, x2 = 3.29f, y2 = 4.29f)
                reflectiveQuadTo(x1 = 4f, y1 = 4f)
                reflectiveQuadTo(x1 = 4.71f, y1 = 4.29f)
                reflectiveQuadTo(x1 = 5f, y1 = 5f)
                verticalLineTo(y = 6.35f)
                quadTo(x1 = 6.28f, y1 = 4.75f, x2 = 8.11f, y2 = 3.88f)
                reflectiveQuadTo(x1 = 12f, y1 = 3f)
                quadToRelative(dx1 = 1.88f, dy1 = 0f, dx2 = 3.51f, dy2 = 0.71f)
                reflectiveQuadToRelative(dx1 = 2.85f, dy1 = 1.93f)
                reflectiveQuadToRelative(dx1 = 1.93f, dy1 = 2.85f)
                reflectiveQuadTo(x1 = 21f, y1 = 12f)
                reflectiveQuadToRelative(dx1 = -0.71f, dy1 = 3.51f)
                reflectiveQuadToRelative(dx1 = -1.93f, dy1 = 2.85f)
                reflectiveQuadToRelative(dx1 = -2.85f, dy1 = 1.93f)
                reflectiveQuadTo(x1 = 12f, y1 = 21f)
                close()
                moveToRelative(dx = 1f, dy = -9.4f)
                lineToRelative(dx = 2.5f, dy = 2.5f)
                quadToRelative(dx1 = 0.28f, dy1 = 0.28f, dx2 = 0.28f, dy2 = 0.7f)
                quadToRelative(dx1 = 0f, dy1 = 0.43f, dx2 = -0.28f, dy2 = 0.7f)
                reflectiveQuadToRelative(dx1 = -0.7f, dy1 = 0.28f)
                reflectiveQuadTo(x1 = 14.1f, y1 = 15.5f)
                lineTo(x = 11.3f, y = 12.7f)
                quadTo(x1 = 11.15f, y1 = 12.55f, x2 = 11.08f, y2 = 12.36f)
                reflectiveQuadTo(x1 = 11f, y1 = 11.98f)
                verticalLineTo(y = 8f)
                quadTo(x1 = 11f, y1 = 7.57f, x2 = 11.29f, y2 = 7.29f)
                reflectiveQuadTo(x1 = 12f, y1 = 7f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = 0.29f)
                reflectiveQuadTo(x1 = 13f, y1 = 8f)
                verticalLineToRelative(dy = 3.6f)
                close()
            }
        }.build()
