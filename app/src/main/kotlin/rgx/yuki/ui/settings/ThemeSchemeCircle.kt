package rgx.yuki.ui.settings

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val RING_EXTRA_RADIUS = 4f
private const val RING_STROKE_WIDTH = 3f
private const val CHECK_FONT_SIZE = 14
private const val BORDER_STROKE_WIDTH = 1.5f

/**
 * A circle showing the color breakdown of a scheme: top half = primary,
 * bottom half split vertically = secondary (left) and tertiary (right).
 * Selected circles get a thick white outer ring and a checkmark badge.
 */
@Composable
fun SchemeColorCircle(
    primary: Color,
    secondary: Color,
    tertiary: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val diam = radius * 2f
        // Top half: primary
        drawArc(
            color = primary,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(diam, diam),
        )
        // Bottom-left: secondary
        drawArc(
            color = secondary,
            startAngle = 0f,
            sweepAngle = 90f,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(diam, diam),
        )
        // Bottom-right: tertiary
        drawArc(
            color = tertiary,
            startAngle = 90f,
            sweepAngle = 90f,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(diam, diam),
        )
        // Border
        drawCircle(
            color = Color.Gray,
            radius = radius,
            center = center,
            style = Stroke(width = BORDER_STROKE_WIDTH),
        )
        if (selected) {
            drawCircle(
                color = Color.White,
                radius = radius + RING_EXTRA_RADIUS,
                center = center,
                style = Stroke(width = RING_STROKE_WIDTH),
            )
            val layout =
                textMeasurer.measure(
                    "✓",
                    TextStyle(color = Color.Black, fontSize = CHECK_FONT_SIZE.sp, fontWeight = FontWeight.Bold),
                )
            drawText(
                textLayoutResult = layout,
                topLeft =
                    Offset(
                        center.x - layout.size.width / 2f,
                        center.y - layout.size.height / 2f,
                    ),
            )
        }
    }
}
