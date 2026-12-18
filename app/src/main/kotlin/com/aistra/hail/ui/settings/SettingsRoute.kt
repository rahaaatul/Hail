@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.aistra.hail.ui.settings

import android.Manifest.permission.CHANGE_COMPONENT_ENABLED_STATE
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aistra.hail.BuildConfig
import com.aistra.hail.HailApp.Companion.app
import com.aistra.hail.R
import com.aistra.hail.app.AppManager
import com.aistra.hail.app.HailApi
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

@Composable
fun SettingsRoute() {
    val context = LocalContext.current
    val mainActivity = context as? MainActivity

    val scope = rememberCoroutineScope()
    val viewModel: BackupRestoreViewModel = viewModel()

    val iconPackValuesState = remember { mutableStateOf(listOf(HailData.ACTION_NONE)) }
    val iconPackNamesState = remember { mutableStateOf(mapOf<String, String>()) }

    var showDeviceOwnerDialog by remember { mutableStateOf(false) }
    var showTerminalDialog by remember { mutableStateOf(false) }
    var terminalCommand by remember { mutableStateOf("") }
    var terminalResult by remember { mutableStateOf<Pair<Int, String?>?>(null) }
    var showRebuildCacheDialog by remember { mutableStateOf(false) }
    var showPinShortcutDialog by remember { mutableStateOf(false) }
    var showPinFreezeTagDialog by remember { mutableStateOf(false) }
    var showPinUnfreezeTagDialog by remember { mutableStateOf(false) }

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

    fun onWorkingModeChange(
        rememberState: MutableState<String>,
        mode: String,
    ): Boolean {
        when {
            mode.startsWith(HailData.OWNER) -> {
                if (!HPolicy.isDeviceOwnerActive) {
                    showDeviceOwnerDialog = true
                    return false
                }
            }

            mode.startsWith(HailData.DHIZUKU) -> {
                return runCatching {
                    Dhizuku.init(app)
                    when {
                        Dhizuku.isPermissionGranted() -> {
                            true
                        }

                        else -> {
                            scope.launch {
                                val result =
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
                                if (result) {
                                    rememberState.value = mode
                                    if (HTarget.O) HDhizuku.setDelegatedScopes()
                                }
                            }
                            false
                        }
                    }
                }.getOrElse {
                    HLog.e(it)
                    HUI.showToast(R.string.permission_denied)
                    false
                }
            }

            mode.startsWith(HailData.SU) -> {
                if (!HShell.checkSU) {
                    HUI.showToast(R.string.permission_denied)
                    return false
                }
            }

            mode == HailData.MODE_JAILBREAK_DISABLE -> {
                if (
                    ContextCompat.checkSelfPermission(
                        context,
                        CHANGE_COMPONENT_ENABLED_STATE,
                    ) == PackageManager.PERMISSION_DENIED &&
                    !HShell.grantPermission(context.packageName, CHANGE_COMPONENT_ENABLED_STATE)
                ) {
                    HUI.showToast(R.string.permission_denied)
                    return false
                }
            }

            mode.startsWith(HailData.SHIZUKU) -> {
                return runCatching {
                    when {
                        Shizuku.isPreV11() -> {
                            throw IllegalStateException("unsupported shizuku version")
                        }

                        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED -> {
                            true
                        }

                        Shizuku.shouldShowRequestPermissionRationale() -> {
                            HUI.showToast(R.string.permission_denied)
                            false
                        }

                        else -> {
                            scope.launch {
                                val result =
                                    callbackFlow {
                                        val shizukuRequestCode = 0
                                        val listener =
                                            Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
                                                if (requestCode != shizukuRequestCode) return@OnRequestPermissionResultListener
                                                trySendBlocking(grantResult == PackageManager.PERMISSION_GRANTED)
                                            }
                                        Shizuku.addRequestPermissionResultListener(listener)
                                        Shizuku.requestPermission(shizukuRequestCode)
                                        awaitClose {
                                            Shizuku.removeRequestPermissionResultListener(listener)
                                        }
                                    }.first()
                                if (result) rememberState.value = mode
                            }
                            false
                        }
                    }
                }.getOrElse {
                    HLog.e(it)
                    HUI.showToast(R.string.shizuku_missing)
                    false
                }
            }

            mode.startsWith(HailData.ISLAND) -> {
                return runCatching {
                    when {
                        mode == HailData.MODE_ISLAND_HIDE && HIsland.freezePermissionGranted() -> {
                            true
                        }

                        mode == HailData.MODE_ISLAND_SUSPEND && HIsland.suspendPermissionGranted() -> {
                            true
                        }

                        else -> {
                            scope.launch {
                                requestPermissionLauncher.launch(
                                    if (mode == HailData.MODE_ISLAND_HIDE) {
                                        HIsland.PERMISSION_FREEZE_PACKAGE
                                    } else {
                                        HIsland.PERMISSION_SUSPEND_PACKAGE
                                    },
                                )
                            }
                            false
                        }
                    }
                }.getOrElse {
                    HLog.e(it)
                    HUI.showToast(R.string.permission_denied)
                    false
                }.also {
                    if (it) {
                        HIsland.checkOwnerApp()
                    }
                }
            }

            mode.startsWith(HailData.PRIVAPP) -> {
                if (!HPackages.isPrivilegedApp(app.packageName)) {
                    HUI.showToast(R.string.permission_denied)
                    return false
                }
            }
        }

        return true
    }

    suspend fun onTerminalResult(
        exitValue: Int,
        msg: String?,
    ) = withContext(Dispatchers.Main) {
        if (exitValue == 0 && msg.isNullOrBlank()) return@withContext
        terminalResult = Pair(exitValue, msg)
    }

    fun showTerminalDialog() {
        terminalCommand = ""
        showTerminalDialog = true
    }

    AppTheme {
        ProvidePreferenceTheme {
            SettingsContent(
                iconPackValuesState = iconPackValuesState,
                iconPackNamesState = iconPackNamesState,
                viewModel = viewModel,
                createBackupLauncher = createBackupLauncher,
                onWorkingModeChange = ::onWorkingModeChange,
                showTerminalDialog = ::showTerminalDialog,
                navController = mainActivity?.navController,
                onOwnerRemoveDialog = { mainActivity?.ownerRemoveDialog() },
            )
        }
        // Compose dialogs replacing Android MaterialAlertDialogBuilder.
        if (showDeviceOwnerDialog) {
            AlertDialog(
                onDismissRequest = { showDeviceOwnerDialog = false },
                title = { Text(text = stringResource(R.string.title_set_owner)) },
                text = { Text(text = context.getString(R.string.msg_set_owner, HPolicy.ADB_COMMAND)) },
                confirmButton = {
                    TextButton(onClick = { showDeviceOwnerDialog = false }) {
                        Text(text = stringResource(android.R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { HUI.copyText(HPolicy.ADB_COMMAND); showDeviceOwnerDialog = false }) {
                        Text(text = stringResource(android.R.string.copy))
                    }
                },
            )
        }
        if (showRebuildCacheDialog) {
            AlertDialog(
                onDismissRequest = { showRebuildCacheDialog = false },
                title = { Text(text = stringResource(R.string.action_rebuild_cache)) },
                text = { Text(text = stringResource(R.string.msg_confirm_rebuild_cache)) },
                confirmButton = {
                    TextButton(onClick = {
                        AppIconCache.clear()
                        AppMetaCache.clearAndRebuild()
                        showRebuildCacheDialog = false
                    }) {
                        Text(text = stringResource(R.string.action_rebuild_cache))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRebuildCacheDialog = false }) {
                        Text(text = stringResource(android.R.string.cancel))
                    }
                },
            )
        }
        if (showTerminalDialog) {
            AlertDialog(
                onDismissRequest = { showTerminalDialog = false },
                title = { Text(text = stringResource(R.string.action_terminal)) },
                text = {
                    OutlinedTextField(
                        value = terminalCommand,
                        onValueChange = { terminalCommand = it },
                        label = { Text(text = stringResource(R.string.command)) },
                        singleLine = true,
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        showTerminalDialog = false
                        scope.launch {
                            val result = AppManager.execute(terminalCommand)
                            onTerminalResult(result.first, result.second)
                        }
                    }) {
                        Text(text = stringResource(android.R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showTerminalDialog = false }) {
                        Text(text = stringResource(android.R.string.cancel))
                    }
                },
            )
        }
        terminalResult?.let { (exitValue, msg) ->
            AlertDialog(
                onDismissRequest = { terminalResult = null },
                title = {
                    if (!msg.isNullOrBlank() && exitValue != 0) {
                        Text(text = context.getString(R.string.operation_failed, exitValue.toString()))
                    }
                },
                text = {
                    if (!msg.isNullOrBlank()) {
                        Text(text = msg)
                    } else if (exitValue != 0) {
                        Text(text = context.getString(R.string.operation_failed, exitValue.toString()))
                    }
                },
                confirmButton = {
                    TextButton(onClick = { terminalResult = null }) {
                        Text(text = stringResource(android.R.string.ok))
                    }
                },
                dismissButton = {
                    if (!msg.isNullOrBlank()) {
                        TextButton(onClick = { HUI.copyText(msg!!); terminalResult = null }) {
                            Text(text = stringResource(android.R.string.copy))
                        }
                    }
                },
            )
        }
        if (showPinShortcutDialog) {
            val entries = context.resources.getStringArray(R.array.pin_shortcut_entries)
            AlertDialog(
                onDismissRequest = { showPinShortcutDialog = false },
                title = { Text(text = stringResource(R.string.action_add_pin_shortcut)) },
                text = {
                    Column {
                        entries.forEachIndexed { index, label ->
                            TextButton(onClick = {
                                showPinShortcutDialog = false
                                when (index) {
                                    0 -> showPinFreezeTagDialog = true
                                    1 -> showPinUnfreezeTagDialog = true
                                    2 -> HShortcuts.addPinShortcut(
                                        AppCompatResources.getDrawable(context, R.drawable.ic_round_frozen_shortcut)!!,
                                        HailApi.ACTION_FREEZE_ALL,
                                        context.getString(R.string.action_freeze_all),
                                        Intent(HailApi.ACTION_FREEZE_ALL),
                                    )
                                    3 -> HShortcuts.addPinShortcut(
                                        AppCompatResources.getDrawable(context, R.drawable.ic_round_unfrozen_shortcut)!!,
                                        HailApi.ACTION_UNFREEZE_ALL,
                                        context.getString(R.string.action_unfreeze_all),
                                        Intent(HailApi.ACTION_UNFREEZE_ALL),
                                    )
                                    4 -> HShortcuts.addPinShortcut(
                                        AppCompatResources.getDrawable(context, R.drawable.ic_round_frozen_shortcut)!!,
                                        HailApi.ACTION_FREEZE_NON_WHITELISTED,
                                        context.getString(R.string.action_freeze_unpinned),
                                        Intent(HailApi.ACTION_FREEZE_NON_WHITELISTED),
                                    )
                                    5 -> HShortcuts.addPinShortcut(
                                        AppCompatResources.getDrawable(context, R.drawable.ic_outline_lock_shortcut)!!,
                                        HailApi.ACTION_LOCK,
                                        context.getString(R.string.action_lock),
                                        Intent(HailApi.ACTION_LOCK),
                                    )
                                    6 -> HShortcuts.addPinShortcut(
                                        AppCompatResources.getDrawable(context, R.drawable.ic_outline_lock_shortcut)!!,
                                        HailApi.ACTION_LOCK_FREEZE,
                                        context.getString(R.string.action_lock_freeze),
                                        Intent(HailApi.ACTION_LOCK_FREEZE),
                                    )
                                }
                            }) {
                                Text(text = label)
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showPinShortcutDialog = false }) {
                        Text(text = stringResource(android.R.string.cancel))
                    }
                },
            )
        }
        if (showPinFreezeTagDialog) {
            AlertDialog(
                onDismissRequest = { showPinFreezeTagDialog = false },
                title = { Text(text = stringResource(R.string.action_freeze_tag)) },
                text = {
                    Column {
                        HailData.tags.forEach { (label, _) ->
                            TextButton(onClick = {
                                val tag = label
                                HShortcuts.addPinShortcut(
                                    AppCompatResources.getDrawable(context, R.drawable.ic_round_frozen_shortcut)!!,
                                    HailApi.ACTION_FREEZE_TAG + tag,
                                    tag,
                                    HailApi.getIntentForTag(HailApi.ACTION_FREEZE_TAG, tag),
                                )
                                showPinFreezeTagDialog = false
                            }) {
                                Text(text = label)
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showPinFreezeTagDialog = false }) {
                        Text(text = stringResource(android.R.string.cancel))
                    }
                },
            )
        }
        if (showPinUnfreezeTagDialog) {
            AlertDialog(
                onDismissRequest = { showPinUnfreezeTagDialog = false },
                title = { Text(text = stringResource(R.string.action_unfreeze_tag)) },
                text = {
                    Column {
                        HailData.tags.forEach { (label, _) ->
                            TextButton(onClick = {
                                val tag = label
                                HShortcuts.addPinShortcut(
                                    AppCompatResources.getDrawable(context, R.drawable.ic_round_unfrozen_shortcut)!!,
                                    HailApi.ACTION_UNFREEZE_TAG + tag,
                                    tag,
                                    HailApi.getIntentForTag(HailApi.ACTION_UNFREEZE_TAG, tag),
                                )
                                showPinUnfreezeTagDialog = false
                            }) {
                                Text(text = label)
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showPinUnfreezeTagDialog = false }) {
                        Text(text = stringResource(android.R.string.cancel))
                    }
                },
            )
        }
    }
}

@Composable
private fun SettingsContent(
    iconPackValuesState: MutableState<List<String>>,
    iconPackNamesState: MutableState<Map<String, String>>,
    viewModel: BackupRestoreViewModel,
    createBackupLauncher: androidx.activity.result.ActivityResultLauncher<String>,
    onWorkingModeChange: (MutableState<String>, String) -> Boolean,
    showTerminalDialog: () -> Unit,
    navController: androidx.navigation.NavController?,
    onOwnerRemoveDialog: () -> Unit,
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
                    IconButton(onClick = { navController?.popBackStack() }) {
                        Icon(
                            imageVector = ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                actions = {
                    SettingsAppBarActions(
                        showTerminalDialog = showTerminalDialog,
                        onOwnerRemoveDialog = onOwnerRemoveDialog,
                        navController = navController,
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
                iconPackValuesState = iconPackValuesState,
                iconPackNamesState = iconPackNamesState,
                viewModel = viewModel,
                createBackupLauncher = createBackupLauncher,
                onWorkingModeChange = onWorkingModeChange,
                navController = navController,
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
    iconPackValuesState: MutableState<List<String>>,
    iconPackNamesState: MutableState<Map<String, String>>,
    viewModel: BackupRestoreViewModel,
    createBackupLauncher: androidx.activity.result.ActivityResultLauncher<String>,
    onWorkingModeChange: (MutableState<String>, String) -> Boolean,
    navController: androidx.navigation.NavController?,
) {
    if (BuildConfig.DEBUG) {
        SideEffect {
            Log.d("SettingsRecompose", "SettingsScreen recomposed")
        }
    }
    val iconPackValues by iconPackValuesState
    val settingsState = HailSettings.settingsData.collectAsState()

    val workingMode = rememberSettingState(settingsState, SettingsData::workingMode) { HailSettings.workingMode = it }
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
    val hideSectionHeaders = rememberSettingState(settingsState, SettingsData::hideSectionHeaders) { HailSettings.hideSectionHeaders = it }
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
    val context = LocalContext.current
    val skipForegroundApp =
        rememberSettingState(settingsState, SettingsData::skipForegroundApp) { value ->
            if (value && !HSystem.checkOpUsageStats(context)) {
                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } else {
                HailSettings.skipForegroundApp = value
            }
        }
    val skipNotifyingApp =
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
    val dynamicShortcutAction =
        rememberSettingState(settingsState, SettingsData::dynamicShortcutAction) { value ->
            HailSettings.dynamicShortcutAction = value
            HShortcuts.removeAllDynamicShortcuts()
            HShortcuts.addDynamicShortcutAction(value)
        }

    var showBackupDialog by remember { mutableStateOf(false) }
    val restoreState by viewModel.restoreState.collectAsStateWithLifecycle()
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        listPreference(
            state = workingMode,
            onValueChange = onWorkingModeChange,
            entries = options(context, HailData.WORKING_MODE_VALUES, R.array.working_mode_entries, ListPreferenceType.ALERT_DIALOG),
            titleId = R.string.working_mode,
            icon = Adb,
        )
        switchPreference(
            state = biometricLogin,
            titleId = R.string.action_biometric,
            icon = Fingerprint,
        )
        preference(
            key = "data",
            title = { Text(text = stringResource(R.string.action_data)) },
            summary = { Text(text = stringResource(R.string.summary_data)) },
            icon = { Icon(imageVector = Storage, contentDescription = null) },
            onClick = {
                navController?.navigate("nav_data")
            },
        )
        horizontalDivider()
        preferenceCategory(key = "customize", title = { Text(text = stringResource(R.string.title_customize)) })
        listPreference(
            state = appTheme,
            entries = options(context, HailData.APP_THEME_VALUES, R.array.app_theme_entries),
            titleId = R.string.app_theme,
            icon = DarkMode,
        )
        listPreference(
            state = iconPack,
            entries = ListEntries(iconPackValues, iconPackValues.associateWith { iconPackName(it, iconPackNamesState.value) }),
            titleId = R.string.icon_pack,
            icon = Palette,
        )
        switchPreference(
            state = grayscaleIcon,
            titleId = R.string.grayscale_icon,
            icon = FilterBAndW,
        )
        switchPreference(
            state = hideSectionHeaders,
            titleId = R.string.hide_section_headers,
            icon = DashboardCustomize,
        )
        switchPreference(
            state = compactIcon,
            titleId = R.string.compact_icon,
            icon = Apps,
        )
        switchPreference(
            state = synthesizeAdaptiveIcons,
            titleId = R.string.synthesize_adaptive_icons,
            icon = Layers,
        )
        sliderPreference(
            state = homeFontSize,
            titleId = R.string.home_font_size,
            range = 11..16,
            icon = TextFields,
        )
        switchPreference(
            state = fuzzySearch,
            titleId = R.string.fuzzy_search,
            icon = ManageSearch,
        )
        switchPreference(
            state = nineKeySearch,
            titleId = R.string.nine_key,
            icon = Dialpad,
        )
        listPreference(
            state = tileAction,
            entries = options(context, HailData.TILE_ACTION_VALUES, R.array.tile_action_entries),
            titleId = R.string.tile_action,
            icon = DashboardCustomize,
        )
        horizontalDivider()
        preferenceCategory(key = "auto_freeze", title = { Text(text = stringResource(R.string.auto_freeze)) })
        switchPreference(
            state = autoFreezeAfterLock,
            titleId = R.string.auto_freeze_after_lock,
            icon = ScreenLockPortrait,
        )
        sliderPreference(
            state = autoFreezeDelay,
            titleId = R.string.auto_freeze_delay,
            range = 0..30,
            enabled = autoFreezeAfterLock.value,
            icon = LockClock,
        )
        switchPreference(
            state = skipWhileCharging,
            titleId = R.string.skip_while_charging,
            enabled = autoFreezeAfterLock.value,
            icon = BatteryChargingFull,
        )
        switchPreference(
            state = skipForegroundApp,
            titleId = R.string.skip_foreground_app,
            enabled = autoFreezeAfterLock.value,
            icon = Android,
        )
        switchPreference(
            state = skipNotifyingApp,
            titleId = R.string.skip_notifying_app,
            enabled = autoFreezeAfterLock.value,
            icon = NotificationsActive,
        )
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
            onClick = { showPinShortcutDialog = true },
        )
        listPreference(
            state = dynamicShortcutAction,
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
        horizontalDivider()
        preferenceCategory(key = "cache", title = { Text(text = stringResource(R.string.title_cache)) })
        preference(
            key = "rebuild_cache",
            title = { Text(text = stringResource(R.string.action_rebuild_cache)) },
            summary = { Text(text = stringResource(R.string.summary_rebuild_cache)) },
            icon = { Icon(imageVector = DeleteSweep, contentDescription = null) },
            onClick = { showRebuildCacheDialog = true },
        )
        preference(
            key = "background_activity",
            title = { Text(text = stringResource(R.string.allow_background_activity)) },
            summary = { Text(text = stringResource(R.string.summary_background_activity)) },
            icon = { Icon(imageVector = BatterySaver, contentDescription = null) },
            onClick = { requestBackgroundActivity(context) },
        )
    }
    if (showBackupDialog) {
        BackupDialog(
            onDismissRequest = { showBackupDialog = false },
            viewModel = viewModel,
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
