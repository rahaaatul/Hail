package rgx.yuki.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val PageHeader: ImageVector =
    ImageVector
        .Builder(
            name = "pageheader",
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
                moveTo(x = 4f, y = 5f)
                quadTo(x1 = 3.58f, y1 = 5f, x2 = 3.29f, y2 = 4.71f)
                reflectiveQuadTo(x1 = 3f, y1 = 4f)
                quadTo(x1 = 3f, y1 = 3.57f, x2 = 3.29f, y2 = 3.29f)
                reflectiveQuadTo(x1 = 4f, y1 = 3f)
                horizontalLineTo(x = 20f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 21f, y1 = 4f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 20f, y1 = 5f)
                horizontalLineTo(x = 4f)
                close()
                moveTo(x = 19f, y = 7f)
                quadToRelative(dx1 = 0.83f, dy1 = 0f, dx2 = 1.41f, dy2 = 0.59f)
                reflectiveQuadTo(x1 = 21f, y1 = 9f)
                verticalLineTo(y = 19f)
                quadToRelative(dx1 = 0f, dy1 = 0.82f, dx2 = -0.59f, dy2 = 1.41f)
                reflectiveQuadTo(x1 = 19f, y1 = 21f)
                horizontalLineTo(x = 5f)
                quadTo(x1 = 4.18f, y1 = 21f, x2 = 3.59f, y2 = 20.41f)
                reflectiveQuadTo(x1 = 3f, y1 = 19f)
                verticalLineTo(y = 9f)
                quadTo(x1 = 3f, y1 = 8.17f, x2 = 3.59f, y2 = 7.59f)
                reflectiveQuadTo(x1 = 5f, y1 = 7f)
                horizontalLineTo(x = 19f)
                close()
                moveToRelative(dx = 0f, dy = 2f)
                horizontalLineTo(x = 5f)
                verticalLineTo(y = 19f)
                horizontalLineTo(x = 19f)
                verticalLineTo(y = 9f)
                close()
                moveTo(x = 5f, y = 9f)
                verticalLineTo(y = 19f)
                verticalLineTo(y = 9f)
                close()
            }
        }.build()
