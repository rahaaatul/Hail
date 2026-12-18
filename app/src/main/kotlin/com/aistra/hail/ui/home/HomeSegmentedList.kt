package com.aistra.hail.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Segmented app list for the Home screen (T7): a [LazyColumn] over
 * [HomeUiState.sections] with a [SectionHeader] per section (honoring C9 via
 * `showHeader`) and an [AppRow] per item. Item keys from the ViewModel are unique
 * across sections by construction (pinned copies carry the `-pinned` suffix, D5).
 * Selection mode (checkbox leading) is active while [HomeUiState.selection] is
 * non-empty.
 */
@Composable
fun HomeSegmentedList(
    uiState: HomeUiState,
    callbacks: HomeListCallbacks,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    state: LazyListState = rememberLazyListState(),
) {
    val selectionMode = uiState.selection.isNotEmpty()
    LazyColumn(
        modifier = modifier,
        state = state,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        uiState.sections.forEach { section ->
            item(key = "header-${section.key}") {
                SectionHeader(section = section)
            }
            itemsIndexed(section.items, key = { _, item -> item.key }) { index, item ->
                AppRow(
                    appInfo = item.appInfo,
                    callbacks =
                        AppRowCallbacks(
                            onClick = { callbacks.onAppClick(item.appInfo) },
                            onLongClick = { callbacks.onAppLongClick(item.appInfo) },
                            onTrailingClick = { callbacks.onAppTrailingClick(item.appInfo) },
                        ),
                    selected = item.appInfo.packageName in uiState.selection,
                    selectionMode = selectionMode,
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = section.items.size),
                )
            }
        }
    }
}
