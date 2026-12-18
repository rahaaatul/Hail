@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.aistra.hail.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistra.hail.R
import com.aistra.hail.ui.icons.ExpandLess
import com.aistra.hail.ui.icons.ExpandMore

/** Horizontal scrolling icon-shortcut row at the top of Home sheets (T8 first row). */
@Composable
internal fun HomeShortcutRow(
    shortcuts: List<SheetShortcut>,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.space200)),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        items(shortcuts, key = { it.labelRes }) { shortcut ->
            Column(
                modifier =
                    Modifier
                        .width(76.dp)
                        .clickable(onClick = shortcut.onClick)
                        .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = shortcut.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(shortcut.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2,
                    textAlign = TextAlign.Center,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Divider between a Home sheet's shortcut row and its segmented list (T8 second row). */
@Composable
internal fun HomeSheetDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier =
            modifier.padding(
                horizontal = dimensionResource(R.dimen.space200),
                vertical = dimensionResource(R.dimen.space200),
            ),
    )
}

/** Segmented action list at the bottom of Home sheets (T8 third row). */
@Composable
internal fun HomeSegmentedSectionRows(
    rows: List<SheetSegmentedRow>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier.padding(
                start = dimensionResource(R.dimen.space200),
                end = dimensionResource(R.dimen.space200),
                bottom = dimensionResource(R.dimen.space200),
            ),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        rows.forEachIndexed { index, row ->
            SegmentedListItem(
                onClick = row.onClick,
                shapes = ListItemDefaults.segmentedShapes(index = index, count = rows.size),
                colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                leadingContent = {
                    Icon(
                        imageVector = row.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                },
                content = { Text(text = stringResource(row.labelRes), style = MaterialTheme.typography.bodyLarge) },
                trailingContent = {
                    row.expanded?.let { expanded ->
                        Icon(
                            imageVector = if (expanded) ExpandLess else ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                },
            )
        }
    }
}
