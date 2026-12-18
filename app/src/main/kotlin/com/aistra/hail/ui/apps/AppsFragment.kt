package com.aistra.hail.ui.apps

import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.aistra.hail.BuildConfig
import com.aistra.hail.HailApp.Companion.app
import com.aistra.hail.R
import com.aistra.hail.app.AppManager
import com.aistra.hail.app.HailData
import com.aistra.hail.app.HailSettings
import com.aistra.hail.extensions.exportFileName
import com.aistra.hail.ui.components.AppBar
import com.aistra.hail.ui.icons.Close
import com.aistra.hail.ui.icons.FilterList
import com.aistra.hail.ui.icons.SelectAll
import com.aistra.hail.ui.main.MainFragment
import com.aistra.hail.ui.theme.AppTheme
import com.aistra.hail.utils.AppMetaCache
import com.aistra.hail.utils.HFiles
import com.aistra.hail.utils.HPackages
import com.aistra.hail.utils.HPolicy
import com.aistra.hail.utils.HUI
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.FileInputStream

class AppsFragment : MainFragment() {
    private val model: AppsViewModel by viewModels()

    // Hoisted UI state shared with the Compose list (checked set, filter sheet, empty toast).
    private val ui = AppsUiState()

    // Tracks the app-list snapshot `displayApps` was last filtered for, so an unchanged
    // emission is not filtered twice. Starts null so the first emission always runs.
    private var lastAppsHash: Int? = null
    private lateinit var lastQuery: String

    private var exportApkPkg: String? = null
    private val exportApk =
        registerForActivityResult(CreateDocument("application/vnd.android.package-archive")) { uri ->
            val exportApkPkg = exportApkPkg
            this.exportApkPkg = null
            if (exportApkPkg == null || uri == null) return@registerForActivityResult
            lifecycleScope.launch {
                val applicationInfo =
                    withContext(Dispatchers.IO) { HPackages.getApplicationInfoOrNull(exportApkPkg) }
                if (applicationInfo == null) {
                    HUI.showToast(R.string.operation_failed, exportApkPkg)
                    return@launch
                }
                val dialog =
                    MaterialAlertDialogBuilder(activity).setView(R.layout.dialog_progress).setCancelable(false).show()
                runCatching {
                    withContext(Dispatchers.IO) {
                        FileInputStream(applicationInfo.sourceDir).use { source ->
                            activity.contentResolver.openOutputStream(uri, "rwt").use { target ->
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
                dialog.dismiss()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        observeModel()
        return createComposeView()
    }

    private fun observeModel() {
        // Re-filter whenever the app list changes. The hash starts null so the first emission
        // always runs (the list can't be left stale); identical later emissions are skipped to
        // avoid filtering the same data twice.
        model.apps.observe(viewLifecycleOwner) { apps ->
            val hash = apps?.hashCode()
            if (hash != lastAppsHash) {
                lastAppsHash = hash
                model.updateDisplayAppList()
            }
        }
        model.query.apply {
            lastQuery = value ?: ""
            observe(viewLifecycleOwner) {
                if (it != lastQuery) model.updateDisplayAppList()
                lastQuery = it
            }
        }
        model.displayApps.observe(viewLifecycleOwner) {
            val empty = it.isNullOrEmpty()
            // Consume the one-shot flag: surface an informational toast when a user-triggered
            // refresh yields no apps matching the selected filters.
            if (ui.showEmptyToast) {
                ui.showEmptyToast = false
                if (empty) {
                    HUI.showToast(R.string.msg_no_apps_match)
                }
            }
        }
        model.isRefreshing.observe(viewLifecycleOwner) { refreshing ->
            if (refreshing) ui.showEmptyToast = true
        }

        // Background reload: whenever the app metadata cache revision changes
        // (app state changed via freeze/enable/disable/etc.), re-filter the displayed list.
        viewLifecycleOwner.lifecycleScope.launch {
            AppMetaCache.revision.collect { _ ->
                model.updateDisplayAppList()
            }
        }
    }

    private fun createComposeView(): ComposeView =
        ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
                AppTheme {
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
                                onToggleSelectAll = ::toggleSelectAll,
                            )
                        },
                        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
                    ) { padding ->
                        AppsScreen(
                            model = model,
                            ui = ui,
                            actions = appsActions(),
                            padding = padding,
                        )
                    }
                }
            }
        }

    private fun appsActions(): AppsActions =
        AppsActions(
            onToggleChecked = { pkg, checked ->
                if (checked) {
                    HailData.addCheckedApp(pkg)
                } else {
                    HailData.removeCheckedApp(pkg)
                }
                ui.checkedRevision++
            },
            onAction = ::onAppAction,
            onCopyText = { text ->
                HUI.copyText(text)
                HUI.showToast(R.string.msg_text_copied, text)
            },
            onExtractApk = { info ->
                val pkg = info.packageName
                exportApkPkg = pkg
                exportApk.launch(HPackages.getUnhiddenPackageInfoOrNull(pkg)?.exportFileName ?: pkg)
            },
        )

    override fun onResume() {
        super.onResume()
        model.updateAppList()
    }

    private fun onAppAction(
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
                uninstallApp(name, pkg)
            }

            AppAction.FORCE_STOP -> {
                lifecycleScope.launch {
                    val success = withContext(Dispatchers.IO) { AppManager.forceStopApp(pkg) }
                    if (success) {
                        HUI.showToast(R.string.msg_force_stopped, name)
                    } else {
                        HUI.showToast(R.string.operation_failed, name)
                    }
                }
            }

            AppAction.REINSTALL -> {
                lifecycleScope.launch {
                    val (success, error) = withContext(Dispatchers.IO) { AppManager.reinstallApp(pkg) }
                    if (success) {
                        updateAppList(true)
                        HUI.showToast(R.string.msg_reinstalled, name)
                    } else {
                        HUI.showToast(R.string.operation_failed, error?.takeIf { it.isNotBlank() } ?: name)
                    }
                }
            }
        }
    }

    private fun uninstallApp(
        name: CharSequence,
        pkg: String,
    ) {
        when {
            HPackages.isAppUninstalled(pkg) -> {
                HUI.showToast(R.string.app_not_installed)
            }

            pkg == app.packageName -> {
                when {
                    HPolicy.isDeviceOwnerActive -> activity.ownerRemoveDialog()
                    HPolicy.isProfileOwner -> HPolicy.removeProfileOwner()
                    HPolicy.isAdminActive -> HPolicy.removeActiveAdmin()
                    else -> showUninstallDialog(name, pkg)
                }
            }

            HailSettings.workingMode == HailData.MODE_DEFAULT -> {
                AppManager.uninstallApp(pkg)
            }

            else -> {
                showUninstallDialog(name, pkg)
            }
        }
    }

    private fun showUninstallDialog(
        name: CharSequence,
        pkg: String,
    ) {
        MaterialAlertDialogBuilder(activity)
            .setTitle(name)
            .setMessage(R.string.msg_uninstall)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                lifecycleScope.launch {
                    val (success, error) = withContext(Dispatchers.IO) { AppManager.uninstallApp(pkg) }
                    if (success) {
                        updateAppList(true)
                        HUI.showToast(R.string.msg_uninstalled, name)
                    } else {
                        HUI.showToast(R.string.operation_failed, error?.takeIf { it.isNotBlank() } ?: name)
                    }
                }
            }.setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun toggleSelectAll() {
        val displayedApps = model.displayApps.value.orEmpty()
        val selfPkg = BuildConfig.APPLICATION_ID
        val allChecked = displayedApps.isNotEmpty() && displayedApps.all { it.packageName == selfPkg || HailData.isChecked(it.packageName) }
        if (allChecked) {
            displayedApps.forEach { if (it.packageName != selfPkg) HailData.removeCheckedApp(it.packageName, false) }
        } else {
            displayedApps.forEach { if (it.packageName != selfPkg) HailData.addCheckedApp(it.packageName, 0, false) }
        }
        HailData.saveApps()
        ui.checkedRevision++
    }

    private fun updateAppList(forceRefresh: Boolean) = model.updateAppList(forceRefresh)

    @Composable
    private fun AppsAppBar(
        model: AppsViewModel,
        ui: AppsUiState,
        scrollBehavior: TopAppBarScrollBehavior?,
        onToggleSelectAll: () -> Unit,
    ) {
        val displayApps by model.displayApps.observeAsState(emptyList())
        val selfPkg = BuildConfig.APPLICATION_ID
        // Subscribe to the checked set so this recomposes whenever checked apps change.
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
}
