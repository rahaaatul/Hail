package com.aistra.hail.ui.apps

import android.content.pm.ApplicationInfo
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aistra.hail.BuildConfig
import com.aistra.hail.HailApp.Companion.app
import com.aistra.hail.R
import com.aistra.hail.app.AppManager
import com.aistra.hail.app.HailData
import com.aistra.hail.app.HailSettings
import com.aistra.hail.extensions.exportFileName
import com.aistra.hail.ui.components.AppBar
import com.aistra.hail.ui.components.ProgressDialog
import com.aistra.hail.ui.icons.Close
import com.aistra.hail.ui.icons.FilterList
import com.aistra.hail.ui.icons.SelectAll
import com.aistra.hail.ui.main.MainActivity
import com.aistra.hail.ui.theme.AppTheme
import com.aistra.hail.utils.AppMetaCache
import com.aistra.hail.utils.HFiles
import com.aistra.hail.utils.HPackages
import com.aistra.hail.utils.HPolicy
import com.aistra.hail.utils.HUI
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.FileInputStream

@Composable
fun AppsRoute() {
    val context = LocalContext.current
    val ui =
        (context as? MainActivity)?.appsUi
            ?: error("AppsRoute must be hosted by MainActivity")
    val model: AppsViewModel = viewModel()
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val exportState = remember { ApkExportState() }
    val exportApk = rememberApkExportLauncher(context, scope, exportState)
    var uninstallTarget by remember { mutableStateOf<UninstallTarget?>(null) }

    // Replicate onResume(): reload app list whenever the screen resumes.
    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    model.updateAppList()
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    AppsModelObserver(model = model, ui = ui)

    val actions =
        rememberAppsActions(
            ui = ui,
            env =
                AppsActionEnv(
                    activity = context as MainActivity,
                    model = model,
                    scope = scope,
                    onShowUninstallDialog = { name, pkg ->
                        uninstallTarget = UninstallTarget(name, pkg)
                    },
                ),
            onLaunchExportApk = { pkg, fileName ->
                exportState.pkg = pkg
                exportApk.launch(fileName)
            },
        )

    AppTheme {
        AppsHostScreen(
            model = model,
            ui = ui,
            actions = actions,
            onToggleSelectAll = { toggleSelectAll(model, ui) },
        )
        AppsDialogs(
            model = model,
            scope = scope,
            exportProgress = exportState.progress,
            uninstallTarget = uninstallTarget,
            onDismissUninstall = { uninstallTarget = null },
        )
    }
}

private data class UninstallTarget(
    val name: String,
    val pkg: String,
)

private class ApkExportState {
    var pkg by mutableStateOf<String?>(null)
    var progress by mutableStateOf(false)
}

@Composable
private fun rememberApkExportLauncher(
    context: android.content.Context,
    scope: CoroutineScope,
    state: ApkExportState,
) = rememberLauncherForActivityResult(CreateDocument("application/vnd.android.package-archive")) { uri ->
    val pkg = state.pkg
    state.pkg = null
    if (pkg != null && uri != null) {
        scope.launch {
            state.progress = true
            try {
                exportApkToUri(context, uri, pkg)
            } finally {
                state.progress = false
            }
        }
    }
}

private data class AppsActionEnv(
    val activity: MainActivity,
    val model: AppsViewModel,
    val scope: CoroutineScope,
    val onShowUninstallDialog: (String, String) -> Unit,
)

@Composable
private fun AppsDialogs(
    model: AppsViewModel,
    scope: CoroutineScope,
    exportProgress: Boolean,
    uninstallTarget: UninstallTarget?,
    onDismissUninstall: () -> Unit,
) {
    if (exportProgress) {
        ProgressDialog()
    }
    uninstallTarget?.let { target ->
        UninstallDialog(
            target = target,
            onDismiss = onDismissUninstall,
            onConfirm = {
                scope.launch {
                    val (success, error) =
                        withContext(Dispatchers.IO) { AppManager.uninstallApp(target.pkg) }
                    if (success) {
                        model.updateAppList(true)
                        HUI.showToast(R.string.msg_uninstalled, target.name)
                    } else {
                        HUI.showToast(
                            R.string.operation_failed,
                            error?.takeIf { it.isNotBlank() } ?: target.name,
                        )
                    }
                    onDismissUninstall()
                }
            },
        )
    }
}

@Composable
private fun AppsModelObserver(
    model: AppsViewModel,
    ui: AppsUiState,
) {
    // Track state for observation-driven re-filtering.
    var lastAppsHash by remember { mutableStateOf<Int?>(null) }
    var lastQuery by remember { mutableStateOf(model.query.value ?: "") }

    // Replicate observeModel(): re-filter when the app list changes.
    val apps by model.apps.observeAsState()
    val appsHash = apps?.hashCode()
    LaunchedEffect(appsHash, model) {
        if (appsHash != lastAppsHash) {
            lastAppsHash = appsHash
            model.updateDisplayAppList()
        }
    }

    // Re-filter when query changes.
    val query by model.query.observeAsState("")
    LaunchedEffect(query, model) {
        if (query != lastQuery) {
            lastQuery = query
            model.updateDisplayAppList()
        }
    }

    // Consume the one-shot empty-toast flag when displayApps changes.
    val displayApps by model.displayApps.observeAsState()
    LaunchedEffect(displayApps, ui) {
        val empty = displayApps.isNullOrEmpty()
        if (ui.showEmptyToast) {
            ui.showEmptyToast = false
            if (empty) {
                HUI.showToast(R.string.msg_no_apps_match)
            }
        }
    }

    // Set the empty-toast flag whenever a refresh starts.
    val isRefreshing by model.isRefreshing.observeAsState(false)
    LaunchedEffect(isRefreshing, ui) {
        if (isRefreshing) {
            ui.showEmptyToast = true
        }
    }

    // Background reload: whenever the app metadata cache revision changes, re-filter.
    val cacheRevision by AppMetaCache.revision.collectAsStateWithLifecycle()
    LaunchedEffect(cacheRevision, model) {
        model.updateDisplayAppList()
    }
}

private suspend fun exportApkToUri(
    context: android.content.Context,
    uri: android.net.Uri,
    pkg: String,
) {
    val applicationInfo =
        withContext(Dispatchers.IO) { HPackages.getApplicationInfoOrNull(pkg) }
            ?: run {
                HUI.showToast(R.string.operation_failed, pkg)
                return
            }
    runCatching {
        withContext(Dispatchers.IO) {
            FileInputStream(applicationInfo.sourceDir).use { source ->
                context.contentResolver.openOutputStream(uri, "rwt").use { target ->
                    if (target == null) return@withContext
                    HFiles.copy(source, target)
                }
            }
        }
    }.onSuccess {
        HUI.showToast(R.string.msg_extract_apk, uri.toString())
    }.onFailure {
        HUI.showToast(R.string.operation_failed, it.localizedMessage ?: "Unknown", true)
    }
}

@Composable
private fun rememberAppsActions(
    ui: AppsUiState,
    env: AppsActionEnv,
    onLaunchExportApk: (String, String) -> Unit,
) = remember(ui, env.activity, env.model, env.scope) {
    AppsActions(
        onToggleChecked = { pkg, checked ->
            if (checked) {
                HailData.addCheckedApp(pkg)
            } else {
                HailData.removeCheckedApp(pkg)
            }
            ui.checkedRevision++
        },
        onAction = { info, action ->
            handleAppAction(env, info, action)
        },
        onCopyText = { text ->
            HUI.copyText(text)
            HUI.showToast(R.string.msg_text_copied, text)
        },
        onExtractApk = { info ->
            val pkg = info.packageName
            val fileName = HPackages.getUnhiddenPackageInfoOrNull(pkg)?.exportFileName ?: pkg
            onLaunchExportApk(pkg, fileName)
        },
    )
}

private fun handleAppAction(
    env: AppsActionEnv,
    info: ApplicationInfo,
    action: AppAction,
) {
    val name = AppMetaCache.get(info.packageName)?.name ?: info.packageName
    val pkg = info.packageName
    when (action) {
        AppAction.DETAILS -> {
            HUI.startActivity(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                HPackages.packageUri(pkg),
            )
        }

        AppAction.UNINSTALL -> {
            uninstallApp(env.activity, name, pkg, env.onShowUninstallDialog)
        }

        AppAction.FORCE_STOP -> {
            env.scope.launch {
                val success = withContext(Dispatchers.IO) { AppManager.forceStopApp(pkg) }
                if (success) {
                    HUI.showToast(R.string.msg_force_stopped, name)
                } else {
                    HUI.showToast(R.string.operation_failed, name)
                }
            }
        }

        AppAction.REINSTALL -> {
            env.scope.launch {
                val (success, error) = withContext(Dispatchers.IO) { AppManager.reinstallApp(pkg) }
                if (success) {
                    env.model.updateAppList(true)
                    HUI.showToast(R.string.msg_reinstalled, name)
                } else {
                    HUI.showToast(R.string.operation_failed, error?.takeIf { it.isNotBlank() } ?: name)
                }
            }
        }
    }
}

private fun toggleSelectAll(
    model: AppsViewModel,
    ui: AppsUiState,
) {
    val displayedApps = model.displayApps.value.orEmpty()
    val selfPkg = BuildConfig.APPLICATION_ID
    val allChecked =
        displayedApps.isNotEmpty() && displayedApps.all { it.packageName == selfPkg || HailData.isChecked(it.packageName) }
    if (allChecked) {
        displayedApps.forEach { if (it.packageName != selfPkg) HailData.removeCheckedApp(it.packageName, false) }
    } else {
        displayedApps.forEach { if (it.packageName != selfPkg) HailData.addCheckedApp(it.packageName, 0, false) }
    }
    HailData.saveApps()
    ui.checkedRevision++
}

private fun uninstallApp(
    activity: MainActivity,
    name: String,
    pkg: String,
    onShowUninstallDialog: (String, String) -> Unit,
) {
    when {
        HPackages.isAppUninstalled(pkg) -> {
            HUI.showToast(R.string.app_not_installed)
        }

        pkg == app.packageName -> {
            when {
                HPolicy.isDeviceOwnerActive -> {
                    androidx.lifecycle
                        .ViewModelProvider(activity)
                        .get(com.aistra.hail.ui.main.MainViewModel::class.java)
                        .ownerRemoveDialog()
                }

                HPolicy.isProfileOwner -> {
                    HPolicy.removeProfileOwner()
                }

                HPolicy.isAdminActive -> {
                    HPolicy.removeActiveAdmin()
                }

                else -> {
                    onShowUninstallDialog(name, pkg)
                }
            }
        }

        HailSettings.workingMode == HailData.MODE_DEFAULT -> {
            AppManager.uninstallApp(pkg)
        }

        else -> {
            onShowUninstallDialog(name, pkg)
        }
    }
}

@Composable
private fun UninstallDialog(
    target: UninstallTarget,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = target.name) },
        text = { Text(text = stringResource(R.string.msg_uninstall)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(android.R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(android.R.string.cancel))
            }
        },
    )
}

@Composable
private fun AppsHostScreen(
    model: AppsViewModel,
    ui: AppsUiState,
    actions: AppsActions,
    onToggleSelectAll: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier =
            Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            AppsAppBar(
                model = model,
                ui = ui,
                scrollBehavior = scrollBehavior,
                onToggleSelectAll = onToggleSelectAll,
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
    ) { padding ->
        AppsScreen(
            model = model,
            ui = ui,
            actions = actions,
            padding = padding,
        )
    }
}

@Composable
private fun AppsAppBar(
    model: AppsViewModel,
    ui: AppsUiState,
    scrollBehavior: TopAppBarScrollBehavior?,
    onToggleSelectAll: () -> Unit,
) {
    val displayApps by model.displayApps.observeAsState(emptyList())
    val selfPkg = BuildConfig.APPLICATION_ID
    val checkedPackages by HailData.checkedPackages
    val allSelected =
        displayApps.isNotEmpty() && displayApps.all { it.packageName == selfPkg || it.packageName in checkedPackages }
    AppBar(
        title = { Text(text = stringResource(R.string.title_apps)) },
        navigationIcon = null,
        actions = {
            IconButton(onClick = onToggleSelectAll) {
                Icon(
                    imageVector = if (allSelected) Close else SelectAll,
                    contentDescription =
                        stringResource(
                            if (allSelected) R.string.action_select_none else R.string.action_select_all,
                        ),
                )
            }
            IconButton(onClick = { ui.filterSheetVisible = true }) {
                Icon(
                    imageVector = FilterList,
                    contentDescription = stringResource(R.string.action_filter),
                )
            }
        },
        scrollBehavior = scrollBehavior,
    )
}
