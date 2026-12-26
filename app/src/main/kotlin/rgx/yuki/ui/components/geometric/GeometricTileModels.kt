package rgx.yuki.ui.components.geometric

import androidx.compose.ui.graphics.Color

private const val CYAN = 0xFF0096B4
private const val LCG_MULT = 6364136223846793005L
private const val LCG_ADD = 1442695040888963407L
private const val SHIFT_HIGH = 33
private const val SHIFT_LOW = 40
private const val MASK_24 = 0xFFFFFF
private const val SCALE_24 = 16777216f
private const val MUSTARD = 0xFFF4C815
private const val VERMILION = 0xFFF0321E
private const val CREAM = 0xFFF4EEDB
private const val INK = 0xFF0A0A0A

data class TilePalette(
    val cyan: Color = Color(CYAN),
    val mustard: Color = Color(MUSTARD),
    val vermilion: Color = Color(VERMILION),
    val cream: Color = Color(CREAM),
    val ink: Color = Color(INK),
) {
    fun colors(): List<Color> = listOf(cyan, mustard, vermilion, cream, ink)
}

enum class TileArchetype {
    GRID_DOTS,
    STRIPED_BARS,
    QUARTER_ARC,
    FOUR_POINT_STAR,
    ISOMETRIC_BLOCKS,
    SPLIT_QUADRANTS,
    EYE_ORBITAL,
    DROPLET_CAPSULE,
}

class SeededRandom(
    private val seed: Long,
) {
    private var state: Long = seed

    fun nextLong(): Long {
        state = state * LCG_MULT + LCG_ADD
        return state
    }

    fun nextInt(bound: Int): Int {
        if (bound <= 0) return 0
        return (nextLong().ushr(SHIFT_HIGH) % bound.toLong()).toInt()
    }

    fun nextFloat(): Float = (nextLong().ushr(SHIFT_LOW) and MASK_24.toLong()) / SCALE_24

    fun nextBoolean(): Boolean = nextLong() < 0

    fun pick(list: List<Color>): Color = list[nextInt(list.size)]
}

private const val GRID_COUNT = 30

data class TileSpec(
    val seed: Long,
    val archetype: TileArchetype,
    val palette: TilePalette = TilePalette(),
) {
    fun random(): SeededRandom = SeededRandom(seed)

    companion object {
        fun grid(seed: Long): List<TileSpec> {
            val rng = SeededRandom(seed)
            val archetypes = TileArchetype.entries
            val list = mutableListOf<TileSpec>()
            repeat(GRID_COUNT) {
                val s = rng.nextLong()
                val a = archetypes[rng.nextInt(archetypes.size)]
                list.add(TileSpec(seed = s, archetype = a))
            }
            return list
        }
    }
}
