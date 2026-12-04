package com.aistra.hail.ui.actions

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.dp
import com.aistra.hail.ui.components.HailBottomSheet
import com.aistra.hail.ui.components.SheetOptions
import com.aistra.hail.ui.components.animateHide
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppPickerSheet(ui: ActionsUiState) {
    val picker = ui.pickerTarget ?: return
    val pickerSheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
    LaunchedEffect(Unit) { pickerSheetState.show() }
    val scope = rememberCoroutineScope()
    HailBottomSheet(
        onDismissRequest = { handleAppPickerDismiss(ui) },
        options =
            SheetOptions(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                fillMaxHeight = true,
                sheetState = pickerSheetState,
            ),
    ) {
        AppPickerContent(
            target = picker,
            apps = ui.pickerApps,
            selected = ui.draftSelectedApps,
            sheetState = pickerSheetState,
            actions =
                PickerActions(
                    onToggle = { pkg ->
                        if (picker.multi) {
                            if (pkg in ui.draftSelectedApps) {
                                ui.draftSelectedApps.remove(pkg)
                            } else {
                                ui.draftSelectedApps.add(pkg)
                            }
                        } else {
                            ui.draftSelectedApps.clear()
                            ui.draftSelectedApps.add(pkg)
                        }
                    },
                    onConfirm = { selected ->
                        scope.launch { animateHide(pickerSheetState) { commitPickerDraft(ui, selected) } }
                    },
                ),
        )
    }
}

private fun handleAppPickerDismiss(ui: ActionsUiState) {
    val isCreate = ui.editorTarget?.existing == null
    val shouldCommit = shouldCommitDraftOnDismiss(isCreate, pickerOpen = true)
    val shouldClear = shouldClearOnDismiss(isCreate, pickerOpen = true)
    if (shouldCommit) {
        val draft = ui.draftSelectedApps
        when (ui.pickerTarget) {
            is PickerTarget.Single -> ui.editorLaunch = draft.firstOrNull() ?: ""
            is PickerTarget.Multi -> ui.editorUnfreeze = draft.toList()
            null -> Unit
        }
        ui.draftSelectedApps.clear()
        ui.pickerTarget = null
    } else if (shouldClear) {
        resetEditor(ui, commit = false)
    }
}
