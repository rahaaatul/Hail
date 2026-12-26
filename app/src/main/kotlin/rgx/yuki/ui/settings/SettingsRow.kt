@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package rgx.yuki.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import rgx.yuki.ui.RowTokens
import rgx.yuki.ui.actions.ChevronRightIcon

@Composable
fun SettingsRow(
    row: SettingsRowModel,
    darkTheme: Boolean,
    shapeState: Int,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    val shape = settingsRowShape(shapeState)
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    start = RowTokens.RowOuterHorizontalPadding,
                    end = RowTokens.RowOuterHorizontalPadding,
                    top = RowTokens.RowOuterTopPadding,
                    bottom = RowTokens.RowOuterBottomPadding,
                ).clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .then(
                        if (onClick != null) {
                            Modifier.clickable(onClick = onClick)
                        } else {
                            Modifier
                        },
                    ).minimumInteractiveComponentSize()
                    .padding(
                        horizontal = RowTokens.RowInnerHorizontalPadding,
                        vertical = RowTokens.RowInnerVerticalPadding,
                    ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SettingsIconTile(
                icon = row.icon,
                color = row.iconColor.resolve(darkTheme),
            )
            Spacer(modifier = Modifier.width(RowTokens.RowContentGap))
            SettingsRowTitle(row = row, modifier = Modifier.weight(1f))
            if (trailing != null) {
                Spacer(modifier = Modifier.width(RowTokens.RowContentGap))
                trailing()
            } else if (onClick != null) {
                Spacer(modifier = Modifier.width(RowTokens.RowContentGap))
                Icon(
                    modifier = Modifier.size(RowTokens.RowChevronSize),
                    imageVector = ChevronRightIcon,
                    contentDescription = null,
                )
            }
        }
    }
}

@Composable
private fun SettingsRowTitle(
    row: SettingsRowModel,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(row.title),
            style = MaterialTheme.typography.titleMedium,
            color = LocalContentColor.current,
        )
        if (row.subtitle != null) {
            Text(
                text = stringResource(row.subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SettingsIconTile(
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .size(RowTokens.IconTileSize)
                .clip(RowTokens.IconTileShape)
                .background(color),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            modifier = Modifier.size(RowTokens.IconTileIconSize),
            imageVector = icon,
            contentDescription = null,
            tint = RowTokens.IconTileIconTint,
        )
    }
}

/**
 * Shape positions inside a settings group. The first row has rounded top
 * corners, the last row has rounded bottom corners, and the middle rows have
 * small inner corners.
 */
object SettingsShapeState {
    const val CENTER = 0
    const val START = 1
    const val END = 2
    const val ALL = START or END
}

fun settingsShapeState(
    index: Int,
    count: Int,
): Int {
    var flags = 0
    if (index == 0) flags = flags or SettingsShapeState.START
    if (index == count - 1) flags = flags or SettingsShapeState.END
    return flags
}

@Composable
fun settingsRowShape(shapeState: Int): CornerBasedShape {
    val large = MaterialTheme.shapes.large
    val inner = CornerSize(RowTokens.RowInnerCornerSize)
    return when (shapeState) {
        SettingsShapeState.START -> {
            large.copy(bottomStart = inner, bottomEnd = inner)
        }

        SettingsShapeState.CENTER -> {
            large.copy(
                topStart = inner,
                topEnd = inner,
                bottomStart = inner,
                bottomEnd = inner,
            )
        }

        SettingsShapeState.END -> {
            large.copy(topStart = inner, topEnd = inner)
        }

        else -> {
            large
        }
    }
}
