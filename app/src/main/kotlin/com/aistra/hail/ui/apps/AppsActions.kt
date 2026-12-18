package com.aistra.hail.ui.apps

import android.content.pm.ApplicationInfo

/** Per-app action callbacks for the Apps list screen. */
data class AppsActions(
    val onToggleChecked: (packageName: String, checked: Boolean) -> Unit,
    val onAction: (info: ApplicationInfo, action: AppAction) -> Unit,
    val onCopyText: (text: String) -> Unit,
    val onExtractApk: (info: ApplicationInfo) -> Unit,
)
