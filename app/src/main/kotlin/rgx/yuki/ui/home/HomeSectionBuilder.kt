package rgx.yuki.ui.home

import android.content.pm.ApplicationInfo
import rgx.yuki.YukiAppInfo
import rgx.yuki.YukiData
import rgx.yuki.ui.apps.StatusFilter
import rgx.yuki.ui.apps.matchesStatusFilter
import rgx.yuki.utils.AppMetaCache
import rgx.yuki.utils.NameComparator
import rgx.yuki.utils.SettingsData
import java.text.Collator
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

/**
 * Pure section bucketing for the Home list (T4). No Android/UI dependencies beyond
 * [YukiAppInfo]/settings values, so every function is directly unit-testable.
 *
 * Layout: pinned section first (when non-empty), then sort-mode buckets built from ALL
 * filtered apps — pinned apps are duplicated into their bucket (T7 pinned duplication);
 * item keys stay unique via the `-pinned` suffix on the pinned copy.
 */
internal object HomeSectionBuilder {
    internal fun displayName(app: YukiAppInfo): String = app.name.takeIf { it.isNotBlank() } ?: app.packageName

    internal fun buildSections(
        apps: List<YukiAppInfo>,
        settings: SettingsData,
    ): List<HomeUiState.Section> {
        // Keep uninstalled apps only when the user opted into showing them (filterUninstalledApps);
        // otherwise drop them. Apps whose metadata is not loaded yet (null) are kept so the
        // first paint does not drop apps before AppMetaCache has finished hydrating.
        val keepUninstalled = settings.filterUninstalledApps
        val installedApps =
            apps.filter { app ->
                val entry = AppMetaCache.get(app.packageName)
                entry == null ||
                    (
                        entry.installed &&
                            entry.state != YukiAppInfo.State.UNINSTALLED &&
                            entry.state != YukiAppInfo.State.NOT_FOUND
                    ) ||
                    (keepUninstalled && entry.state == YukiAppInfo.State.UNINSTALLED)
            }
        val pinnedApps = installedApps.filter { it.pinned }
        val pinnedSection =
            if (pinnedApps.isEmpty()) {
                null
            } else {
                HomeUiState.Section(
                    key = "pinned-section",
                    items =
                        pinnedApps.map { app ->
                            HomeUiState.Section.Item(
                                key = "${app.packageName}-pinned",
                                appInfo = app,
                                isPinned = true,
                            )
                        },
                    showHeader = false,
                )
            }
        val bucketSections =
            when (settings.sortBy) {
                YukiData.SORT_NAME -> buildNameSections(installedApps, settings)
                YukiData.SORT_INSTALL -> buildDaySections(installedApps, settings, install = true)
                YukiData.SORT_UPDATE -> buildDaySections(installedApps, settings, install = false)
                else -> singleUnbucketedSection(installedApps, settings)
            }
        return listOfNotNull(pinnedSection) + bucketSections
    }

    private fun buildNameSections(
        apps: List<YukiAppInfo>,
        settings: SettingsData,
    ): List<HomeUiState.Section> {
        val descending = settings.sortDirections[YukiData.SORT_NAME] == false
        val collator = Collator.getInstance(Locale.getDefault())
        collator.strength = Collator.PRIMARY
        val groups = LinkedHashMap<String, MutableList<YukiAppInfo>>()
        for (app in apps) {
            val first = displayName(app).firstOrNull()
            val letter =
                if (first != null && first.isLetter()) {
                    first.toString().uppercase(Locale.getDefault())
                } else {
                    "#"
                }
            groups.getOrPut(letter) { mutableListOf() }.add(app)
        }
        val keys = groups.keys.sortedWith(collator).let { if (descending) it.reversed() else it }
        return keys.map { letter ->
            val sorted =
                groups.getValue(letter).sortedWith(NameComparator).let {
                    if (descending) it.reversed() else it
                }
            HomeUiState.Section(
                key = "$letter-section",
                items =
                    sorted.map { app ->
                        HomeUiState.Section.Item(
                            key = "${app.packageName}-$letter",
                            appInfo = app,
                            isPinned = app.pinned,
                        )
                    },
                showHeader = !settings.hideSectionHeaders,
            )
        }
    }

    private fun buildDaySections(
        apps: List<YukiAppInfo>,
        settings: SettingsData,
        install: Boolean,
    ): List<HomeUiState.Section> {
        val sortKey = if (install) YukiData.SORT_INSTALL else YukiData.SORT_UPDATE
        val prefix = if (install) "install" else "update"
        val descending = settings.sortDirections[sortKey] == false
        val groups = LinkedHashMap<String, MutableList<YukiAppInfo>>()
        for (app in apps) {
            val cached = AppMetaCache.get(app.packageName)
            val millis =
                if (install) {
                    cached?.firstInstallTime ?: 0L
                } else {
                    cached?.lastUpdateTime ?: 0L
                }
            val day =
                Instant
                    .ofEpochMilli(millis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                    .toString()
            groups.getOrPut(day) { mutableListOf() }.add(app)
        }
        val keys = groups.keys.sorted().let { if (descending) it.reversed() else it }
        return keys.map { day ->
            val sorted =
                groups.getValue(day).sortedWith(NameComparator).let {
                    if (descending) it.reversed() else it
                }
            HomeUiState.Section(
                key = "$prefix-$day-section",
                items =
                    sorted.map { app ->
                        HomeUiState.Section.Item(
                            key = "${app.packageName}-$prefix-$day",
                            appInfo = app,
                            isPinned = app.pinned,
                        )
                    },
                showHeader = !settings.hideSectionHeaders,
            )
        }
    }

    private fun singleUnbucketedSection(
        apps: List<YukiAppInfo>,
        settings: SettingsData,
    ): List<HomeUiState.Section> {
        val descending = settings.sortDirections[settings.sortBy] == false
        val sorted = apps.sortedWith(NameComparator).let { if (descending) it.reversed() else it }
        return listOf(
            HomeUiState.Section(
                key = "unbucketed-section",
                items =
                    sorted.map { app ->
                        HomeUiState.Section.Item(
                            key = "${app.packageName}-unbucketed",
                            appInfo = app,
                            isPinned = app.pinned,
                        )
                    },
                showHeader = !settings.hideSectionHeaders,
            ),
        )
    }

    internal fun filterHomeApps(
        apps: List<YukiAppInfo>,
        tagId: Int?,
        query: String,
        settings: SettingsData = SettingsData(),
    ): List<YukiAppInfo> {
        val statusFilter =
            StatusFilter(
                enabled = settings.filterEnabledApps,
                disabled = settings.filterDisabledApps,
                suspended = settings.filterSuspendedApps,
                hidden = settings.filterHiddenApps,
                stopped = settings.filterStoppedApps,
                uninstalled = settings.filterUninstalledApps,
            )
        return apps.filter { app ->
            val tagOk = tagId == null || app.tagIdList.contains(tagId)
            val queryOk =
                query.isEmpty() ||
                    displayName(app).contains(query, ignoreCase = true) ||
                    app.packageName.contains(query, ignoreCase = true)
            val metadata = AppMetaCache.get(app.packageName)
            val isSystemApp =
                metadata?.isSystemApp
                    ?: ((app.applicationInfo?.flags ?: 0) and ApplicationInfo.FLAG_SYSTEM == ApplicationInfo.FLAG_SYSTEM)
            val typeOk =
                (settings.filterUserApps && !isSystemApp) ||
                    (settings.filterSystemApps && isSystemApp)
            val statusOk =
                matchesStatusFilter(app.state, metadata?.enabled, isSystemApp, statusFilter)
            tagOk && queryOk && typeOk && statusOk
        }
    }
}
