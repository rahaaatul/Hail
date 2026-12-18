package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val FileDownload: ImageVector =
    ImageVector
        .Builder(
            name = "file_download",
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
                moveTo(x = 11.63f, y = 15.51f)
                quadTo(x1 = 11.45f, y1 = 15.45f, x2 = 11.3f, y2 = 15.3f)
                lineTo(x = 7.7f, y = 11.7f)
                quadTo(x1 = 7.4f, y1 = 11.4f, x2 = 7.41f, y2 = 11f)
                reflectiveQuadTo(x1 = 7.7f, y1 = 10.3f)
                quadTo(x1 = 8f, y1 = 10f, x2 = 8.41f, y2 = 9.99f)
                quadTo(x1 = 8.83f, y1 = 9.98f, x2 = 9.13f, y2 = 10.27f)
                lineTo(x = 11f, y = 12.15f)
                verticalLineTo(y = 5f)
                quadTo(x1 = 11f, y1 = 4.57f, x2 = 11.29f, y2 = 4.29f)
                reflectiveQuadTo(x1 = 12f, y1 = 4f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = 0.29f)
                reflectiveQuadTo(x1 = 13f, y1 = 5f)
                verticalLineToRelative(dy = 7.15f)
                lineToRelative(dx = 1.88f, dy = -1.88f)
                quadToRelative(dx1 = 0.3f, dy1 = -0.3f, dx2 = 0.71f, dy2 = -0.29f)
                reflectiveQuadTo(x1 = 16.3f, y1 = 10.3f)
                quadToRelative(dx1 = 0.27f, dy1 = 0.3f, dx2 = 0.29f, dy2 = 0.7f)
                reflectiveQuadTo(x1 = 16.3f, y1 = 11.7f)
                lineToRelative(dx = -3.6f, dy = 3.6f)
                quadToRelative(dx1 = -0.15f, dy1 = 0.15f, dx2 = -0.33f, dy2 = 0.21f)
                reflectiveQuadTo(x1 = 12f, y1 = 15.58f)
                reflectiveQuadTo(x1 = 11.63f, y1 = 15.51f)
                close()
                moveTo(x = 6f, y = 20f)
                quadTo(x1 = 5.18f, y1 = 20f, x2 = 4.59f, y2 = 19.41f)
                reflectiveQuadTo(x1 = 4f, y1 = 18f)
                verticalLineTo(y = 16f)
                quadTo(x1 = 4f, y1 = 15.58f, x2 = 4.29f, y2 = 15.29f)
                reflectiveQuadTo(x1 = 5f, y1 = 15f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = 0.29f)
                reflectiveQuadTo(x1 = 6f, y1 = 16f)
                verticalLineToRelative(dy = 2f)
                horizontalLineTo(x = 18f)
                verticalLineTo(y = 16f)
                quadToRelative(dx1 = 0f, dy1 = -0.43f, dx2 = 0.29f, dy2 = -0.71f)
                reflectiveQuadTo(x1 = 19f, y1 = 15f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = 0.29f)
                reflectiveQuadTo(x1 = 20f, y1 = 16f)
                verticalLineToRelative(dy = 2f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 18f, y1 = 20f)
                horizontalLineTo(x = 6f)
                close()
            }
        }.build()
