package rgx.yuki.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val HighDensity: ImageVector =
    ImageVector
        .Builder(
            name = "highdensity",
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
                moveTo(x = 3f, y = 15f)
                verticalLineTo(y = 5f)
                quadTo(x1 = 3f, y1 = 4.17f, x2 = 3.59f, y2 = 3.59f)
                reflectiveQuadTo(x1 = 5f, y1 = 3f)
                horizontalLineTo(x = 15f)
                quadToRelative(dx1 = 0.83f, dy1 = 0f, dx2 = 1.41f, dy2 = 0.59f)
                reflectiveQuadTo(x1 = 17f, y1 = 5f)
                verticalLineTo(y = 15f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 15f, y1 = 17f)
                horizontalLineTo(x = 5f)
                quadTo(x1 = 4.18f, y1 = 17f, x2 = 3.59f, y2 = 16.41f)
                reflectiveQuadTo(x1 = 3f, y1 = 15f)
                close()
                moveToRelative(dx = 2f, dy = 0f)
                horizontalLineTo(x = 15f)
                verticalLineTo(y = 5f)
                horizontalLineTo(x = 5f)
                verticalLineTo(y = 15f)
                close()
                moveTo(x = 19.29f, y = 4.71f)
                quadTo(x1 = 19f, y1 = 4.42f, x2 = 19f, y2 = 4f)
                quadTo(x1 = 19f, y1 = 3.57f, x2 = 19.29f, y2 = 3.29f)
                reflectiveQuadTo(x1 = 20f, y1 = 3f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 21f, y1 = 4f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 20f, y1 = 5f)
                reflectiveQuadTo(x1 = 19.29f, y1 = 4.71f)
                close()
                moveToRelative(dx = 0f, dy = 4f)
                quadTo(x1 = 19f, y1 = 8.42f, x2 = 19f, y2 = 8f)
                quadTo(x1 = 19f, y1 = 7.57f, x2 = 19.29f, y2 = 7.29f)
                reflectiveQuadTo(x1 = 20f, y1 = 7f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 21f, y1 = 8f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 20f, y1 = 9f)
                reflectiveQuadTo(x1 = 19.29f, y1 = 8.71f)
                close()
                moveToRelative(dx = 0f, dy = 4f)
                quadTo(x1 = 19f, y1 = 12.43f, x2 = 19f, y2 = 12f)
                reflectiveQuadToRelative(dx1 = 0.29f, dy1 = -0.71f)
                reflectiveQuadTo(x1 = 20f, y1 = 11f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 21f, y1 = 12f)
                reflectiveQuadToRelative(dx1 = -0.29f, dy1 = 0.71f)
                reflectiveQuadTo(x1 = 20f, y1 = 13f)
                reflectiveQuadTo(x1 = 19.29f, y1 = 12.71f)
                close()
                moveToRelative(dx = 0f, dy = 4f)
                quadTo(x1 = 19f, y1 = 16.43f, x2 = 19f, y2 = 16f)
                reflectiveQuadToRelative(dx1 = 0.29f, dy1 = -0.71f)
                reflectiveQuadTo(x1 = 20f, y1 = 15f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 21f, y1 = 16f)
                reflectiveQuadToRelative(dx1 = -0.29f, dy1 = 0.71f)
                reflectiveQuadTo(x1 = 20f, y1 = 17f)
                reflectiveQuadTo(x1 = 19.29f, y1 = 16.71f)
                close()
                moveToRelative(dx = -16f, dy = 4f)
                quadTo(x1 = 3f, y1 = 20.43f, x2 = 3f, y2 = 20f)
                reflectiveQuadTo(x1 = 3.29f, y1 = 19.29f)
                reflectiveQuadTo(x1 = 4f, y1 = 19f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = 0.29f)
                reflectiveQuadTo(x1 = 5f, y1 = 20f)
                reflectiveQuadTo(x1 = 4.71f, y1 = 20.71f)
                reflectiveQuadTo(x1 = 4f, y1 = 21f)
                reflectiveQuadTo(x1 = 3.29f, y1 = 20.71f)
                close()
                moveToRelative(dx = 4f, dy = 0f)
                quadTo(x1 = 7f, y1 = 20.43f, x2 = 7f, y2 = 20f)
                reflectiveQuadTo(x1 = 7.29f, y1 = 19.29f)
                reflectiveQuadTo(x1 = 8f, y1 = 19f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = 0.29f)
                reflectiveQuadTo(x1 = 9f, y1 = 20f)
                reflectiveQuadTo(x1 = 8.71f, y1 = 20.71f)
                reflectiveQuadTo(x1 = 8f, y1 = 21f)
                quadTo(x1 = 7.58f, y1 = 21f, x2 = 7.29f, y2 = 20.71f)
                close()
                moveToRelative(dx = 4f, dy = 0f)
                quadTo(x1 = 11f, y1 = 20.43f, x2 = 11f, y2 = 20f)
                reflectiveQuadToRelative(dx1 = 0.29f, dy1 = -0.71f)
                reflectiveQuadTo(x1 = 12f, y1 = 19f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = 0.29f)
                reflectiveQuadTo(x1 = 13f, y1 = 20f)
                reflectiveQuadToRelative(dx1 = -0.29f, dy1 = 0.71f)
                reflectiveQuadTo(x1 = 12f, y1 = 21f)
                reflectiveQuadTo(x1 = 11.29f, y1 = 20.71f)
                close()
                moveToRelative(dx = 4f, dy = 0f)
                quadTo(x1 = 15f, y1 = 20.43f, x2 = 15f, y2 = 20f)
                reflectiveQuadToRelative(dx1 = 0.29f, dy1 = -0.71f)
                reflectiveQuadTo(x1 = 16f, y1 = 19f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 17f, y1 = 20f)
                reflectiveQuadToRelative(dx1 = -0.29f, dy1 = 0.71f)
                reflectiveQuadTo(x1 = 16f, y1 = 21f)
                reflectiveQuadTo(x1 = 15.29f, y1 = 20.71f)
                close()
                moveToRelative(dx = 4f, dy = 0f)
                quadTo(x1 = 19f, y1 = 20.43f, x2 = 19f, y2 = 20f)
                reflectiveQuadToRelative(dx1 = 0.29f, dy1 = -0.71f)
                reflectiveQuadTo(x1 = 20f, y1 = 19f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 21f, y1 = 20f)
                reflectiveQuadToRelative(dx1 = -0.29f, dy1 = 0.71f)
                reflectiveQuadTo(x1 = 20f, y1 = 21f)
                reflectiveQuadTo(x1 = 19.29f, y1 = 20.71f)
                close()
                moveTo(x = 10f, y = 10f)
                close()
            }
        }.build()
