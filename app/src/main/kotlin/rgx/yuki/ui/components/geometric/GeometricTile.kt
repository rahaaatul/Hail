package rgx.yuki.ui.components.geometric

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect

private const val R_DOT = 0.06f
private const val R_ARC_MIN = 0.3f
private const val R_ARC_MAX_ADD = 0.3f
private const val R_ARC_INNER = 0.6f
private const val R_STAR_OUTER = 0.4f
private const val R_STAR_INNER = 0.15f
private const val BLOCK = 0.25f
private const val BLOCK_STEP = 1.1f
private const val BLOCK_Y_STEP = 0.6f
private const val START_X = 0.2f
private const val START_Y = 0.3f
private const val EYE_R = 0.3f
private const val EYE_INNER = 0.5f
private const val EYE_ARC_R = 1.4f
private const val EYE_ARC_H = 0.4f
private const val EYE_ARC_W = 2.8f
private const val EYE_STROKE = 0.04f
private const val STAR_POINTS = 8
private const val STAR_DEG = 45
private const val BLOCK_COUNT = 3
private const val HALF_DIV = 2
private const val QUAD_LAST_INDEX = 3
private const val DROP_W = 0.3f
private const val DROP_H = 0.6f
private const val DROP_DOT = 0.1f
private const val DROP_DOT_Y = 0.6f
private const val COLS_BASE = 2
private const val COLS_ADD = 2
private const val ROWS_BASE = 2
private const val ROWS_ADD = 2
private const val STRIPE_COUNT_BASE = 4
private const val STRIPE_COUNT_ADD = 4

@Composable
fun GeometricTile(
    spec: TileSpec,
    modifier: Modifier = Modifier,
) {
    val rng = spec.random()
    val colors = spec.palette.colors()
    Canvas(modifier = modifier) {
        clipRect {
            drawTile(spec.archetype, rng, colors, size)
        }
    }
}

private fun DrawScope.drawTile(
    archetype: TileArchetype,
    rng: SeededRandom,
    colors: List<Color>,
    size: Size,
) {
    when (archetype) {
        TileArchetype.GRID_DOTS -> drawGridDots(rng, colors, size)
        TileArchetype.STRIPED_BARS -> drawStripedBars(rng, colors, size)
        TileArchetype.QUARTER_ARC -> drawQuarterArc(rng, colors, size)
        TileArchetype.FOUR_POINT_STAR -> drawFourPointStar(rng, colors, size)
        TileArchetype.ISOMETRIC_BLOCKS -> drawIsometricBlocks(rng, colors, size)
        TileArchetype.SPLIT_QUADRANTS -> drawSplitQuadrants(colors, size)
        TileArchetype.EYE_ORBITAL -> drawEyeOrbital(rng, colors, size)
        TileArchetype.DROPLET_CAPSULE -> drawDropletCapsule(rng, colors, size)
    }
}

private fun DrawScope.drawGridDots(
    rng: SeededRandom,
    colors: List<Color>,
    size: Size,
) {
    val bg = rng.pick(colors)
    drawRect(bg, size = size)
    val cols = COLS_BASE + rng.nextInt(COLS_ADD)
    val rows = ROWS_BASE + rng.nextInt(ROWS_ADD)
    val cellW = size.width / cols
    val cellH = size.height / rows
    val r = size.minDimension * R_DOT
    for (i in 0 until cols) {
        for (j in 0 until rows) {
            val cx = (i + 1) * cellW - cellW / HALF_DIV
            val cy = (j + 1) * cellH - cellH / HALF_DIV
            drawCircle(rng.pick(colors), r, Offset(cx, cy))
        }
    }
}

private fun DrawScope.drawStripedBars(
    rng: SeededRandom,
    colors: List<Color>,
    size: Size,
) {
    val bg = rng.pick(colors)
    drawRect(bg, size = size)
    val vertical = rng.nextBoolean()
    val count = STRIPE_COUNT_BASE + rng.nextInt(STRIPE_COUNT_ADD)
    if (vertical) {
        val w = size.width / count
        for (i in 0 until count) {
            if (i % 2 == 0) {
                drawRect(rng.pick(colors), Offset(i * w, 0f), Size(w, size.height))
            }
        }
    } else {
        val h = size.height / count
        for (i in 0 until count) {
            if (i % 2 == 0) {
                drawRect(rng.pick(colors), Offset(0f, i * h), Size(size.width, h))
            }
        }
    }
}

private fun DrawScope.drawQuarterArc(
    rng: SeededRandom,
    colors: List<Color>,
    size: Size,
) {
    val bg = rng.pick(colors)
    drawRect(bg, size = size)
    val min = size.minDimension
    val r = min * (R_ARC_MIN + rng.nextFloat() * R_ARC_MAX_ADD)
    val cx = if (rng.nextBoolean()) 0f else size.width
    val cy = if (rng.nextBoolean()) 0f else size.height
    drawArc(
        color = rng.pick(colors),
        startAngle = 0f,
        sweepAngle = 90f,
        useCenter = true,
        topLeft = Offset(cx - r, cy - r),
        size = Size(r * 2, r * 2),
    )
    val r2 = r * R_ARC_INNER
    drawArc(
        color = rng.pick(colors),
        startAngle = 180f,
        sweepAngle = 90f,
        useCenter = true,
        topLeft = Offset(cx - r2, cy - r2),
        size = Size(r2 * 2, r2 * 2),
    )
}

private fun DrawScope.drawFourPointStar(
    rng: SeededRandom,
    colors: List<Color>,
    size: Size,
) {
    val bg = rng.pick(colors)
    drawRect(bg, size = size)
    val cx = size.width / 2f
    val cy = size.height / 2f
    val min = size.minDimension
    val outer = min * R_STAR_OUTER
    val inner = min * R_STAR_INNER
    val path = Path()
    for (i in 0 until STAR_POINTS) {
        val angle = Math.toRadians((i * STAR_DEG).toDouble())
        val r = if (i % 2 == 0) outer else inner
        val x = cx + (r * Math.cos(angle)).toFloat()
        val y = cy + (r * Math.sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, rng.pick(colors))
}

private fun DrawScope.drawIsometricBlocks(
    rng: SeededRandom,
    colors: List<Color>,
    size: Size,
) {
    val bg = rng.pick(colors)
    drawRect(bg, size = size)
    val min = size.minDimension
    val block = min * BLOCK
    val startX = size.width * START_X
    val startY = size.height * START_Y
    for (i in 0 until BLOCK_COUNT) {
        val x = startX + i * block * BLOCK_STEP
        val y = startY + i * block * BLOCK_Y_STEP
        drawRect(rng.pick(colors), Offset(x, y), Size(block, block))
    }
}

private fun DrawScope.drawSplitQuadrants(
    colors: List<Color>,
    size: Size,
) {
    val halfW = size.width / HALF_DIV
    val halfH = size.height / HALF_DIV
    drawRect(colors[0], Offset(0f, 0f), Size(halfW, halfH))
    drawRect(colors[1], Offset(halfW, 0f), Size(halfW, halfH))
    drawRect(colors[2], Offset(0f, halfH), Size(halfW, halfH))
    drawRect(colors[QUAD_LAST_INDEX], Offset(halfW, halfH), Size(halfW, halfH))
}

private fun DrawScope.drawEyeOrbital(
    rng: SeededRandom,
    colors: List<Color>,
    size: Size,
) {
    val bg = rng.pick(colors)
    drawRect(bg, size = size)
    val cx = size.width / 2f
    val cy = size.height / 2f
    val min = size.minDimension
    val r = min * EYE_R
    drawCircle(rng.pick(colors), r, Offset(cx, cy))
    drawCircle(rng.pick(colors), r * EYE_INNER, Offset(cx, cy))
    drawArc(
        color = rng.pick(colors),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - r * EYE_ARC_R, cy - r * EYE_ARC_H),
        size = Size(r * EYE_ARC_W, r * EYE_ARC_H * 2f),
        style = Stroke(width = min * EYE_STROKE, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawDropletCapsule(
    rng: SeededRandom,
    colors: List<Color>,
    size: Size,
) {
    val bg = rng.pick(colors)
    drawRect(bg, size = size)
    val cx = size.width / 2f
    val cy = size.height / 2f
    val min = size.minDimension
    val w = min * DROP_W
    val h = min * DROP_H
    drawOval(rng.pick(colors), Offset(cx - w, cy - h), Size(w * 2f, h * 2f))
    drawCircle(rng.pick(colors), min * DROP_DOT, Offset(cx, cy - h * DROP_DOT_Y))
}
