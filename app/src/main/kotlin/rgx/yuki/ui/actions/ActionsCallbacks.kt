package rgx.yuki.ui.actions

import androidx.compose.runtime.Immutable
import rgx.yuki.utils.LaunchAction

@Immutable
data class ActionsCallbacks(
    val onExecute: (LaunchAction) -> Unit,
    val onEdit: (LaunchAction?) -> Unit,
    val onDuplicate: (LaunchAction) -> Unit,
    val onDelete: (LaunchAction) -> Unit,
    val onCreateShortcut: (LaunchAction) -> Unit,
    val onSaveAction: (existingId: String?, launchPackage: String, unfreezePackages: List<String>) -> Unit,
    val onDiscardDraft: () -> Unit,
)
