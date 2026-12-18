package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Whatshot: ImageVector =
    ImageVector
        .Builder(
            name = "whatshot",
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
                quadTo(x1 = 9.5f, y1 = 22f, x2 = 7.41f, y2 = 20.9f)
                reflectiveQuadTo(x1 = 3.95f, y1 = 17.95f)
                lineToRelative(dx = 4.1f, dy = -4.1f)
                lineToRelative(dx = 2.3f, dy = 1.93f)
                quadToRelative(dx1 = 0.3f, dy1 = 0.25f, dx2 = 0.69f, dy2 = 0.22f)
                reflectiveQuadTo(x1 = 11.7f, y1 = 15.7f)
                lineTo(x = 16f, y = 11.4f)
                verticalLineTo(y = 13f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = 0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 17f, y1 = 14f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = -0.29f)
                quadTo(x1 = 18f, y1 = 13.43f, x2 = 18f, y2 = 13f)
                verticalLineTo(y = 9f)
                quadTo(x1 = 18f, y1 = 8.57f, x2 = 17.71f, y2 = 8.29f)
                reflectiveQuadTo(x1 = 17f, y1 = 8f)
                horizontalLineTo(x = 13f)
                quadTo(x1 = 12.58f, y1 = 8f, x2 = 12.29f, y2 = 8.29f)
                reflectiveQuadTo(x1 = 12f, y1 = 9f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = 0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 13f, y1 = 10f)
                horizontalLineToRelative(dx = 1.6f)
                lineToRelative(dx = -3.65f, dy = 3.65f)
                lineTo(x = 8.65f, y = 11.73f)
                quadTo(x1 = 8.35f, y1 = 11.48f, x2 = 7.96f, y2 = 11.5f)
                quadTo(x1 = 7.58f, y1 = 11.52f, x2 = 7.3f, y2 = 11.8f)
                lineTo(x = 2.9f, y = 16.2f)
                quadTo(x1 = 2.48f, y1 = 15.25f, x2 = 2.24f, y2 = 14.19f)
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
