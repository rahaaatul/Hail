package rgx.yuki.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val General: ImageVector =
    ImageVector
        .Builder(
            name = "display_settings",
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
                moveTo(x = 7.5f, y = 13.75f)
                verticalLineToRelative(dy = 0.5f)
                quadToRelative(dx1 = 0f, dy1 = 0.32f, dx2 = 0.21f, dy2 = 0.54f)
                reflectiveQuadTo(x1 = 8.25f, y1 = 15f)
                quadToRelative(dx1 = 0.33f, dy1 = 0f, dx2 = 0.54f, dy2 = -0.21f)
                reflectiveQuadTo(x1 = 9f, y1 = 14.25f)
                verticalLineToRelative(dy = -2.5f)
                quadTo(x1 = 9f, y1 = 11.43f, x2 = 8.79f, y2 = 11.21f)
                quadTo(x1 = 8.58f, y1 = 11f, x2 = 8.25f, y2 = 11f)
                quadTo(x1 = 7.93f, y1 = 11f, x2 = 7.71f, y2 = 11.21f)
                quadTo(x1 = 7.5f, y1 = 11.43f, x2 = 7.5f, y2 = 11.75f)
                verticalLineToRelative(dy = 0.5f)
                horizontalLineTo(x = 6.75f)
                quadToRelative(dx1 = -0.32f, dy1 = 0f, dx2 = -0.54f, dy2 = 0.21f)
                quadTo(x1 = 6f, y1 = 12.68f, x2 = 6f, y2 = 13f)
                reflectiveQuadToRelative(dx1 = 0.21f, dy1 = 0.54f)
                reflectiveQuadToRelative(dx1 = 0.54f, dy1 = 0.21f)
                horizontalLineTo(x = 7.5f)
                close()
                moveToRelative(dx = 3.25f, dy = 0f)
                horizontalLineToRelative(dx = 6.5f)
                quadToRelative(dx1 = 0.32f, dy1 = 0f, dx2 = 0.54f, dy2 = -0.21f)
                reflectiveQuadTo(x1 = 18f, y1 = 13f)
                reflectiveQuadTo(x1 = 17.79f, y1 = 12.46f)
                reflectiveQuadTo(x1 = 17.25f, y1 = 12.25f)
                horizontalLineToRelative(dx = -6.5f)
                quadToRelative(dx1 = -0.32f, dy1 = 0f, dx2 = -0.54f, dy2 = 0.21f)
                quadTo(x1 = 10f, y1 = 12.68f, x2 = 10f, y2 = 13f)
                reflectiveQuadToRelative(dx1 = 0.21f, dy1 = 0.54f)
                reflectiveQuadToRelative(dx1 = 0.54f, dy1 = 0.21f)
                close()
                moveToRelative(dx = 5.75f, dy = -4f)
                horizontalLineToRelative(dx = 0.75f)
                quadToRelative(dx1 = 0.32f, dy1 = 0f, dx2 = 0.54f, dy2 = -0.21f)
                reflectiveQuadTo(x1 = 18f, y1 = 9f)
                quadTo(x1 = 18f, y1 = 8.67f, x2 = 17.79f, y2 = 8.46f)
                reflectiveQuadTo(x1 = 17.25f, y1 = 8.25f)
                horizontalLineTo(x = 16.5f)
                verticalLineTo(y = 7.75f)
                quadToRelative(dx1 = 0f, dy1 = -0.32f, dx2 = -0.21f, dy2 = -0.54f)
                reflectiveQuadTo(x1 = 15.75f, y1 = 7f)
                reflectiveQuadTo(x1 = 15.21f, y1 = 7.21f)
                quadTo(x1 = 15f, y1 = 7.43f, x2 = 15f, y2 = 7.75f)
                verticalLineToRelative(dy = 2.5f)
                quadToRelative(dx1 = 0f, dy1 = 0.32f, dx2 = 0.21f, dy2 = 0.54f)
                reflectiveQuadTo(x1 = 15.75f, y1 = 11f)
                reflectiveQuadToRelative(dx1 = 0.54f, dy1 = -0.21f)
                reflectiveQuadTo(x1 = 16.5f, y1 = 10.25f)
                verticalLineTo(y = 9.75f)
                close()
                moveToRelative(dx = -9.75f, dy = 0f)
                horizontalLineToRelative(dx = 6.5f)
                quadToRelative(dx1 = 0.33f, dy1 = 0f, dx2 = 0.54f, dy2 = -0.21f)
                reflectiveQuadTo(x1 = 14f, y1 = 9f)
                quadTo(x1 = 14f, y1 = 8.67f, x2 = 13.79f, y2 = 8.46f)
                reflectiveQuadTo(x1 = 13.25f, y1 = 8.25f)
                horizontalLineTo(x = 6.75f)
                quadToRelative(dx1 = -0.32f, dy1 = 0f, dx2 = -0.54f, dy2 = 0.21f)
                reflectiveQuadTo(x1 = 6f, y1 = 9f)
                quadTo(x1 = 6f, y1 = 9.32f, x2 = 6.21f, y2 = 9.54f)
                reflectiveQuadTo(x1 = 6.75f, y1 = 9.75f)
                close()
                moveTo(x = 4f, y = 19f)
                quadTo(x1 = 3.18f, y1 = 19f, x2 = 2.59f, y2 = 18.41f)
                reflectiveQuadTo(x1 = 2f, y1 = 17f)
                verticalLineTo(y = 5f)
                quadTo(x1 = 2f, y1 = 4.17f, x2 = 2.59f, y2 = 3.59f)
                reflectiveQuadTo(x1 = 4f, y1 = 3f)
                horizontalLineTo(x = 20f)
                quadToRelative(dx1 = 0.83f, dy1 = 0f, dx2 = 1.41f, dy2 = 0.59f)
                reflectiveQuadTo(x1 = 22f, y1 = 5f)
                verticalLineTo(y = 17f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 20f, y1 = 19f)
                horizontalLineTo(x = 16f)
                verticalLineToRelative(dy = 1f)
                quadToRelative(dx1 = 0f, dy1 = 0.43f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 15f, y1 = 21f)
                horizontalLineTo(x = 9f)
                quadTo(x1 = 8.58f, y1 = 21f, x2 = 8.29f, y2 = 20.71f)
                quadTo(x1 = 8f, y1 = 20.43f, x2 = 8f, y2 = 20f)
                verticalLineTo(y = 19f)
                horizontalLineTo(x = 4f)
                close()
            }
        }.build()
