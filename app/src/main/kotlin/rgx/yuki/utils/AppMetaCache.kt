package rgx.yuki.utils

import android.content.pm.ApplicationInfo
import androidx.room3.Room
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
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

    private val cache = ConcurrentHashMap<String, Entry>()
    private val installedApplications = ConcurrentHashMap<String, ApplicationInfo>()
    private val packageLocks = ConcurrentHashMap<String, Mutex>()

    // loadLabel() loads each app's APK resources while holding the process-wide
    // ResourcesManager lock. Fanning out one coroutine per app (100+) starves the main
    // thread on a configuration change and triggers ANRs, so cap how many load at once.
    private const val LABEL_LOAD_CONCURRENCY = 4
    private val labelLoadPermits = Semaphore(LABEL_LOAD_CONCURRENCY)

    // A cache-ready gate that never completes must not hang prefetch indefinitely.
    private const val CACHE_READY_TIMEOUT_MS = 5_000L

    // Named so the migration versions read as a version pair rather than two bare integers.
    private const val DB_VERSION_6 = 6
    private const val DB_VERSION_7 = 7
    private const val DB_VERSION_8 = 8

    // Tests swap in an in-memory database; production always uses the lazy builder below.
    private var databaseOverride: AppMetadataDatabase? = null

    private val databaseDelegate by lazy {
        Room
            .databaseBuilder(YukiApp.app, AppMetadataDatabase::class.java, "app_metadata.db")
            .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
                MIGRATION_6_7,
                MIGRATION_7_8,
            ).build()
    }

    private val database: AppMetadataDatabase get() = databaseOverride ?: databaseDelegate

    internal fun database(): AppMetadataDatabase = database

    internal fun useDatabaseForTest(database: AppMetadataDatabase?) {
        databaseOverride = database
    }

    private val scope = YukiApp.app.applicationScope
    private val revisionState = MutableStateFlow(0L)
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

    fun cachedApplications(): List<ApplicationInfo> = installedApplications.values.toList()

    private suspend fun loadDatabaseIntoCache() {
        runCatching {
            database.appMetadataDao().loadAll().forEach { entity ->
                cache[entity.packageName] = entity.toEntry()
            }
            revisionState.value++
        }
    }

    fun warmUp(): Job =
        scope.launch {
            loadDatabaseIntoCache()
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
            persist()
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
        cachedApplications().takeIf { it.isNotEmpty() && !forceRefresh }?.let { return it }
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
            persist()
        }

    fun clearAndRebuild(): Job =
        scope.launch {
            cache.clear()
            packageLocks.clear()
            database.appMetadataDao().deleteAll()
            revisionState.value++
            val applicationInfo = Packages.getInstalledApplications()
            val installedPackages = applicationInfo.mapTo(HashSet()) { it.packageName }
            applicationInfo
                .map { info ->
                    async { labelLoadPermits.withPermit { loadIfStale(info.packageName, info) } }
                }.awaitAll()
            val toRemove = packageLocks.keys.filterNot { it in installedPackages }
            toRemove.forEach { packageLocks.remove(it) }
            persist()
            AppIconCache.prefetch(YukiApp.app, applicationInfo)
        }

    /**
     * Re-derives the cached and persisted state of [packageNames] from PackageManager.
     *
     * Runs on [scope] because the binder queries must not block the caller, and writes the delta to
     * Room so the corrected state survives a process death.
     */
    fun invalidateState(packageNames: Collection<String>) {
        scope.launch {
            val changed =
                withContext(Dispatchers.IO) {
                    packageNames.mapNotNull { packageName ->
                        val info = Packages.getApplicationInfoOrNull(packageName)
                        cache.computeIfPresent(packageName) { _, entry ->
                            entry.withFreshState(info)
                        }
                    }
                }
            if (changed.isNotEmpty()) runCatching { database.appMetadataDao().upsertAll(changed.map { it.toEntity() }) }
            revisionState.value++
        }
    }

    /**
     * Targeted refresh for a single package after a package-change event (add/remove/enable/
     * disable/suspend/hide). Updates the installed-apps map and metadata cache, then bumps the
     * revision so the list re-filters. Unlike [invalidateState] this also re-derives the state
     * (including UNINSTALLED) and keeps [installedApplications] in sync.
     */
    fun invalidatePackage(packageName: String): Job =
        scope.launch {
            withContext(Dispatchers.IO) {
                val info = Packages.getApplicationInfoOrNull(packageName)
                if (info == null) {
                    installedApplications.remove(packageName)
                } else {
                    installedApplications[packageName] = info
                }
                labelLoadPermits.withPermit { loadIfStale(packageName, info) }
                // The icon memory LRU is keyed only by package/user/size, so a reinstall would
                // keep serving the "missing APK" icon; the disk key already carries the signature.
                AppIconCache.invalidate(packageName)
                // Persist the single re-derived row: a process death must not resurrect the stale
                // Room entry for a package that was uninstalled or changed while we were stopped.
                cache[packageName]?.let { entry ->
                    runCatching { database.appMetadataDao().upsertAll(listOf(entry.toEntity())) }
                }
            }
        }

    private suspend fun loadIfStale(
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
                    Entry(
                        packageName = packageName,
                        name = info.loadLabel(YukiApp.app.packageManager).toString(),
                        isSystemApp = info.flags and ApplicationInfo.FLAG_SYSTEM != 0,
                        firstInstallTime = packageInfo?.firstInstallTime ?: 0L,
                        lastUpdateTime = packageInfo?.lastUpdateTime ?: 0L,
                        flags = info.flags,
                        enabled = info.enabled,
                        installed = installedFrom(info),
                        state = stateFrom(info),
                        sourceSignature = sourceSignature,
                    )
                }
            if (entry == null) cache.remove(packageName) else cache[packageName] = entry
            revisionState.value++
        }
    }

    internal fun installedFrom(info: ApplicationInfo?): Boolean {
        // Mirrors Packages.isInstalled: a broken record keeps FLAG_INSTALLED but its APK is gone.
        return info != null &&
            info.flags and ApplicationInfo.FLAG_INSTALLED != 0 &&
            (info.sourceDir == null || File(info.sourceDir).exists())
    }

    /**
     * Re-derives every flag-derived field of an entry, including `enabled`.
     *
     * `state` alone cannot detect an enable/disable toggle: it does not change sourceDir, APK mtime
     * or lastUpdateTime, so the source signature still matches and a copy that only refreshes
     * state/installed would leave `enabled` stale forever.
     */
    internal fun Entry.withFreshState(info: ApplicationInfo?): Entry =
        copy(
            installed = installedFrom(info),
            state = stateFrom(info),
            enabled = info?.enabled ?: false,
        )

    internal fun stateFrom(info: ApplicationInfo?): YukiAppInfo.State {
        if (info == null) return YukiAppInfo.State.NOT_FOUND
        return when {
            !installedFrom(info) -> YukiAppInfo.State.UNINSTALLED
            isSuspended(info) -> YukiAppInfo.State.SUSPENDED
            isHidden(info) -> YukiAppInfo.State.HIDDEN
            isStopped(info) -> YukiAppInfo.State.STOPPED
            isDisabled(info) -> YukiAppInfo.State.DISABLED
            else -> YukiAppInfo.State.ENABLED
        }
    }

    // Packages.isApp* re-query PackageManager for each flag; derive the same checks from a single
    // already-fetched ApplicationInfo so one lookup serves the whole state.
    private fun isSuspended(info: ApplicationInfo): Boolean = Target.N && info.flags and ApplicationInfo.FLAG_SUSPENDED == ApplicationInfo.FLAG_SUSPENDED

    // privateFlags is @hide and absent on some ApplicationInfo instances (test doubles, future
    // platforms); a missing field means the hidden bit cannot be read, so treat it as not hidden.
    private fun isHidden(info: ApplicationInfo): Boolean =
        runCatching {
            (ApplicationInfo::class.java.getField("privateFlags").get(info) as Int) and 1 == 1
        }.getOrDefault(false)

    private fun isStopped(info: ApplicationInfo): Boolean = info.flags and ApplicationInfo.FLAG_STOPPED == ApplicationInfo.FLAG_STOPPED

    private fun isDisabled(info: ApplicationInfo): Boolean = info.enabled.not()

    private suspend fun persist() {
        runCatching {
            database.appMetadataDao().upsertAll(cache.values.map { it.toEntity() })
        }
    }

    private fun AppMetadataEntity.toEntry() =
        Entry(
            packageName = packageName,
            name = name,
            isSystemApp = systemApp,
            firstInstallTime = firstInstallTime,
            lastUpdateTime = lastUpdateTime,
            flags = flags,
            enabled = enabled,
            installed = installed,
            state = YukiAppInfo.State.values()[frozen.coerceIn(0, YukiAppInfo.State.values().size - 1)],
            sourceSignature = sourceSignature,
        )

    private fun Entry.toEntity() =
        AppMetadataEntity(
            packageName = packageName,
            name = name,
            systemApp = isSystemApp,
            firstInstallTime = firstInstallTime,
            lastUpdateTime = lastUpdateTime,
            flags = flags,
            enabled = enabled,
            installed = installed,
            frozen = state.ordinal,
            sourceSignature = sourceSignature,
        )

    private val MIGRATION_1_2 =
        object : Migration(1, 2) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE app_metadata ADD COLUMN installed INTEGER NOT NULL DEFAULT 0")
            }
        }

    private val MIGRATION_2_3 =
        object : Migration(2, 3) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS actions (id TEXT NOT NULL, launchPackage TEXT NOT NULL, PRIMARY KEY(id))",
                )
                connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS action_dependencies (actionId TEXT NOT NULL, packageName TEXT NOT NULL, ordering INTEGER NOT NULL, PRIMARY KEY(actionId, packageName), FOREIGN KEY(actionId) REFERENCES actions(id) ON UPDATE NO ACTION ON DELETE CASCADE)",
                )
            }
        }

    private val MIGRATION_3_4 =
        object : Migration(3, 4) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL("DROP INDEX IF EXISTS index_action_dependencies_actionId")
            }
        }

    private val MIGRATION_4_5 =
        object : Migration(4, 5) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE app_metadata ADD COLUMN frozen INTEGER NOT NULL DEFAULT 0")
            }
        }

    private val MIGRATION_5_6 =
        object : Migration(5, 6) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "CREATE TABLE app_metadata_new (" +
                        "packageName TEXT NOT NULL, " +
                        "name TEXT NOT NULL, " +
                        "systemApp INTEGER NOT NULL, " +
                        "firstInstallTime INTEGER NOT NULL, " +
                        "lastUpdateTime INTEGER NOT NULL, " +
                        "flags INTEGER NOT NULL, " +
                        "enabled INTEGER NOT NULL, " +
                        "installed INTEGER NOT NULL, " +
                        "frozen INTEGER NOT NULL DEFAULT 0, " +
                        "sourceSignature TEXT NOT NULL, " +
                        "PRIMARY KEY(packageName))",
                )
                connection.execSQL(
                    "INSERT INTO app_metadata_new " +
                        "SELECT packageName, COALESCE(name, ''), systemApp, firstInstallTime, " +
                        "lastUpdateTime, flags, enabled, installed, frozen, sourceSignature " +
                        "FROM app_metadata",
                )
                connection.execSQL(
                    "UPDATE app_metadata_new SET frozen = CASE frozen WHEN 1 THEN 2 ELSE 1 END",
                )
                connection.execSQL("DROP TABLE app_metadata")
                connection.execSQL("ALTER TABLE app_metadata_new RENAME TO app_metadata")
            }
        }

    internal val MIGRATION_6_7 =
        object : Migration(DB_VERSION_6, DB_VERSION_7) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS checked_apps (" +
                        "packageName TEXT NOT NULL, " +
                        "pinned INTEGER NOT NULL, " +
                        "whitelisted INTEGER NOT NULL, " +
                        "tagIds TEXT NOT NULL, " +
                        "PRIMARY KEY(packageName))",
                )
                connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS tags (" +
                        "id INTEGER NOT NULL, " +
                        "name TEXT NOT NULL, " +
                        "PRIMARY KEY(id))",
                )
                connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS state_flags (" +
                        "key TEXT NOT NULL, " +
                        "value INTEGER NOT NULL, " +
                        "PRIMARY KEY(key))",
                )
            }
        }

    internal val MIGRATION_7_8 =
        object : Migration(DB_VERSION_7, DB_VERSION_8) {
            override suspend fun migrate(connection: SQLiteConnection) {
                // The whitelisted flag is merged into pinned: an app that was whitelisted must stay
                // pinned so it is never auto-frozen. Recreate the table without the whitelisted
                // column, carrying the merged value across.
                connection.execSQL(
                    "CREATE TABLE checked_apps_new (" +
                        "packageName TEXT NOT NULL, " +
                        "pinned INTEGER NOT NULL, " +
                        "tagIds TEXT NOT NULL, " +
                        "PRIMARY KEY(packageName))",
                )
                connection.execSQL(
                    "INSERT INTO checked_apps_new (packageName, pinned, tagIds) " +
                        "SELECT packageName, pinned OR whitelisted, tagIds FROM checked_apps",
                )
                connection.execSQL("DROP TABLE checked_apps")
                connection.execSQL("ALTER TABLE checked_apps_new RENAME TO checked_apps")
            }
        }
}
