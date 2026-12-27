package rgx.yuki.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val ThemeLight: ImageVector =
    ImageVector
        .Builder(
            name = "light_mode",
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
                moveTo(x = 14.13f, y = 14.13f)
                quadTo(x1 = 15f, y1 = 13.25f, x2 = 15f, y2 = 12f)
                reflectiveQuadTo(x1 = 14.13f, y1 = 9.88f)
                reflectiveQuadTo(x1 = 12f, y1 = 9f)
                reflectiveQuadTo(x1 = 9.88f, y1 = 9.88f)
                reflectiveQuadTo(x1 = 9f, y1 = 12f)
                reflectiveQuadToRelative(dx1 = 0.88f, dy1 = 2.13f)
                reflectiveQuadTo(x1 = 12f, y1 = 15f)
                reflectiveQuadToRelative(dx1 = 2.13f, dy1 = -0.88f)
                close()
                moveTo(x = 8.46f, y = 15.54f)
                quadTo(x1 = 7f, y1 = 14.08f, x2 = 7f, y2 = 12f)
                quadTo(x1 = 7f, y1 = 9.92f, x2 = 8.46f, y2 = 8.46f)
                reflectiveQuadTo(x1 = 12f, y1 = 7f)
                reflectiveQuadToRelative(dx1 = 3.54f, dy1 = 1.46f)
                reflectiveQuadTo(x1 = 17f, y1 = 12f)
                reflectiveQuadToRelative(dx1 = -1.46f, dy1 = 3.54f)
                reflectiveQuadTo(x1 = 12f, y1 = 17f)
                quadTo(x1 = 9.93f, y1 = 17f, x2 = 8.46f, y2 = 15.54f)
                close()
                moveTo(x = 2f, y = 13f)
                quadTo(x1 = 1.58f, y1 = 13f, x2 = 1.29f, y2 = 12.71f)
                quadTo(x1 = 1f, y1 = 12.43f, x2 = 1f, y2 = 12f)
                reflectiveQuadTo(x1 = 1.29f, y1 = 11.29f)
                reflectiveQuadTo(x1 = 2f, y1 = 11f)
                horizontalLineTo(x = 4f)
                quadToRelative(dx1 = 0.42f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 5f, y1 = 12f)
                reflectiveQuadTo(x1 = 4.71f, y1 = 12.71f)
                reflectiveQuadTo(x1 = 4f, y1 = 13f)
                horizontalLineTo(x = 2f)
                close()
                moveToRelative(dx = 18f, dy = 0f)
                quadToRelative(dx1 = -0.42f, dy1 = 0f, dx2 = -0.71f, dy2 = -0.29f)
                quadTo(x1 = 19f, y1 = 12.43f, x2 = 19f, y2 = 12f)
                reflectiveQuadToRelative(dx1 = 0.29f, dy1 = -0.71f)
                reflectiveQuadTo(x1 = 20f, y1 = 11f)
                horizontalLineToRelative(dx = 2f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 23f, y1 = 12f)
                reflectiveQuadToRelative(dx1 = -0.29f, dy1 = 0.71f)
                reflectiveQuadTo(x1 = 22f, y1 = 13f)
                horizontalLineTo(x = 20f)
                close()
                moveTo(x = 11.29f, y = 4.71f)
                quadTo(x1 = 11f, y1 = 4.42f, x2 = 11f, y2 = 4f)
                verticalLineTo(y = 2f)
                quadTo(x1 = 11f, y1 = 1.57f, x2 = 11.29f, y2 = 1.29f)
                reflectiveQuadTo(x1 = 12f, y1 = 1f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = 0.29f)
                reflectiveQuadTo(x1 = 13f, y1 = 2f)
                verticalLineTo(y = 4f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 12f, y1 = 5f)
                reflectiveQuadTo(x1 = 11.29f, y1 = 4.71f)
                close()
                moveToRelative(dx = 0f, dy = 18f)
                quadTo(x1 = 11f, y1 = 22.43f, x2 = 11f, y2 = 22f)
                verticalLineTo(y = 20f)
                quadToRelative(dx1 = 0f, dy1 = -0.43f, dx2 = 0.29f, dy2 = -0.71f)
                reflectiveQuadTo(x1 = 12f, y1 = 19f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = 0.29f)
                reflectiveQuadTo(x1 = 13f, y1 = 20f)
                verticalLineToRelative(dy = 2f)
                quadToRelative(dx1 = 0f, dy1 = 0.43f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 12f, y1 = 23f)
                reflectiveQuadTo(x1 = 11.29f, y1 = 22.71f)
                close()
                moveTo(x = 5.65f, y = 7.05f)
                lineTo(x = 4.58f, y = 6f)
                quadTo(x1 = 4.28f, y1 = 5.72f, x2 = 4.29f, y2 = 5.3f)
                reflectiveQuadTo(x1 = 4.58f, y1 = 4.57f)
                quadTo(x1 = 4.88f, y1 = 4.27f, x2 = 5.3f, y2 = 4.27f)
                reflectiveQuadTo(x1 = 6f, y1 = 4.57f)
                lineTo(x = 7.05f, y = 5.65f)
                quadToRelative(dx1 = 0.27f, dy1 = 0.3f, dx2 = 0.27f, dy2 = 0.7f)
                reflectiveQuadTo(x1 = 7.05f, y1 = 7.05f)
                reflectiveQuadTo(x1 = 6.36f, y1 = 7.34f)
                reflectiveQuadTo(x1 = 5.65f, y1 = 7.05f)
                close()
                moveTo(x = 18f, y = 19.43f)
                lineTo(x = 16.95f, y = 18.35f)
                quadToRelative(dx1 = -0.27f, dy1 = -0.3f, dx2 = -0.27f, dy2 = -0.71f)
                quadToRelative(dx1 = 0f, dy1 = -0.41f, dx2 = 0.27f, dy2 = -0.69f)
                quadToRelative(dx1 = 0.28f, dy1 = -0.3f, dx2 = 0.69f, dy2 = -0.29f)
                reflectiveQuadToRelative(dx1 = 0.71f, dy1 = 0.29f)
                lineTo(x = 19.43f, y = 18f)
                quadToRelative(dx1 = 0.3f, dy1 = 0.27f, dx2 = 0.29f, dy2 = 0.7f)
                reflectiveQuadToRelative(dx1 = -0.29f, dy1 = 0.73f)
                quadToRelative(dx1 = -0.3f, dy1 = 0.3f, dx2 = -0.73f, dy2 = 0.3f)
                quadToRelative(dx1 = -0.42f, dy1 = 0f, dx2 = -0.7f, dy2 = -0.3f)
                close()
                moveTo(x = 16.95f, y = 7.05f)
                quadTo(x1 = 16.65f, y1 = 6.77f, x2 = 16.66f, y2 = 6.36f)
                reflectiveQuadTo(x1 = 16.95f, y1 = 5.65f)
                lineTo(x = 18f, y = 4.57f)
                quadToRelative(dx1 = 0.28f, dy1 = -0.3f, dx2 = 0.7f, dy2 = -0.29f)
                quadToRelative(dx1 = 0.43f, dy1 = 0.01f, dx2 = 0.73f, dy2 = 0.29f)
                quadToRelative(dx1 = 0.3f, dy1 = 0.3f, dx2 = 0.3f, dy2 = 0.73f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.3f, dy2 = 0.7f)
                lineTo(x = 18.35f, y = 7.05f)
                quadToRelative(dx1 = -0.3f, dy1 = 0.27f, dx2 = -0.7f, dy2 = 0.27f)
                reflectiveQuadTo(x1 = 16.95f, y1 = 7.05f)
                close()
                moveTo(x = 4.58f, y = 19.43f)
                quadTo(x1 = 4.28f, y1 = 19.13f, x2 = 4.28f, y2 = 18.7f)
                reflectiveQuadTo(x1 = 4.58f, y1 = 18f)
                lineTo(x = 5.65f, y = 16.95f)
                quadToRelative(dx1 = 0.3f, dy1 = -0.27f, dx2 = 0.71f, dy2 = -0.27f)
                reflectiveQuadToRelative(dx1 = 0.69f, dy1 = 0.27f)
                quadToRelative(dx1 = 0.3f, dy1 = 0.28f, dx2 = 0.29f, dy2 = 0.69f)
                reflectiveQuadTo(x1 = 7.05f, y1 = 18.35f)
                lineTo(x = 6f, y = 19.43f)
                quadToRelative(dx1 = -0.27f, dy1 = 0.3f, dx2 = -0.7f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 4.58f, y1 = 19.43f)
                close()
                moveTo(x = 12f, y = 12f)
                close()
            }
        }.build()
