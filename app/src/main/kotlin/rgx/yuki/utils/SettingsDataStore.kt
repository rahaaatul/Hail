package rgx.yuki.utils

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import rgx.yuki.YukiApp.Companion.app
import rgx.yuki.YukiData
import rgx.yuki.backup.SettingsBackup
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/**
 * All user settings, mirrored from YukiData constants.
 * This is the in-memory representation backed by Proto DataStore.
 */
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
    val themeSchemeIndex: Int = 0,
    val themePaletteIndex: Int = 0,
    val themeSeedColor: Long = 0L,
    val themeSpecVersion: Int = 1,
    val themeDynamic: Boolean = true,
    val themeContrastLevel: Int = 1,
    val themeAnimationSpeed: Int = 1,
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
        themeSchemeIndex = valueOrDefault(hasThemeSchemeIndex(), themeSchemeIndex, 0),
        themePaletteIndex = valueOrDefault(hasThemePaletteIndex(), themePaletteIndex, 0),
        themeSeedColor = valueOrDefault(hasThemeSeedColor(), themeSeedColor, 0L),
        themeSpecVersion = valueOrDefault(hasThemeSpecVersion(), themeSpecVersion, 1),
        themeDynamic = valueOrDefault(hasThemeDynamic(), themeDynamic, true),
        themeContrastLevel = valueOrDefault(hasThemeContrastLevel(), themeContrastLevel, 1),
        themeAnimationSpeed = valueOrDefault(hasThemeAnimationSpeed(), themeAnimationSpeed, 1),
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
 * Protobuf Serializer for Proto DataStore.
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
 * Proto DataStore for user settings.
 */
object SettingsDataStore {
    private const val DATA_STORE_NAME = "yuki_settings.pb"

    private val dataStore: DataStore<SettingsBackup> by lazy {
        DataStoreFactory.create(
            serializer = SettingsSerializer,
            produceFile = { settingsFile(app, DATA_STORE_NAME) },
            corruptionHandler = ReplaceFileCorruptionHandler { SettingsBackup.getDefaultInstance() },
        )
    }

    /**
     * Ensures the DataStore instance is created. Call this early in app startup to
     * initialize DataStore eagerly rather than on first read.
     */
    fun ensureInitialized() = dataStore

    val settingsFlow: kotlinx.coroutines.flow.Flow<SettingsData>
        get() = dataStore.data.map { it.toSettingsData() }

    /**
     * Atomically updates the DataStore value using [transform] on the current [SettingsBackup.Builder].
     */
    suspend fun updateSettings(transform: suspend SettingsBackup.Builder.() -> Unit) {
        dataStore.updateData { current ->
            current.toBuilder().apply { transform() }.build()
        }
    }

    /**
     * Reads current settings from DataStore (suspends until DataStore is ready).
     */
    suspend fun readSettings(): SettingsData = dataStore.data.first().toSettingsData()

    /**
     * Restores the default settings for tests. DataStore has no public reset API, so the default
     * proto is written through the same single instance production code uses.
     */
    internal fun resetForTest() {
        runBlocking {
            dataStore.updateData { SettingsBackup.getDefaultInstance() }
        }
    }
}

/**
 * Returns the file DataStore will use for storage.
 */
private fun settingsFile(
    context: Context,
    name: String,
): File = File(context.filesDir, "datastore/$name")
