package rgx.yuki.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Advanced: ImageVector =
    ImageVector
        .Builder(
            name = "experiment",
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
                moveTo(x = 5f, y = 21f)
                quadTo(x1 = 3.73f, y1 = 21f, x2 = 3.19f, y2 = 19.86f)
                reflectiveQuadTo(x1 = 3.45f, y1 = 17.75f)
                lineTo(x = 9f, y = 11f)
                verticalLineTo(y = 5f)
                horizontalLineTo(x = 8f)
                quadTo(x1 = 7.58f, y1 = 5f, x2 = 7.29f, y2 = 4.71f)
                reflectiveQuadTo(x1 = 7f, y1 = 4f)
                quadTo(x1 = 7f, y1 = 3.57f, x2 = 7.29f, y2 = 3.29f)
                reflectiveQuadTo(x1 = 8f, y1 = 3f)
                horizontalLineToRelative(dx = 8f)
                quadToRelative(dx1 = 0.43f, dy1 = 0f, dx2 = 0.71f, dy2 = 0.29f)
                reflectiveQuadTo(x1 = 17f, y1 = 4f)
                quadToRelative(dx1 = 0f, dy1 = 0.42f, dx2 = -0.29f, dy2 = 0.71f)
                reflectiveQuadTo(x1 = 16f, y1 = 5f)
                horizontalLineTo(x = 15f)
                verticalLineToRelative(dy = 6f)
                lineToRelative(dx = 5.55f, dy = 6.75f)
                quadToRelative(dx1 = 0.8f, dy1 = 0.98f, dx2 = 0.26f, dy2 = 2.11f)
                quadTo(x1 = 20.28f, y1 = 21f, x2 = 19f, y2 = 21f)
                horizontalLineTo(x = 5f)
                close()
                moveTo(x = 7f, y = 18f)
                horizontalLineTo(x = 17f)
                lineTo(x = 13.6f, y = 14f)
                horizontalLineTo(x = 10.4f)
                lineTo(x = 7f, y = 18f)
                close()
            }
        }.build()
