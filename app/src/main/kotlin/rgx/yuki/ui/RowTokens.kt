package rgx.yuki.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Custom layout values for rows (list items, settings rows, sheet rows). These
 * values have no Material 3 token. Usable anywhere in the UI.
 */
object RowTokens {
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
