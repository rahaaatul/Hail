package rgx.yuki.ui.home

import rgx.yuki.AppInfo

/** App interaction callbacks for [HomeSegmentedList] (bundled to keep its parameter list short). */
data class HomeListCallbacks(
    val onAppClick: (AppInfo) -> Unit,
    val onAppLongClick: (AppInfo) -> Unit,
    val onAppTrailingClick: (AppInfo) -> Unit,
)
