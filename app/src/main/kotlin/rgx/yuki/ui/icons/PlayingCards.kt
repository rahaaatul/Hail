package rgx.yuki.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val PlayingCards: ImageVector =
    ImageVector
        .Builder(
            name = "playingcards",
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
                moveTo(x = 15.38f, y = 14.13f)
                lineToRelative(dx = 0.78f, dy = -2.8f)
                quadToRelative(dx1 = 0.1f, dy1 = -0.3f, dx2 = -0.01f, dy2 = -0.6f)
                quadToRelative(dx1 = -0.11f, dy1 = -0.3f, dx2 = -0.39f, dy2 = -0.5f)
                lineTo(x = 13.38f, y = 8.6f)
                quadTo(x1 = 13.18f, y1 = 8.45f, x2 = 12.94f, y2 = 8.54f)
                reflectiveQuadTo(x1 = 12.63f, y1 = 8.88f)
                lineToRelative(dx = -0.77f, dy = 2.8f)
                quadToRelative(dx1 = -0.1f, dy1 = 0.3f, dx2 = 0.01f, dy2 = 0.6f)
                quadToRelative(dx1 = 0.11f, dy1 = 0.3f, dx2 = 0.39f, dy2 = 0.5f)
                lineToRelative(dx = 2.38f, dy = 1.63f)
                quadToRelative(dx1 = 0.2f, dy1 = 0.15f, dx2 = 0.44f, dy2 = 0.06f)
                reflectiveQuadToRelative(dx1 = 0.31f, dy1 = -0.34f)
                close()
                moveTo(x = 4f, y = 18.83f)
                lineTo(x = 3.18f, y = 18.43f)
                quadTo(x1 = 2.4f, y1 = 18.1f, x2 = 2.13f, y2 = 17.31f)
                reflectiveQuadTo(x1 = 2.2f, y1 = 15.75f)
                lineTo(x = 4f, y = 11.85f)
                verticalLineToRelative(dy = 6.98f)
                close()
                moveTo(x = 8f, y = 21f)
                quadTo(x1 = 7.18f, y1 = 21f, x2 = 6.59f, y2 = 20.4f)
                reflectiveQuadTo(x1 = 6f, y1 = 18.98f)
                verticalLineTo(y = 13f)
                lineToRelative(dx = 2.68f, dy = 7.35f)
                quadToRelative(dx1 = 0.07f, dy1 = 0.17f, dx2 = 0.13f, dy2 = 0.34f)
                reflectiveQuadTo(x1 = 8.98f, y1 = 21f)
                horizontalLineTo(x = 8f)
                close()
                moveToRelative(dx = 5.15f, dy = -0.13f)
                quadTo(x1 = 12.38f, y1 = 21.15f, x2 = 11.6f, y2 = 20.8f)
                reflectiveQuadTo(x1 = 10.55f, y1 = 19.68f)
                lineTo(x = 6.13f, y = 7.45f)
                quadTo(x1 = 5.85f, y1 = 6.68f, x2 = 6.2f, y2 = 5.91f)
                reflectiveQuadTo(x1 = 7.33f, y1 = 4.88f)
                lineTo(x = 14.85f, y = 2.13f)
                quadTo(x1 = 15.63f, y1 = 1.85f, x2 = 16.39f, y2 = 2.2f)
                reflectiveQuadToRelative(dx1 = 1.04f, dy1 = 1.13f)
                lineToRelative(dx = 4.45f, dy = 12.23f)
                quadToRelative(dx1 = 0.28f, dy1 = 0.78f, dx2 = -0.07f, dy2 = 1.54f)
                reflectiveQuadToRelative(dx1 = -1.13f, dy1 = 1.04f)
                lineToRelative(dx = -7.53f, dy = 2.75f)
                close()
                moveTo(x = 12.45f, y = 19f)
                lineTo(x = 20f, y = 16.25f)
                lineTo(x = 15.53f, y = 4f)
                lineTo(x = 8f, y = 6.75f)
                lineTo(x = 12.45f, y = 19f)
                close()
                moveTo(x = 14f, y = 11.5f)
                close()
            }
        }.build()
