package com.aistra.hail.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistra.hail.R
import com.aistra.hail.app.HailData
import com.aistra.hail.ui.icons.Check

/**
 * Horizontal tag-chip row for the Home screen (T6): "All" plus one chip per
 * [HailData.tags] entry, each showing its app count from the ViewModel
 * (`uiState.tagCounts`, null key = All). Clicking a chip calls
 * `viewModel.selectTag(name)` (null for All).
 */
@Composable
fun HomeTagChips(
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedTag = uiState.tag

    LazyRow(
        modifier = modifier.height(48.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        item(key = "all") {
            TagChip(
                label = stringResource(R.string.filter_all_apps),
                selected = selectedTag == null,
                count = uiState.tagCounts[null] ?: 0,
                onClick = { viewModel.selectTag(null) },
            )
        }
        items(HailData.tags, key = { it.second }) { tag ->
            TagChip(
                label = tag.first,
                selected = selectedTag == tag.first,
                count = uiState.tagCounts[tag.first] ?: 0,
                onClick = { viewModel.selectTag(tag.first) },
            )
        }
    }
}

@Composable
private fun TagChip(
    label: String,
    selected: Boolean,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        label = {
            Text(text = "$label ($count)")
        },
        leadingIcon = {
            if (selected) {
                Icon(
                    imageVector = Check,
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize),
                )
            }
        },
        shapes = FilterChipDefaults.shapes(),
        colors =
            FilterChipDefaults.filterChipColors(
                containerColor = Color.Transparent,
            ),
        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selected),
    )
}
