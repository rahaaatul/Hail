package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Palette: ImageVector =
    ImageVector
        .Builder(
            name = "palette",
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
                moveTo(x = 12f, y = 22f)
                quadTo(x1 = 9.95f, y1 = 22f, x2 = 8.13f, y2 = 21.21f)
                quadTo(x1 = 6.3f, y1 = 20.43f, x2 = 4.94f, y2 = 19.06f)
                quadTo(x1 = 3.58f, y1 = 17.7f, x2 = 2.79f, y2 = 15.88f)
                reflectiveQuadTo(x1 = 2f, y1 = 12f)
                quadTo(x1 = 2f, y1 = 9.92f, x2 = 2.81f, y2 = 8.1f)
                quadTo(x1 = 3.63f, y1 = 6.27f, x2 = 5.01f, y2 = 4.93f)
                quadTo(x1 = 6.4f, y1 = 3.57f, x2 = 8.25f, y2 = 2.79f)
                reflectiveQuadTo(x1 = 12.2f, y1 = 2f)
                quadToRelative(dx1 = 2f, dy1 = 0f, dx2 = 3.78f, dy2 = 0.69f)
                reflectiveQuadToRelative(dx1 = 3.11f, dy1 = 1.9f)
                reflectiveQuadToRelative(dx1 = 2.13f, dy1 = 2.88f)
                quadTo(x1 = 22f, y1 = 9.13f, x2 = 22f, y2 = 11.05f)
                quadToRelative(dx1 = 0f, dy1 = 2.88f, dx2 = -1.75f, dy2 = 4.41f)
                reflectiveQuadTo(x1 = 16f, y1 = 17f)
                horizontalLineTo(x = 14.15f)
                quadToRelative(dx1 = -0.22f, dy1 = 0f, dx2 = -0.31f, dy2 = 0.13f)
                reflectiveQuadTo(x1 = 13.75f, y1 = 17.4f)
                quadToRelative(dx1 = 0f, dy1 = 0.3f, dx2 = 0.38f, dy2 = 0.86f)
                reflectiveQuadToRelative(dx1 = 0.38f, dy1 = 1.29f)
                quadToRelative(dx1 = 0f, dy1 = 1.25f, dx2 = -0.69f, dy2 = 1.85f)
                reflectiveQuadTo(x1 = 12f, y1 = 22f)
                close()
                moveTo(x = 7.58f, y = 12.58f)
                quadTo(x1 = 8f, y1 = 12.15f, x2 = 8f, y2 = 11.5f)
                reflectiveQuadTo(x1 = 7.58f, y1 = 10.43f)
                reflectiveQuadTo(x1 = 6.5f, y1 = 10f)
                reflectiveQuadTo(x1 = 5.43f, y1 = 10.43f)
                reflectiveQuadTo(x1 = 5f, y1 = 11.5f)
                reflectiveQuadToRelative(dx1 = 0.43f, dy1 = 1.07f)
                reflectiveQuadTo(x1 = 6.5f, y1 = 13f)
                reflectiveQuadTo(x1 = 7.58f, y1 = 12.58f)
                close()
                moveToRelative(dx = 3f, dy = -4f)
                quadTo(x1 = 11f, y1 = 8.15f, x2 = 11f, y2 = 7.5f)
                reflectiveQuadTo(x1 = 10.58f, y1 = 6.43f)
                reflectiveQuadTo(x1 = 9.5f, y1 = 6f)
                reflectiveQuadTo(x1 = 8.43f, y1 = 6.43f)
                reflectiveQuadTo(x1 = 8f, y1 = 7.5f)
                reflectiveQuadTo(x1 = 8.43f, y1 = 8.57f)
                reflectiveQuadTo(x1 = 9.5f, y1 = 9f)
                reflectiveQuadTo(x1 = 10.58f, y1 = 8.57f)
                close()
                moveToRelative(dx = 5f, dy = 0f)
                quadTo(x1 = 16f, y1 = 8.15f, x2 = 16f, y2 = 7.5f)
                reflectiveQuadTo(x1 = 15.58f, y1 = 6.43f)
                reflectiveQuadTo(x1 = 14.5f, y1 = 6f)
                reflectiveQuadTo(x1 = 13.43f, y1 = 6.43f)
                reflectiveQuadTo(x1 = 13f, y1 = 7.5f)
                reflectiveQuadToRelative(dx1 = 0.43f, dy1 = 1.07f)
                reflectiveQuadTo(x1 = 14.5f, y1 = 9f)
                reflectiveQuadTo(x1 = 15.58f, y1 = 8.57f)
                close()
                moveToRelative(dx = 3f, dy = 4f)
                quadTo(x1 = 19f, y1 = 12.15f, x2 = 19f, y2 = 11.5f)
                reflectiveQuadTo(x1 = 18.58f, y1 = 10.43f)
                reflectiveQuadTo(x1 = 17.5f, y1 = 10f)
                reflectiveQuadToRelative(dx1 = -1.07f, dy1 = 0.42f)
                reflectiveQuadTo(x1 = 16f, y1 = 11.5f)
                reflectiveQuadToRelative(dx1 = 0.43f, dy1 = 1.07f)
                reflectiveQuadTo(x1 = 17.5f, y1 = 13f)
                reflectiveQuadToRelative(dx1 = 1.07f, dy1 = -0.43f)
                close()
            }
        }.build()
