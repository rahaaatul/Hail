@file:Suppress("MatchingDeclarationName")

package rgx.yuki.ui.apps

import rgx.yuki.YukiAppInfo

internal data class StatusFilter(
    val enabled: Boolean,
    val disabled: Boolean,
    val suspended: Boolean,
    val hidden: Boolean,
    val stopped: Boolean,
    val uninstalled: Boolean,
)

internal fun matchesStatusFilter(
    status: YukiAppInfo.State?,
    enabled: Boolean?,
    isSystemApp: Boolean,
    filter: StatusFilter,
): Boolean {
    if (status == null || status == YukiAppInfo.State.UNKNOWN) return true
    return matchesKnownState(status, enabled, isSystemApp, filter)
}

private fun matchesKnownState(
    status: YukiAppInfo.State,
    enabled: Boolean?,
    isSystemApp: Boolean,
    filter: StatusFilter,
): Boolean =
    when (status) {
        // A user app cannot be reinstalled once its APK is gone, so it is hidden entirely; a
        // system app can come back with `pm install-existing` and is only shown on request.
        YukiAppInfo.State.UNINSTALLED -> {
            filter.uninstalled && isSystemApp
        }

        YukiAppInfo.State.NOT_FOUND -> {
            false
        }

        else -> {
            (filter.enabled && enabled == true) ||
                (filter.disabled && enabled == false) ||
                (filter.suspended && status == YukiAppInfo.State.SUSPENDED) ||
                (filter.hidden && status == YukiAppInfo.State.HIDDEN) ||
                (filter.stopped && status == YukiAppInfo.State.STOPPED)
        }
    }
