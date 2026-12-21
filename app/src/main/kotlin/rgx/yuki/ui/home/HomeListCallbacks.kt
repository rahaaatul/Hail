package rgx.yuki.ui.home

import rgx.yuki.YukiAppInfo

/** App interaction callbacks for [HomeSegmentedList] (bundled to keep its parameter list short). */
data class HomeListCallbacks(
    val onAppClick: (YukiAppInfo) -> Unit,
    val onAppLongClick: (YukiAppInfo) -> Unit,
    val onAppTrailingClick: (YukiAppInfo) -> Unit,
)
