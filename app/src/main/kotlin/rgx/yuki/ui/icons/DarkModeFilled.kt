package rgx.yuki.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val DarkModeFilled: ImageVector =
    ImageVector
        .Builder(
            name = "dark_mode_fill1",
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
                quadTo(x1 = 8.23f, y1 = 21f, x2 = 5.61f, y2 = 18.39f)
                quadTo(x1 = 3f, y1 = 15.78f, x2 = 3f, y2 = 12f)
                quadTo(x1 = 3f, y1 = 8.55f, x2 = 5.25f, y2 = 6.01f)
                reflectiveQuadTo(x1 = 11f, y1 = 3.05f)
                quadTo(x1 = 11.33f, y1 = 3f, x2 = 11.58f, y2 = 3.14f)
                reflectiveQuadToRelative(dx1 = 0.4f, dy1 = 0.36f)
                quadToRelative(dx1 = 0.15f, dy1 = 0.22f, dx2 = 0.16f, dy2 = 0.52f)
                reflectiveQuadTo(x1 = 11.95f, y1 = 4.6f)
                quadTo(x1 = 11.53f, y1 = 5.25f, x2 = 11.31f, y2 = 5.97f)
                reflectiveQuadTo(x1 = 11.1f, y1 = 7.5f)
                quadToRelative(dx1 = 0f, dy1 = 2.25f, dx2 = 1.57f, dy2 = 3.82f)
                reflectiveQuadTo(x1 = 16.5f, y1 = 12.9f)
                quadToRelative(dx1 = 0.78f, dy1 = 0f, dx2 = 1.54f, dy2 = -0.22f)
                reflectiveQuadTo(x1 = 19.4f, y1 = 12.05f)
                quadToRelative(dx1 = 0.27f, dy1 = -0.17f, dx2 = 0.56f, dy2 = -0.16f)
                reflectiveQuadToRelative(dx1 = 0.51f, dy1 = 0.14f)
                quadToRelative(dx1 = 0.25f, dy1 = 0.13f, dx2 = 0.39f, dy2 = 0.38f)
                reflectiveQuadTo(x1 = 20.95f, y1 = 13f)
                quadToRelative(dx1 = -0.35f, dy1 = 3.45f, dx2 = -2.94f, dy2 = 5.73f)
                quadTo(x1 = 15.43f, y1 = 21f, x2 = 12f, y2 = 21f)
                close()
            }
        }.build()
