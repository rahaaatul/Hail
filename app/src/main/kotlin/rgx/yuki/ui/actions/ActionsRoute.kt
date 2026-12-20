package rgx.yuki.ui.actions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rgx.yuki.R
import rgx.yuki.ui.theme.AppTheme
import rgx.yuki.utils.ActionExecutor
import rgx.yuki.utils.ActionsRepository
import rgx.yuki.utils.AppMetaCache
import rgx.yuki.utils.LaunchAction
import rgx.yuki.utils.YukiShortcuts
import rgx.yuki.utils.YukiUI

@Composable
fun ActionsRoute() {
    val context = LocalContext.current
    val viewModel: ActionsViewModel = viewModel()
    val ui = viewModel.ui
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    fun loadActions() {
        scope.launch {
            ui.actions = ActionsRepository.loadAll()
            ui.pickerApps =
                withContext(Dispatchers.IO) {
                    AppMetaCache.getInstalledApplicationsCacheFirst()
                }
        }
    }

    fun execute(action: LaunchAction) {
        scope.launch {
            ActionExecutor
                .prepare(action)
                .onSuccess { context.startActivity(it) }
                .onFailure { YukiUI.showToast(it.message ?: context.getString(R.string.action_unavailable), true) }
        }
    }

    fun clearDraft() {
        ui.editorLaunch = ""
        ui.editorUnfreeze = emptyList<String>()
        ui.draftSelectedApps.clear()
        ui.pickerTarget = null
        ui.editorTarget = null
    }

    fun showEditor(existing: LaunchAction?) {
        if (existing != null) {
            ui.editorLaunch = existing.launchPackage
            ui.editorUnfreeze = existing.unfreezePackages
            ui.draftSelectedApps.clear()
            ui.draftSelectedApps.addAll(existing.unfreezePackages)
            ui.pickerTarget = null
            ui.editorTarget = EditorTarget.Edit(existing)
        } else {
            val draftInProgress =
                ui.pickerTarget != null ||
                    ui.draftSelectedApps.isNotEmpty() ||
                    ui.editorLaunch.isNotEmpty() ||
                    ui.editorUnfreeze.isNotEmpty()
            if (!draftInProgress) {
                ui.editorLaunch = ""
                ui.editorUnfreeze = emptyList<String>()
                ui.draftSelectedApps.clear()
                ui.pickerTarget = null
            }
            ui.editorTarget = EditorTarget.New
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    loadActions()
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val callbacks =
        remember {
            ActionsCallbacks(
                onExecute = { action -> execute(action) },
                onEdit = { action -> showEditor(action) },
                onDuplicate = { action ->
                    scope.launch {
                        ActionsRepository.duplicate(action)
                        loadActions()
                    }
                },
                onDelete = { action ->
                    scope.launch {
                        ActionsRepository.delete(action.id)
                        clearDraft()
                        loadActions()
                    }
                },
                onCreateShortcut = { action -> YukiShortcuts.addActionShortcut(action) },
                onSaveAction = { existingId, launchPackage, unfreezePackages ->
                    scope.launch {
                        val saved =
                            ActionsRepository.save(
                                existingId ?: java.util.UUID
                                    .randomUUID()
                                    .toString(),
                                launchPackage,
                                unfreezePackages,
                            )
                        YukiShortcuts.updateActionShortcut(saved)
                        clearDraft()
                        loadActions()
                    }
                },
                onDiscardDraft = { clearDraft() },
            )
        }

    AppTheme {
        ActionsScreen(ui = ui, callbacks = callbacks)
    }
}
