@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.aistra.hail.ui.settings

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aistra.hail.BuildConfig
import com.aistra.hail.HailApp.Companion.app
import com.aistra.hail.R
import com.aistra.hail.app.HailData
import com.aistra.hail.app.HailSettings
import com.aistra.hail.app.SettingsData
import com.aistra.hail.ui.backup.BackupDialog
import com.aistra.hail.ui.backup.BackupRestoreViewModel
import com.aistra.hail.ui.backup.RestoreDialog
import com.aistra.hail.ui.components.AppBar
import com.aistra.hail.ui.icons.Adb
import com.aistra.hail.ui.icons.Android
import com.aistra.hail.ui.icons.AppShortcut
import com.aistra.hail.ui.icons.Apps
import com.aistra.hail.ui.icons.ArrowBack
import com.aistra.hail.ui.icons.BatteryChargingFull
import com.aistra.hail.ui.icons.BatterySaver
import com.aistra.hail.ui.icons.CleaningServices
import com.aistra.hail.ui.icons.DarkMode
import com.aistra.hail.ui.icons.DashboardCustomize
import com.aistra.hail.ui.icons.DeleteSweep
import com.aistra.hail.ui.icons.Dialpad
import com.aistra.hail.ui.icons.FilterBAndW
import com.aistra.hail.ui.icons.Fingerprint
import com.aistra.hail.ui.icons.Info
import com.aistra.hail.ui.icons.Layers
import com.aistra.hail.ui.icons.LockClock
import com.aistra.hail.ui.icons.ManageSearch
import com.aistra.hail.ui.icons.NotificationsActive
import com.aistra.hail.ui.icons.Palette
import com.aistra.hail.ui.icons.RemoveOwner
import com.aistra.hail.ui.icons.ScreenLockPortrait
import com.aistra.hail.ui.icons.Shortcut
import com.aistra.hail.ui.icons.Storage
import com.aistra.hail.ui.icons.Terminal
import com.aistra.hail.ui.icons.TextFields
import com.aistra.hail.ui.main.MainActivity
import com.aistra.hail.ui.theme.AppTheme
import com.aistra.hail.utils.AppIconCache
import com.aistra.hail.utils.HPackages
import com.aistra.hail.utils.HPolicy
import com.aistra.hail.utils.HShortcuts
import com.aistra.hail.utils.HSystem
import com.aistra.hail.utils.HTarget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.zhanghai.compose.preference.ListPreference
import me.zhanghai.compose.preference.ListPreferenceType
import me.zhanghai.compose.preference.ProvidePreferenceTheme
import me.zhanghai.compose.preference.SliderPreference
import me.zhanghai.compose.preference.SwitchPreference
import me.zhanghai.compose.preference.preference
import me.zhanghai.compose.preference.preferenceCategory

/**
 * The values a list preference offers, their localized labels and how the list is presented.
 */
private class ListEntries(
    val values: List<String>,
    val labels: Map<String, String>,
    val type: ListPreferenceType = ListPreferenceType.DROPDOWN_MENU,
)

private data class SettingsState(
    val iconPackValuesState: MutableState<List<String>>,
    val iconPackNamesState: MutableState<Map<String, String>>,
    val viewModel: BackupRestoreViewModel,
    val createBackupLauncher: androidx.activity.result.ActivityResultLauncher<String>,
    val dialogs: SettingsDialogState,
)

private data class SettingsCallbacks(
    val onWorkingModeChange: (MutableState<String>, String) -> Boolean,
    val showTerminalDialog: () -> Unit,
    val onOwnerRemoveDialog: () -> Unit,
    val navController: androidx.navigation.NavController?,
)

@Composable
fun SettingsRoute(navController: androidx.navigation.NavController? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mainViewModel: com.aistra.hail.ui.main.MainViewModel = viewModel()
    val viewModel: BackupRestoreViewModel = viewModel()

    val (iconPackValuesState, iconPackNamesState) = rememberIconPackState(scope)

    val dialogState = remember { SettingsDialogState() }

    val requestPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

    val createBackupLauncher =
        rememberLauncherForActivityResult(CreateDocument("application/zip")) { uri ->
            uri?.let { destinationUri ->
                context.contentResolver.takePersistableUriPermission(
                    destinationUri,
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
                viewModel.performBackup(destinationUri)
            }
        }

    val onWorkingModeChange =
        workingModeChangeHandler(context, scope, requestPermissionLauncher, dialogState)

    AppTheme {
        ProvidePreferenceTheme {
            SettingsContent(
                state =
                    SettingsState(
                        iconPackValuesState = iconPackValuesState,
                        iconPackNamesState = iconPackNamesState,
                        viewModel = viewModel,
                        createBackupLauncher = createBackupLauncher,
                        dialogs = dialogState,
                    ),
                callbacks =
                    SettingsCallbacks(
                        onWorkingModeChange = onWorkingModeChange,
                        showTerminalDialog = dialogState::openTerminal,
                        onOwnerRemoveDialog = { mainViewModel.ownerRemoveDialog() },
                        navController = navController,
                    ),
            )
        }
        SettingsDialogs(
            state = dialogState,
            context = context,
            scope = scope,
        )
    }
}

@Composable
private fun SettingsContent(
    state: SettingsState,
    callbacks: SettingsCallbacks,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier =
            Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            AppBar(
                title = {
                    Text(text = stringResource(R.string.title_settings))
                },
                navigationIcon = {
                    IconButton(onClick = { callbacks.navController?.popBackStack() }) {
                        Icon(
                            imageVector = ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                actions = {
                    SettingsAppBarActions(
                        showTerminalDialog = callbacks.showTerminalDialog,
                        onOwnerRemoveDialog = callbacks.onOwnerRemoveDialog,
                        navController = callbacks.navController,
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
        contentWindowInsets =
            WindowInsets.safeDrawing.only(
                WindowInsetsSides.Horizontal,
            ),
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            SettingsScreen(
                state = state,
                callbacks = callbacks,
            )
        }
    }
}

@Composable
private fun SettingsAppBarActions(
    showTerminalDialog: () -> Unit,
    onOwnerRemoveDialog: () -> Unit,
    navController: androidx.navigation.NavController?,
) {
    val settingsState = HailSettings.settingsData.collectAsState()
    val workingMode = settingsState.value.workingMode
    val showTerminal =
        workingMode.startsWith(HailData.SU) || workingMode.startsWith(HailData.SHIZUKU)
    val isDeviceOwnerActive by HPolicy.isDeviceOwnerActiveState.collectAsState()
    val showRemoveOwner = !showTerminal && isDeviceOwnerActive
    if (showTerminal) {
        IconButton(onClick = showTerminalDialog) {
            Icon(
                imageVector = Terminal,
                contentDescription = stringResource(R.string.action_terminal),
            )
        }
    }
    if (showRemoveOwner) {
        IconButton(onClick = onOwnerRemoveDialog) {
            Icon(
                imageVector = RemoveOwner,
                contentDescription = stringResource(R.string.title_remove_owner),
            )
        }
    }
    IconButton(onClick = { navController?.navigate("nav_about") }) {
        Icon(
            imageVector = Info,
            contentDescription = stringResource(R.string.title_about),
        )
    }
}

@Composable
private fun SettingsScreen(
    state: SettingsState,
    callbacks: SettingsCallbacks,
) {
    if (BuildConfig.DEBUG) {
        SideEffect {
            Log.d("SettingsRecompose", "SettingsScreen recomposed")
        }
    }
    val context = LocalContext.current
    val settingsState = HailSettings.settingsData.collectAsState()
    val prefs = rememberSettingsPreferenceStates(settingsState, context)
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        generalSettings(callbacks, prefs, context)
        appearanceSettings(state, prefs, context)
        searchAndShortcutSettings(prefs, context)
        autoFreezeSettings(prefs)
        shortcutSettings(state, prefs, context)
        cacheSettings(state, context)
    }
    SettingsBackupDialogs(state, context)
}

private class SettingsPreferenceStates {
    lateinit var workingMode: MutableState<String>
    lateinit var biometricLogin: MutableState<Boolean>
    lateinit var appTheme: MutableState<String>
    lateinit var iconPack: MutableState<String>
    lateinit var grayscaleIcon: MutableState<Boolean>
    lateinit var hideSectionHeaders: MutableState<Boolean>
    lateinit var compactIcon: MutableState<Boolean>
    lateinit var synthesizeAdaptiveIcons: MutableState<Boolean>
    lateinit var homeFontSize: MutableState<Float>
    lateinit var fuzzySearch: MutableState<Boolean>
    lateinit var nineKeySearch: MutableState<Boolean>
    lateinit var tileAction: MutableState<String>
    lateinit var autoFreezeAfterLock: MutableState<Boolean>
    lateinit var autoFreezeDelay: MutableState<Float>
    lateinit var skipWhileCharging: MutableState<Boolean>
    lateinit var skipForegroundApp: MutableState<Boolean>
    lateinit var skipNotifyingApp: MutableState<Boolean>
    lateinit var dynamicShortcutAction: MutableState<String>
}

@Composable
private fun rememberSettingsPreferenceStates(
    settingsState: State<SettingsData>,
    context: Context,
): SettingsPreferenceStates {
    val prefs = remember { SettingsPreferenceStates() }
    rememberGeneralPreferenceStates(prefs, settingsState)
    rememberAutoFreezePreferenceStates(prefs, settingsState, context)
    return prefs
}

@Composable
private fun rememberGeneralPreferenceStates(
    prefs: SettingsPreferenceStates,
    settingsState: State<SettingsData>,
) {
    prefs.workingMode = rememberSettingState(settingsState, SettingsData::workingMode) { HailSettings.workingMode = it }
    prefs.biometricLogin =
        rememberSettingState(settingsState, SettingsData::biometricLogin) { value ->
            HailSettings.biometricLogin = value
            if (value) resetDynamicShortcuts()
        }
    prefs.appTheme =
        rememberSettingState(settingsState, SettingsData::appTheme) { value ->
            HailSettings.appTheme = value
            app.setAppTheme(value)
        }
    prefs.iconPack =
        rememberSettingState(settingsState, SettingsData::iconPack) { value ->
            HailSettings.iconPack = value
            AppIconCache.clear()
        }
    prefs.grayscaleIcon = rememberSettingState(settingsState, SettingsData::grayscaleIcon) { HailSettings.grayscaleIcon = it }
    prefs.hideSectionHeaders = rememberSettingState(settingsState, SettingsData::hideSectionHeaders) { HailSettings.hideSectionHeaders = it }
    prefs.compactIcon = rememberSettingState(settingsState, SettingsData::compactIcon) { HailSettings.compactIcon = it }
    prefs.synthesizeAdaptiveIcons =
        rememberSettingState(settingsState, SettingsData::synthesizeAdaptiveIcons) { HailSettings.synthesizeAdaptiveIcons = it }
    prefs.homeFontSize = rememberSettingState(settingsState, SettingsData::homeFontSize) { HailSettings.homeFontSize = it }
    prefs.fuzzySearch = rememberSettingState(settingsState, SettingsData::fuzzySearch) { HailSettings.fuzzySearch = it }
    prefs.nineKeySearch = rememberSettingState(settingsState, SettingsData::nineKeySearch) { HailSettings.nineKeySearch = it }
    prefs.tileAction = rememberSettingState(settingsState, SettingsData::tileAction) { HailSettings.tileAction = it }
}

@Composable
private fun rememberAutoFreezePreferenceStates(
    prefs: SettingsPreferenceStates,
    settingsState: State<SettingsData>,
    context: Context,
) {
    prefs.autoFreezeAfterLock =
        rememberSettingState(settingsState, SettingsData::autoFreezeAfterLock) { value ->
            HailSettings.autoFreezeAfterLock = value
            app.setAutoFreezeService(value)
        }
    prefs.autoFreezeDelay = rememberSettingState(settingsState, SettingsData::autoFreezeDelay) { HailSettings.autoFreezeDelay = it }
    prefs.skipWhileCharging = rememberSettingState(settingsState, SettingsData::skipWhileCharging) { HailSettings.skipWhileCharging = it }
    prefs.skipForegroundApp =
        rememberSettingState(settingsState, SettingsData::skipForegroundApp) { value ->
            if (value && !HSystem.checkOpUsageStats(context)) {
                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } else {
                HailSettings.skipForegroundApp = value
            }
        }
    prefs.skipNotifyingApp =
        rememberSettingState(settingsState, SettingsData::skipNotifyingApp) { value ->
            val isGranted =
                NotificationManagerCompat
                    .getEnabledListenerPackages(context)
                    .contains(context.packageName)
            if (value && !isGranted) {
                app.setAutoFreezeServiceEnabled(true)
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } else {
                HailSettings.skipNotifyingApp = value
            }
        }
    prefs.dynamicShortcutAction =
        rememberSettingState(settingsState, SettingsData::dynamicShortcutAction) { value ->
            HailSettings.dynamicShortcutAction = value
            HShortcuts.removeAllDynamicShortcuts()
            HShortcuts.addDynamicShortcutAction(value)
        }
}

@Composable
private fun SettingsBackupDialogs(
    state: SettingsState,
    context: Context,
) {
    var showBackupDialog by remember { mutableStateOf(false) }
    val restoreState by state.viewModel.restoreState.collectAsStateWithLifecycle()
    if (showBackupDialog) {
        BackupDialog(
            onDismissRequest = { showBackupDialog = false },
            viewModel = state.viewModel,
            onCreateBackupClick = {
                showBackupDialog = false
                val appName = app.getString(R.string.app_name).lowercase()
                val versionName =
                    context
                        .packageManager
                        .getPackageInfo(context.packageName, 0)
                        .versionName
                        ?.substringBefore("-g")
                        ?: "unknown"
                state.createBackupLauncher.launch("$appName-$versionName-${System.currentTimeMillis()}.hail")
            },
        )
    }
    if (restoreState.fileName != null) {
        RestoreDialog(
            onDismissRequest = state.viewModel::clearStagedArchive,
            viewModel = state.viewModel,
            onRestoreConfirmed = state.viewModel::onRestoreConfirmed,
        )
    }
}

private fun LazyListScope.generalSettings(
    callbacks: SettingsCallbacks,
    prefs: SettingsPreferenceStates,
    context: Context,
) {
    listPreference(
        state = prefs.workingMode,
        onValueChange = callbacks.onWorkingModeChange,
        entries = options(context, HailData.WORKING_MODE_VALUES, R.array.working_mode_entries, ListPreferenceType.ALERT_DIALOG),
        titleId = R.string.working_mode,
        icon = Adb,
    )
    switchPreference(
        state = prefs.biometricLogin,
        titleId = R.string.action_biometric,
        icon = Fingerprint,
    )
    preference(
        key = "data",
        title = { Text(text = stringResource(R.string.action_data)) },
        summary = { Text(text = stringResource(R.string.summary_data)) },
        icon = { Icon(imageVector = Storage, contentDescription = null) },
        onClick = { callbacks.navController?.navigate("nav_data") },
    )
}

private fun LazyListScope.appearanceSettings(
    state: SettingsState,
    prefs: SettingsPreferenceStates,
    context: Context,
) {
    val iconPackValues by state.iconPackValuesState
    horizontalDivider()
    preferenceCategory(key = "customize", title = { Text(text = stringResource(R.string.title_customize)) })
    listPreference(
        state = prefs.appTheme,
        entries = options(context, HailData.APP_THEME_VALUES, R.array.app_theme_entries),
        titleId = R.string.app_theme,
        icon = DarkMode,
    )
    listPreference(
        state = prefs.iconPack,
        entries = ListEntries(iconPackValues, iconPackValues.associateWith { iconPackName(it, state.iconPackNamesState.value) }),
        titleId = R.string.icon_pack,
        icon = Palette,
    )
    switchPreference(
        state = prefs.grayscaleIcon,
        titleId = R.string.grayscale_icon,
        icon = FilterBAndW,
    )
    switchPreference(
        state = prefs.hideSectionHeaders,
        titleId = R.string.hide_section_headers,
        icon = DashboardCustomize,
    )
    switchPreference(
        state = prefs.compactIcon,
        titleId = R.string.compact_icon,
        icon = Apps,
    )
    switchPreference(
        state = prefs.synthesizeAdaptiveIcons,
        titleId = R.string.synthesize_adaptive_icons,
        icon = Layers,
    )
    sliderPreference(
        state = prefs.homeFontSize,
        titleId = R.string.home_font_size,
        range = 11..16,
        icon = TextFields,
    )
}

private fun LazyListScope.searchAndShortcutSettings(
    prefs: SettingsPreferenceStates,
    context: Context,
) {
    switchPreference(
        state = prefs.fuzzySearch,
        titleId = R.string.fuzzy_search,
        icon = ManageSearch,
    )
    switchPreference(
        state = prefs.nineKeySearch,
        titleId = R.string.nine_key,
        icon = Dialpad,
    )
    listPreference(
        state = prefs.tileAction,
        entries = options(context, HailData.TILE_ACTION_VALUES, R.array.tile_action_entries),
        titleId = R.string.tile_action,
        icon = DashboardCustomize,
    )
}

private fun LazyListScope.autoFreezeSettings(prefs: SettingsPreferenceStates) {
    horizontalDivider()
    preferenceCategory(key = "auto_freeze", title = { Text(text = stringResource(R.string.auto_freeze)) })
    switchPreference(
        state = prefs.autoFreezeAfterLock,
        titleId = R.string.auto_freeze_after_lock,
        icon = ScreenLockPortrait,
    )
    sliderPreference(
        state = prefs.autoFreezeDelay,
        titleId = R.string.auto_freeze_delay,
        range = 0..30,
        enabled = prefs.autoFreezeAfterLock.value,
        icon = LockClock,
    )
    switchPreference(
        state = prefs.skipWhileCharging,
        titleId = R.string.skip_while_charging,
        enabled = prefs.autoFreezeAfterLock.value,
        icon = BatteryChargingFull,
    )
    switchPreference(
        state = prefs.skipForegroundApp,
        titleId = R.string.skip_foreground_app,
        enabled = prefs.autoFreezeAfterLock.value,
        icon = Android,
    )
    switchPreference(
        state = prefs.skipNotifyingApp,
        titleId = R.string.skip_notifying_app,
        enabled = prefs.autoFreezeAfterLock.value,
        icon = NotificationsActive,
    )
}

private fun LazyListScope.shortcutSettings(
    state: SettingsState,
    prefs: SettingsPreferenceStates,
    context: Context,
) {
    horizontalDivider()
    preferenceCategory(key = "shortcuts", title = { Text(text = stringResource(R.string.title_shortcuts)) })
    preference(
        key = "add_pin_shortcut",
        title = { Text(text = stringResource(R.string.action_add_pin_shortcut)) },
        icon = {
            Icon(
                imageVector = Shortcut,
                contentDescription = null,
                modifier =
                    Modifier.scale(
                        scaleX = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f,
                        scaleY = 1f,
                    ),
            )
        },
        onClick = { state.dialogs.showPinShortcutDialog = true },
    )
    listPreference(
        state = prefs.dynamicShortcutAction,
        entries = options(context, HailData.DYNAMIC_SHORTCUT_ACTIONS, R.array.dynamic_shortcut_entries),
        titleId = R.string.dynamic_shortcut_action,
        icon = AppShortcut,
    )
    preference(
        key = "clear_dynamic_shortcuts",
        title = { Text(text = stringResource(R.string.action_clear_dynamic_shortcuts)) },
        icon = { Icon(imageVector = CleaningServices, contentDescription = null) },
        onClick = ::resetDynamicShortcuts,
    )
}

private fun LazyListScope.cacheSettings(
    state: SettingsState,
    context: Context,
) {
    horizontalDivider()
    preferenceCategory(key = "cache", title = { Text(text = stringResource(R.string.title_cache)) })
    preference(
        key = "rebuild_cache",
        title = { Text(text = stringResource(R.string.action_rebuild_cache)) },
        summary = { Text(text = stringResource(R.string.summary_rebuild_cache)) },
        icon = { Icon(imageVector = DeleteSweep, contentDescription = null) },
        onClick = { state.dialogs.showRebuildCacheDialog = true },
    )
    preference(
        key = "background_activity",
        title = { Text(text = stringResource(R.string.allow_background_activity)) },
        summary = { Text(text = stringResource(R.string.summary_background_activity)) },
        icon = { Icon(imageVector = BatterySaver, contentDescription = null) },
        onClick = { requestBackgroundActivity(context) },
    )
}

private fun LazyListScope.horizontalDivider() = item { HorizontalDivider() }

private fun LazyListScope.switchPreference(
    state: MutableState<Boolean>,
    @StringRes titleId: Int,
    enabled: Boolean = true,
    icon: ImageVector,
    mirrored: Boolean = false,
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
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier =
                    Modifier.scale(
                        scaleX = if (mirrored && LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f,
                        scaleY = 1f,
                    ),
            )
        },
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
    context: android.content.Context,
    values: List<String>,
    @ArrayRes entriesId: Int,
    type: ListPreferenceType = ListPreferenceType.DROPDOWN_MENU,
): ListEntries {
    val entries = context.resources.getStringArray(entriesId)
    return ListEntries(
        values = values,
        labels = values.mapIndexed { index, value -> value to entries.getOrElse(index) { value } }.toMap(),
        type = type,
    )
}

private fun resetDynamicShortcuts() {
    HShortcuts.removeAllDynamicShortcuts()
    HShortcuts.addDynamicShortcutAction(HailSettings.dynamicShortcutAction)
}

private fun iconPackName(
    pack: String,
    iconPackNames: Map<String, String>,
): String =
    if (pack == HailData.ACTION_NONE) {
        app.getString(R.string.action_none)
    } else {
        iconPackNames[pack] ?: pack
    }

private fun requestBackgroundActivity(context: android.content.Context) {
    val powerManager = context.getSystemService(PowerManager::class.java)
    if (powerManager.isIgnoringBatteryOptimizations(context.packageName)) return
    context.startActivity(
        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
        },
    )
}

@Composable
private fun rememberIconPackState(scope: CoroutineScope): Pair<MutableState<List<String>>, MutableState<Map<String, String>>> {
    val iconPackValuesState = remember { mutableStateOf(listOf(HailData.ACTION_NONE)) }
    val iconPackNamesState = remember { mutableStateOf(mapOf<String, String>()) }
    // Load icon packs on first composition
    SideEffect {
        if (iconPackValuesState.value.size == 1) {
            scope.launch(Dispatchers.IO) {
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
    }
    return iconPackValuesState to iconPackNamesState
}

private fun workingModeChangeHandler(
    context: Context,
    scope: CoroutineScope,
    requestPermissionLauncher: ActivityResultLauncher<String>,
    dialogState: SettingsDialogState,
): (MutableState<String>, String) -> Boolean =
    { rememberState, mode ->
        handleWorkingModeChange(
            rememberState = rememberState,
            mode = mode,
            ctx =
                WorkingModeContext(
                    context = context,
                    scope = scope,
                    requestPermissionLauncher = requestPermissionLauncher,
                    onShowDeviceOwnerDialog = { dialogState.showDeviceOwnerDialog = true },
                ),
        )
    }
