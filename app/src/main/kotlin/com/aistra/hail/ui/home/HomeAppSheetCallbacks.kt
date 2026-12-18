package com.aistra.hail.ui.home

/** Host actions for [HomeAppSheet] rows (freeze/pin go through the ViewModel in the sheet itself). */
data class HomeAppSheetCallbacks(
    val onTag: () -> Unit,
    val onRemove: () -> Unit,
    val onCreateShortcut: () -> Unit,
    val onAppInfo: () -> Unit,
    val onExportClipboard: () -> Unit,
    val onExportApk: () -> Unit,
)
