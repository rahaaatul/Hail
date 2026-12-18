package com.aistra.hail.ui.home

/** Host actions for [HomeOverflowSheet]'s import/export rows (clipboard/host wiring is T11). */
data class HomeOverflowCallbacks(
    val onImportFromClipboard: () -> Unit,
    val onImportFrozen: () -> Unit,
    val onExportVisible: () -> Unit,
    val onExportAll: () -> Unit,
)
