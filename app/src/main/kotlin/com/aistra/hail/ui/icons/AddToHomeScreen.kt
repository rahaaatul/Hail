package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val AddToHomeScreen: ImageVector =
    ImageVector
        .Builder(
            name = "add_to_home_screen",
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
                moveTo(x = 13f, y = 12.4f)
                verticalLineTo(y = 14f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = 0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 14f, y1 = 15f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = -0.29f)
                reflectiveQuadTo(x1 = 15f, y1 = 14f)
                verticalLineTo(y = 10f)
                quadTo(x1 = 15f, y1 = 9.57f, x2 = 14.71f, y2 = 9.29f)
                reflectiveQuadTo(x1 = 14f, y1 = 9f)
                horizontalLineTo(x = 10f)
                quadTo(x1 = 9.58f, y1 = 9f, x2 = 9.29f, y2 = 9.29f)
                reflectiveQuadTo(x1 = 9f, y1 = 10f)
                reflectiveQuadToRelative(dx1 = 0.29f, dy1 = 0.71f)
                quadTo(x1 = 9.58f, y1 = 11f, x2 = 10f, y2 = 11f)
                horizontalLineToRelative(dx = 1.6f)
                lineTo(x = 9.2f, y = 13.38f)
                quadToRelative(dx1 = -0.3f, dy1 = 0.3f, dx2 = -0.3f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 9.2f, y1 = 14.8f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = 0.3f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = -0.3f)
                lineTo(x = 13f, y = 12.4f)
                close()
            }
        }.build()
