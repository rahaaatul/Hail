package com.aistra.hail.ui.home

import android.content.pm.ApplicationInfo
import com.aistra.hail.app.AppInfo
import com.aistra.hail.app.HailData
import com.aistra.hail.app.HailSettings
import com.aistra.hail.app.SettingsData
import com.aistra.hail.ui.apps.StatusFilter
import com.aistra.hail.ui.apps.matchesStatusFilter
import com.aistra.hail.utils.AppMetaCache
import com.aistra.hail.utils.NameComparator
import java.text.Collator
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

/**
 * Pure section bucketing for the Home list (T4). No Android/UI dependencies beyond
 * [AppInfo]/settings values, so every function is directly unit-testable.
 *
 * Layout: pinned section first (when non-empty), then sort-mode buckets built from ALL
 * filtered apps — pinned apps are duplicated into their bucket (T7 pinned duplication);
 * item keys stay unique via the `-pinned` suffix on the pinned copy.
 */
internal object HomeSectionBuilder {
    internal fun displayName(app: AppInfo): String = app.name.takeIf { it.isNotBlank() } ?: app.packageName

    internal fun buildSections(
        apps: List<AppInfo>,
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
                            entry.state != AppInfo.State.UNINSTALLED &&
                            entry.state != AppInfo.State.NOT_FOUND
                    ) ||
                    (keepUninstalled && entry.state == AppInfo.State.UNINSTALLED)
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
                HailData.SORT_NAME -> buildNameSections(installedApps, settings)
                HailData.SORT_INSTALL -> buildDaySections(installedApps, settings, install = true)
                HailData.SORT_UPDATE -> buildDaySections(installedApps, settings, install = false)
                else -> singleUnbucketedSection(installedApps, settings)
            }
        return listOfNotNull(pinnedSection) + bucketSections
    }

    private fun buildNameSections(
        apps: List<AppInfo>,
        settings: SettingsData,
    ): List<HomeUiState.Section> {
        val descending = settings.sortDirections[HailData.SORT_NAME] == false
        val collator = Collator.getInstance(Locale.getDefault())
        collator.strength = Collator.PRIMARY
        val groups = LinkedHashMap<String, MutableList<AppInfo>>()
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
        apps: List<AppInfo>,
        settings: SettingsData,
        install: Boolean,
    ): List<HomeUiState.Section> {
        val sortKey = if (install) HailData.SORT_INSTALL else HailData.SORT_UPDATE
        val prefix = if (install) "install" else "update"
        val descending = settings.sortDirections[sortKey] == false
        val groups = LinkedHashMap<String, MutableList<AppInfo>>()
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
        apps: List<AppInfo>,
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
        apps: List<AppInfo>,
        tagId: Int?,
        query: String,
    ): List<AppInfo> {
        val statusFilter =
            StatusFilter(
                enabled = HailSettings.filterEnabledApps,
                disabled = HailSettings.filterDisabledApps,
                suspended = HailSettings.filterSuspendedApps,
                hidden = HailSettings.filterHiddenApps,
                stopped = HailSettings.filterStoppedApps,
                uninstalled = HailSettings.filterUninstalledApps,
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
                (HailSettings.filterUserApps && !isSystemApp) ||
                    (HailSettings.filterSystemApps && isSystemApp)
            val statusOk =
                matchesStatusFilter(app.state, metadata?.enabled, isSystemApp, statusFilter)
            tagOk && queryOk && typeOk && statusOk
        }
    }
}
