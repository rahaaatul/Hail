@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package rgx.yuki.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import rgx.yuki.R
import rgx.yuki.YukiAppInfo
import rgx.yuki.ui.components.BottomSheet
import rgx.yuki.ui.components.SheetOptions
import rgx.yuki.ui.components.animateHide
import rgx.yuki.ui.icons.AcUnit
import rgx.yuki.ui.icons.AddToHomeScreen
import rgx.yuki.ui.icons.BookmarkRemove
import rgx.yuki.ui.icons.FileUpload
import rgx.yuki.ui.icons.Info
import rgx.yuki.ui.icons.LocalOffer
import rgx.yuki.ui.icons.PushPin
import rgx.yuki.utils.AppMetaCache

/**
 * Per-app bottom sheet for Home (T8, spec H): horizontal shortcuts
 * (Freeze/Unfreeze, Pin/Unpin, Tag, Remove, Create shortcut), divider, then a
 * segmented list (App info, expandable Export → clipboard/APK). Freeze and pin go
 * through [HomeViewModel]; the remaining actions are host callbacks.
 */
@Composable
fun HomeAppSheet(
    appInfo: YukiAppInfo,
    viewModel: HomeViewModel,
    callbacks: HomeAppSheetCallbacks,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { runCatching { sheetState.show() }.onFailure { } }

    fun dismiss() {
        scope.launch { animateHide(sheetState) { onDismissRequest() } }
    }

    val revision by AppMetaCache.revision.collectAsStateWithLifecycle()
    val frozen = remember(revision, appInfo.packageName) { AppMetaCache.get(appInfo.packageName)?.state?.isFrozen == true }
    var exportExpanded by rememberSaveable(appInfo.packageName) { mutableStateOf(false) }

    val rows =
        buildList {
            add(
                SheetSegmentedRow(
                    icon = Info,
                    labelRes = R.string.action_details,
                    onClick = {
                        callbacks.onYukiAppInfo()
                        dismiss()
                    },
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
        title = appInfo.name,
        options =
            SheetOptions(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                fillMaxHeight = false,
                sheetState = sheetState,
            ),
    ) {
        Column(modifier = modifier) {
            HomeShortcutRow(
                shortcuts =
                    appShortcuts(
                        appInfo = appInfo,
                        frozen = frozen,
                        viewModel = viewModel,
                        callbacks = callbacks,
                        onDismiss = ::dismiss,
                    ),
            )
            HomeSheetDivider()
            HomeSegmentedSectionRows(rows = rows)
        }
    }
}

private fun appShortcuts(
    appInfo: YukiAppInfo,
    frozen: Boolean,
    viewModel: HomeViewModel,
    callbacks: HomeAppSheetCallbacks,
    onDismiss: () -> Unit,
): List<SheetShortcut> =
    listOf(
        SheetShortcut(
            icon = AcUnit,
            labelRes = if (frozen) R.string.action_unfreeze else R.string.action_freeze,
        ) {
            viewModel.setFrozen(!frozen, listOf(appInfo.packageName))
            onDismiss()
        },
        SheetShortcut(
            icon = PushPin,
            labelRes = if (appInfo.pinned) R.string.action_unpin else R.string.action_pin,
        ) {
            viewModel.togglePin(appInfo.packageName)
            onDismiss()
        },
        SheetShortcut(LocalOffer, R.string.action_tag_set) {
            callbacks.onTag()
            onDismiss()
        },
        SheetShortcut(BookmarkRemove, R.string.action_remove_home) {
            callbacks.onRemove()
            onDismiss()
        },
        SheetShortcut(AddToHomeScreen, R.string.action_create_shortcut) {
            callbacks.onCreateShortcut()
            onDismiss()
        },
    )

private fun exportRows(
    expanded: Boolean,
    callbacks: HomeAppSheetCallbacks,
    onToggle: () -> Unit,
    onChildClick: () -> Unit,
): List<SheetSegmentedRow> =
    buildList {
        add(
            SheetSegmentedRow(
                icon = FileUpload,
                labelRes = R.string.action_export_app,
                onClick = onToggle,
                expanded = expanded,
            ),
        )
        if (expanded) {
            add(
                SheetSegmentedRow(
                    icon = FileUpload,
                    labelRes = R.string.action_export_clipboard,
                    onClick = {
                        callbacks.onExportClipboard()
                        onChildClick()
                    },
                ),
            )
            add(
                SheetSegmentedRow(
                    icon = FileUpload,
                    labelRes = R.string.action_export_apk,
                    onClick = {
                        callbacks.onExportApk()
                        onChildClick()
                    },
                ),
            )
        }
    }
