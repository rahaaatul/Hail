package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Group: ImageVector =
    ImageVector
        .Builder(
            name = "group",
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
                moveTo(x = 1f, y = 17.2f)
                quadTo(x1 = 1f, y1 = 16.35f, x2 = 1.44f, y2 = 15.64f)
                quadTo(x1 = 1.88f, y1 = 14.93f, x2 = 2.6f, y2 = 14.55f)
                quadTo(x1 = 4.15f, y1 = 13.77f, x2 = 5.75f, y2 = 13.39f)
                reflectiveQuadTo(x1 = 9f, y1 = 13f)
                reflectiveQuadToRelative(dx1 = 3.25f, dy1 = 0.39f)
                reflectiveQuadToRelative(dx1 = 3.15f, dy1 = 1.16f)
                quadToRelative(dx1 = 0.72f, dy1 = 0.38f, dx2 = 1.16f, dy2 = 1.09f)
                reflectiveQuadTo(x1 = 17f, y1 = 17.2f)
                verticalLineTo(y = 18f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 15f, y1 = 20f)
                horizontalLineTo(x = 3f)
                quadTo(x1 = 2.18f, y1 = 20f, x2 = 1.59f, y2 = 19.41f)
                reflectiveQuadTo(x1 = 1f, y1 = 18f)
                verticalLineTo(y = 17.2f)
                close()
                moveTo(x = 18.45f, y = 20f)
                quadToRelative(dx1 = 0.28f, dy1 = -0.45f, dx2 = 0.41f, dy2 = -0.96f)
                quadTo(x1 = 19f, y1 = 18.52f, x2 = 19f, y2 = 18f)
                verticalLineTo(y = 17f)
                quadToRelative(dx1 = 0f, dy1 = -1.1f, dx2 = -0.61f, dy2 = -2.11f)
                quadTo(x1 = 17.78f, y1 = 13.88f, x2 = 16.65f, y2 = 13.15f)
                quadToRelative(dx1 = 1.27f, dy1 = 0.15f, dx2 = 2.4f, dy2 = 0.51f)
                quadToRelative(dx1 = 1.13f, dy1 = 0.36f, dx2 = 2.1f, dy2 = 0.89f)
                quadToRelative(dx1 = 0.9f, dy1 = 0.5f, dx2 = 1.38f, dy2 = 1.11f)
                reflectiveQuadTo(x1 = 23f, y1 = 17f)
                verticalLineToRelative(dy = 1f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 21f, y1 = 20f)
                horizontalLineTo(x = 18.45f)
                close()
                moveTo(x = 6.18f, y = 10.83f)
                quadTo(x1 = 5f, y1 = 9.65f, x2 = 5f, y2 = 8f)
                reflectiveQuadTo(x1 = 6.18f, y1 = 5.18f)
                reflectiveQuadTo(x1 = 9f, y1 = 4f)
                reflectiveQuadToRelative(dx1 = 2.83f, dy1 = 1.18f)
                reflectiveQuadTo(x1 = 13f, y1 = 8f)
                reflectiveQuadToRelative(dx1 = -1.17f, dy1 = 2.82f)
                reflectiveQuadTo(x1 = 9f, y1 = 12f)
                reflectiveQuadTo(x1 = 6.18f, y1 = 10.83f)
                close()
                moveToRelative(dx = 11.65f, dy = 0f)
                quadTo(x1 = 16.65f, y1 = 12f, x2 = 15f, y2 = 12f)
                quadToRelative(dx1 = -0.27f, dy1 = 0f, dx2 = -0.7f, dy2 = -0.06f)
                reflectiveQuadTo(x1 = 13.6f, y1 = 11.8f)
                quadTo(x1 = 14.28f, y1 = 11f, x2 = 14.64f, y2 = 10.02f)
                reflectiveQuadTo(x1 = 15f, y1 = 8f)
                reflectiveQuadTo(x1 = 14.64f, y1 = 5.97f)
                reflectiveQuadTo(x1 = 13.6f, y1 = 4.2f)
                quadTo(x1 = 13.95f, y1 = 4.07f, x2 = 14.3f, y2 = 4.04f)
                reflectiveQuadTo(x1 = 15f, y1 = 4f)
                quadToRelative(dx1 = 1.65f, dy1 = 0f, dx2 = 2.82f, dy2 = 1.18f)
                reflectiveQuadTo(x1 = 19f, y1 = 8f)
                reflectiveQuadToRelative(dx1 = -1.18f, dy1 = 2.82f)
                close()
            }
        }.build()
