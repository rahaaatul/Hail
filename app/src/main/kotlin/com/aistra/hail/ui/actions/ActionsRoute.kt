package com.aistra.hail.ui.actions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.aistra.hail.R
import com.aistra.hail.ui.main.MainActivity
import com.aistra.hail.ui.theme.AppTheme
import com.aistra.hail.utils.ActionExecutor
import com.aistra.hail.utils.ActionsRepository
import com.aistra.hail.utils.AppMetaCache
import com.aistra.hail.utils.HShortcuts
import com.aistra.hail.utils.HUI
import com.aistra.hail.utils.LaunchAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ActionsRoute() {
    val context = LocalContext.current
    val ui =
        (context as? MainActivity)?.actionsUi
            ?: error("ActionsRoute must be hosted by MainActivity")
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
                .onFailure { HUI.showToast(it.message ?: context.getString(R.string.action_unavailable), true) }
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
                onCreateShortcut = { action -> HShortcuts.addActionShortcut(action) },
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
                        HShortcuts.updateActionShortcut(saved)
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
