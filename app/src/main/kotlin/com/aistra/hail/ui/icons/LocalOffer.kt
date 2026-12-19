package com.aistra.hail.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val LocalOffer: ImageVector =
    ImageVector
        .Builder(
            name = "local_offer",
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
                moveTo(x = 21.4f, y = 14.25f)
                lineTo(x = 14.25f, y = 21.4f)
                quadToRelative(dx1 = -0.3f, dy1 = 0.3f, dx2 = -0.67f, dy2 = 0.45f)
                reflectiveQuadTo(x1 = 12.83f, y1 = 22f)
                reflectiveQuadTo(x1 = 12.08f, y1 = 21.85f)
                reflectiveQuadTo(x1 = 11.4f, y1 = 21.4f)
                lineTo(x = 2.58f, y = 12.58f)
                quadTo(x1 = 2.3f, y1 = 12.3f, x2 = 2.15f, y2 = 11.94f)
                reflectiveQuadTo(x1 = 2f, y1 = 11.18f)
                verticalLineTo(y = 4f)
                quadTo(x1 = 2f, y1 = 3.17f, x2 = 2.59f, y2 = 2.59f)
                reflectiveQuadTo(x1 = 4f, y1 = 2f)
                horizontalLineToRelative(dx = 7.18f)
                quadToRelative(dx1 = 0.4f, dy1 = 0f, dx2 = 0.78f, dy2 = 0.16f)
                reflectiveQuadTo(x1 = 12.6f, y1 = 2.6f)
                lineToRelative(dx = 8.8f, dy = 8.83f)
                quadToRelative(dx1 = 0.3f, dy1 = 0.3f, dx2 = 0.44f, dy2 = 0.68f)
                reflectiveQuadToRelative(dx1 = 0.14f, dy1 = 0.75f)
                reflectiveQuadToRelative(dx1 = -0.14f, dy1 = 0.74f)
                reflectiveQuadTo(x1 = 21.4f, y1 = 14.25f)
                close()
                moveTo(x = 6.5f, y = 8f)
                quadTo(x1 = 7.13f, y1 = 8f, x2 = 7.56f, y2 = 7.56f)
                reflectiveQuadTo(x1 = 8f, y1 = 6.5f)
                reflectiveQuadTo(x1 = 7.56f, y1 = 5.44f)
                reflectiveQuadTo(x1 = 6.5f, y1 = 5f)
                reflectiveQuadTo(x1 = 5.44f, y1 = 5.44f)
                reflectiveQuadTo(x1 = 5f, y1 = 6.5f)
                reflectiveQuadTo(x1 = 5.44f, y1 = 7.56f)
                reflectiveQuadTo(x1 = 6.5f, y1 = 8f)
                close()
            }
        }.build()
