package com.aistra.hail.ui.home

import com.aistra.hail.app.AppInfo

/**
 * Immutable UI state for the Home screen (T4 + T6).
 *
 * [sections] are rendered top-to-bottom as a LazyColumn: the pinned section first
 * (when non-empty, with `showHeader = false` — its label is handled by T7 UI), then
 * sort-mode buckets in which pinned apps are duplicated (D5). Item and section keys are
 * stable and unique across sections for composite LazyColumn keys; [selection] is a
 * package-name set, so a duplicated app is still selected once.
 *
 * [tagCounts] maps tag name (or null for "All") to the number of checked apps
 * that have that tag in their tagIdList, computed from the UNFILTERED HailData.checkedList.
 */
data class HomeUiState(
    val sections: List<Section>,
    val selection: Set<String>,
    val query: String,
    val tag: String?,
    val sortBy: String,
    val sortDirections: Map<String, Boolean>,
    /** Maps tag name (null = "All") to app count from UNFILTERED checkedList. */
    val tagCounts: Map<String?, Int>,
) {
    data class Section(
        val key: String,
        val items: List<Item>,
        val showHeader: Boolean,
    ) {
        data class Item(
            val key: String,
            val appInfo: AppInfo,
            val isPinned: Boolean,
        )
    }
}
