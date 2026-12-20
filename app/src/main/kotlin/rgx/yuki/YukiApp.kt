package rgx.yuki

import android.app.Application
import android.app.UiModeManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.os.StrictMode
import android.os.UserHandle
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import rgx.yuki.AppManager
import rgx.yuki.DirtyDataUpdater
import rgx.yuki.SettingsDataStore
import rgx.yuki.YukiData
import rgx.yuki.YukiSettings
import rgx.yuki.migrateSettingsFromSharedPreferences
import rgx.yuki.services.AutoFreezeService
import rgx.yuki.utils.AppMetaCache
import rgx.yuki.utils.YukiDhizuku
import rgx.yuki.utils.YukiLog
import rgx.yuki.utils.YukiShell
import rgx.yuki.utils.YukiTarget

class YukiApp : Application() {
    override fun onCreate() {
        super.onCreate()
        app = this
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy
                    .Builder()
                    .detectAll()
                    .penaltyLog()
                    .build(),
            )
        }
        AppMetaCache.warmUp()
        YukiData.warmUp()
        // The one-time SharedPreferences import and the settings seed must complete before
        // anything below reads settings. YukiSettings.startSync() starts the DataStore collector
        // only after the seed, so a pre-migration emission cannot overwrite it, and the collector
        // below needs the seeded working mode so it does not fire a spurious shell restart.
        // withContext(Dispatchers.IO) moves the SharedPreferences/DataStore reads off the main
        // thread; runBlocking keeps the seed visible synchronously to the rest of onCreate.
        runBlocking {
            withContext(Dispatchers.IO) {
                migrateSettingsFromSharedPreferences()
                YukiSettings.seedSettings(SettingsDataStore.readSettings())
                YukiSettings.startSync()
            }
        }
        // Registered for the whole process lifetime so cache invalidation happens regardless of
        // which tab is visible (a data-only uninstall must disappear from Home even from Apps).
        (getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps)
            ?.registerCallback(launcherAppsCallback, Handler(Looper.getMainLooper()))
        DirtyDataUpdater.update(app)

        // Observe working_mode changes from Proto DataStore and sync root shell.
        applicationScope.launch {
            withContext(Dispatchers.Main) {
                var lastWorkingMode = YukiSettings.workingMode
                YukiSettings.settingsData.collect { settings ->
                    if (settings.workingMode != lastWorkingMode) {
                        lastWorkingMode = settings.workingMode
                        syncRootShell()
                    }
                    if (settings.workingMode.startsWith(YukiData.DHIZUKU)) YukiDhizuku.init()
                }
            }
        }

        if (YukiSettings.workingMode.startsWith(YukiData.DHIZUKU)) YukiDhizuku.init()
    }

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun syncRootShell() {
        if (YukiSettings.workingMode.startsWith(YukiData.SU)) YukiShell.start() else YukiShell.stop()
    }

    fun setAutoFreezeService(
        autoFreezeAfterLock: Boolean = YukiSettings.autoFreezeAfterLock,
        context: Context = app,
    ) {
        val start =
            autoFreezeAfterLock &&
                YukiData.checkedList.any {
                    it.packageName != packageName && it.isInstalled && !AppManager.isAppFrozen(it.packageName) && !it.pinned
                }
        val intent = Intent(app, AutoFreezeService::class.java)
        if (start) {
            setAutoFreezeServiceEnabled(true)
            // Background start limits (Android 12+) can reject this; a rejected start must not crash
            // the caller, and the next lifecycle event retries it.
            runCatching { ContextCompat.startForegroundService(context, intent) }
                .onFailure { YukiLog.e(it) }
        } else {
            stopService(intent)
            setAutoFreezeServiceEnabled(false)
        }
    }

    private val launcherAppsCallback =
        object : LauncherApps.Callback() {
            override fun onPackageAdded(
                packageName: String,
                user: UserHandle,
            ) {
                AppMetaCache.invalidatePackage(packageName)
            }

            override fun onPackageRemoved(
                packageName: String,
                user: UserHandle,
            ) {
                AppMetaCache.invalidatePackage(packageName)
            }

            override fun onPackageChanged(
                packageName: String,
                user: UserHandle,
            ) {
                AppMetaCache.invalidatePackage(packageName)
            }

            override fun onPackagesAvailable(
                packageNames: Array<String>,
                user: UserHandle,
                available: Boolean,
            ) {
                packageNames.forEach { AppMetaCache.invalidatePackage(it) }
            }

            override fun onPackagesUnavailable(
                packageNames: Array<String>,
                user: UserHandle,
                available: Boolean,
            ) {
                packageNames.forEach { AppMetaCache.invalidatePackage(it) }
            }

            override fun onPackagesSuspended(
                packageNames: Array<String>,
                user: UserHandle,
            ) {
                packageNames.forEach { AppMetaCache.invalidatePackage(it) }
            }

            override fun onPackagesUnsuspended(
                packageNames: Array<String>,
                user: UserHandle,
            ) {
                packageNames.forEach { AppMetaCache.invalidatePackage(it) }
            }
        }

    fun setAutoFreezeServiceEnabled(enabled: Boolean) {
        packageManager.setComponentEnabledSetting(
            ComponentName(app, AutoFreezeService::class.java),
            if (enabled) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            },
            PackageManager.DONT_KILL_APP,
        )
    }

    fun setAppTheme(theme: String) {
        if (YukiTarget.S) {
            getSystemService<UiModeManager>()!!.setApplicationNightMode(
                when (theme) {
                    YukiData.THEME_LIGHT -> UiModeManager.MODE_NIGHT_NO
                    YukiData.THEME_DARK -> UiModeManager.MODE_NIGHT_YES
                    else -> UiModeManager.MODE_NIGHT_AUTO
                },
            )
        }
    }

    companion object {
        lateinit var app: YukiApp private set

        fun setAppForTest(testApp: YukiApp) {
            app = testApp
        }
    }
}
