package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val InstallMobile: ImageVector =
    ImageVector
        .Builder(
            name = "install_mobile",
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
                moveTo(x = 7f, y = 23f)
                quadTo(x1 = 6.18f, y1 = 23f, x2 = 5.59f, y2 = 22.41f)
                reflectiveQuadTo(x1 = 5f, y1 = 21f)
                verticalLineTo(y = 3f)
                quadTo(x1 = 5f, y1 = 2.17f, x2 = 5.59f, y2 = 1.59f)
                reflectiveQuadTo(x1 = 7f, y1 = 1f)
                horizontalLineTo(x = 17f)
                quadToRelative(dx1 = 0.82f, dy1 = 0f, dx2 = 1.41f, dy2 = 0.59f)
                reflectiveQuadTo(x1 = 19f, y1 = 3f)
                verticalLineTo(y = 6.1f)
                quadToRelative(dx1 = 0.45f, dy1 = 0.18f, dx2 = 0.73f, dy2 = 0.55f)
                reflectiveQuadTo(x1 = 20f, y1 = 7.5f)
                verticalLineToRelative(dy = 2f)
                quadToRelative(dx1 = 0f, dy1 = 0.47f, dx2 = -0.27f, dy2 = 0.85f)
                reflectiveQuadTo(x1 = 19f, y1 = 10.9f)
                verticalLineTo(y = 21f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 17f, y1 = 23f)
                horizontalLineTo(x = 7f)
                close()
                moveToRelative(dx = 5.38f, dy = -7.49f)
                quadTo(x1 = 12.55f, y1 = 15.45f, x2 = 12.7f, y2 = 15.3f)
                lineToRelative(dx = 2.6f, dy = -2.6f)
                quadToRelative(dx1 = 0.28f, dy1 = -0.28f, dx2 = 0.29f, dy2 = -0.69f)
                reflectiveQuadTo(x1 = 15.3f, y1 = 11.3f)
                quadTo(x1 = 15.03f, y1 = 11.02f, x2 = 14.61f, y2 = 11.01f)
                reflectiveQuadTo(x1 = 13.9f, y1 = 11.27f)
                lineTo(x = 13f, y = 12.15f)
                verticalLineTo(y = 9f)
                quadTo(x1 = 13f, y1 = 8.57f, x2 = 12.71f, y2 = 8.29f)
                reflectiveQuadTo(x1 = 12f, y1 = 8f)
                reflectiveQuadTo(x1 = 11.29f, y1 = 8.29f)
                reflectiveQuadTo(x1 = 11f, y1 = 9f)
                verticalLineToRelative(dy = 3.15f)
                lineTo(x = 10.1f, y = 11.27f)
                quadTo(x1 = 9.83f, y1 = 11f, x2 = 9.41f, y2 = 11f)
                reflectiveQuadTo(x1 = 8.7f, y1 = 11.3f)
                quadTo(x1 = 8.43f, y1 = 11.58f, x2 = 8.43f, y2 = 12f)
                reflectiveQuadTo(x1 = 8.7f, y1 = 12.7f)
                lineToRelative(dx = 2.6f, dy = 2.6f)
                quadToRelative(dx1 = 0.15f, dy1 = 0.15f, dx2 = 0.32f, dy2 = 0.21f)
                reflectiveQuadTo(x1 = 12f, y1 = 15.58f)
                reflectiveQuadToRelative(dx1 = 0.38f, dy1 = -0.06f)
                close()
            }
        }.build()
