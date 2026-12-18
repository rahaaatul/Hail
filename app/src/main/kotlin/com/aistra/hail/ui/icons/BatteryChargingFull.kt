package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val BatteryChargingFull: ImageVector =
    ImageVector
        .Builder(
            name = "battery_charging_full",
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
                moveTo(x = 16.5f, y = 19f)
                horizontalLineTo(x = 14.95f)
                quadToRelative(dx1 = -0.3f, dy1 = 0f, dx2 = -0.44f, dy2 = -0.26f)
                reflectiveQuadToRelative(dx1 = 0.04f, dy1 = -0.51f)
                lineToRelative(dx = 2.5f, dy = -3.58f)
                quadToRelative(dx1 = 0.13f, dy1 = -0.15f, dx2 = 0.29f, dy2 = -0.1f)
                reflectiveQuadTo(x1 = 17.5f, y1 = 14.8f)
                verticalLineTo(y = 17f)
                horizontalLineToRelative(dx = 1.55f)
                quadToRelative(dx1 = 0.3f, dy1 = 0f, dx2 = 0.44f, dy2 = 0.26f)
                reflectiveQuadToRelative(dx1 = -0.04f, dy1 = 0.51f)
                lineToRelative(dx = -2.5f, dy = 3.58f)
                quadToRelative(dx1 = -0.13f, dy1 = 0.15f, dx2 = -0.29f, dy2 = 0.1f)
                reflectiveQuadTo(x1 = 16.5f, y1 = 21.2f)
                verticalLineTo(y = 19f)
                close()
                moveTo(x = 8f, y = 22f)
                quadTo(x1 = 7.58f, y1 = 22f, x2 = 7.29f, y2 = 21.71f)
                quadTo(x1 = 7f, y1 = 21.43f, x2 = 7f, y2 = 21f)
                verticalLineTo(y = 5f)
                quadTo(x1 = 7f, y1 = 4.57f, x2 = 7.29f, y2 = 4.29f)
                reflectiveQuadTo(x1 = 8f, y1 = 4f)
                horizontalLineToRelative(dx = 2f)
                verticalLineTo(y = 3f)
                quadTo(x1 = 10f, y1 = 2.57f, x2 = 10.29f, y2 = 2.29f)
                reflectiveQuadTo(x1 = 11f, y1 = 2f)
                horizontalLineToRelative(dx = 2f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 14f, y1 = 3f)
                verticalLineTo(y = 4f)
                horizontalLineToRelative(dx = 2f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 17f, y1 = 5f)
                verticalLineToRelative(dy = 6.32f)
                quadToRelative(dx1 = 0f, dy1 = 0.28f, dx2 = -0.2f, dy2 = 0.47f)
                reflectiveQuadToRelative(dx1 = -0.48f, dy1 = 0.25f)
                quadToRelative(dx1 = -1.05f, dy1 = 0.13f, dx2 = -1.95f, dy2 = 0.56f)
                reflectiveQuadToRelative(dx1 = -1.6f, dy1 = 1.14f)
                quadToRelative(dx1 = -0.8f, dy1 = 0.8f, dx2 = -1.29f, dy2 = 1.89f)
                reflectiveQuadTo(x1 = 11f, y1 = 18f)
                quadToRelative(dx1 = 0f, dy1 = 0.75f, dx2 = 0.18f, dy2 = 1.45f)
                reflectiveQuadTo(x1 = 11.7f, y1 = 20.8f)
                quadToRelative(dx1 = 0.2f, dy1 = 0.43f, dx2 = 0f, dy2 = 0.81f)
                reflectiveQuadTo(x1 = 11.08f, y1 = 22f)
                horizontalLineTo(x = 8f)
                close()
            }
        }.build()
