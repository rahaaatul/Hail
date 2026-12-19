package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val BookmarkRemove: ImageVector =
    ImageVector
        .Builder(
            name = "bookmark_remove",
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
                moveTo(x = 16f, y = 7f)
                quadTo(x1 = 15.58f, y1 = 7f, x2 = 15.29f, y2 = 6.71f)
                quadTo(x1 = 15f, y1 = 6.43f, x2 = 15f, y2 = 6f)
                reflectiveQuadTo(x1 = 15.29f, y1 = 5.29f)
                reflectiveQuadTo(x1 = 16f, y1 = 5f)
                horizontalLineToRelative(dx = 4f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 21f, y1 = 6f)
                reflectiveQuadTo(x1 = 20.71f, y1 = 6.71f)
                reflectiveQuadTo(x1 = 20f, y1 = 7f)
                horizontalLineTo(x = 16f)
                close()
                moveTo(x = 12f, y = 18f)
                lineTo(x = 7.8f, y = 19.8f)
                quadToRelative(dx1 = -1f, dy1 = 0.43f, dx2 = -1.9f, dy2 = -0.16f)
                reflectiveQuadTo(x1 = 5f, y1 = 17.98f)
                verticalLineTo(y = 5f)
                quadTo(x1 = 5f, y1 = 4.17f, x2 = 5.59f, y2 = 3.59f)
                reflectiveQuadTo(x1 = 7f, y1 = 3f)
                horizontalLineToRelative(dx = 5.63f)
                quadToRelative(dx1 = 0.45f, dy1 = 0f, dx2 = 0.68f, dy2 = 0.4f)
                reflectiveQuadToRelative(dx1 = 0.03f, dy1 = 0.82f)
                quadTo(x1 = 13.15f, y1 = 4.65f, x2 = 13.08f, y2 = 5.07f)
                reflectiveQuadTo(x1 = 13f, y1 = 6f)
                quadToRelative(dx1 = 0f, dy1 = 1.8f, dx2 = 1.14f, dy2 = 3.17f)
                reflectiveQuadTo(x1 = 17f, y1 = 10.9f)
                quadToRelative(dx1 = 0.3f, dy1 = 0.05f, dx2 = 0.54f, dy2 = 0.06f)
                quadToRelative(dx1 = 0.24f, dy1 = 0.01f, dx2 = 0.46f, dy2 = 0.01f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.26f)
                reflectiveQuadTo(x1 = 19f, y1 = 11.9f)
                verticalLineToRelative(dy = 6.08f)
                quadToRelative(dx1 = 0f, dy1 = 1.07f, dx2 = -0.9f, dy2 = 1.66f)
                quadToRelative(dx1 = -0.9f, dy1 = 0.59f, dx2 = -1.9f, dy2 = 0.16f)
                lineTo(x = 12f, y = 18f)
                close()
            }
        }.build()
