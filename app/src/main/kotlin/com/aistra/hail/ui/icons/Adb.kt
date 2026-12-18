package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Adb: ImageVector =
    ImageVector
        .Builder(
            name = "adb",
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
                moveTo(x = 5f, y = 11f)
                verticalLineTo(y = 10f)
                quadTo(x1 = 5f, y1 = 8.2f, x2 = 5.81f, y2 = 6.71f)
                reflectiveQuadTo(x1 = 8f, y1 = 4.27f)
                lineTo(x = 6.13f, y = 2.4f)
                lineTo(x = 7f, y = 1.5f)
                lineTo(x = 9.13f, y = 3.63f)
                quadTo(x1 = 9.78f, y1 = 3.32f, x2 = 10.51f, y2 = 3.16f)
                reflectiveQuadTo(x1 = 12f, y1 = 3f)
                reflectiveQuadToRelative(dx1 = 1.49f, dy1 = 0.16f)
                reflectiveQuadToRelative(dx1 = 1.39f, dy1 = 0.46f)
                lineTo(x = 17f, y = 1.5f)
                lineToRelative(dx = 0.88f, dy = 0.9f)
                lineTo(x = 16f, y = 4.27f)
                quadToRelative(dx1 = 1.38f, dy1 = 0.95f, dx2 = 2.19f, dy2 = 2.44f)
                reflectiveQuadTo(x1 = 19f, y1 = 10f)
                verticalLineToRelative(dy = 1f)
                horizontalLineTo(x = 5f)
                close()
                moveTo(x = 15.71f, y = 8.71f)
                quadTo(x1 = 16f, y1 = 8.42f, x2 = 16f, y2 = 8f)
                quadTo(x1 = 16f, y1 = 7.57f, x2 = 15.71f, y2 = 7.29f)
                reflectiveQuadTo(x1 = 15f, y1 = 7f)
                reflectiveQuadTo(x1 = 14.29f, y1 = 7.29f)
                reflectiveQuadTo(x1 = 14f, y1 = 8f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = 0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 15f, y1 = 9f)
                reflectiveQuadTo(x1 = 15.71f, y1 = 8.71f)
                close()
                moveToRelative(dx = -6f, dy = 0f)
                quadTo(x1 = 10f, y1 = 8.42f, x2 = 10f, y2 = 8f)
                quadTo(x1 = 10f, y1 = 7.57f, x2 = 9.71f, y2 = 7.29f)
                reflectiveQuadTo(x1 = 9f, y1 = 7f)
                quadTo(x1 = 8.58f, y1 = 7f, x2 = 8.29f, y2 = 7.29f)
                reflectiveQuadTo(x1 = 8f, y1 = 8f)
                quadTo(x1 = 8f, y1 = 8.42f, x2 = 8.29f, y2 = 8.71f)
                quadTo(x1 = 8.58f, y1 = 9f, x2 = 9f, y2 = 9f)
                quadTo(x1 = 9.43f, y1 = 9f, x2 = 9.71f, y2 = 8.71f)
                close()
                moveTo(x = 7.04f, y = 20.96f)
                quadTo(x1 = 5f, y1 = 18.93f, x2 = 5f, y2 = 16f)
                verticalLineTo(y = 12f)
                horizontalLineTo(x = 19f)
                verticalLineToRelative(dy = 4f)
                quadToRelative(dx1 = 0f, dy1 = 2.93f, dx2 = -2.04f, dy2 = 4.96f)
                reflectiveQuadTo(x1 = 12f, y1 = 23f)
                quadTo(x1 = 9.08f, y1 = 23f, x2 = 7.04f, y2 = 20.96f)
                close()
            }
        }.build()
