package rgx.yuki

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import rgx.yuki.utils.SettingsData
import rgx.yuki.utils.SettingsRepository

/**
 * Settings facade backed by Room.
 *
 * Reads are served from an in-memory snapshot. Every setter updates that snapshot synchronously —
 * so the UI reflects the change immediately — and persists the same change to Room (via
 * [SettingsRepository]) in the background. The snapshot is kept in sync with Room by a collector
 * that is started only after [seedSettings], so a pre-migration emission can never overwrite the
 * seeded value.
 *
 * Settings keys stay on [YukiData] (`YukiData.WORKING_MODE`, `YukiData.FILTER_USER_APPS`, ...) so
 * the persisted preference names and the public constants do not change.
 */
object YukiSettings {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _settingsData = MutableStateFlow(SettingsData())

    /** Hot snapshot of the settings, updated synchronously by setters and by the Room collector. */
    val settingsData: StateFlow<SettingsData> = _settingsData.asStateFlow()

    @Volatile
    private var collectorJob: Job? = null

    // ── Synchronous getters (read from the snapshot) ──

    val sortBy get() = settingsData.value.sortBy
    val sortDirections: Map<String, Boolean> get() = settingsData.value.sortDirections

    fun sortAscending(sort: String): Boolean = sortDirections[sort] ?: (sort == YukiData.SORT_NAME)

    val filterUserApps get() = settingsData.value.filterUserApps
    val filterSystemApps get() = settingsData.value.filterSystemApps
    val filterEnabledApps get() = settingsData.value.filterEnabledApps
    val filterDisabledApps get() = settingsData.value.filterDisabledApps
    val filterSuspendedApps get() = settingsData.value.filterSuspendedApps
    val filterHiddenApps get() = settingsData.value.filterHiddenApps
    val filterStoppedApps get() = settingsData.value.filterStoppedApps
    val filterUninstalledApps get() = settingsData.value.filterUninstalledApps

    // ── Settings with optimistic setters ──
    // Every setter updates the in-memory snapshot synchronously so the UI reflects the change
    // immediately, then persists it to Room in the background.

    var workingMode: String
        get() = settingsData.value.workingMode
        set(value) {
            updateOptimistically({ copy(workingMode = value) })
        }

    var biometricLogin: Boolean
        get() = settingsData.value.biometricLogin
        set(value) {
            updateOptimistically({ copy(biometricLogin = value) })
        }

    var appTheme: String
        get() = settingsData.value.appTheme
        set(value) {
            updateOptimistically({ copy(appTheme = value) })
        }

    var iconPack: String
        get() = settingsData.value.iconPack
        set(value) {
            updateOptimistically({ copy(iconPack = value) })
        }

    var grayscaleIcon: Boolean
        get() = settingsData.value.grayscaleIcon
        set(value) {
            updateOptimistically({ copy(grayscaleIcon = value) })
        }

    var hideSectionHeaders: Boolean
        get() = settingsData.value.hideSectionHeaders
        set(value) {
            updateOptimistically({ copy(hideSectionHeaders = value) })
        }

    var compactIcon: Boolean
        get() = settingsData.value.compactIcon
        set(value) {
            updateOptimistically({ copy(compactIcon = value) })
        }

    var synthesizeAdaptiveIcons: Boolean
        get() = settingsData.value.synthesizeAdaptiveIcons
        set(value) {
            updateOptimistically({ copy(synthesizeAdaptiveIcons = value) })
        }

    var homeFontSize: Float
        get() = settingsData.value.homeFontSize
        set(value) {
            updateOptimistically({ copy(homeFontSize = value) })
        }

    var fuzzySearch: Boolean
        get() = settingsData.value.fuzzySearch
        set(value) {
            updateOptimistically({ copy(fuzzySearch = value) })
        }

    var nineKeySearch: Boolean
        get() = settingsData.value.nineKeySearch
        set(value) {
            updateOptimistically({ copy(nineKeySearch = value) })
        }

    var tileAction: String
        get() = settingsData.value.tileAction
        set(value) {
            updateOptimistically({ copy(tileAction = value) })
        }

    var autoFreezeAfterLock: Boolean
        get() = settingsData.value.autoFreezeAfterLock
        set(value) {
            updateOptimistically({ copy(autoFreezeAfterLock = value) })
        }

    var autoFreezeDelay: Float
        get() = settingsData.value.autoFreezeDelay
        set(value) {
            updateOptimistically({ copy(autoFreezeDelay = value) })
        }

    var skipWhileCharging: Boolean
        get() = settingsData.value.skipWhileCharging
        set(value) {
            updateOptimistically({ copy(skipWhileCharging = value) })
        }

    var skipForegroundApp: Boolean
        get() = settingsData.value.skipForegroundApp
        set(value) {
            updateOptimistically({ copy(skipForegroundApp = value) })
        }

    var skipNotifyingApp: Boolean
        get() = settingsData.value.skipNotifyingApp
        set(value) {
            updateOptimistically({ copy(skipNotifyingApp = value) })
        }

    var dynamicShortcutAction: String
        get() = settingsData.value.dynamicShortcutAction
        set(value) {
            updateOptimistically({ copy(dynamicShortcutAction = value) })
        }

    var themeSchemeIndex: Int
        get() = settingsData.value.themeSchemeIndex
        set(value) {
            updateOptimistically({ copy(themeSchemeIndex = value) })
        }

    var themePaletteIndex: Int
        get() = settingsData.value.themePaletteIndex
        set(value) {
            updateOptimistically({ copy(themePaletteIndex = value) })
        }

    var themeSeedColor: Long
        get() = settingsData.value.themeSeedColor
        set(value) {
            updateOptimistically({ copy(themeSeedColor = value) })
        }

    var themeSpecVersion: Int
        get() = settingsData.value.themeSpecVersion
        set(value) {
            updateOptimistically({ copy(themeSpecVersion = value) })
        }

    var themeDynamic: Boolean
        get() = settingsData.value.themeDynamic
        set(value) {
            updateOptimistically({ copy(themeDynamic = value) })
        }

    var themeContrastLevel: Int
        get() = settingsData.value.themeContrastLevel
        set(value) {
            updateOptimistically({ copy(themeContrastLevel = value) })
        }

    var themeAnimationSpeed: Int
        get() = settingsData.value.themeAnimationSpeed
        set(value) {
            updateOptimistically({ copy(themeAnimationSpeed = value) })
        }

    var font: String
        get() = settingsData.value.font
        set(value) {
            updateOptimistically({ copy(font = value) }, { setFont(value) })
        }

    // ── Sorting and filtering ──

    fun changeSort(
        sort: String,
        ascending: Boolean,
    ) {
        updateOptimistically {
            copy(sortBy = sort, sortDirections = sortDirections + (sort to ascending))
        }
    }

    fun changeAppsFilter(
        filter: String,
        enabled: Boolean,
    ) {
        updateOptimistically { applyFilterToSettings(filter, enabled) }
    }

    /**
     * Applies [update] to the synchronous snapshot and persists the resulting [SettingsData] to
     * Room in the background. Every optimistic setter goes through here.
     */
    private fun updateOptimistically(update: SettingsData.() -> SettingsData) {
        _settingsData.value = _settingsData.value.update()
        scope.launch {
            SettingsRepository.updateSettings { it.update() }
        }
    }

    /**
     * Seeds the synchronous snapshot from Room. Called once at startup, before [startSync].
     */
    internal fun seedSettings(settings: SettingsData) {
        _settingsData.value = settings
    }

    /**
     * Starts mirroring Room updates into the snapshot. Idempotent; must be called after
     * [seedSettings] so the first emission is already the seeded value.
     */
    internal fun startSync() {
        if (collectorJob != null) return
        collectorJob =
            scope.launch {
                SettingsRepository.settingsFlow.collect { _settingsData.value = it }
            }
    }

    /**
     * Cancels the Room collector and restores the default snapshot; tests only.
     *
     * The cancellation is joined so no in-flight emission can land after the snapshot is reset,
     * which keeps optimistic-setter assertions deterministic.
     */
    internal fun resetSettingsForTest() =
        runBlocking {
            collectorJob?.cancelAndJoin()
            collectorJob = null
            SettingsRepository.resetToDefaults()
            _settingsData.value = SettingsData()
        }
}

private fun SettingsData.applyFilterToSettings(
    filter: String,
    enabled: Boolean,
): SettingsData =
    when (filter) {
        YukiData.FILTER_USER_APPS -> copy(filterUserApps = enabled)
        YukiData.FILTER_SYSTEM_APPS -> copy(filterSystemApps = enabled)
        YukiData.FILTER_ENABLED_APPS -> copy(filterEnabledApps = enabled)
        YukiData.FILTER_DISABLED_APPS -> copy(filterDisabledApps = enabled)
        YukiData.FILTER_SUSPENDED_APPS -> copy(filterSuspendedApps = enabled)
        YukiData.FILTER_HIDDEN_APPS -> copy(filterHiddenApps = enabled)
        YukiData.FILTER_STOPPED_APPS -> copy(filterStoppedApps = enabled)
        YukiData.FILTER_UNINSTALLED_APPS -> copy(filterUninstalledApps = enabled)
        else -> this
    }
