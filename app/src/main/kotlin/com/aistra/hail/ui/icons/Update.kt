package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Update: ImageVector =
    ImageVector
        .Builder(
            name = "update",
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
                moveTo(x = 12f, y = 21f)
                quadTo(x1 = 10.13f, y1 = 21f, x2 = 8.49f, y2 = 20.29f)
                reflectiveQuadTo(x1 = 5.64f, y1 = 18.36f)
                reflectiveQuadTo(x1 = 3.71f, y1 = 15.51f)
                reflectiveQuadTo(x1 = 3f, y1 = 12f)
                reflectiveQuadTo(x1 = 3.71f, y1 = 8.49f)
                reflectiveQuadTo(x1 = 5.64f, y1 = 5.64f)
                quadTo(x1 = 6.85f, y1 = 4.42f, x2 = 8.49f, y2 = 3.71f)
                reflectiveQuadTo(x1 = 12f, y1 = 3f)
                quadToRelative(dx1 = 2.05f, dy1 = 0f, dx2 = 3.89f, dy2 = 0.88f)
                reflectiveQuadTo(x1 = 19f, y1 = 6.35f)
                verticalLineTo(y = 5f)
                quadTo(x1 = 19f, y1 = 4.57f, x2 = 19.29f, y2 = 4.29f)
                reflectiveQuadTo(x1 = 20f, y1 = 4f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 21f, y1 = 5f)
                verticalLineTo(y = 9f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 20f, y1 = 10f)
                horizontalLineTo(x = 16f)
                quadTo(x1 = 15.58f, y1 = 10f, x2 = 15.29f, y2 = 9.71f)
                reflectiveQuadTo(x1 = 15f, y1 = 9f)
                quadTo(x1 = 15f, y1 = 8.57f, x2 = 15.29f, y2 = 8.29f)
                reflectiveQuadTo(x1 = 16f, y1 = 8f)
                horizontalLineToRelative(dx = 1.75f)
                quadTo(x1 = 16.73f, y1 = 6.6f, x2 = 15.23f, y2 = 5.8f)
                reflectiveQuadTo(x1 = 12f, y1 = 5f)
                quadTo(x1 = 9.08f, y1 = 5f, x2 = 7.04f, y2 = 7.04f)
                reflectiveQuadTo(x1 = 5f, y1 = 12f)
                reflectiveQuadToRelative(dx1 = 2.04f, dy1 = 4.96f)
                reflectiveQuadTo(x1 = 12f, y1 = 19f)
                quadToRelative(dx1 = 2.38f, dy1 = 0f, dx2 = 4.25f, dy2 = -1.43f)
                reflectiveQuadTo(x1 = 18.73f, y1 = 13.9f)
                quadToRelative(dx1 = 0.13f, dy1 = -0.4f, dx2 = 0.45f, dy2 = -0.6f)
                reflectiveQuadTo(x1 = 19.9f, y1 = 13.15f)
                quadToRelative(dx1 = 0.43f, dy1 = 0.05f, dx2 = 0.68f, dy2 = 0.36f)
                reflectiveQuadToRelative(dx1 = 0.15f, dy1 = 0.69f)
                quadTo(x1 = 20f, y1 = 17.18f, x2 = 17.58f, y2 = 19.09f)
                reflectiveQuadTo(x1 = 12f, y1 = 21f)
                close()
                moveToRelative(dx = 1f, dy = -9.4f)
                lineToRelative(dx = 2.5f, dy = 2.5f)
                quadToRelative(dx1 = 0.28f, dy1 = 0.28f, dx2 = 0.28f, dy2 = 0.7f)
                quadToRelative(dx1 = 0f, dy1 = 0.43f, dx2 = -0.28f, dy2 = 0.7f)
                reflectiveQuadToRelative(dx1 = -0.7f, dy1 = 0.28f)
                reflectiveQuadTo(x1 = 14.1f, y1 = 15.5f)
                lineTo(x = 11.3f, y = 12.7f)
                quadTo(x1 = 11.15f, y1 = 12.55f, x2 = 11.08f, y2 = 12.36f)
                reflectiveQuadTo(x1 = 11f, y1 = 11.98f)
                verticalLineTo(y = 8f)
                quadTo(x1 = 11f, y1 = 7.57f, x2 = 11.29f, y2 = 7.29f)
                reflectiveQuadTo(x1 = 12f, y1 = 7f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = 0.29f)
                reflectiveQuadTo(x1 = 13f, y1 = 8f)
                verticalLineToRelative(dy = 3.6f)
                close()
            }
        }.build()
