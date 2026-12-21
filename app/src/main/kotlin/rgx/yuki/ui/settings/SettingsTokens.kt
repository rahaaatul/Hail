package rgx.yuki.ui.settings

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Custom values for the settings rows. These values have no Material 3 token.
 */
internal object SettingsTokens {
    val GroupGap = 16.dp
    val RowOuterHorizontalPadding = 16.dp
    val RowOuterTopPadding = 1.dp
    val RowOuterBottomPadding = 2.dp
    val RowGap = RowOuterTopPadding + RowOuterBottomPadding
    val BetweenGroupsGap = GroupGap - RowGap
    val AfterCardGap = GroupGap - RowOuterTopPadding
    val BottomGap = GroupGap - RowOuterBottomPadding
    val RowInnerHorizontalPadding = 16.dp
    val RowInnerVerticalPadding = 10.dp
    val RowContentGap = 16.dp
    val RowChevronSize = 20.dp
    val RowInnerCornerSize = 4.dp
    val RowMinHeight = 48.dp
    val IconTileSize = 28.dp
    val IconTileShape = RoundedCornerShape(percent = 25)
    val IconTileIconSize = 16.8.dp
    val IconTileIconTint = Color.White
    const val SUBTITLE_OPACITY = 0.6f
}

/**
 * Tile colors for the settings categories. A color looks the same in every
 * theme, so each one has a light and a dark value. [PURPLE] is also the
 * Premium accent.
 */
internal enum class SettingsTileColor(
    private val light: Long,
    private val dark: Long,
) {
    BLUE(light = 0xFF2F6FE4, dark = 0xFF4C8DF6),
    GRAY(light = 0xFF7D828C, dark = 0xFF8A909A),
    ORANGE(light = 0xFFE8781A, dark = 0xFFF08F3A),
    RED(light = 0xFFE5484D, dark = 0xFFF0645F),
    GREEN(light = 0xFF2E9E4E, dark = 0xFF3DB463),
    TEAL(light = 0xFF13999E, dark = 0xFF28B2B7),
    PINK(light = 0xFFD9457A, dark = 0xFFEC6394),
    INDIGO(light = 0xFF5856D6, dark = 0xFF7472EE),
    PURPLE(light = 0xFF8E4FD6, dark = 0xFFA876EC),
    BROWN(light = 0xFFA2845E, dark = 0xFFB0916B),
    ;

    fun resolve(darkTheme: Boolean): Color = Color(if (darkTheme) dark else light)
}
