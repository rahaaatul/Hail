package rgx.yuki.ui.actions

import android.content.pm.ApplicationInfo
import rgx.yuki.utils.AppMetaCache

internal fun filterPickerApps(
    apps: List<ApplicationInfo>,
    query: String,
    exclude: Set<String>,
): List<ApplicationInfo> {
    val q = query.trim().lowercase()
    return apps.filter { info ->
        if (info.packageName in exclude) {
            false
        } else if (q.isEmpty()) {
            true
        } else {
            AppMetaCache.displayName(info.packageName).lowercase().contains(q) ||
                info.packageName.lowercase().contains(q)
        }
    }
}

internal fun sortPickerApps(
    apps: List<ApplicationInfo>,
    selected: Set<String>,
): List<ApplicationInfo> =
    apps.sortedWith(
        compareByDescending<ApplicationInfo> { it.packageName in selected }
            .thenBy { AppMetaCache.displayName(it.packageName).lowercase() },
    )

internal fun commitPickerDraft(
    ui: ActionsUiState,
    selected: Set<String>,
) {
    when (ui.pickerTarget) {
        is PickerTarget.Single -> ui.editorLaunch = selected.firstOrNull() ?: ""
        is PickerTarget.Multi -> ui.editorUnfreeze = selected.toList()
        null -> Unit
    }
    ui.draftSelectedApps.clear()
    ui.pickerTarget = null
}
