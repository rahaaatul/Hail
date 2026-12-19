package com.aistra.hail.ui.home

import com.aistra.hail.app.AppInfo

/** App interaction callbacks for [HomeSegmentedList] (bundled to keep its parameter list short). */
data class HomeListCallbacks(
    val onAppClick: (AppInfo) -> Unit,
    val onAppLongClick: (AppInfo) -> Unit,
    val onAppTrailingClick: (AppInfo) -> Unit,
)
