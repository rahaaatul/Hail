package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val AppShortcut: ImageVector =
    ImageVector
        .Builder(
            name = "app_shortcut",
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
                moveTo(x = 12.15f, y = 13f)
                lineToRelative(dx = -0.38f, dy = 0.4f)
                quadTo(x1 = 11.5f, y1 = 13.7f, x2 = 11.5f, y2 = 14.1f)
                reflectiveQuadToRelative(dx1 = 0.3f, dy1 = 0.7f)
                quadToRelative(dx1 = 0.28f, dy1 = 0.28f, dx2 = 0.7f, dy2 = 0.28f)
                reflectiveQuadTo(x1 = 13.2f, y1 = 14.8f)
                lineToRelative(dx = 2.1f, dy = -2.1f)
                quadToRelative(dx1 = 0.15f, dy1 = -0.15f, dx2 = 0.21f, dy2 = -0.32f)
                reflectiveQuadTo(x1 = 15.58f, y1 = 12f)
                reflectiveQuadTo(x1 = 15.51f, y1 = 11.63f)
                reflectiveQuadTo(x1 = 15.3f, y1 = 11.3f)
                lineTo(x = 13.2f, y = 9.2f)
                quadTo(x1 = 12.93f, y1 = 8.92f, x2 = 12.5f, y2 = 8.92f)
                reflectiveQuadToRelative(dx1 = -0.72f, dy1 = 0.3f)
                quadTo(x1 = 11.5f, y1 = 9.5f, x2 = 11.5f, y2 = 9.9f)
                reflectiveQuadToRelative(dx1 = 0.28f, dy1 = 0.7f)
                lineTo(x = 12.15f, y = 11f)
                horizontalLineTo(x = 10f)
                quadTo(x1 = 9.18f, y1 = 11f, x2 = 8.59f, y2 = 11.59f)
                quadTo(x1 = 8f, y1 = 12.18f, x2 = 8f, y2 = 13f)
                verticalLineToRelative(dy = 2f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = 0.29f, dy2 = 0.71f)
                quadTo(x1 = 8.58f, y1 = 16f, x2 = 9f, y2 = 16f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = -0.29f)
                reflectiveQuadTo(x1 = 10f, y1 = 15f)
                verticalLineTo(y = 13f)
                horizontalLineToRelative(dx = 2.15f)
                close()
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
            }
        }.build()
