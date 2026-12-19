package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val FileUpload: ImageVector =
    ImageVector
        .Builder(
            name = "file_upload",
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
                moveTo(x = 11f, y = 7.85f)
                lineTo(x = 9.13f, y = 9.73f)
                quadToRelative(dx1 = -0.3f, dy1 = 0.3f, dx2 = -0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 7.7f, y1 = 9.7f)
                quadTo(x1 = 7.43f, y1 = 9.4f, x2 = 7.41f, y2 = 9f)
                reflectiveQuadTo(x1 = 7.7f, y1 = 8.3f)
                lineTo(x = 11.3f, y = 4.7f)
                quadTo(x1 = 11.45f, y1 = 4.55f, x2 = 11.63f, y2 = 4.49f)
                reflectiveQuadTo(x1 = 12f, y1 = 4.42f)
                reflectiveQuadToRelative(dx1 = 0.38f, dy1 = 0.06f)
                reflectiveQuadTo(x1 = 12.7f, y1 = 4.7f)
                lineToRelative(dx = 3.6f, dy = 3.6f)
                quadTo(x1 = 16.6f, y1 = 8.6f, x2 = 16.59f, y2 = 9f)
                reflectiveQuadTo(x1 = 16.3f, y1 = 9.7f)
                quadTo(x1 = 16f, y1 = 10f, x2 = 15.59f, y2 = 10.01f)
                reflectiveQuadTo(x1 = 14.88f, y1 = 9.73f)
                lineTo(x = 13f, y = 7.85f)
                verticalLineTo(y = 15f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 12f, y1 = 16f)
                reflectiveQuadTo(x1 = 11.29f, y1 = 15.71f)
                reflectiveQuadTo(x1 = 11f, y1 = 15f)
                verticalLineTo(y = 7.85f)
                close()
            }
        }.build()
