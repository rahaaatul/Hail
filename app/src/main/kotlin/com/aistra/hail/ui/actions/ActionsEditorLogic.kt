package com.aistra.hail.ui.actions

internal fun editorDraftValid(ui: ActionsUiState): Boolean =
    ui.editorLaunch.isNotEmpty() &&
        ui.editorUnfreeze.isNotEmpty() &&
        ui.editorUnfreeze.any { it != ui.editorLaunch }

/**
 * Reset the action editor state.
 *
 * Always clears `editorLaunch`, `editorUnfreeze`, `draftSelectedApps` and `pickerTarget`.
 * When [commit] is `true`, also clears `editorTarget` (finishing the editor session).
 * When [commit] is `false`, leaves `editorTarget` untouched (returning from the picker).
 */
internal fun resetEditor(
    ui: ActionsUiState,
    commit: Boolean,
) {
    ui.editorLaunch = ""
    ui.editorUnfreeze = emptyList<String>()
    ui.draftSelectedApps.clear()
    ui.pickerTarget = null
    if (commit) ui.editorTarget = null
}
