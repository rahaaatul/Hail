package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Android: ImageVector =
    ImageVector
        .Builder(
            name = "android",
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
                moveTo(x = 1f, y = 18f)
                quadTo(x1 = 1.25f, y1 = 15.38f, x2 = 2.6f, y2 = 13.23f)
                reflectiveQuadTo(x1 = 6.08f, y1 = 9.73f)
                lineTo(x = 4.15f, y = 6.5f)
                quadTo(x1 = 3.93f, y1 = 6.15f, x2 = 4.04f, y2 = 5.75f)
                reflectiveQuadTo(x1 = 4.5f, y1 = 5.15f)
                quadTo(x1 = 4.85f, y1 = 4.93f, x2 = 5.25f, y2 = 5.02f)
                quadToRelative(dx1 = 0.4f, dy1 = 0.1f, dx2 = 0.6f, dy2 = 0.45f)
                lineToRelative(dx = 2f, dy = 3.33f)
                quadTo(x1 = 8.8f, y1 = 8.4f, x2 = 9.84f, y2 = 8.2f)
                reflectiveQuadTo(x1 = 12f, y1 = 8f)
                reflectiveQuadToRelative(dx1 = 2.16f, dy1 = 0.2f)
                reflectiveQuadToRelative(dx1 = 1.99f, dy1 = 0.6f)
                lineToRelative(dx = 2f, dy = -3.33f)
                quadToRelative(dx1 = 0.2f, dy1 = -0.35f, dx2 = 0.6f, dy2 = -0.45f)
                quadToRelative(dx1 = 0.4f, dy1 = -0.1f, dx2 = 0.75f, dy2 = 0.13f)
                quadToRelative(dx1 = 0.35f, dy1 = 0.2f, dx2 = 0.45f, dy2 = 0.6f)
                reflectiveQuadTo(x1 = 19.85f, y1 = 6.5f)
                lineTo(x = 17.93f, y = 9.73f)
                quadToRelative(dx1 = 2.13f, dy1 = 1.35f, dx2 = 3.48f, dy2 = 3.5f)
                reflectiveQuadTo(x1 = 23f, y1 = 18f)
                horizontalLineTo(x = 1f)
                close()
                moveTo(x = 18.01f, y = 14.21f)
                quadToRelative(dx1 = 0.04f, dy1 = -0.44f, dx2 = -0.24f, dy2 = -0.86f)
                reflectiveQuadTo(x1 = 17.1f, y1 = 12.8f)
                reflectiveQuadToRelative(dx1 = -0.73f, dy1 = 0.1f)
                quadTo(x1 = 16.05f, y1 = 13.13f, x2 = 16f, y2 = 13.55f)
                quadToRelative(dx1 = -0.05f, dy1 = 0.43f, dx2 = 0.23f, dy2 = 0.85f)
                quadToRelative(dx1 = 0.27f, dy1 = 0.43f, dx2 = 0.69f, dy2 = 0.56f)
                reflectiveQuadToRelative(dx1 = 0.74f, dy1 = -0.09f)
                reflectiveQuadToRelative(dx1 = 0.36f, dy1 = -0.66f)
                close()
                moveTo(x = 7.1f, y = 14.95f)
                quadTo(x1 = 7.5f, y1 = 14.83f, x2 = 7.78f, y2 = 14.4f)
                quadTo(x1 = 8.05f, y1 = 13.98f, x2 = 8.01f, y2 = 13.54f)
                reflectiveQuadTo(x1 = 7.65f, y1 = 12.88f)
                reflectiveQuadTo(x1 = 6.91f, y1 = 12.79f)
                reflectiveQuadTo(x1 = 6.23f, y1 = 13.35f)
                quadTo(x1 = 5.95f, y1 = 13.77f, x2 = 6f, y2 = 14.2f)
                reflectiveQuadToRelative(dx1 = 0.38f, dy1 = 0.65f)
                reflectiveQuadToRelative(dx1 = 0.73f, dy1 = 0.1f)
                close()
            }
        }.build()
