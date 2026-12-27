package rgx.yuki.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Speed: ImageVector =
    ImageVector
        .Builder(
            name = "speed",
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
                moveTo(x = 12f, y = 16.09f)
                quadToRelative(dx1 = 0.95f, dy1 = -0.01f, dx2 = 1.4f, dy2 = -0.69f)
                lineTo(x = 17.63f, y = 9.07f)
                quadTo(x1 = 17.85f, y1 = 8.73f, x2 = 17.56f, y2 = 8.44f)
                quadTo(x1 = 17.28f, y1 = 8.15f, x2 = 16.93f, y2 = 8.38f)
                lineTo(x = 10.6f, y = 12.6f)
                quadTo(x1 = 9.93f, y1 = 13.05f, x2 = 9.89f, y2 = 13.98f)
                reflectiveQuadToRelative(dx1 = 0.56f, dy1 = 1.53f)
                reflectiveQuadTo(x1 = 12f, y1 = 16.09f)
                close()
                moveTo(x = 12f, y = 4f)
                quadToRelative(dx1 = 0.9f, dy1 = 0f, dx2 = 1.78f, dy2 = 0.15f)
                reflectiveQuadToRelative(dx1 = 1.7f, dy1 = 0.48f)
                quadToRelative(dx1 = 0.4f, dy1 = 0.15f, dx2 = 0.85f, dy2 = 0.56f)
                quadToRelative(dx1 = 0.45f, dy1 = 0.41f, dx2 = 0.25f, dy2 = 0.79f)
                quadToRelative(dx1 = -0.2f, dy1 = 0.38f, dx2 = -0.9f, dy2 = 0.5f)
                reflectiveQuadTo(x1 = 14.55f, y1 = 6.45f)
                quadTo(x1 = 13.93f, y1 = 6.22f, x2 = 13.29f, y2 = 6.11f)
                reflectiveQuadTo(x1 = 12f, y1 = 6f)
                quadTo(x1 = 8.68f, y1 = 6f, x2 = 6.34f, y2 = 8.34f)
                quadTo(x1 = 4f, y1 = 10.68f, x2 = 4f, y2 = 14f)
                quadToRelative(dx1 = 0f, dy1 = 1.05f, dx2 = 0.29f, dy2 = 2.07f)
                reflectiveQuadTo(x1 = 5.1f, y1 = 18f)
                horizontalLineTo(x = 18.9f)
                quadToRelative(dx1 = 0.57f, dy1 = -0.95f, dx2 = 0.84f, dy2 = -1.98f)
                reflectiveQuadTo(x1 = 20f, y1 = 13.9f)
                quadToRelative(dx1 = 0f, dy1 = -0.65f, dx2 = -0.11f, dy2 = -1.27f)
                reflectiveQuadTo(x1 = 19.55f, y1 = 11.4f)
                quadTo(x1 = 19.4f, y1 = 10.98f, x2 = 19.5f, y2 = 10.58f)
                reflectiveQuadTo(x1 = 19.95f, y1 = 9.9f)
                quadTo(x1 = 20.28f, y1 = 9.65f, x2 = 20.66f, y2 = 9.75f)
                reflectiveQuadTo(x1 = 21.2f, y1 = 10.2f)
                quadToRelative(dx1 = 0.38f, dy1 = 0.88f, dx2 = 0.57f, dy2 = 1.79f)
                reflectiveQuadTo(x1 = 22f, y1 = 13.85f)
                quadToRelative(dx1 = 0.03f, dy1 = 1.43f, dx2 = -0.32f, dy2 = 2.72f)
                reflectiveQuadToRelative(dx1 = -1.02f, dy1 = 2.48f)
                quadToRelative(dx1 = -0.28f, dy1 = 0.45f, dx2 = -0.75f, dy2 = 0.7f)
                reflectiveQuadTo(x1 = 18.9f, y1 = 20f)
                horizontalLineTo(x = 5.1f)
                quadToRelative(dx1 = -0.53f, dy1 = 0f, dx2 = -1f, dy2 = -0.25f)
                reflectiveQuadTo(x1 = 3.35f, y1 = 19.05f)
                quadTo(x1 = 2.7f, y1 = 17.93f, x2 = 2.35f, y2 = 16.66f)
                reflectiveQuadTo(x1 = 2f, y1 = 14f)
                quadTo(x1 = 2f, y1 = 11.93f, x2 = 2.79f, y2 = 10.11f)
                reflectiveQuadTo(x1 = 4.94f, y1 = 6.94f)
                quadTo(x1 = 6.3f, y1 = 5.57f, x2 = 8.13f, y2 = 4.79f)
                reflectiveQuadTo(x1 = 12f, y1 = 4f)
                close()
                moveToRelative(dx = 0.18f, dy = 7.82f)
                close()
            }
        }.build()
