@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package rgx.yuki.ui.home

import android.content.Context
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarScrollBehavior
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rgx.yuki.R
import rgx.yuki.YukiApi
import rgx.yuki.YukiAppInfo
import rgx.yuki.YukiAppManager
import rgx.yuki.YukiData
import rgx.yuki.YukiDataStore
import rgx.yuki.extensions.exportFileName
import rgx.yuki.ui.apps.FilterBottomSheetContent
import rgx.yuki.ui.components.BottomSheet
import rgx.yuki.ui.components.HomeFab
import rgx.yuki.ui.components.ProgressDialog
import rgx.yuki.ui.components.SearchAppBar
import rgx.yuki.ui.components.SheetOptions
import rgx.yuki.ui.components.animateHide
import rgx.yuki.ui.icons.Close
import rgx.yuki.ui.icons.FilterList
import rgx.yuki.ui.icons.MoreVert
import rgx.yuki.ui.icons.SelectAll
import rgx.yuki.ui.navigation.Navigator
import rgx.yuki.ui.theme.AppTheme
import rgx.yuki.utils.AppActions
import rgx.yuki.utils.AppMetaCache
import rgx.yuki.utils.AppMetaStore
import rgx.yuki.utils.Files
import rgx.yuki.utils.Packages
import rgx.yuki.utils.Shortcuts
import rgx.yuki.utils.StateWriter
import rgx.yuki.utils.UI
import java.io.FileInputStream

@Composable
fun HomeRoute(navigator: Navigator? = null) {
    val context = LocalContext.current
    val viewModel: HomeViewModel = viewModel()
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    var exportApkPkg by rememberSaveable { mutableStateOf<String?>(null) }
    var exportProgress by remember { mutableStateOf(false) }
    var tagDialogTarget by remember { mutableStateOf<YukiAppInfo?>(null) }
    val exportApkLauncher =
        rememberLauncherForActivityResult(CreateDocument("application/vnd.android.package-archive")) { uri ->
            val pkg = exportApkPkg
            exportApkPkg = null
            if (pkg != null && uri != null) {
                scope.launch {
                    exportProgress = true
                    try {
                        exportApkTo(context, uri, pkg)
                    } finally {
                        exportProgress = false
                    }
                }
            }
        }

    val selection by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler(enabled = selection.selection.isNotEmpty()) {
        viewModel.clearSelection()
    }

    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    AppMetaStore.invalidateState(YukiData.checkedList.map { it.packageName })
                    AppMetaCache.prefetchPackages(YukiData.checkedList.map { it.packageName })
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val actions =
        homeHostActions(
            env = HomeHostEnv(context, scope, viewModel),
            onTag = { info -> tagDialogTarget = info },
            exportApkLauncher = { pkg, fileName ->
                exportApkPkg = pkg
                exportApkLauncher.launch(fileName)
            },
            navigator = navigator,
        )

    AppTheme {
        HomeHostScreen(viewModel = viewModel, actions = actions)
        HomeDialogs(
            viewModel = viewModel,
            exportProgress = exportProgress,
            tagDialogTarget = tagDialogTarget,
            onDismissTagDialog = { tagDialogTarget = null },
        )
    }
}

private data class HomeHostEnv(
    val context: Context,
    val scope: CoroutineScope,
    val viewModel: HomeViewModel,
)

@Composable
private fun HomeDialogs(
    viewModel: HomeViewModel,
    exportProgress: Boolean,
    tagDialogTarget: YukiAppInfo?,
    onDismissTagDialog: () -> Unit,
) {
    if (exportProgress) {
        ProgressDialog()
    }
    tagDialogTarget?.let { target ->
        AppTagDialog(
            info = target,
            onDismiss = onDismissTagDialog,
            onConfirm = { tagIds ->
                applyTagSelection(viewModel, target, tagIds)
                onDismissTagDialog()
            },
        )
    }
}

private data class HomeHostActions(
    val onLaunch: (YukiAppInfo) -> Unit,
    val onTag: (YukiAppInfo) -> Unit,
    val onRemove: (YukiAppInfo) -> Unit,
    val onCreateShortcut: (YukiAppInfo) -> Unit,
    val onYukiAppInfo: (YukiAppInfo) -> Unit,
    val onExportClipboard: (YukiAppInfo) -> Unit,
    val onExportApk: (YukiAppInfo) -> Unit,
    val onImportClipboard: () -> Unit,
    val onImportFrozen: () -> Unit,
    val onExportVisible: () -> Unit,
    val onExportAll: () -> Unit,
    val onFabClick: () -> Unit,
)

private fun homeHostActions(
    env: HomeHostEnv,
    onTag: (YukiAppInfo) -> Unit,
    exportApkLauncher: (String, String) -> Unit,
    navigator: Navigator?,
): HomeHostActions =
    HomeHostActions(
        onLaunch = { info -> launchApp(env.context, env.scope, info) },
        onTag = onTag,
        onRemove = { info -> env.viewModel.removeFromChecked(listOf(info.packageName)) },
        onCreateShortcut = { info -> createPinShortcut(info) },
        onYukiAppInfo = { info -> openYukiAppInfo(info) },
        onExportClipboard = { info -> exportToClipboard(listOf(info)) },
        onExportApk = { info ->
            val fileName =
                Packages.getUnhiddenPackageInfoOrNull(info.packageName)?.exportFileName
                    ?: info.packageName
            exportApkLauncher(info.packageName, fileName)
        },
        onImportClipboard = { importFromClipboard(env.context, env.viewModel) },
        onImportFrozen = { env.scope.launch { importFrozenApps(env.context, env.viewModel) } },
        onExportVisible = { exportToClipboard(visibleApps(env.viewModel)) },
        onExportAll = { exportToClipboard(YukiData.checkedList) },
        onFabClick = { navigator?.navigate(rgx.yuki.ui.navigation.AppsKey) },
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
    var appSheetTarget by remember { mutableStateOf<YukiAppInfo?>(null) }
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

private data class HomeHostUi(
    val viewModel: HomeViewModel,
    val actions: HomeHostActions,
    val uiState: HomeUiState,
    val listState: LazyListState,
    val snackbarHostState: SnackbarHostState,
    val scope: CoroutineScope,
    val overflowVisible: Boolean,
    val filterVisible: Boolean,
    val appSheetTarget: YukiAppInfo?,
    val setOverflowVisible: (Boolean) -> Unit,
    val setFilterVisible: (Boolean) -> Unit,
    val setAppSheetTarget: (YukiAppInfo?) -> Unit,
    val onFabClick: () -> Unit,
)

@Composable
private fun HomeHostBody(ui: HomeHostUi) {
    val scrollBehavior = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()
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
            onFilterChanged = { ui.viewModel.refresh() },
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
                    onYukiAppInfo = { ui.actions.onYukiAppInfo(target) },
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

    fun dismiss() {
        scope.launch { animateHide(sheetState) { onDismissRequest() } }
    }
    BottomSheet(
        onDismissRequest = ::dismiss,
        title = "Filter",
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
    val setAppSheetTarget: (YukiAppInfo?) -> Unit,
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
    context: Context,
    scope: CoroutineScope,
    info: YukiAppInfo,
) {
    val pkg = info.packageName
    scope.launch {
        if (YukiAppManager.isAppFrozen(pkg)) {
            AppActions.ensureUnfrozen(pkg)
        }
        AppActions
            .getLaunchIntent(pkg)
            .onSuccess { intent ->
                Shortcuts.addDynamicShortcut(pkg)
                context.startActivity(intent)
            }.onFailure {
                UI.showToast(R.string.activity_not_found)
            }
    }
}

@Composable
private fun AppTagDialog(
    info: YukiAppInfo,
    onDismiss: () -> Unit,
    onConfirm: (Set<Int>) -> Unit,
) {
    val tags = remember(info) { YukiData.tags.toList() }
    var selected by remember(info) { mutableStateOf(info.tagIdList.toSet()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.action_tag_set)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                tags.forEach { (name, id) ->
                    val checked = id in selected
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .toggleable(
                                    value = checked,
                                    role = Role.Checkbox,
                                    onValueChange = { isChecked ->
                                        selected = if (isChecked) selected + id else selected - id
                                    },
                                ).padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = checked, onCheckedChange = null)
                        Text(text = name, modifier = Modifier.padding(start = 16.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selected) }) {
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

private fun applyTagSelection(
    viewModel: HomeViewModel,
    info: YukiAppInfo,
    selectedTagIds: Set<Int>,
) {
    info.tagIdList.clear()
    YukiData.tags.forEach { (_, id) ->
        if (id in selectedTagIds) {
            info.tagIdList.add(id)
        }
    }
    if (info.tagIdList.isEmpty()) {
        viewModel.removeFromChecked(listOf(info.packageName))
    } else {
        // Row-level write through StateWriter instead of a full snapshot diff.
        YukiDataStore.scope.launch { StateWriter.setTags(info.packageName, info.tagIdList.toList()) }
    }
}

private fun createPinShortcut(info: YukiAppInfo) {
    val pkg = info.packageName
    Shortcuts.addPinShortcut(
        info,
        pkg,
        info.name,
        YukiApi.getIntentForPackage(YukiApi.ACTION_LAUNCH, pkg),
    )
}

private fun openYukiAppInfo(info: YukiAppInfo) {
    UI.startActivity(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Packages.packageUri(info.packageName),
    )
}

private fun importFromClipboard(
    context: Context,
    viewModel: HomeViewModel,
) {
    val text = UI.pasteText()
    if (text == null) return
    val names = HomeImportExport.parseImportText(text)
    val count = viewModel.importPackages(names, selectedTagId(viewModel))
    UI.showToast(context.getString(R.string.msg_imported, count.toString()))
}

private suspend fun importFrozenApps(
    context: Context,
    viewModel: HomeViewModel,
): Int {
    val tagId = selectedTagId(viewModel)
    val names =
        withContext(Dispatchers.IO) {
            Packages
                .getInstalledApplications()
                .map { it.packageName }
                .filter { YukiAppManager.isAppFrozen(it) && !YukiData.isChecked(it) }
        }
    val count = viewModel.importPackages(names, tagId)
    UI.showToast(context.getString(R.string.msg_imported, count.toString()))
    return count
}

private fun selectedTagId(viewModel: HomeViewModel): Int {
    val tag = viewModel.uiState.value.tag ?: return 0
    return YukiData.tags.firstOrNull { it.first == tag }?.second ?: 0
}

private fun visibleApps(viewModel: HomeViewModel): List<YukiAppInfo> =
    viewModel.uiState.value.sections
        .flatMap { section -> section.items.map { it.appInfo } }
        .distinctBy { it.packageName }

private fun exportToClipboard(apps: List<YukiAppInfo>) {
    if (apps.isEmpty()) return
    UI.copyText(HomeImportExport.exportText(apps))
    UI.showToast(
        R.string.msg_exported,
        if (apps.size > 1) apps.size.toString() else apps[0].name,
    )
}

private suspend fun exportApkTo(
    context: Context,
    uri: Uri,
    packageName: String,
) {
    val applicationInfo =
        withContext(Dispatchers.IO) { Packages.getApplicationInfoOrNull(packageName) }
    if (applicationInfo == null) {
        UI.showToast(R.string.operation_failed, packageName)
        return
    }
    runCatching {
        withContext(Dispatchers.IO) {
            FileInputStream(applicationInfo.sourceDir).use { source ->
                context.contentResolver.openOutputStream(uri, "rwt").use { target ->
                    if (target == null) return@withContext
                    Files.copy(source, target)
                }
            }
        }
    }.onSuccess {
        UI.showToast(R.string.msg_extract_apk, uri.toString())
    }.onFailure {
        UI.showToast(R.string.operation_failed, it.localizedMessage ?: "Unknown", true)
    }
}
