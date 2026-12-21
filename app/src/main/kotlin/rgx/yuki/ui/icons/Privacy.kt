package rgx.yuki.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Privacy: ImageVector =
    ImageVector
        .Builder(
            name = "verified_user",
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
                moveTo(x = 10.95f, y = 12.7f)
                lineTo(x = 9.55f, y = 11.3f)
                quadTo(x1 = 9.25f, y1 = 11f, x2 = 8.85f, y2 = 11f)
                reflectiveQuadToRelative(dx1 = -0.7f, dy1 = 0.3f)
                reflectiveQuadToRelative(dx1 = -0.3f, dy1 = 0.71f)
                reflectiveQuadToRelative(dx1 = 0.3f, dy1 = 0.71f)
                lineToRelative(dx = 2.1f, dy = 2.13f)
                quadToRelative(dx1 = 0.3f, dy1 = 0.3f, dx2 = 0.7f, dy2 = 0.3f)
                reflectiveQuadToRelative(dx1 = 0.7f, dy1 = -0.3f)
                lineTo(x = 15.9f, y = 10.6f)
                quadToRelative(dx1 = 0.3f, dy1 = -0.3f, dx2 = 0.3f, dy2 = -0.71f)
                reflectiveQuadTo(x1 = 15.9f, y1 = 9.17f)
                quadTo(x1 = 15.6f, y1 = 8.88f, x2 = 15.19f, y2 = 8.88f)
                quadToRelative(dx1 = -0.41f, dy1 = 0f, dx2 = -0.71f, dy2 = 0.3f)
                lineTo(x = 10.95f, y = 12.7f)
                close()
                moveToRelative(dx = 0.72f, dy = 9.18f)
                quadTo(x1 = 11.53f, y1 = 21.85f, x2 = 11.38f, y2 = 21.8f)
                quadTo(x1 = 8f, y1 = 20.68f, x2 = 6f, y2 = 17.64f)
                reflectiveQuadTo(x1 = 4f, y1 = 11.1f)
                verticalLineTo(y = 6.38f)
                quadTo(x1 = 4f, y1 = 5.75f, x2 = 4.36f, y2 = 5.25f)
                quadTo(x1 = 4.73f, y1 = 4.75f, x2 = 5.3f, y2 = 4.52f)
                lineToRelative(dx = 6f, dy = -2.25f)
                quadTo(x1 = 11.65f, y1 = 2.15f, x2 = 12f, y2 = 2.15f)
                reflectiveQuadToRelative(dx1 = 0.7f, dy1 = 0.13f)
                lineToRelative(dx = 6f, dy = 2.25f)
                quadToRelative(dx1 = 0.58f, dy1 = 0.23f, dx2 = 0.94f, dy2 = 0.73f)
                reflectiveQuadTo(x1 = 20f, y1 = 6.38f)
                verticalLineTo(y = 11.1f)
                quadToRelative(dx1 = 0f, dy1 = 3.5f, dx2 = -2f, dy2 = 6.54f)
                quadToRelative(dx1 = -2f, dy1 = 3.04f, dx2 = -5.38f, dy2 = 4.16f)
                quadToRelative(dx1 = -0.15f, dy1 = 0.05f, dx2 = -0.3f, dy2 = 0.07f)
                reflectiveQuadTo(x1 = 12f, y1 = 21.9f)
                reflectiveQuadTo(x1 = 11.68f, y1 = 21.88f)
                close()
            }
        }.build()
