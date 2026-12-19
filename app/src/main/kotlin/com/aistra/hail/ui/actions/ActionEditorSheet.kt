@file:OptIn(ExperimentalMaterial3Api::class)

package com.aistra.hail.ui.actions

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import com.aistra.hail.R
import com.aistra.hail.ui.components.BottomSheet
import com.aistra.hail.ui.components.SheetOptions
import com.aistra.hail.ui.components.animateHide
import com.aistra.hail.utils.HUI
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ActionEditorSheet(
    ui: ActionsUiState,
    callbacks: ActionsCallbacks,
    onDiscardDraft: () -> Unit = callbacks.onDiscardDraft,
) {
    val target = ui.editorTarget ?: return
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
        )
    LaunchedEffect(Unit) { sheetState.show() }
    val scope = rememberCoroutineScope()
    BottomSheet(
        onDismissRequest = {
            val isCreate = ui.editorTarget?.existing == null
            if (isCreate) {
                ui.editorTarget = null
            } else {
                onDiscardDraft()
                ui.editorTarget = null
            }
        },
        title = if (target.existing == null) "New action" else "Edit action",
        options =
            SheetOptions(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                fillMaxHeight = false,
                sheetState = sheetState,
            ),
    ) {
        ActionEditorContent(ui = ui, actions = editorContentActions(ui, callbacks, target, sheetState, scope))
    }
}

private fun editorContentActions(
    ui: ActionsUiState,
    callbacks: ActionsCallbacks,
    target: EditorTarget,
    sheetState: androidx.compose.material3.SheetState,
    scope: kotlinx.coroutines.CoroutineScope,
): EditorContentActions =
    EditorContentActions(
        onSave = {
            if (!editorDraftValid(ui)) {
                HUI.showToast(R.string.action_required_unfreeze)
            } else {
                val id = target.existing?.id
                callbacks.onSaveAction(id, ui.editorLaunch, ui.editorUnfreeze)
                scope.launch { animateHide(sheetState) { resetEditor(ui, commit = true) } }
            }
        },
        onDelete = {
            val existing = target.existing
            if (existing != null) callbacks.onDelete(existing)
            scope.launch { animateHide(sheetState) { resetEditor(ui, commit = true) } }
        },
        onPickUnfreeze = {
            val seed = seedDraftForPicker(ui.draftSelectedApps, ui.editorUnfreeze)
            if (ui.draftSelectedApps.isEmpty()) ui.draftSelectedApps.addAll(seed)
            ui.pickerTarget = PickerTarget.Multi(selected = seed, exclude = setOf(ui.editorLaunch))
        },
        onPickLaunch = {
            val committed = if (ui.editorLaunch.isNotEmpty()) listOf(ui.editorLaunch) else emptyList()
            ui.pickerTarget = PickerTarget.Single(selected = committed.toSet(), exclude = ui.editorUnfreeze.toSet())
        },
    )
