package rgx.yuki.utils

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.runBlocking
import rgx.yuki.YukiData
import rgx.yuki.backup.SettingsBackup
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/**
 * All user settings, mirrored from YukiData constants.
 * This is the in-memory representation backed by Proto DataStore.
 */
private const val DEFAULT_THEME_SCHEME_INDEX = 9
private const val DEFAULT_THEME_PALETTE_INDEX = 13
private const val DEFAULT_THEME_SPEC_VERSION = 2

data class SettingsData(
    val sortBy: String = YukiData.SORT_NAME,
    val sortDirections: Map<String, Boolean> = emptyMap(),
    val filterUserApps: Boolean = true,
    val filterSystemApps: Boolean = false,
    val filterEnabledApps: Boolean = true,
    val filterDisabledApps: Boolean = true,
    val filterSuspendedApps: Boolean = true,
    val filterHiddenApps: Boolean = true,
    val filterStoppedApps: Boolean = true,
    val filterUninstalledApps: Boolean = false,
    val workingMode: String = YukiData.MODE_DEFAULT,
    val biometricLogin: Boolean = false,
    val appTheme: String = YukiData.FOLLOW_SYSTEM,
    val iconPack: String = YukiData.ACTION_NONE,
    val grayscaleIcon: Boolean = true,
    val hideSectionHeaders: Boolean = false,
    val compactIcon: Boolean = false,
    val synthesizeAdaptiveIcons: Boolean = false,
    val homeFontSize: Float = 14f,
    val fuzzySearch: Boolean = false,
    val nineKeySearch: Boolean = false,
    val tileAction: String = YukiData.AUTO_FREEZE_AFTER_LOCK,
    val autoFreezeAfterLock: Boolean = false,
    val autoFreezeDelay: Float = 0f,
    val skipWhileCharging: Boolean = false,
    val skipForegroundApp: Boolean = false,
    val skipNotifyingApp: Boolean = false,
    val dynamicShortcutAction: String = YukiData.ACTION_NONE,
    val settingsMigratedFromSp: Boolean = false,
    val themeSchemeIndex: Int = DEFAULT_THEME_SCHEME_INDEX,
    val themePaletteIndex: Int = DEFAULT_THEME_PALETTE_INDEX,
    val themeSeedColor: Long = 0L,
    val themeSpecVersion: Int = DEFAULT_THEME_SPEC_VERSION,
    val themeDynamic: Boolean = true,
    val themeContrastLevel: Int = 1,
    val themeAnimationSpeed: Int = 2,
    val font: String = "system",
)

/**
 * Returns [value] when the proto field is present ([hasValue]); otherwise [default].
 *
 * Proto3 optional fields use [SettingsBackup.hasXxx] to distinguish "explicitly backed up"
 * from "default", so each field must be checked before being copied into [SettingsData].
 */
private fun <T> valueOrDefault(
    hasValue: Boolean,
    value: T,
    default: T,
): T = if (hasValue) value else default

/**
 * Converts [SettingsBackup] (protobuf wire format) to [SettingsData].
 */
fun SettingsBackup.toSettingsData(): SettingsData =
    SettingsData(
        sortBy = valueOrDefault(hasSortBy(), sortBy, YukiData.SORT_NAME),
        sortDirections = sortDirectionsMap,
        filterUserApps = valueOrDefault(hasFilterUserApps(), filterUserApps, true),
        filterSystemApps = valueOrDefault(hasFilterSystemApps(), filterSystemApps, false),
        filterEnabledApps = valueOrDefault(hasFilterEnabledApps(), filterEnabledApps, true),
        filterDisabledApps = valueOrDefault(hasFilterDisabledApps(), filterDisabledApps, true),
        filterSuspendedApps = valueOrDefault(hasFilterSuspendedApps(), filterSuspendedApps, true),
        filterHiddenApps = valueOrDefault(hasFilterHiddenApps(), filterHiddenApps, true),
        filterStoppedApps = valueOrDefault(hasFilterStoppedApps(), filterStoppedApps, true),
        filterUninstalledApps = valueOrDefault(hasFilterUninstalledApps(), filterUninstalledApps, false),
        workingMode = valueOrDefault(hasWorkingMode(), workingMode, YukiData.MODE_DEFAULT),
        biometricLogin = valueOrDefault(hasBiometricLogin(), biometricLogin, false),
        appTheme = valueOrDefault(hasAppTheme(), appTheme, YukiData.FOLLOW_SYSTEM),
        iconPack = valueOrDefault(hasIconPack(), iconPack, YukiData.ACTION_NONE),
        grayscaleIcon = valueOrDefault(hasGrayscaleIcon(), grayscaleIcon, true),
        hideSectionHeaders = valueOrDefault(hasHideSectionHeaders(), hideSectionHeaders, false),
        compactIcon = valueOrDefault(hasCompactIcon(), compactIcon, false),
        synthesizeAdaptiveIcons = valueOrDefault(hasSynthesizeAdaptiveIcons(), synthesizeAdaptiveIcons, false),
        homeFontSize = valueOrDefault(hasHomeFontSize(), homeFontSize, default = 14f),
        fuzzySearch = valueOrDefault(hasFuzzySearch(), fuzzySearch, false),
        nineKeySearch = valueOrDefault(hasNineKeySearch(), nineKeySearch, false),
        tileAction = valueOrDefault(hasTileAction(), tileAction, YukiData.AUTO_FREEZE_AFTER_LOCK),
        autoFreezeAfterLock = valueOrDefault(hasAutoFreezeAfterLock(), autoFreezeAfterLock, false),
        autoFreezeDelay = valueOrDefault(hasAutoFreezeDelay(), autoFreezeDelay, 0f),
        skipWhileCharging = valueOrDefault(hasSkipWhileCharging(), skipWhileCharging, false),
        skipForegroundApp = valueOrDefault(hasSkipForegroundApp(), skipForegroundApp, false),
        skipNotifyingApp = valueOrDefault(hasSkipNotifyingApp(), skipNotifyingApp, false),
        dynamicShortcutAction = valueOrDefault(hasDynamicShortcutAction(), dynamicShortcutAction, YukiData.ACTION_NONE),
        settingsMigratedFromSp = valueOrDefault(hasSettingsMigratedFromSp(), settingsMigratedFromSp, false),
        themeSchemeIndex = valueOrDefault(hasThemeSchemeIndex(), themeSchemeIndex, DEFAULT_THEME_SCHEME_INDEX),
        themePaletteIndex = valueOrDefault(hasThemePaletteIndex(), themePaletteIndex, DEFAULT_THEME_PALETTE_INDEX),
        themeSeedColor = valueOrDefault(hasThemeSeedColor(), themeSeedColor, 0L),
        themeSpecVersion = valueOrDefault(hasThemeSpecVersion(), themeSpecVersion, DEFAULT_THEME_SPEC_VERSION),
        themeDynamic = valueOrDefault(hasThemeDynamic(), themeDynamic, true),
        themeContrastLevel = valueOrDefault(hasThemeContrastLevel(), themeContrastLevel, 1),
        themeAnimationSpeed = valueOrDefault(hasThemeAnimationSpeed(), themeAnimationSpeed, 2),
        font = valueOrDefault(hasFont(), font, "system"),
    )

/**
 * Converts [SettingsData] to [SettingsBackup] (protobuf wire format) for backup/restore.
 */
fun SettingsData.toSettingsBackup(): SettingsBackup =
    SettingsBackup
        .newBuilder()
        .setSortBy(sortBy)
        .putAllSortDirections(sortDirections)
        .setWorkingMode(workingMode)
        .setAppTheme(appTheme)
        .setIconPack(iconPack)
        .setTileAction(tileAction)
        .setDynamicShortcutAction(dynamicShortcutAction)
        .setFilterUserApps(filterUserApps)
        .setFilterSystemApps(filterSystemApps)
        .setFilterEnabledApps(filterEnabledApps)
        .setFilterDisabledApps(filterDisabledApps)
        .setFilterSuspendedApps(filterSuspendedApps)
        .setFilterHiddenApps(filterHiddenApps)
        .setFilterStoppedApps(filterStoppedApps)
        .setFilterUninstalledApps(filterUninstalledApps)
        .setBiometricLogin(biometricLogin)
        .setGrayscaleIcon(grayscaleIcon)
        .setHideSectionHeaders(hideSectionHeaders)
        .setCompactIcon(compactIcon)
        .setSynthesizeAdaptiveIcons(synthesizeAdaptiveIcons)
        .setFuzzySearch(fuzzySearch)
        .setNineKeySearch(nineKeySearch)
        .setAutoFreezeAfterLock(autoFreezeAfterLock)
        .setSkipWhileCharging(skipWhileCharging)
        .setSkipForegroundApp(skipForegroundApp)
        .setSkipNotifyingApp(skipNotifyingApp)
        .setHomeFontSize(homeFontSize)
        .setAutoFreezeDelay(autoFreezeDelay)
        .setThemeSchemeIndex(themeSchemeIndex)
        .setThemePaletteIndex(themePaletteIndex)
        .setThemeSeedColor(themeSeedColor)
        .setThemeSpecVersion(themeSpecVersion)
        .setThemeDynamic(themeDynamic)
        .setThemeContrastLevel(themeContrastLevel)
        .setThemeAnimationSpeed(themeAnimationSpeed)
        .setFont(font)
        .build()

/**
 * Protobuf Serializer for SettingsBackup (kept for the backup/restore serialization path and
 * its serialization tests). Live settings are no longer stored here; [SettingsDataStore] is now
 * a thin facade over [SettingsRepository] (Room).
 */
object SettingsSerializer : Serializer<SettingsBackup> {
    override val defaultValue: SettingsBackup = SettingsBackup.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): SettingsBackup =
        try {
            SettingsBackup.parseFrom(input)
        } catch (e: IOException) {
            throw CorruptionException("Unable to read SettingsBackup proto.", e)
        }

    override suspend fun writeTo(
        t: SettingsBackup,
        output: OutputStream,
    ) {
        t.writeTo(output)
    }
}

/**
 * Thin facade over [SettingsRepository] so existing call sites (YukiApp, HomeViewModel, Backup,
 * tests) keep compiling. Live settings persistence is SettingsData-direct via Room; the
 * Builder-based [updateSettings] is adapted through [SettingsData] <-> [SettingsBackup].
 */
object SettingsDataStore {
    /**
     * Ensures the Room database is created. Kept for call-site compatibility; Room creates the
     * database lazily on first access, so this just touches it.
     */
    fun ensureInitialized() = AppMetaCache.database()

    val settingsFlow: Flow<SettingsData>
        get() = SettingsRepository.settingsFlow

    /**
     * Reads current settings from Room (suspends until Room is ready).
     */
    suspend fun readSettings(): SettingsData = SettingsRepository.readSettings()

    /**
     * Atomically updates Room using [transform] on the current [SettingsBackup.Builder]. The
     * Builder is applied to a copy of the current SettingsData and the result is persisted to
     * Room as SettingsData (SettingsData-direct persistence, not a Builder boundary).
     */
    suspend fun updateSettings(transform: suspend SettingsBackup.Builder.() -> Unit) {
        SettingsRepository.updateSettings { current ->
            current
                .toSettingsBackup()
                .toBuilder()
                .apply { transform() }
                .build()
                .toSettingsData()
        }
    }

    /**
     * Restores the default settings for tests. Resets Room to defaults.
     */
    internal fun resetForTest() {
        runBlocking { SettingsRepository.resetToDefaults() }
    }
}
