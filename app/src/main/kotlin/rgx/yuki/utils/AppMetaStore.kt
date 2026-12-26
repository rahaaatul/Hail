package rgx.yuki.utils

import android.content.pm.ApplicationInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import rgx.yuki.YukiApp

/**
 * Persistence and cache maintenance for [AppMetaCache].
 *
 * Owns the writes that touch Room and the invalidation flows, leaving [AppMetaCache] the public
 * read/ensure surface and the in-memory state holders.
 */
internal object AppMetaStore {
    internal fun cachedApplications(): List<ApplicationInfo> = AppMetaCache.installedApplications.values.toList()

    internal fun loadDatabaseIntoCache() {
        runCatching {
            val quarantined = mutableListOf<AppMetaState.EntryCorruption>()
            AppMetaCache.database().appMetadataDao().loadAll().forEach { entity ->
                val outcome = AppMetaState.toEntry(entity)
                if (outcome.corruption != null) {
                    // Corrupt row is skipped (not coerced); the raw row stays in Room untouched.
                    quarantined += outcome.corruption
                } else {
                    AppMetaCache.cache[entity.packageName] = outcome.entry
                }
            }
            if (quarantined.isNotEmpty()) {
                quarantined.forEach { corruption ->
                    android.util.Log.e(
                        "Quarantine",
                        "skipping app_metadata row ${corruption.packageName}: " +
                            corruption.fields.joinToString { "${it.field}=${it.reason}" },
                    )
                }
            }
            AppMetaCache.revisionState.value++
        }.onFailure { }
    }

    internal fun persist() {
        runCatching {
            AppMetaCache.database().appMetadataDao().upsertAll(AppMetaCache.cache.values.map { AppMetaState.toEntity(it) })
        }.onFailure { }
    }

    internal fun clearAndRebuild(): Job =
        AppMetaCache.scope.launch {
            AppMetaCache.cache.clear()
            AppMetaCache.packageLocks.clear()
            AppMetaCache.database().appMetadataDao().deleteAll()
            AppMetaCache.revisionState.value++
            val applicationInfo = Packages.getInstalledApplications()
            val installedPackages = applicationInfo.mapTo(HashSet()) { it.packageName }
            applicationInfo
                .map { info ->
                    async { AppMetaCache.labelLoadPermits.withPermit { AppMetaCache.loadIfStale(info.packageName, info) } }
                }.awaitAll()
            val toRemove = AppMetaCache.packageLocks.keys.filterNot { it in installedPackages }
            toRemove.forEach { AppMetaCache.packageLocks.remove(it) }
            AppMetaStore.persist()
            AppIconCache.prefetch(YukiApp.app, applicationInfo)
        }

    internal fun invalidateState(packageNames: Collection<String>) {
        AppMetaCache.scope.launch {
            val changed =
                withContext(Dispatchers.IO) {
                    packageNames.mapNotNull { packageName ->
                        val info = Packages.getApplicationInfoOrNull(packageName)
                        AppMetaCache.cache.computeIfPresent(packageName) { _, entry ->
                            entry.withFreshState(info)
                        }
                    }
                }
            if (changed.isNotEmpty()) runCatching { AppMetaCache.database().appMetadataDao().upsertAll(changed.map { AppMetaState.toEntity(it) }) }.onFailure { }
            AppMetaCache.revisionState.value++
        }
    }

    internal fun invalidatePackage(packageName: String) {
        AppMetaCache.scope.launch {
            withContext(Dispatchers.IO) {
                val info = Packages.getApplicationInfoOrNull(packageName)
                if (info == null) {
                    AppMetaCache.installedApplications.remove(packageName)
                } else {
                    AppMetaCache.installedApplications[packageName] = info
                }
                AppMetaCache.labelLoadPermits.withPermit { AppMetaCache.loadIfStale(packageName, info) }
                // The icon memory LRU is keyed only by package/user/size, so a reinstall would
                // keep serving the "missing APK" icon; the disk key already carries the signature.
                AppIconCache.invalidate(packageName)
                // Persist the single re-derived row: a process death must not resurrect the stale
                // Room entry for a package that was uninstalled or changed while we were stopped.
                AppMetaCache.cache[packageName]?.let { entry ->
                    runCatching { AppMetaCache.database().appMetadataDao().upsertAll(listOf(AppMetaState.toEntity(entry))) }.onFailure { }
                }
            }
        }
    }
}
