package rgx.yuki.utils

import androidx.room3.withWriteTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import rgx.yuki.YukiApp
import rgx.yuki.backup.SettingsBackup
import java.io.File

/**
 * Settings repository backed by Room (normalized domain tables: theme_settings, filter_settings,
 * appearance_settings, sort_profile, sort_direction).
 *
 * [SettingsBackup] remains the backup/restore wire DTO; this repository converts [SettingsData]
 * <-> domain entities for live use, and [SettingsData] <-> [SettingsBackup] for backup/restore
 * (kept in [SettingsDataStore]).
 *
 * All single-row tables use id = 1. A missing row falls back to the entity's default values,
 * which mirror [SettingsData] defaults.
 */
object SettingsRepository {
    private const val SETTINGS_ID = 1
    private val updateMutex = Mutex()

    /**
     * Reactive stream of live settings. Emits whenever any domain table or sort direction changes.
     * [YukiSettings.settingsFlow] exposes this to the UI.
     */
    val settingsFlow: Flow<SettingsData> =
        combine(
            AppMetaCache.database().themeSettingsDao().themeSettingsFlow(),
            AppMetaCache.database().filterSettingsDao().filterSettingsFlow(),
            AppMetaCache.database().appearanceSettingsDao().appearanceSettingsFlow(),
            AppMetaCache.database().sortSettingsDao().sortProfileFlow(),
            AppMetaCache.database().sortSettingsDao().sortDirectionsFlow(SETTINGS_ID),
        ) { theme, filter, appearance, profile, directions ->
            toSettingsData(theme, filter, appearance, profile, directions)
        }

    /**
     * Reads the current settings from Room, applying defaults when any row is absent and
     * creating the default single-row settings (id = 1) on a fresh install so the non-null
     * Flow queries in [settingsFlow] always have a row.
     */
    suspend fun readSettings(): SettingsData {
        val database = AppMetaCache.database()
        if (database.themeSettingsDao().loadThemeSettings() == null) {
            loadLegacySettings()?.let { legacy ->
                save(legacy)
                return legacy
            }
            database.themeSettingsDao().upsertThemeSettings(ThemeSettingsEntity())
        }
        if (database.filterSettingsDao().loadFilterSettings() == null) {
            database.filterSettingsDao().upsertFilterSettings(FilterSettingsEntity())
        }
        if (database.appearanceSettingsDao().loadAppearanceSettings() == null) {
            database.appearanceSettingsDao().upsertAppearanceSettings(AppearanceSettingsEntity())
        }
        if (database.sortSettingsDao().loadSortProfile() == null) {
            database.sortSettingsDao().upsertSortProfile(SortProfileEntity())
        }
        val theme = database.themeSettingsDao().loadThemeSettings() ?: ThemeSettingsEntity()
        val filter = database.filterSettingsDao().loadFilterSettings() ?: FilterSettingsEntity()
        val appearance =
            database.appearanceSettingsDao().loadAppearanceSettings() ?: AppearanceSettingsEntity()
        val profile = database.sortSettingsDao().loadSortProfile() ?: SortProfileEntity()
        val directions = database.sortSettingsDao().loadSortDirections(SETTINGS_ID)
        return toSettingsData(theme, filter, appearance, profile, directions)
    }

    /**
     * Applies [transform] to the current [SettingsData] and persists the result to Room. Runs on
     * Dispatchers.IO.
     */
    suspend fun updateSettings(transform: suspend (SettingsData) -> SettingsData) {
        updateMutex.withLock {
            withContext(Dispatchers.IO) {
                AppMetaCache.database().withWriteTransaction {
                    val current = readSettings()
                    val updated = transform(current)
                    save(updated)
                }
            }
        }
    }

    /**
     * Resets Room to the default [SettingsData]; used by tests.
     */
    internal suspend fun resetToDefaults() {
        withContext(Dispatchers.IO) {
            val database = AppMetaCache.database()
            database.themeSettingsDao().upsertThemeSettings(ThemeSettingsEntity())
            database.filterSettingsDao().upsertFilterSettings(FilterSettingsEntity())
            database.appearanceSettingsDao().upsertAppearanceSettings(AppearanceSettingsEntity())
            database.sortSettingsDao().upsertSortProfile(SortProfileEntity())
            database.sortSettingsDao().deleteAllSortDirections(SETTINGS_ID)
        }
    }

    private fun save(settings: SettingsData) {
        val database = AppMetaCache.database()
        database.themeSettingsDao().upsertThemeSettings(settings.toThemeEntity())
        database.filterSettingsDao().upsertFilterSettings(settings.toFilterEntity())
        database.appearanceSettingsDao().upsertAppearanceSettings(settings.toAppearanceEntity())
        database.sortSettingsDao().upsertSortProfile(settings.toSortProfileEntity())
        database.sortSettingsDao().deleteAllSortDirections(SETTINGS_ID)
        database.sortSettingsDao().upsertAllSortDirections(settings.sortDirections.toSortDirectionEntities())
    }

    // ── Conversions: SettingsData <-> domain entities ──

    private fun toSettingsData(
        theme: ThemeSettingsEntity,
        filter: FilterSettingsEntity,
        appearance: AppearanceSettingsEntity,
        profile: SortProfileEntity,
        directions: List<SortDirectionEntity>,
    ): SettingsData =
        SettingsData(
            sortBy = profile.sortBy,
            sortDirections = directions.associate { it.field to it.ascending },
            filterUserApps = filter.filterUserApps,
            filterSystemApps = filter.filterSystemApps,
            filterEnabledApps = filter.filterEnabledApps,
            filterDisabledApps = filter.filterDisabledApps,
            filterSuspendedApps = filter.filterSuspendedApps,
            filterHiddenApps = filter.filterHiddenApps,
            filterStoppedApps = filter.filterStoppedApps,
            filterUninstalledApps = filter.filterUninstalledApps,
            workingMode = appearance.workingMode,
            biometricLogin = appearance.biometricLogin,
            appTheme = appearance.appTheme,
            iconPack = appearance.iconPack,
            grayscaleIcon = appearance.grayscaleIcon,
            hideSectionHeaders = appearance.hideSectionHeaders,
            compactIcon = appearance.compactIcon,
            synthesizeAdaptiveIcons = appearance.synthesizeAdaptiveIcons,
            homeFontSize = appearance.homeFontSize,
            fuzzySearch = appearance.fuzzySearch,
            nineKeySearch = appearance.nineKeySearch,
            tileAction = appearance.tileAction,
            autoFreezeAfterLock = appearance.autoFreezeAfterLock,
            autoFreezeDelay = appearance.autoFreezeDelay,
            skipWhileCharging = appearance.skipWhileCharging,
            skipForegroundApp = appearance.skipForegroundApp,
            skipNotifyingApp = appearance.skipNotifyingApp,
            dynamicShortcutAction = appearance.dynamicShortcutAction,
            settingsMigratedFromSp = appearance.settingsMigratedFromSp,
            font = appearance.font,
            themeSchemeIndex = theme.themeSchemeIndex,
            themePaletteIndex = theme.themePaletteIndex,
            themeSeedColor = theme.themeSeedColor,
            themeSpecVersion = theme.themeSpecVersion,
            themeDynamic = theme.themeDynamic,
            themeContrastLevel = theme.themeContrastLevel,
            themeAnimationSpeed = theme.themeAnimationSpeed,
        )

    private fun SettingsData.toThemeEntity(): ThemeSettingsEntity =
        ThemeSettingsEntity(
            id = SETTINGS_ID,
            themeSchemeIndex = themeSchemeIndex,
            themePaletteIndex = themePaletteIndex,
            themeSeedColor = themeSeedColor,
            themeSpecVersion = themeSpecVersion,
            themeDynamic = themeDynamic,
            themeContrastLevel = themeContrastLevel,
            themeAnimationSpeed = themeAnimationSpeed,
        )

    private fun SettingsData.toFilterEntity(): FilterSettingsEntity =
        FilterSettingsEntity(
            id = SETTINGS_ID,
            filterUserApps = filterUserApps,
            filterSystemApps = filterSystemApps,
            filterEnabledApps = filterEnabledApps,
            filterDisabledApps = filterDisabledApps,
            filterSuspendedApps = filterSuspendedApps,
            filterHiddenApps = filterHiddenApps,
            filterStoppedApps = filterStoppedApps,
            filterUninstalledApps = filterUninstalledApps,
        )

    private fun SettingsData.toAppearanceEntity(): AppearanceSettingsEntity =
        AppearanceSettingsEntity(
            id = SETTINGS_ID,
            appTheme = appTheme,
            iconPack = iconPack,
            grayscaleIcon = grayscaleIcon,
            hideSectionHeaders = hideSectionHeaders,
            compactIcon = compactIcon,
            synthesizeAdaptiveIcons = synthesizeAdaptiveIcons,
            homeFontSize = homeFontSize,
            workingMode = workingMode,
            biometricLogin = biometricLogin,
            tileAction = tileAction,
            dynamicShortcutAction = dynamicShortcutAction,
            autoFreezeAfterLock = autoFreezeAfterLock,
            autoFreezeDelay = autoFreezeDelay,
            skipWhileCharging = skipWhileCharging,
            skipForegroundApp = skipForegroundApp,
            skipNotifyingApp = skipNotifyingApp,
            settingsMigratedFromSp = settingsMigratedFromSp,
            fuzzySearch = fuzzySearch,
            nineKeySearch = nineKeySearch,
            font = font,
        )

    private fun SettingsData.toSortProfileEntity(): SortProfileEntity = SortProfileEntity(id = SETTINGS_ID, sortBy = sortBy)

    private fun Map<String, Boolean>.toSortDirectionEntities(): List<SortDirectionEntity> =
        map { (field, ascending) -> SortDirectionEntity(profileId = SETTINGS_ID, field = field, ascending = ascending) }
}

private const val LEGACY_DATA_STORE_PATH = "datastore/yuki_settings.pb"

/**
 * Reads the pre-Room Proto DataStore settings file when it exists and is readable.
 * Returns null when the file is absent or unreadable.
 */
private suspend fun loadLegacySettings(): SettingsData? {
    val legacyFile = File(YukiApp.app.filesDir, LEGACY_DATA_STORE_PATH)
    return if (legacyFile.isFile) {
        runCatching {
            legacyFile.inputStream().use { SettingsBackup.parseFrom(it) }.toSettingsData()
        }.getOrNull()
    } else {
        null
    }
}
