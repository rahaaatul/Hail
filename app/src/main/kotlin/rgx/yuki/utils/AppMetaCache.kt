package rgx.yuki.utils

import android.content.pm.ApplicationInfo
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.db.SupportSQLiteDatabase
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

    // Named so the migration versions read as a version pair rather than two bare integers.
    private const val DB_VERSION_1 = 1
    private const val DB_VERSION_2 = 2
    private const val DB_VERSION_3 = 3
    private const val DB_VERSION_4 = 4
    private const val DB_VERSION_5 = 5
    private const val DB_VERSION_6 = 6
    private const val DB_VERSION_7 = 7
    private const val DB_VERSION_8 = 8
    private const val DB_VERSION_9 = 9

    // Tests swap in an in-memory database; production always uses the builder below.
    private var databaseOverride: AppMetadataDatabase? = null

    // Foreign keys are declared in the schema but SQLite enforces them only when PRAGMA
    // foreign_keys = ON is executed on each connection. Run it idempotently in onOpen so the
    // production database enforces FK constraints without changing any schema or migration.
    private val foreignKeyCallback =
        object : RoomDatabase.Callback() {
            override suspend fun onOpen(db: androidx.sqlite.SQLiteConnection) {
                db.prepare("PRAGMA foreign_keys = ON").use { it.step() }
            }
        }

    // Exposed so the UI can warn the user when the database file was quarantined due to
    // physical corruption and prompt a restore from backup. Never silently starts blank.
    private val _databaseQuarantined = MutableStateFlow(false)
    val databaseQuarantined: StateFlow<Boolean> = _databaseQuarantined

    private val _quarantinedFilePath = MutableStateFlow<String?>(null)
    val quarantinedFilePath: StateFlow<String?> = _quarantinedFilePath

    private val _quarantinedTimestamp = MutableStateFlow<Long?>(null)
    val quarantinedTimestamp: StateFlow<Long?> = _quarantinedTimestamp

    /**
     * Clears the quarantine flags after the user has acknowledged the warning (e.g., after
     * restoring from backup or dismissing the notice).
     */
    val acknowledgeQuarantine: () -> Unit = {
        _databaseQuarantined.value = false
        _quarantinedFilePath.value = null
        _quarantinedTimestamp.value = null
    }
    private val databaseLock = Any()
    private var databaseInstance: AppMetadataDatabase? = null

    internal fun database(): AppMetadataDatabase {
        databaseOverride?.let { return it }
        return synchronized(databaseLock) {
            databaseInstance ?: run {
                val buildDb: () -> AppMetadataDatabase = {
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
                            MIGRATION_8_9,
                        ).setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
                        .addCallback(foreignKeyCallback)
                        .build()
                }
                val db = buildDb()
                // Force open and run a lightweight integrity check so physical corruption is
                // detected at startup rather than surfacing as a crash mid-query.
                val integrity = DatabaseIntegrity.check(db)
                val result =
                    if (integrity is IntegrityResult.Corrupt) {
                        val quarantined = DatabaseIntegrity.quarantine(db, "app_metadata.db")
                        if (quarantined != null) {
                            _quarantinedFilePath.value = quarantined.first
                            _quarantinedTimestamp.value = quarantined.second
                        }
                        _databaseQuarantined.value = true
                        integrity.cause?.let { android.util.Log.e("AppMetaCache", "Database corrupt; quarantined", it) }
                            ?: android.util.Log.e("AppMetaCache", "Database corrupt (quick_check failed); quarantined")
                        buildDb()
                    } else {
                        db
                    }
                databaseInstance = result
                result
            }
        }
    }

    internal fun useDatabaseForTest(database: AppMetadataDatabase?) {
        databaseOverride = database
        synchronized(databaseLock) { databaseInstance = null }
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

    private val MIGRATION_1_2 =
        object : Migration(DB_VERSION_1, DB_VERSION_2) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE app_metadata ADD COLUMN installed INTEGER NOT NULL DEFAULT 0")
            }
        }

    private val MIGRATION_2_3 =
        object : Migration(DB_VERSION_2, DB_VERSION_3) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS actions (id TEXT NOT NULL, launchPackage TEXT NOT NULL, PRIMARY KEY(id))",
                )
                connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS action_dependencies (" +
                        "actionId TEXT NOT NULL, packageName TEXT NOT NULL, ordering INTEGER NOT NULL, " +
                        "PRIMARY KEY(actionId, packageName), " +
                        "FOREIGN KEY(actionId) REFERENCES actions(id) ON UPDATE NO ACTION ON DELETE CASCADE)",
                )
            }
        }

    private val MIGRATION_3_4 =
        object : Migration(DB_VERSION_3, DB_VERSION_4) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL("DROP INDEX IF EXISTS index_action_dependencies_actionId")
            }
        }

    private val MIGRATION_4_5 =
        object : Migration(DB_VERSION_4, DB_VERSION_5) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE app_metadata ADD COLUMN frozen INTEGER NOT NULL DEFAULT 0")
            }
        }

    private val MIGRATION_5_6 =
        object : Migration(DB_VERSION_5, DB_VERSION_6) {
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

    private const val CREATE_THEME_SETTINGS_SQL =
        "CREATE TABLE IF NOT EXISTS theme_settings (" +
            "id INTEGER NOT NULL, " +
            "themeSchemeIndex INTEGER NOT NULL, " +
            "themePaletteIndex INTEGER NOT NULL, " +
            "themeSeedColor INTEGER NOT NULL, " +
            "themeSpecVersion INTEGER NOT NULL, " +
            "themeDynamic INTEGER NOT NULL, " +
            "themeContrastLevel INTEGER NOT NULL, " +
            "themeAnimationSpeed INTEGER NOT NULL, " +
            "PRIMARY KEY(id))"

    private const val CREATE_FILTER_SETTINGS_SQL =
        "CREATE TABLE IF NOT EXISTS filter_settings (" +
            "id INTEGER NOT NULL, " +
            "filterUserApps INTEGER NOT NULL, " +
            "filterSystemApps INTEGER NOT NULL, " +
            "filterEnabledApps INTEGER NOT NULL, " +
            "filterDisabledApps INTEGER NOT NULL, " +
            "filterSuspendedApps INTEGER NOT NULL, " +
            "filterHiddenApps INTEGER NOT NULL, " +
            "filterStoppedApps INTEGER NOT NULL, " +
            "filterUninstalledApps INTEGER NOT NULL, " +
            "PRIMARY KEY(id))"

    private const val CREATE_APPEARANCE_SETTINGS_SQL =
        "CREATE TABLE IF NOT EXISTS appearance_settings (" +
            "id INTEGER NOT NULL, " +
            "appTheme TEXT NOT NULL, " +
            "iconPack TEXT NOT NULL, " +
            "grayscaleIcon INTEGER NOT NULL, " +
            "hideSectionHeaders INTEGER NOT NULL, " +
            "compactIcon INTEGER NOT NULL, " +
            "synthesizeAdaptiveIcons INTEGER NOT NULL, " +
            "homeFontSize REAL NOT NULL, " +
            "workingMode TEXT NOT NULL, " +
            "biometricLogin INTEGER NOT NULL, " +
            "tileAction TEXT NOT NULL, " +
            "dynamicShortcutAction TEXT NOT NULL, " +
            "autoFreezeAfterLock INTEGER NOT NULL, " +
            "autoFreezeDelay REAL NOT NULL, " +
            "skipWhileCharging INTEGER NOT NULL, " +
            "skipForegroundApp INTEGER NOT NULL, " +
            "skipNotifyingApp INTEGER NOT NULL, " +
            "settingsMigratedFromSp INTEGER NOT NULL, " +
            "fuzzySearch INTEGER NOT NULL, " +
            "nineKeySearch INTEGER NOT NULL, " +
            "font TEXT NOT NULL, " +
            "PRIMARY KEY(id))"

    private const val CREATE_SORT_PROFILE_SQL =
        "CREATE TABLE IF NOT EXISTS sort_profile (" +
            "id INTEGER NOT NULL, " +
            "sortBy TEXT NOT NULL, " +
            "PRIMARY KEY(id))"

    private const val CREATE_SORT_DIRECTION_SQL =
        "CREATE TABLE IF NOT EXISTS sort_direction (" +
            "profileId INTEGER NOT NULL, " +
            "field TEXT NOT NULL, " +
            "ascending INTEGER NOT NULL, " +
            "PRIMARY KEY(profileId, field), " +
            "FOREIGN KEY(profileId) REFERENCES sort_profile(id) ON UPDATE NO ACTION ON DELETE CASCADE)"

    internal val MIGRATION_8_9 =
        object : Migration(DB_VERSION_8, DB_VERSION_9) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(CREATE_THEME_SETTINGS_SQL)
                connection.execSQL(CREATE_FILTER_SETTINGS_SQL)
                connection.execSQL(CREATE_APPEARANCE_SETTINGS_SQL)
                connection.execSQL(CREATE_SORT_PROFILE_SQL)
                connection.execSQL(CREATE_SORT_DIRECTION_SQL)
            }
        }
}
