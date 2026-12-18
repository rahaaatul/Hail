package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val ScreenLockPortrait: ImageVector =
    ImageVector
        .Builder(
            name = "screen_lock_portrait",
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
                moveTo(x = 9.85f, y = 16f)
                horizontalLineToRelative(dx = 4.3f)
                quadToRelative(dx1 = 0.35f, dy1 = 0f, dx2 = 0.6f, dy2 = -0.25f)
                reflectiveQuadTo(x1 = 15f, y1 = 15.15f)
                verticalLineToRelative(dy = -3.3f)
                quadToRelative(dx1 = 0f, dy1 = -0.35f, dx2 = -0.25f, dy2 = -0.6f)
                reflectiveQuadTo(x1 = 14.15f, y1 = 11f)
                horizontalLineTo(x = 14f)
                verticalLineTo(y = 10f)
                quadTo(x1 = 14f, y1 = 9.17f, x2 = 13.41f, y2 = 8.59f)
                reflectiveQuadTo(x1 = 12f, y1 = 8f)
                reflectiveQuadTo(x1 = 10.59f, y1 = 8.59f)
                reflectiveQuadTo(x1 = 10f, y1 = 10f)
                verticalLineToRelative(dy = 1f)
                horizontalLineTo(x = 9.85f)
                quadTo(x1 = 9.5f, y1 = 11f, x2 = 9.25f, y2 = 11.25f)
                reflectiveQuadTo(x1 = 9f, y1 = 11.85f)
                verticalLineToRelative(dy = 3.3f)
                quadToRelative(dx1 = 0f, dy1 = 0.35f, dx2 = 0.25f, dy2 = 0.6f)
                reflectiveQuadTo(x1 = 9.85f, y1 = 16f)
                close()
                moveTo(x = 11f, y = 11f)
                verticalLineTo(y = 10f)
                quadTo(x1 = 11f, y1 = 9.57f, x2 = 11.29f, y2 = 9.29f)
                reflectiveQuadTo(x1 = 12f, y1 = 9f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = 0.29f)
                reflectiveQuadTo(x1 = 13f, y1 = 10f)
                verticalLineToRelative(dy = 1f)
                horizontalLineTo(x = 11f)
                close()
            }
        }.build()
