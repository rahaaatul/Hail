package com.aistra.hail.ui.settings

import android.Manifest.permission.CHANGE_COMPONENT_ENABLED_STATE
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ManageSearch
import androidx.compose.material.icons.automirrored.outlined.Shortcut
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.outlined.Adb
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.AppShortcut
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.FilterBAndW
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.ScreenLockPortrait
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.aistra.hail.BuildConfig
import com.aistra.hail.HailApp.Companion.app
import com.aistra.hail.R
import com.aistra.hail.app.AppManager
import com.aistra.hail.app.FreezeConfiguration
import com.aistra.hail.app.FreezeMode
import com.aistra.hail.app.FreezeProvider
import com.aistra.hail.app.HailApi
import com.aistra.hail.app.HailData
import com.aistra.hail.app.HailSettings
import com.aistra.hail.app.ProviderCapability
import com.aistra.hail.app.SettingsData
import com.aistra.hail.databinding.DialogInputBinding
import com.aistra.hail.ui.backup.BackupDialog
import com.aistra.hail.ui.backup.BackupRestoreViewModel
import com.aistra.hail.ui.backup.RestoreDialog
import com.aistra.hail.ui.main.MainActivity
import com.aistra.hail.ui.main.MainFragment
import com.aistra.hail.ui.theme.AppTheme
import com.aistra.hail.utils.AppIconCache
import com.aistra.hail.utils.AppMetaCache
import com.aistra.hail.utils.HDhizuku
import com.aistra.hail.utils.HIsland
import com.aistra.hail.utils.HLog
import com.aistra.hail.utils.HPackages
import com.aistra.hail.utils.HPolicy
import com.aistra.hail.utils.HShell
import com.aistra.hail.utils.HShortcuts
import com.aistra.hail.utils.HSystem
import com.aistra.hail.utils.HTarget
import com.aistra.hail.utils.HUI
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textview.MaterialTextView
import com.rosan.dhizuku.api.Dhizuku
import com.rosan.dhizuku.api.DhizukuRequestPermissionListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.zhanghai.compose.preference.ListPreference
import me.zhanghai.compose.preference.ListPreferenceType
import me.zhanghai.compose.preference.ProvidePreferenceTheme
import me.zhanghai.compose.preference.SliderPreference
import me.zhanghai.compose.preference.SwitchPreference
import me.zhanghai.compose.preference.preference
import me.zhanghai.compose.preference.preferenceCategory
import rikka.shizuku.Shizuku

/**
 * The values a list preference offers, their localized labels and how the list is presented.
 */
private class ListEntries(
    val values: List<String>,
    val labels: Map<String, String>,
    val type: ListPreferenceType = ListPreferenceType.DROPDOWN_MENU,
)

private enum class FreezeProviderReadiness {
    READY,
    PERMISSION_REQUIRED,
    SETUP_REQUIRED,
    UNAVAILABLE,
}

class SettingsFragment :
    MainFragment(),
    MenuProvider {
    private var pendingFreezePermissionAction: (() -> Unit)? = null
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val action = pendingFreezePermissionAction
            pendingFreezePermissionAction = null
            if (granted) {
                HIsland.checkOwnerApp()
                action?.invoke()
            } else {
                HUI.showToast(R.string.permission_denied)
            }
        }
    private val iconPackValuesState = mutableStateOf(listOf(HailData.ACTION_NONE))
    private val iconPackNamesState = mutableStateOf(mapOf<String, String>())

    private val viewModel: BackupRestoreViewModel by viewModels()
    private lateinit var composeView: ComposeView

    private val createBackupLauncher =
        registerForActivityResult(CreateDocument("application/zip")) { uri ->
            uri?.let { destinationUri ->
                requireContext().contentResolver.takePersistableUriPermission(
                    destinationUri,
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
                viewModel.performBackup(destinationUri)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val menuHost = requireActivity() as MenuHost
        menuHost.addMenuProvider(this, viewLifecycleOwner, Lifecycle.State.RESUMED)
        if (iconPackValuesState.value.size == 1) {
            viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                val values =
                    mutableListOf(HailData.ACTION_NONE).apply {
                        addAll(
                            Intent(Intent.ACTION_MAIN)
                                .addCategory("com.anddoes.launcher.THEME")
                                .let {
                                    if (HTarget.T) {
                                        app.packageManager.queryIntentActivities(
                                            it,
                                            PackageManager.ResolveInfoFlags.of(0),
                                        )
                                    } else {
                                        app.packageManager.queryIntentActivities(it, 0)
                                    }
                                }.map { it.activityInfo.packageName },
                        )
                    }

                val names =
                    values.associateWith { pack ->
                        if (pack == HailData.ACTION_NONE) {
                            app.getString(R.string.action_none)
                        } else {
                            HPackages.getApplicationInfoOrNull(pack)?.loadLabel(app.packageManager)?.toString() ?: pack
                        }
                    }
                withContext(Dispatchers.Main) {
                    iconPackValuesState.value = values
                    iconPackNamesState.value = names
                }
            }
        }

        composeView =
            ComposeView(requireContext()).apply {
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                setContent {
                    AppTheme {
                        // The preferences read LocalPreferenceTheme, which has no default; only the
                        // theme is provided here now that no preference state comes from the library.
                        ProvidePreferenceTheme {
                            SettingsScreen()
                        }
                    }
                }
            }
        return composeView
    }

    @Composable
    private fun SettingsScreen() {
        if (BuildConfig.DEBUG) {
            SideEffect {
                Log.d("SettingsRecompose", "SettingsScreen recomposed")
            }
        }
        val iconPackValues by iconPackValuesState
        val settingsState = HailSettings.settingsData.collectAsState()

        // One typed state per preference: reads come from the collected settings snapshot, writes go
        // through HailSettings' optimistic setters and are persisted in the background.
        val freezeProvider =
            rememberSettingState(
                settingsState,
                { it.freezeConfiguration?.provider?.id ?: HailData.MODE_DEFAULT },
            ) { providerId -> onFreezeProviderChanged(settingsState.value, providerId) }
        val freezeMode =
            rememberSettingState(
                settingsState,
                { it.freezeConfiguration?.mode?.id ?: FreezeMode.FORCE_STOP.id },
            ) { modeId -> onFreezeModeChanged(settingsState.value, modeId) }
        val biometricLogin =
            rememberSettingState(settingsState, SettingsData::biometricLogin) { value ->
                HailSettings.biometricLogin = value
                if (value) resetDynamicShortcuts()
            }
        val appTheme =
            rememberSettingState(settingsState, SettingsData::appTheme) { value ->
                HailSettings.appTheme = value
                app.setAppTheme(value)
            }
        val iconPack =
            rememberSettingState(settingsState, SettingsData::iconPack) { value ->
                HailSettings.iconPack = value
                AppIconCache.clear()
            }
        val grayscaleIcon = rememberSettingState(settingsState, SettingsData::grayscaleIcon) { HailSettings.grayscaleIcon = it }
        val compactIcon = rememberSettingState(settingsState, SettingsData::compactIcon) { HailSettings.compactIcon = it }
        val synthesizeAdaptiveIcons =
            rememberSettingState(settingsState, SettingsData::synthesizeAdaptiveIcons) { HailSettings.synthesizeAdaptiveIcons = it }
        val homeFontSize = rememberSettingState(settingsState, SettingsData::homeFontSize) { HailSettings.homeFontSize = it }
        val fuzzySearch = rememberSettingState(settingsState, SettingsData::fuzzySearch) { HailSettings.fuzzySearch = it }
        val nineKeySearch = rememberSettingState(settingsState, SettingsData::nineKeySearch) { HailSettings.nineKeySearch = it }
        val tileAction = rememberSettingState(settingsState, SettingsData::tileAction) { HailSettings.tileAction = it }
        val autoFreezeAfterLock =
            rememberSettingState(settingsState, SettingsData::autoFreezeAfterLock) { value ->
                HailSettings.autoFreezeAfterLock = value
                app.setAutoFreezeService(value)
            }
        val autoFreezeDelay = rememberSettingState(settingsState, SettingsData::autoFreezeDelay) { HailSettings.autoFreezeDelay = it }
        val skipWhileCharging = rememberSettingState(settingsState, SettingsData::skipWhileCharging) { HailSettings.skipWhileCharging = it }
        val skipForegroundApp =
            rememberSettingState(settingsState, SettingsData::skipForegroundApp) { value ->
                if (value && !HSystem.checkOpUsageStats(requireContext())) {
                    startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } else {
                    HailSettings.skipForegroundApp = value
                }
            }
        val skipNotifyingApp =
            rememberSettingState(settingsState, SettingsData::skipNotifyingApp) { value ->
                val isGranted =
                    NotificationManagerCompat
                        .getEnabledListenerPackages(requireContext())
                        .contains(requireContext().packageName)
                if (value && !isGranted) {
                    app.setAutoFreezeServiceEnabled(true)
                    startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } else {
                    HailSettings.skipNotifyingApp = value
                }
            }
        val dynamicShortcutAction =
            rememberSettingState(settingsState, SettingsData::dynamicShortcutAction) { value ->
                HailSettings.dynamicShortcutAction = value
                HShortcuts.removeAllDynamicShortcuts()
                HShortcuts.addDynamicShortcutAction(value)
            }

        var showBackupDialog by remember { mutableStateOf(false) }
        val restoreState by viewModel.restoreState.collectAsState()
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            preferenceCategory(key = "working_mode", title = { Text(text = stringResource(R.string.working_mode)) })
            listPreference(
                state = freezeProvider,
                entries =
                    options(
                        listOf(HailData.MODE_DEFAULT) + FreezeProvider.entries.map { it.id },
                        R.array.freeze_provider_entries,
                        ListPreferenceType.ALERT_DIALOG,
                    ),
                titleId = R.string.freeze_provider,
                icon = Icons.Outlined.Adb,
            )
            if (freezeProvider.value != HailData.MODE_DEFAULT) {
                val provider = FreezeProvider.fromId(freezeProvider.value)
                if (provider != null) {
                    listPreference(
                        state = freezeMode,
                        entries = freezeModeOptions(provider),
                        titleId = R.string.freeze_mode,
                        icon = Icons.Outlined.ScreenLockPortrait,
                    )
                }
            }
            switchPreference(
                state = biometricLogin,
                titleId = R.string.action_biometric,
                icon = Icons.Outlined.Fingerprint,
            )
            preference(
                key = "data",
                title = { Text(text = stringResource(R.string.action_data)) },
                summary = { Text(text = stringResource(R.string.summary_data)) },
                icon = { Icon(imageVector = Icons.Default.Storage, contentDescription = null) },
                onClick = {
                    findNavController().navigate(R.id.action_settings_to_data)
                },
            )
            horizontalDivider()
            preferenceCategory(key = "customize", title = { Text(text = stringResource(R.string.title_customize)) })
            listPreference(
                state = appTheme,
                entries = options(HailData.APP_THEME_VALUES, R.array.app_theme_entries),
                titleId = R.string.app_theme,
                icon = Icons.Outlined.DarkMode,
            )
            listPreference(
                state = iconPack,
                entries = ListEntries(iconPackValues, iconPackValues.associateWith { iconPackName(it) }),
                titleId = R.string.icon_pack,
                icon = Icons.Outlined.Palette,
            )
            switchPreference(
                state = grayscaleIcon,
                titleId = R.string.grayscale_icon,
                icon = Icons.Outlined.FilterBAndW,
            )
            switchPreference(
                state = compactIcon,
                titleId = R.string.compact_icon,
                icon = Icons.Outlined.Apps,
            )
            switchPreference(
                state = synthesizeAdaptiveIcons,
                titleId = R.string.synthesize_adaptive_icons,
                icon = Icons.Outlined.Layers,
            )
            sliderPreference(
                state = homeFontSize,
                titleId = R.string.home_font_size,
                range = 11..16,
                icon = Icons.Outlined.TextFields,
            )
            switchPreference(
                state = fuzzySearch,
                titleId = R.string.fuzzy_search,
                icon = Icons.AutoMirrored.Outlined.ManageSearch,
            )
            switchPreference(
                state = nineKeySearch,
                titleId = R.string.nine_key,
                icon = Icons.Outlined.Dialpad,
            )
            listPreference(
                state = tileAction,
                entries = options(HailData.TILE_ACTION_VALUES, R.array.tile_action_entries),
                titleId = R.string.tile_action,
                icon = Icons.Outlined.DashboardCustomize,
            )
            horizontalDivider()
            preferenceCategory(key = "auto_freeze", title = { Text(text = stringResource(R.string.auto_freeze)) })
            switchPreference(
                state = autoFreezeAfterLock,
                titleId = R.string.auto_freeze_after_lock,
                icon = Icons.Outlined.ScreenLockPortrait,
            )
            sliderPreference(
                state = autoFreezeDelay,
                titleId = R.string.auto_freeze_delay,
                range = 0..30,
                enabled = autoFreezeAfterLock.value,
                icon = Icons.Outlined.LockClock,
            )
            switchPreference(
                state = skipWhileCharging,
                titleId = R.string.skip_while_charging,
                enabled = autoFreezeAfterLock.value,
                icon = Icons.Outlined.BatteryChargingFull,
            )
            switchPreference(
                state = skipForegroundApp,
                titleId = R.string.skip_foreground_app,
                enabled = autoFreezeAfterLock.value,
                icon = Icons.Outlined.Android,
            )
            switchPreference(
                state = skipNotifyingApp,
                titleId = R.string.skip_notifying_app,
                enabled = autoFreezeAfterLock.value,
                icon = Icons.Outlined.NotificationsActive,
            )
            horizontalDivider()
            preferenceCategory(key = "shortcuts", title = { Text(text = stringResource(R.string.title_shortcuts)) })
            preference(
                key = "add_pin_shortcut",
                title = { Text(text = stringResource(R.string.action_add_pin_shortcut)) },
                icon = { Icon(imageVector = Icons.AutoMirrored.Outlined.Shortcut, contentDescription = null) },
                onClick = ::addPinShortcut,
            )
            listPreference(
                state = dynamicShortcutAction,
                entries = options(HailData.DYNAMIC_SHORTCUT_ACTIONS, R.array.dynamic_shortcut_entries),
                titleId = R.string.dynamic_shortcut_action,
                icon = Icons.Outlined.AppShortcut,
            )
            preference(
                key = "clear_dynamic_shortcuts",
                title = { Text(text = stringResource(R.string.action_clear_dynamic_shortcuts)) },
                icon = { Icon(imageVector = Icons.Outlined.CleaningServices, contentDescription = null) },
                onClick = ::resetDynamicShortcuts,
            )
            horizontalDivider()
            preferenceCategory(key = "cache", title = { Text(text = stringResource(R.string.title_cache)) })
            preference(
                key = "rebuild_cache",
                title = { Text(text = stringResource(R.string.action_rebuild_cache)) },
                summary = { Text(text = stringResource(R.string.summary_rebuild_cache)) },
                icon = { Icon(imageVector = Icons.Outlined.DeleteSweep, contentDescription = null) },
                onClick = ::confirmRebuildCache,
            )
            preference(
                key = "background_activity",
                title = { Text(text = stringResource(R.string.allow_background_activity)) },
                summary = { Text(text = stringResource(R.string.summary_background_activity)) },
                icon = { Icon(imageVector = Icons.Outlined.BatterySaver, contentDescription = null) },
                onClick = ::requestBackgroundActivity,
            )
        }
        if (showBackupDialog) {
            BackupDialog(
                onDismissRequest = { showBackupDialog = false },
                viewModel = viewModel,
                onCreateBackupClick = {
                    showBackupDialog = false
                    val appName = getString(R.string.app_name).lowercase()
                    val versionName =
                        requireContext()
                            .packageManager
                            .getPackageInfo(requireContext().packageName, 0)
                            .versionName
                            ?.substringBefore("-g")
                            ?: "unknown"
                    createBackupLauncher.launch("$appName-$versionName-${System.currentTimeMillis()}.hail")
                },
            )
        }
        if (restoreState.fileName != null) {
            RestoreDialog(
                onDismissRequest = viewModel::clearStagedArchive,
                viewModel = viewModel,
                onRestoreConfirmed = viewModel::onRestoreConfirmed,
            )
        }
    }

    private fun requestBackgroundActivity() {
        val powerManager = requireContext().getSystemService(PowerManager::class.java)
        if (powerManager.isIgnoringBatteryOptimizations(requireContext().packageName)) return
        startActivity(
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:${requireContext().packageName}")
            },
        )
    }

    private fun confirmRebuildCache() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.action_rebuild_cache)
            .setMessage(R.string.msg_confirm_rebuild_cache)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.action_rebuild_cache) { _, _ ->
                AppIconCache.clear()
                AppMetaCache.clearAndRebuild()
            }.show()
    }

    private fun LazyListScope.horizontalDivider() = item { HorizontalDivider() }

    private fun LazyListScope.switchPreference(
        state: MutableState<Boolean>,
        @StringRes titleId: Int,
        enabled: Boolean = true,
        icon: ImageVector,
    ) = item(key = titleId, contentType = "SwitchPreference") {
        if (BuildConfig.DEBUG) {
            SideEffect {
                Log.d("SettingsRecompose", "switchPreference(${app.getString(titleId)}) recomposed")
            }
        }
        SwitchPreference(
            value = state.value,
            onValueChange = { state.value = it },
            title = { Text(text = stringResource(titleId)) },
            enabled = enabled,
            icon = { Icon(imageVector = icon, contentDescription = null) },
        )
    }

    private fun LazyListScope.listPreference(
        state: MutableState<String>,
        onValueChange: (MutableState<String>, String) -> Boolean = { _, _ -> true },
        entries: ListEntries,
        @StringRes titleId: Int,
        icon: ImageVector,
    ) = item(key = titleId, contentType = "ListPreference") {
        if (BuildConfig.DEBUG) {
            SideEffect {
                Log.d("SettingsRecompose", "listPreference(${app.getString(titleId)}) recomposed")
            }
        }
        ListPreference(
            value = state.value,
            onValueChange = { if (onValueChange(state, it)) state.value = it },
            values = entries.values,
            title = { Text(text = stringResource(titleId)) },
            icon = { Icon(imageVector = icon, contentDescription = null) },
            summary = { Text(text = entries.labels[state.value] ?: state.value) },
            type = entries.type,
            valueToText = { AnnotatedString(entries.labels[it] ?: it) },
        )
    }

    // Both sliders on this screen snap to whole numbers, so the range is an IntRange and the step
    // count follows from it instead of being passed in separately.
    private fun LazyListScope.sliderPreference(
        state: MutableState<Float>,
        @StringRes titleId: Int,
        range: IntRange,
        enabled: Boolean = true,
        icon: ImageVector,
    ) = item(key = titleId, contentType = "SliderPreference") {
        if (BuildConfig.DEBUG) {
            SideEffect {
                Log.d("SettingsRecompose", "sliderPreference(${app.getString(titleId)}) recomposed")
            }
        }
        SliderPreference(
            state = state,
            title = { Text(text = stringResource(titleId)) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            valueSteps = range.last - range.first - 1,
            enabled = enabled,
            icon = { Icon(imageVector = icon, contentDescription = null) },
            valueText = { Text(text = "%.0f".format(state.value)) },
        )
    }

    /**
     * Builds the values a list preference offers, pairing each one with its localized label. A
     * value with no matching entry (e.g. after an update that changed the available options) falls
     * back to the raw value instead of crashing.
     */
    private fun options(
        values: List<String>,
        @ArrayRes entriesId: Int,
        type: ListPreferenceType = ListPreferenceType.DROPDOWN_MENU,
    ): ListEntries {
        val entries = resources.getStringArray(entriesId)
        return ListEntries(
            values = values,
            labels = values.mapIndexed { index, value -> value to entries.getOrElse(index) { value } }.toMap(),
            type = type,
        )
    }

    private fun freezeModeOptions(provider: FreezeProvider): ListEntries {
        val labels = resources.getStringArray(R.array.freeze_mode_entries)
        return ListEntries(
            values = provider.supportedModes.map { it.id },
            labels = FreezeMode.entries.mapIndexed { index, mode -> mode.id to labels[index] }.toMap(),
            type = ListPreferenceType.ALERT_DIALOG,
        )
    }

    private fun onFreezeProviderChanged(
        settings: SettingsData,
        providerId: String,
    ): Boolean {
        if (providerId == HailData.MODE_DEFAULT) {
            HailSettings.setFreezeConfiguration(null)
            return true
        }
        val provider = FreezeProvider.fromId(providerId)
        return provider?.let { selectedProvider ->
            val currentMode = settings.freezeConfiguration?.mode
            val mode =
                currentMode?.takeIf { it in selectedProvider.supportedModes }
                    ?: selectedProvider.supportedModes.first()
            val configuration = FreezeConfiguration(selectedProvider, mode)
            ensureFreezeConfigurationReady(configuration) {
                HailSettings.setFreezeConfiguration(configuration)
            }
        } ?: false
    }

    private fun onFreezeModeChanged(
        settings: SettingsData,
        modeId: String,
    ): Boolean {
        val configuration =
            settings.freezeConfiguration?.provider?.let { provider ->
                FreezeMode
                    .fromId(modeId)
                    ?.takeIf { it in provider.supportedModes }
                    ?.let { mode -> FreezeConfiguration(provider, mode) }
            } ?: return false
        return ensureFreezeConfigurationReady(configuration) {
            HailSettings.setFreezeConfiguration(configuration)
        }
    }

    private fun ensureFreezeConfigurationReady(
        configuration: FreezeConfiguration,
        onReady: () -> Unit,
    ): Boolean =
        when (freezeProviderReadiness(configuration)) {
            FreezeProviderReadiness.READY -> {
                onReady()
                true
            }

            FreezeProviderReadiness.PERMISSION_REQUIRED -> {
                requestFreezeProviderPermission(configuration, onReady)
            }

            FreezeProviderReadiness.SETUP_REQUIRED -> {
                showDeviceOwnerSetup()
                false
            }

            FreezeProviderReadiness.UNAVAILABLE -> {
                HUI.showToast(R.string.permission_denied)
                false
            }
        }

    private fun freezeProviderReadiness(configuration: FreezeConfiguration): FreezeProviderReadiness =
        when (configuration.provider) {
            FreezeProvider.ROOT_SHELL -> rootShellReadiness()
            FreezeProvider.SHIZUKU -> shizukuReadiness()
            FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER -> rootPackageManagerReadiness()
            FreezeProvider.DHIZUKU -> dhizukuReadiness()
            FreezeProvider.DEVICE_OWNER -> ownerReadiness()
            FreezeProvider.ISLAND -> islandReadiness(configuration)
            FreezeProvider.PRIVILEGED_APP -> privilegedAppReadiness()
        }

    private fun rootShellReadiness(): FreezeProviderReadiness = if (HShell.checkSU) FreezeProviderReadiness.READY else FreezeProviderReadiness.UNAVAILABLE

    private fun shizukuReadiness(): FreezeProviderReadiness =
        when {
            Shizuku.isPreV11() || !Shizuku.pingBinder() -> FreezeProviderReadiness.UNAVAILABLE
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED -> FreezeProviderReadiness.READY
            else -> FreezeProviderReadiness.PERMISSION_REQUIRED
        }

    private fun rootPackageManagerReadiness(): FreezeProviderReadiness =
        when {
            ContextCompat.checkSelfPermission(requireContext(), CHANGE_COMPONENT_ENABLED_STATE) == PackageManager.PERMISSION_GRANTED -> {
                FreezeProviderReadiness.READY
            }

            HShell.checkSU -> {
                FreezeProviderReadiness.PERMISSION_REQUIRED
            }

            else -> {
                FreezeProviderReadiness.UNAVAILABLE
            }
        }

    private fun dhizukuReadiness(): FreezeProviderReadiness =
        runCatching {
            when {
                !Dhizuku.init(app) -> FreezeProviderReadiness.UNAVAILABLE
                Dhizuku.isPermissionGranted() -> FreezeProviderReadiness.READY
                else -> FreezeProviderReadiness.PERMISSION_REQUIRED
            }
        }.getOrElse {
            HLog.e(it)
            FreezeProviderReadiness.UNAVAILABLE
        }

    private fun ownerReadiness(): FreezeProviderReadiness = if (HPolicy.isDeviceOwnerActive) FreezeProviderReadiness.READY else FreezeProviderReadiness.SETUP_REQUIRED

    private fun islandReadiness(configuration: FreezeConfiguration): FreezeProviderReadiness =
        when {
            !HIsland.isOwnerAppActive -> FreezeProviderReadiness.SETUP_REQUIRED
            configuration.mode == FreezeMode.HIDE && HIsland.freezePermissionGranted() -> FreezeProviderReadiness.READY
            configuration.mode == FreezeMode.SUSPEND && HIsland.suspendPermissionGranted() -> FreezeProviderReadiness.READY
            else -> FreezeProviderReadiness.PERMISSION_REQUIRED
        }

    private fun privilegedAppReadiness(): FreezeProviderReadiness = if (HPackages.isPrivilegedApp(app.packageName)) FreezeProviderReadiness.READY else FreezeProviderReadiness.UNAVAILABLE

    private fun requestFreezeProviderPermission(
        configuration: FreezeConfiguration,
        onReady: () -> Unit,
    ): Boolean =
        when (configuration.provider) {
            FreezeProvider.ROOT_GRANTED_PACKAGE_MANAGER -> requestRootPackageManagerPermission(onReady)
            FreezeProvider.DHIZUKU -> requestDhizukuPermission(onReady)
            FreezeProvider.SHIZUKU -> requestShizukuPermission(onReady)
            FreezeProvider.ISLAND -> requestIslandPermission(configuration, onReady)
            else -> false
        }

    private fun requestRootPackageManagerPermission(onReady: () -> Unit): Boolean {
        if (HShell.grantPermission(app.packageName, CHANGE_COMPONENT_ENABLED_STATE)) {
            onReady()
        } else {
            HUI.showToast(R.string.permission_denied)
        }
        return false
    }

    private fun requestDhizukuPermission(onReady: () -> Unit): Boolean {
        lifecycleScope.launch {
            val granted =
                runCatching {
                    callbackFlow {
                        Dhizuku.requestPermission(
                            object : DhizukuRequestPermissionListener() {
                                override fun onRequestPermission(grantResult: Int) {
                                    trySendBlocking(grantResult == PackageManager.PERMISSION_GRANTED)
                                }
                            },
                        )
                        awaitClose()
                    }.first()
                }.onFailure { HLog.e(it) }
                    .getOrDefault(false)
            if (granted) {
                if (HTarget.O) HDhizuku.setDelegatedScopes()
                onReady()
            } else {
                HUI.showToast(R.string.permission_denied)
            }
        }
        return false
    }

    private fun requestShizukuPermission(onReady: () -> Unit): Boolean {
        lifecycleScope.launch {
            val granted =
                runCatching {
                    callbackFlow {
                        val requestCode = 0
                        val listener =
                            Shizuku.OnRequestPermissionResultListener { resultCode, grantResult ->
                                if (resultCode != requestCode) return@OnRequestPermissionResultListener
                                trySendBlocking(grantResult == PackageManager.PERMISSION_GRANTED)
                            }
                        Shizuku.addRequestPermissionResultListener(listener)
                        Shizuku.requestPermission(requestCode)
                        awaitClose { Shizuku.removeRequestPermissionResultListener(listener) }
                    }.first()
                }.onFailure { HLog.e(it) }
                    .getOrDefault(false)
            if (granted) onReady() else HUI.showToast(R.string.permission_denied)
        }
        return false
    }

    private fun requestIslandPermission(
        configuration: FreezeConfiguration,
        onReady: () -> Unit,
    ): Boolean {
        pendingFreezePermissionAction = onReady
        requestPermissionLauncher.launch(
            if (configuration.mode == FreezeMode.HIDE) {
                HIsland.PERMISSION_FREEZE_PACKAGE
            } else {
                HIsland.PERMISSION_SUSPEND_PACKAGE
            },
        )
        return false
    }

    private fun resetDynamicShortcuts() {
        HShortcuts.removeAllDynamicShortcuts()
        HShortcuts.addDynamicShortcutAction(HailSettings.dynamicShortcutAction)
    }

    private fun iconPackName(pack: String): String =
        if (pack == HailData.ACTION_NONE) {
            getString(R.string.action_none)
        } else {
            iconPackNamesState.value[pack] ?: pack
        }

    private fun addPinShortcut() {
        MaterialAlertDialogBuilder(requireActivity())
            .setTitle(R.string.action_add_pin_shortcut)
            .setItems(R.array.pin_shortcut_entries) { _, which ->
                when (which) {
                    0 -> {
                        MaterialAlertDialogBuilder(requireActivity())
                            .setTitle(R.string.action_freeze_tag)
                            .setItems(HailData.tags.map { it.first }.toTypedArray()) { _, index ->
                                val tag = HailData.tags[index].first
                                HShortcuts.addPinShortcut(
                                    AppCompatResources.getDrawable(requireContext(), R.drawable.ic_round_frozen_shortcut)!!,
                                    HailApi.ACTION_FREEZE_TAG + tag,
                                    tag,
                                    HailApi.getIntentForTag(HailApi.ACTION_FREEZE_TAG, tag),
                                )
                            }.setNegativeButton(android.R.string.cancel, null)
                            .show()
                    }

                    1 -> {
                        MaterialAlertDialogBuilder(requireActivity())
                            .setTitle(R.string.action_unfreeze_tag)
                            .setItems(HailData.tags.map { it.first }.toTypedArray()) { _, index ->
                                val tag = HailData.tags[index].first
                                HShortcuts.addPinShortcut(
                                    AppCompatResources.getDrawable(requireContext(), R.drawable.ic_round_unfrozen_shortcut)!!,
                                    HailApi.ACTION_UNFREEZE_TAG + tag,
                                    tag,
                                    HailApi.getIntentForTag(HailApi.ACTION_UNFREEZE_TAG, tag),
                                )
                            }.setNegativeButton(android.R.string.cancel, null)
                            .show()
                    }

                    2 -> {
                        HShortcuts.addPinShortcut(
                            AppCompatResources.getDrawable(requireContext(), R.drawable.ic_round_frozen_shortcut)!!,
                            HailApi.ACTION_FREEZE_ALL,
                            getString(R.string.action_freeze_all),
                            Intent(HailApi.ACTION_FREEZE_ALL),
                        )
                    }

                    3 -> {
                        HShortcuts.addPinShortcut(
                            AppCompatResources.getDrawable(requireContext(), R.drawable.ic_round_unfrozen_shortcut)!!,
                            HailApi.ACTION_UNFREEZE_ALL,
                            getString(R.string.action_unfreeze_all),
                            Intent(HailApi.ACTION_UNFREEZE_ALL),
                        )
                    }

                    4 -> {
                        HShortcuts.addPinShortcut(
                            AppCompatResources.getDrawable(requireContext(), R.drawable.ic_round_frozen_shortcut)!!,
                            HailApi.ACTION_FREEZE_NON_WHITELISTED,
                            getString(R.string.action_freeze_non_whitelisted),
                            Intent(HailApi.ACTION_FREEZE_NON_WHITELISTED),
                        )
                    }

                    5 -> {
                        HShortcuts.addPinShortcut(
                            AppCompatResources.getDrawable(requireContext(), R.drawable.ic_outline_lock_shortcut)!!,
                            HailApi.ACTION_LOCK,
                            getString(R.string.action_lock),
                            Intent(HailApi.ACTION_LOCK),
                        )
                    }

                    6 -> {
                        HShortcuts.addPinShortcut(
                            AppCompatResources.getDrawable(requireContext(), R.drawable.ic_outline_lock_shortcut)!!,
                            HailApi.ACTION_LOCK_FREEZE,
                            getString(R.string.action_lock_freeze),
                            Intent(HailApi.ACTION_LOCK_FREEZE),
                        )
                    }
                }
            }.setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private suspend fun onTerminalResult(
        exitValue: Int,
        msg: String?,
    ) = withContext(Dispatchers.Main) {
        if (exitValue == 0 && msg.isNullOrBlank()) return@withContext
        MaterialAlertDialogBuilder(requireActivity())
            .apply {
                if (!msg.isNullOrBlank()) {
                    if (exitValue != 0) {
                        setTitle(getString(R.string.operation_failed, exitValue.toString()))
                    }
                    setMessage(msg)
                    setNeutralButton(android.R.string.copy) { _, _ -> HUI.copyText(msg) }
                } else if (exitValue != 0) {
                    setMessage(getString(R.string.operation_failed, exitValue.toString()))
                }
            }.setPositiveButton(android.R.string.ok, null)
            .show()
            .findViewById<MaterialTextView>(android.R.id.message)
            ?.setTextIsSelectable(true)
    }

    override fun onMenuItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_terminal -> showTerminalDialog()
            R.id.action_remove_owner -> (requireActivity() as MainActivity).ownerRemoveDialog()
            R.id.action_help -> findNavController().navigate(R.id.nav_about)
        }
        return false
    }

    override fun onCreateMenu(
        menu: Menu,
        inflater: MenuInflater,
    ) {
        inflater.inflate(R.menu.menu_settings, menu)
    }

    override fun onPrepareMenu(menu: Menu) {
        super.onPrepareMenu(menu)
        if (HailSettings.freezeConfiguration?.provider?.supports(ProviderCapability.TERMINAL) == true) {
            menu.findItem(R.id.action_terminal).isVisible = true
        } else if (HPolicy.isDeviceOwnerActive) {
            menu.findItem(R.id.action_remove_owner).isVisible = true
        }
    }

    private fun showTerminalDialog() {
        val binding = DialogInputBinding.inflate(layoutInflater)
        binding.inputLayout.setHint(R.string.command)
        binding.editText.run {
            setSingleLine()
            filters = arrayOf()
        }
        MaterialAlertDialogBuilder(requireActivity())
            .setTitle(R.string.action_terminal)
            .setView(binding.root)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                lifecycleScope.launch {
                    val result = AppManager.execute(binding.editText.text.toString())
                    onTerminalResult(result.first, result.second)
                }
            }.setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showDeviceOwnerSetup() {
        MaterialAlertDialogBuilder(requireActivity())
            .setTitle(R.string.title_set_owner)
            .setMessage(getString(R.string.msg_set_owner, HPolicy.ADB_COMMAND))
            .setPositiveButton(android.R.string.ok, null)
            .setNeutralButton(android.R.string.copy) { _, _ -> HUI.copyText(HPolicy.ADB_COMMAND) }
            .show()
            .findViewById<MaterialTextView>(android.R.id.message)
            ?.setTextIsSelectable(true)
    }
}
