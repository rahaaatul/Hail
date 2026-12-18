@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.aistra.hail.ui.home

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarScrollBehavior
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.aistra.hail.R
import com.aistra.hail.app.AppInfo
import com.aistra.hail.app.AppManager
import com.aistra.hail.app.HailApi
import com.aistra.hail.app.HailData
import com.aistra.hail.extensions.exportFileName
import com.aistra.hail.ui.apps.FilterBottomSheetContent
import com.aistra.hail.ui.components.BottomSheet
import com.aistra.hail.ui.components.HomeFab
import com.aistra.hail.ui.components.SearchAppBar
import com.aistra.hail.ui.components.SheetOptions
import com.aistra.hail.ui.components.animateHide
import com.aistra.hail.ui.icons.Close
import com.aistra.hail.ui.icons.FilterList
import com.aistra.hail.ui.icons.MoreVert
import com.aistra.hail.ui.icons.SelectAll
import com.aistra.hail.ui.main.MainFragment
import com.aistra.hail.ui.theme.AppTheme
import com.aistra.hail.utils.AppActions
import com.aistra.hail.utils.AppMetaCache
import com.aistra.hail.utils.HFiles
import com.aistra.hail.utils.HPackages
import com.aistra.hail.utils.HShortcuts
import com.aistra.hail.utils.HUI
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.FileInputStream

open class HomeFragment : MainFragment() {
    val viewModel: HomeViewModel by viewModels()

    internal companion object {
        var exportApkPkg: String? = null
    }

    internal val exportApk =
        registerForActivityResult(CreateDocument("application/vnd.android.package-archive")) { uri ->
            val pkg = exportApkPkg
            exportApkPkg = null
            if (pkg != null && uri != null) {
                exportApkTo(this@HomeFragment, uri, pkg)
            }
        }

    private lateinit var selectionBackCallback: OnBackPressedCallback

    override fun onAttach(context: Context) {
        super.onAttach(context)
        selectionBackCallback =
            object : OnBackPressedCallback(false) {
                override fun handleOnBackPressed() {
                    viewModel.clearSelection()
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this, selectionBackCallback)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.uiState.collect { state ->
                    selectionBackCallback.isEnabled = state.selection.isNotEmpty()
                }
            }
        }
        val actions = hostActions(this)
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                AppTheme {
                    HomeHostScreen(viewModel = viewModel, actions = actions)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        AppMetaCache.invalidateState(HailData.checkedList.map { it.packageName })
        AppMetaCache.prefetchPackages(HailData.checkedList.map { it.packageName })
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }
}

private fun hostActions(fragment: HomeFragment): HomeHostActions =
    HomeHostActions(
        onLaunch = { info -> launchApp(fragment, info) },
        onTag = { info -> showAppTagDialog(fragment, info) },
        onRemove = { info -> fragment.viewModel.removeFromChecked(listOf(info.packageName)) },
        onCreateShortcut = { info -> createPinShortcut(info) },
        onAppInfo = { info -> openAppInfo(info) },
        onExportClipboard = { info -> exportToClipboard(listOf(info)) },
        onExportApk = { info ->
            HomeFragment.exportApkPkg = info.packageName
            fragment.exportApk.launch(
                HPackages.getUnhiddenPackageInfoOrNull(info.packageName)?.exportFileName
                    ?: info.packageName,
            )
        },
        onImportClipboard = { importFromClipboard(fragment) },
        onImportFrozen = { fragment.lifecycleScope.launch { importFrozenApps(fragment) } },
        onExportVisible = { exportToClipboard(visibleApps(fragment)) },
        onExportAll = { exportToClipboard(HailData.checkedList) },
        onFabClick = { fragment.findNavController().navigate(R.id.nav_apps) },
    )

private data class HomeHostActions(
    val onLaunch: (AppInfo) -> Unit,
    val onTag: (AppInfo) -> Unit,
    val onRemove: (AppInfo) -> Unit,
    val onCreateShortcut: (AppInfo) -> Unit,
    val onAppInfo: (AppInfo) -> Unit,
    val onExportClipboard: (AppInfo) -> Unit,
    val onExportApk: (AppInfo) -> Unit,
    val onImportClipboard: () -> Unit,
    val onImportFrozen: () -> Unit,
    val onExportVisible: () -> Unit,
    val onExportAll: () -> Unit,
    val onFabClick: () -> Unit,
)

private data class HomeHostUi(
    val viewModel: HomeViewModel,
    val actions: HomeHostActions,
    val uiState: HomeUiState,
    val listState: LazyListState,
    val snackbarHostState: SnackbarHostState,
    val scope: CoroutineScope,
    val overflowVisible: Boolean,
    val filterVisible: Boolean,
    val appSheetTarget: AppInfo?,
    val setOverflowVisible: (Boolean) -> Unit,
    val setFilterVisible: (Boolean) -> Unit,
    val setAppSheetTarget: (AppInfo?) -> Unit,
    val onFabClick: () -> Unit,
)

@Composable
private fun HomeHostScreen(
    viewModel: HomeViewModel,
    actions: HomeHostActions,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val overflowVisible by viewModel.overflowVisible.collectAsStateWithLifecycle()
    val filterVisible by viewModel.filterVisible.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var appSheetTarget by remember { mutableStateOf<AppInfo?>(null) }
    HomeHostBody(
        ui =
            HomeHostUi(
                viewModel = viewModel,
                actions = actions,
                uiState = uiState,
                listState = listState,
                snackbarHostState = snackbarHostState,
                scope = scope,
                overflowVisible = overflowVisible,
                filterVisible = filterVisible,
                appSheetTarget = appSheetTarget,
                setOverflowVisible = { viewModel.setSheetVisible(overflow = it) },
                setFilterVisible = { viewModel.setSheetVisible(filter = it) },
                setAppSheetTarget = { appSheetTarget = it },
                onFabClick = actions.onFabClick,
            ),
    )
}

@Composable
private fun HomeHostBody(ui: HomeHostUi) {
    val scrollBehavior = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()
    var extended by remember { mutableStateOf(true) }
    LaunchedEffect(ui.listState, ui.onFabClick) {
        var lastUp: Boolean? = null
        var lastIndex = 0
        var lastOffset = 0
        snapshotFlow {
            ui.listState.firstVisibleItemIndex to ui.listState.firstVisibleItemScrollOffset
        }.distinctUntilChanged().collect { (index, offset) ->
            if (index != lastIndex || offset != lastOffset) {
                // Keep the FAB extended while the list is at the top; only collapse once scrolled.
                val up = if (index == 0) true else index < lastIndex || (index == lastIndex && offset < lastOffset)
                if (up != lastUp) {
                    lastUp = up
                    extended = up
                }
                lastIndex = index
                lastOffset = offset
            }
        }
    }
    Scaffold(
        modifier =
            Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            HomeHostSearchBar(ui = ui, scrollBehavior = scrollBehavior)
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
        floatingActionButton = {
            HomeFab(
                visible = true,
                extended = extended,
                onClick = ui.onFabClick,
            )
        },
    ) { padding ->
        HomeHostContent(ui = ui, padding = padding)
        HomeHostSheets(ui = ui)
    }
}

@Composable
private fun HomeHostSearchBar(
    ui: HomeHostUi,
    scrollBehavior: SearchBarScrollBehavior?,
) {
    val allPackages =
        remember(ui.uiState.sections) {
            ui.uiState.sections
                .flatMap { it.items.map { it.appInfo.packageName } }
                .toSet()
        }
    SearchAppBar(
        query = ui.uiState.query,
        onQueryChange = { ui.viewModel.setQuery(it) },
        scrollBehavior = scrollBehavior,
        content = {
            HomeContentList(
                uiState = ui.uiState,
                callbacks =
                    homeListCallbacks(
                        HomeListCallbacksParams(
                            uiState = ui.uiState,
                            viewModel = ui.viewModel,
                            actions = ui.actions,
                            scope = ui.scope,
                            snackbarHostState = ui.snackbarHostState,
                            setAppSheetTarget = ui.setAppSheetTarget,
                        ),
                    ),
                listState = ui.listState,
            )
        },
        actions = {
            HomeHostSearchActions(ui = ui, allPackages = allPackages)
        },
    )
}

@Composable
private fun HomeHostSearchActions(
    ui: HomeHostUi,
    allPackages: Set<String>,
) {
    val selectionMode = ui.uiState.selection.isNotEmpty()
    val allSelected =
        selectionMode && allPackages.isNotEmpty() &&
            ui.uiState.selection.containsAll(allPackages)
    if (selectionMode) {
        if (allSelected) {
            IconButton(onClick = { ui.viewModel.clearSelection() }) {
                Icon(
                    imageVector = Close,
                    contentDescription = stringResource(R.string.action_select_none),
                )
            }
        } else {
            IconButton(onClick = { ui.viewModel.selectAllVisible(allPackages) }) {
                Icon(
                    imageVector = SelectAll,
                    contentDescription = stringResource(R.string.action_select_all),
                )
            }
        }
    } else {
        IconButton(onClick = { ui.viewModel.setSheetVisible(filter = true) }) {
            Icon(
                imageVector = FilterList,
                contentDescription = stringResource(R.string.action_filter),
            )
        }
        IconButton(onClick = { ui.viewModel.setSheetVisible(overflow = true) }) {
            Icon(
                imageVector = MoreVert,
                contentDescription = stringResource(R.string.action_menu),
            )
        }
    }
}

@Composable
private fun HomeHostContent(
    ui: HomeHostUi,
    padding: PaddingValues,
) {
    Column(modifier = Modifier.fillMaxSize().padding(padding)) {
        HomeTagChips(viewModel = ui.viewModel, modifier = Modifier.padding(top = 8.dp))
        Box(modifier = Modifier.weight(1f)) {
            HomeContentList(
                uiState = ui.uiState,
                callbacks =
                    homeListCallbacks(
                        HomeListCallbacksParams(
                            uiState = ui.uiState,
                            viewModel = ui.viewModel,
                            actions = ui.actions,
                            scope = ui.scope,
                            snackbarHostState = ui.snackbarHostState,
                            setAppSheetTarget = ui.setAppSheetTarget,
                        ),
                    ),
                listState = ui.listState,
            )
        }
        HomeSnackHost(
            hostState = ui.snackbarHostState,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}

@Composable
private fun HomeContentList(
    uiState: HomeUiState,
    callbacks: HomeListCallbacks,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        HomeSegmentedList(
            uiState = uiState,
            callbacks = callbacks,
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    start = 16.dp,
                    top = 0.dp,
                    end = 16.dp,
                    bottom = 80.dp,
                ),
            state = listState,
        )
        if (uiState.sections.flatMap { it.items }.isEmpty()) {
            Text(
                text = stringResource(R.string.nothing_here),
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

@Composable
private fun HomeHostSheets(ui: HomeHostUi) {
    if (ui.overflowVisible) {
        HomeOverflowSheet(
            viewModel = ui.viewModel,
            callbacks =
                HomeOverflowCallbacks(
                    onImportFromClipboard = ui.actions.onImportClipboard,
                    onImportFrozen = ui.actions.onImportFrozen,
                    onExportVisible = ui.actions.onExportVisible,
                    onExportAll = ui.actions.onExportAll,
                ),
            onDismissRequest = { ui.setOverflowVisible(false) },
        )
    }
    if (ui.filterVisible) {
        HomeFilterSheet(
            onDismissRequest = { ui.setFilterVisible(false) },
            onFilterChanged = {},
        )
    }
    ui.appSheetTarget?.let { target ->
        HomeAppSheet(
            appInfo = target,
            viewModel = ui.viewModel,
            callbacks =
                HomeAppSheetCallbacks(
                    onTag = { ui.actions.onTag(target) },
                    onRemove = { ui.actions.onRemove(target) },
                    onCreateShortcut = { ui.actions.onCreateShortcut(target) },
                    onAppInfo = { ui.actions.onAppInfo(target) },
                    onExportClipboard = { ui.actions.onExportClipboard(target) },
                    onExportApk = { ui.actions.onExportApk(target) },
                ),
            onDismissRequest = { ui.setAppSheetTarget(null) },
        )
    }
}

@Composable
private fun HomeFilterSheet(
    onDismissRequest: () -> Unit,
    onFilterChanged: () -> Unit,
) {
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { runCatching { sheetState.show() } }

    fun dismiss() {
        scope.launch { animateHide(sheetState) { onDismissRequest() } }
    }
    BottomSheet(
        onDismissRequest = ::dismiss,
        options =
            SheetOptions(
                containerColor = BottomSheetDefaults.ContainerColor,
                fillMaxHeight = false,
                sheetState = sheetState,
            ),
    ) {
        FilterBottomSheetContent(onFilterChanged = onFilterChanged)
    }
}

private data class HomeListCallbacksParams(
    val uiState: HomeUiState,
    val viewModel: HomeViewModel,
    val actions: HomeHostActions,
    val scope: CoroutineScope,
    val snackbarHostState: SnackbarHostState,
    val setAppSheetTarget: (AppInfo?) -> Unit,
)

@Composable
private fun homeListCallbacks(params: HomeListCallbacksParams): HomeListCallbacks {
    val appNotInstalledMessage = stringResource(R.string.app_not_installed)
    val actionRemoveHomeLabel = stringResource(R.string.action_remove_home)
    return HomeListCallbacks(
        onAppClick = { app ->
            if (params.uiState.selection.isNotEmpty()) {
                params.viewModel.toggleSelection(app.packageName)
            } else if (app.applicationInfo == null) {
                params.scope.launch {
                    val result =
                        params.snackbarHostState.showSnackbar(
                            message = appNotInstalledMessage,
                            actionLabel = actionRemoveHomeLabel,
                        )
                    if (result == SnackbarResult.ActionPerformed) {
                        params.actions.onRemove(app)
                    }
                }
            } else {
                params.actions.onLaunch(app)
            }
        },
        onAppLongClick = { app -> params.viewModel.toggleSelection(app.packageName) },
        onAppTrailingClick = { app ->
            if (params.uiState.selection.isNotEmpty()) {
                params.viewModel.toggleSelection(app.packageName)
            } else {
                params.setAppSheetTarget(app)
            }
        },
    )
}

private fun launchApp(
    fragment: HomeFragment,
    info: AppInfo,
) {
    val pkg = info.packageName
    fragment.viewLifecycleOwner.lifecycleScope.launch {
        if (AppManager.isAppFrozen(pkg)) {
            AppActions.ensureUnfrozen(pkg)
        }
        AppActions
            .getLaunchIntent(pkg)
            .onSuccess { intent ->
                HShortcuts.addDynamicShortcut(pkg)
                fragment.startActivity(intent)
            }.onFailure {
                HUI.showToast(R.string.activity_not_found)
            }
    }
}

private fun showAppTagDialog(
    fragment: HomeFragment,
    info: AppInfo,
) {
    val checked =
        BooleanArray(HailData.tags.size) { index ->
            HailData.tags[index].second in info.tagIdList
        }
    MaterialAlertDialogBuilder(fragment.requireContext())
        .setTitle(R.string.action_tag_set)
        .setMultiChoiceItems(
            HailData.tags.map { it.first }.toTypedArray(),
            checked,
        ) { _, index, isChecked -> checked[index] = isChecked }
        .setPositiveButton(android.R.string.ok) { _, _ ->
            info.tagIdList.clear()
            checked.forEachIndexed { index, isChecked ->
                if (isChecked) {
                    info.tagIdList.add(HailData.tags[index].second)
                }
            }
            if (info.tagIdList.isEmpty()) {
                fragment.viewModel.removeFromChecked(listOf(info.packageName))
            }
            HailData.saveApps()
        }.setNegativeButton(android.R.string.cancel, null)
        .show()
}

private fun createPinShortcut(info: AppInfo) {
    val pkg = info.packageName
    HShortcuts.addPinShortcut(
        info,
        pkg,
        info.name,
        HailApi.getIntentForPackage(HailApi.ACTION_LAUNCH, pkg),
    )
}

private fun openAppInfo(info: AppInfo) {
    HUI.startActivity(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        HPackages.packageUri(info.packageName),
    )
}

private fun importFromClipboard(fragment: HomeFragment) {
    val context = fragment.requireContext()
    val text = HUI.pasteText()
    if (text == null) return
    val names = HomeImportExport.parseImportText(text)
    val count = fragment.viewModel.importPackages(names, selectedTagId(fragment))
    HUI.showToast(context.getString(R.string.msg_imported, count.toString()))
}

private suspend fun importFrozenApps(fragment: HomeFragment): Int {
    val tagId = selectedTagId(fragment)
    val names =
        withContext(Dispatchers.IO) {
            HPackages
                .getInstalledApplications()
                .map { it.packageName }
                .filter { AppManager.isAppFrozen(it) && !HailData.isChecked(it) }
        }
    val count = fragment.viewModel.importPackages(names, tagId)
    HUI.showToast(fragment.getString(R.string.msg_imported, count.toString()))
    return count
}

private fun selectedTagId(fragment: HomeFragment): Int {
    val tag = fragment.viewModel.uiState.value.tag ?: return 0
    return HailData.tags.firstOrNull { it.first == tag }?.second ?: 0
}

private fun visibleApps(fragment: HomeFragment): List<AppInfo> =
    fragment.viewModel.uiState.value.sections
        .flatMap { section -> section.items.map { it.appInfo } }
        .distinctBy { it.packageName }

private fun exportToClipboard(apps: List<AppInfo>) {
    if (apps.isEmpty()) return
    HUI.copyText(HomeImportExport.exportText(apps))
    HUI.showToast(
        R.string.msg_exported,
        if (apps.size > 1) apps.size.toString() else apps[0].name,
    )
}

private fun exportApkTo(
    fragment: HomeFragment,
    uri: Uri,
    packageName: String,
) {
    fragment.lifecycleScope.launch {
        val applicationInfo =
            withContext(Dispatchers.IO) { HPackages.getApplicationInfoOrNull(packageName) }
        if (applicationInfo == null) {
            HUI.showToast(R.string.operation_failed, packageName)
            return@launch
        }
        val dialog =
            MaterialAlertDialogBuilder(fragment.requireContext())
                .setView(R.layout.dialog_progress)
                .setCancelable(false)
                .show()
        runCatching {
            withContext(Dispatchers.IO) {
                FileInputStream(applicationInfo.sourceDir).use { source ->
                    fragment.requireContext().contentResolver.openOutputStream(uri, "rwt").use { target ->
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
