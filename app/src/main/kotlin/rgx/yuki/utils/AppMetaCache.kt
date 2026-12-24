package rgx.yuki.utils

import android.content.pm.ApplicationInfo
import androidx.room3.Room
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import rgx.yuki.YukiApp
import rgx.yuki.YukiAppInfo
import java.io.File
import java.util.concurrent.ConcurrentHashMap

object AppMetaCache {
    data class Entry(
        val packageName: String,
        val name: String,
        val isSystemApp: Boolean,
        val firstInstallTime: Long,
        val lastUpdateTime: Long,
        val flags: Int,
        val enabled: Boolean,
        val installed: Boolean,
        val state: YukiAppInfo.State,
        val sourceSignature: String,
    )

    internal val cache = ConcurrentHashMap<String, Entry>()
    internal val installedApplications = ConcurrentHashMap<String, ApplicationInfo>()
    internal val packageLocks = ConcurrentHashMap<String, Mutex>()

    // loadLabel() loads each app's APK resources while holding the process-wide
    // ResourcesManager lock. Fanning out one coroutine per app (100+) starves the main
    // thread on a configuration change and triggers ANRs, so cap how many load at once.
    private const val LABEL_LOAD_CONCURRENCY = 4
    internal val labelLoadPermits = Semaphore(LABEL_LOAD_CONCURRENCY)

    // A cache-ready gate that never completes must not hang prefetch indefinitely.
    private const val CACHE_READY_TIMEOUT_MS = 5_000L

    // Tests swap in an in-memory database; production always uses the lazy builder below.
    private var databaseOverride: AppMetadataDatabase? = null

    private val databaseDelegate by lazy {
        Room
            .databaseBuilder(YukiApp.app, AppMetadataDatabase::class.java, "app_metadata.db")
            .fallbackToDestructiveMigration()
            .build()
    }

    internal fun database(): AppMetadataDatabase = databaseOverride ?: databaseDelegate

    internal fun useDatabaseForTest(database: AppMetadataDatabase?) {
        databaseOverride = database
    }

    internal val scope = YukiApp.app.applicationScope
    internal val revisionState = MutableStateFlow(0L)
    val revision: StateFlow<Long> = revisionState

    private val cacheReadyDeferred = CompletableDeferred<Unit>()

    /**
     * Completes once Room has been read into the in-memory cache. The UI awaits this before the
     * first render so it paints from cache instead of falling back to PackageManager.
     */
    val cacheReady: Deferred<Unit> = cacheReadyDeferred

    fun get(packageName: String): Entry? = cache[packageName]

    /**
     * The best available display name for [packageName].
     *
     * A broken install record can cache the application class name (or the package name itself) as
     * its label, which renders as a developer-facing string. Fall back to the package name in that
     * case so the row stays readable.
     */
    fun displayName(packageName: String): String {
        val name = get(packageName)?.name ?: return packageName
        return name.takeIf { it.isNotBlank() && it != packageName && !it.startsWith("$packageName.") }
            ?: packageName
    }

    fun warmUp(): Job =
        scope.launch {
            AppMetaStore.loadDatabaseIntoCache()
            cacheReadyDeferred.complete(Unit)
            prefetch(Packages.getInstalledApplications()).join()
        }

    fun prefetch(applicationInfo: Collection<ApplicationInfo>): Job =
        scope.launch {
            // A timeout means the cache is not ready yet: proceed to load from PackageManager.
            withTimeoutOrNull(CACHE_READY_TIMEOUT_MS) { cacheReady.await() }
            val newPackageMap = applicationInfo.associateBy { it.packageName }
            newPackageMap.forEach { (packageName, info) ->
                installedApplications[packageName] = info
            }
            val toRemove = installedApplications.keys.filterNot { it in newPackageMap.keys }
            toRemove.forEach { installedApplications.remove(it) }
            applicationInfo
                .map { info ->
                    async { labelLoadPermits.withPermit { loadIfStale(info.packageName, info) } }
                }.awaitAll()
            val toRemoveLocks = packageLocks.keys.filterNot { it in newPackageMap.keys }
            toRemoveLocks.forEach { packageLocks.remove(it) }
            val removed = cache.keys.filterNot { it in newPackageMap.keys }
            removed.forEach { packageName ->
                cache.computeIfPresent(packageName) { _, entry ->
                    entry.copy(installed = false, state = YukiAppInfo.State.NOT_FOUND)
                }
            }
            if (removed.isNotEmpty()) revisionState.value++
            AppMetaStore.persist()
            AppIconCache.prefetch(YukiApp.app, applicationInfo)
        }

    /**
     * Lazily hydrate a single app's metadata, called from the grid as rows become visible.
     *
     * Keeps the first paint cheap: rows already served from the Room cache resolve immediately,
     * while rows whose cache entry is missing load their label off the main thread. Callers sit on
     * the main thread, so the work is forced onto IO where loadLabel() and lastModified() belong.
     * The ApplicationInfo is deliberately not taken from the caller: cache-derived lists carry a
     * synthetic instance, and deriving state from it would misreport hidden and disabled apps.
     */
    suspend fun ensureLoaded(packageName: String) {
        withContext(Dispatchers.IO) {
            labelLoadPermits.withPermit { loadIfStale(packageName) }
        }
    }

    suspend fun getInstalledApplicationsCacheFirst(forceRefresh: Boolean = false): List<ApplicationInfo> {
        AppMetaStore.cachedApplications().takeIf { it.isNotEmpty() && !forceRefresh }?.let { return it }
        val refreshed = withContext(Dispatchers.IO) { Packages.getInstalledApplications() }
        // State is re-derived asynchronously; callers render UNKNOWN until the revision bumps.
        prefetch(refreshed)
        return refreshed
    }

    fun prefetchPackages(packageNames: Collection<String>): Job =
        scope.launch {
            packageNames
                .map { packageName ->
                    async { labelLoadPermits.withPermit { loadIfStale(packageName) } }
                }.awaitAll()
            AppMetaStore.persist()
        }

    internal suspend fun loadIfStale(
        packageName: String,
        knownInfo: ApplicationInfo? = null,
    ) {
        val lock = packageLocks.getOrPut(packageName) { Mutex() }
        lock.withLock {
            val info = knownInfo ?: Packages.getApplicationInfoOrNull(packageName)
            val packageInfo = Packages.getUnhiddenPackageInfoOrNull(packageName)
            val sourceSignature =
                listOf(
                    info?.sourceDir,
                    info?.sourceDir?.let { File(it).lastModified() },
                    packageInfo?.lastUpdateTime,
                ).joinToString(":")
            val current = cache[packageName]
            if (info != null && current?.sourceSignature == sourceSignature) {
                val updated = current.withFreshState(info)
                if (updated != current) {
                    cache[packageName] = updated
                    revisionState.value++
                }
                return
            }

            val entry =
                if (info == null) {
                    current?.copy(installed = false, state = YukiAppInfo.State.NOT_FOUND)
                } else {
                    AppMetaCache.Entry(
                        packageName = packageName,
                        name = info.loadLabel(YukiApp.app.packageManager).toString(),
                        isSystemApp = info.flags and ApplicationInfo.FLAG_SYSTEM != 0,
                        firstInstallTime = packageInfo?.firstInstallTime ?: 0L,
                        lastUpdateTime = packageInfo?.lastUpdateTime ?: 0L,
                        flags = info.flags,
                        enabled = info.enabled,
                        installed = AppMetaState.installedFrom(info),
                        state = AppMetaState.stateFrom(info),
                        sourceSignature = sourceSignature,
                    )
                }
            if (entry == null) cache.remove(packageName) else cache[packageName] = entry
            revisionState.value++
        }
    }
}
