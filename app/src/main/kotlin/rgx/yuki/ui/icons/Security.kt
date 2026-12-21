package rgx.yuki.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Security: ImageVector =
    ImageVector
        .Builder(
            name = "vpn_key",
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
                moveTo(x = 7f, y = 18f)
                quadTo(x1 = 4.5f, y1 = 18f, x2 = 2.75f, y2 = 16.25f)
                reflectiveQuadTo(x1 = 1f, y1 = 12f)
                reflectiveQuadTo(x1 = 2.75f, y1 = 7.75f)
                reflectiveQuadTo(x1 = 7f, y1 = 6f)
                quadToRelative(dx1 = 2.03f, dy1 = 0f, dx2 = 3.54f, dy2 = 1.14f)
                reflectiveQuadTo(x1 = 12.65f, y1 = 10f)
                horizontalLineTo(x = 21f)
                quadToRelative(dx1 = 0.83f, dy1 = 0f, dx2 = 1.41f, dy2 = 0.59f)
                quadTo(x1 = 23f, y1 = 11.18f, x2 = 23f, y2 = 12f)
                quadToRelative(dx1 = 0f, dy1 = 0.9f, dx2 = -0.63f, dy2 = 1.45f)
                reflectiveQuadTo(x1 = 21f, y1 = 14f)
                verticalLineToRelative(dy = 2f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 19f, y1 = 18f)
                quadToRelative(dx1 = -0.82f, dy1 = 0f, dx2 = -1.41f, dy2 = -0.59f)
                reflectiveQuadTo(x1 = 17f, y1 = 16f)
                verticalLineTo(y = 14f)
                horizontalLineTo(x = 12.65f)
                quadToRelative(dx1 = -0.6f, dy1 = 1.72f, dx2 = -2.11f, dy2 = 2.86f)
                reflectiveQuadTo(x1 = 7f, y1 = 18f)
                close()
                moveTo(x = 7f, y = 14f)
                quadToRelative(dx1 = 0.83f, dy1 = 0f, dx2 = 1.41f, dy2 = -0.59f)
                reflectiveQuadTo(x1 = 9f, y1 = 12f)
                reflectiveQuadTo(x1 = 8.41f, y1 = 10.59f)
                quadTo(x1 = 7.83f, y1 = 10f, x2 = 7f, y2 = 10f)
                reflectiveQuadTo(x1 = 5.59f, y1 = 10.59f)
                quadTo(x1 = 5f, y1 = 11.18f, x2 = 5f, y2 = 12f)
                reflectiveQuadToRelative(dx1 = 0.59f, dy1 = 1.41f)
                reflectiveQuadTo(x1 = 7f, y1 = 14f)
                close()
            }
        }.build()
