@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.aistra.hail.ui.home

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistra.hail.R
import com.aistra.hail.app.HailData
import com.aistra.hail.ui.components.BottomSheet
import com.aistra.hail.ui.components.SheetOptions
import com.aistra.hail.ui.components.animateHide
import com.aistra.hail.ui.icons.AcUnit
import com.aistra.hail.ui.icons.FileDownload
import com.aistra.hail.ui.icons.FileUpload
import com.aistra.hail.ui.icons.Whatshot
import kotlinx.coroutines.launch

/**
 * Overflow (3-dot) bottom sheet for Home (T8, spec G): horizontal freeze/unfreeze
 * shortcuts, divider, then expandable Import/Export segmented lists. Freeze targets:
 * all = every checked app, visible = currently filtered list, unpinned = checked
 * unpinned (freeze-unpinned semantics since T1). Composite overlay icons
 * are deferred (base icons only, see plan).
 */
@Composable
fun HomeOverflowSheet(
    viewModel: HomeViewModel,
    callbacks: HomeOverflowCallbacks,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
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

    var importExpanded by rememberSaveable { mutableStateOf(false) }
    var exportExpanded by rememberSaveable { mutableStateOf(false) }

    val targets = overflowTargets(uiState)

    val rows =
        buildList {
            addAll(
                importRows(
                    expanded = importExpanded,
                    callbacks = callbacks,
                    onToggle = { importExpanded = !importExpanded },
                    onChildClick = ::dismiss,
                ),
            )
            addAll(
                exportRows(
                    expanded = exportExpanded,
                    callbacks = callbacks,
                    onToggle = { exportExpanded = !exportExpanded },
                    onChildClick = ::dismiss,
                ),
            )
        }

    BottomSheet(
        onDismissRequest = ::dismiss,
        title = "More options",
        options =
            SheetOptions(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                fillMaxHeight = false,
                sheetState = sheetState,
            ),
    ) {
        HomeShortcutRow(
            shortcuts =
                overflowShortcuts(
                    viewModel = viewModel,
                    allPackages = targets.allPackages,
                    visiblePackages = targets.visiblePackages,
                    unpinnedPackages = targets.unpinnedPackages,
                    onDismiss = ::dismiss,
                ),
            modifier = modifier,
        )
        HomeSheetDivider()
        HomeSegmentedSectionRows(rows = rows)
    }
}

private fun overflowShortcuts(
    viewModel: HomeViewModel,
    allPackages: List<String>,
    visiblePackages: List<String>,
    unpinnedPackages: List<String>,
    onDismiss: () -> Unit,
): List<SheetShortcut> =
    listOf(
        SheetShortcut(AcUnit, R.string.action_freeze_all) {
            viewModel.setFrozen(true, allPackages)
            onDismiss()
        },
        SheetShortcut(AcUnit, R.string.action_freeze_current) {
            viewModel.setFrozen(true, visiblePackages)
            onDismiss()
        },
        SheetShortcut(AcUnit, R.string.action_freeze_unpinned) {
            viewModel.setFrozen(true, unpinnedPackages)
            onDismiss()
        },
        SheetShortcut(Whatshot, R.string.action_unfreeze_all) {
            viewModel.setFrozen(false, allPackages)
            onDismiss()
        },
        SheetShortcut(Whatshot, R.string.action_unfreeze_current) {
            viewModel.setFrozen(false, visiblePackages)
            onDismiss()
        },
    )

private fun importRows(
    expanded: Boolean,
    callbacks: HomeOverflowCallbacks,
    onToggle: () -> Unit,
    onChildClick: () -> Unit,
): List<SheetSegmentedRow> =
    buildList {
        add(
            SheetSegmentedRow(
                icon = FileDownload,
                labelRes = R.string.action_import_apps,
                onClick = onToggle,
                expanded = expanded,
            ),
        )
        if (expanded) {
            add(
                SheetSegmentedRow(
                    icon = FileDownload,
                    labelRes = R.string.action_import_clipboard,
                    onClick = {
                        callbacks.onImportFromClipboard()
                        onChildClick()
                    },
                ),
            )
            add(
                SheetSegmentedRow(
                    icon = FileDownload,
                    labelRes = R.string.action_import_frozen,
                    onClick = {
                        callbacks.onImportFrozen()
                        onChildClick()
                    },
                ),
            )
        }
    }

private fun exportRows(
    expanded: Boolean,
    callbacks: HomeOverflowCallbacks,
    onToggle: () -> Unit,
    onChildClick: () -> Unit,
): List<SheetSegmentedRow> =
    buildList {
        add(
            SheetSegmentedRow(
                icon = FileUpload,
                labelRes = R.string.action_export_apps,
                onClick = onToggle,
                expanded = expanded,
            ),
        )
        if (expanded) {
            add(
                SheetSegmentedRow(
                    icon = FileUpload,
                    labelRes = R.string.action_export_current,
                    onClick = {
                        callbacks.onExportVisible()
                        onChildClick()
                    },
                ),
            )
            add(
                SheetSegmentedRow(
                    icon = FileUpload,
                    labelRes = R.string.action_export_all,
                    onClick = {
                        callbacks.onExportAll()
                        onChildClick()
                    },
                ),
            )
        }
    }

private fun overflowTargets(uiState: HomeUiState): OverflowTargets {
    val visible =
        uiState.sections
            .flatMap { section ->
                section.items.map { it.appInfo.packageName }
            }.distinct()
    return OverflowTargets(
        allPackages = HailData.checkedList.map { it.packageName },
        visiblePackages = visible,
        unpinnedPackages = HailData.checkedList.filter { !it.pinned }.map { it.packageName },
    )
}
