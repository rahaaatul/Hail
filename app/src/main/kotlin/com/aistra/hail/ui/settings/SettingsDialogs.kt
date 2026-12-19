package com.aistra.hail.ui.settings

import android.content.Context
import android.content.Intent
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.aistra.hail.R
import com.aistra.hail.app.AppManager
import com.aistra.hail.app.HailApi
import com.aistra.hail.app.HailData
import com.aistra.hail.utils.AppIconCache
import com.aistra.hail.utils.AppMetaCache
import com.aistra.hail.utils.HPolicy
import com.aistra.hail.utils.HShortcuts
import com.aistra.hail.utils.HUI
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val PIN_FREEZE_TAG = 0
private const val PIN_UNFREEZE_TAG = 1
private const val PIN_FREEZE_ALL = 2
private const val PIN_UNFREEZE_ALL = 3
private const val PIN_FREEZE_UNPINNED = 4
private const val PIN_LOCK = 5
private const val PIN_LOCK_FREEZE = 6

@Composable
internal fun SettingsDialogs(
    state: SettingsDialogState,
    context: Context,
    scope: CoroutineScope,
) {
    if (state.showDeviceOwnerDialog) {
        DeviceOwnerDialog(
            onDismiss = { state.showDeviceOwnerDialog = false },
            onCopyCommand = {
                HUI.copyText(HPolicy.ADB_COMMAND)
                state.showDeviceOwnerDialog = false
            },
        )
    }
    if (state.showRebuildCacheDialog) {
        RebuildCacheDialog(
            onDismiss = { state.showRebuildCacheDialog = false },
            onConfirm = {
                AppIconCache.clear()
                AppMetaCache.clearAndRebuild()
                state.showRebuildCacheDialog = false
            },
        )
    }
    TerminalDialogs(state, scope)
    PinShortcutDialogs(state, context)
}

@Composable
private fun TerminalDialogs(
    state: SettingsDialogState,
    scope: CoroutineScope,
) {
    if (state.showTerminalDialog) {
        TerminalInputDialog(
            command = state.terminalCommand,
            onCommandChange = { state.terminalCommand = it },
            onDismiss = { state.showTerminalDialog = false },
            onConfirm = {
                state.showTerminalDialog = false
                val command = state.terminalCommand
                scope.launch {
                    val (exitValue, msg) = AppManager.execute(command)
                    if (exitValue != 0 || !msg.isNullOrBlank()) {
                        withContext(Dispatchers.Main) {
                            state.terminalResult = Pair(exitValue, msg)
                        }
                    }
                }
            },
        )
    }
    state.terminalResult?.let { (exitValue, msg) ->
        TerminalResultDialog(
            exitValue = exitValue,
            msg = msg,
            onDismiss = { state.terminalResult = null },
            onCopy = {
                msg?.let { HUI.copyText(it) }
                state.terminalResult = null
            },
        )
    }
}

@Composable
private fun PinShortcutDialogs(
    state: SettingsDialogState,
    context: Context,
) {
    if (state.showPinShortcutDialog) {
        PinShortcutDialog(
            onDismiss = { state.showPinShortcutDialog = false },
            onSelect = { index -> onPinShortcutSelected(context, state, index) },
        )
    }
    if (state.showPinFreezeTagDialog) {
        PinTagDialog(
            titleId = R.string.action_freeze_tag,
            tags = HailData.tags,
            onDismiss = { state.showPinFreezeTagDialog = false },
            onSelect = { tag ->
                addTagShortcut(context, HailApi.ACTION_FREEZE_TAG, tag, R.drawable.ic_round_frozen_shortcut)
                state.showPinFreezeTagDialog = false
            },
        )
    }
    if (state.showPinUnfreezeTagDialog) {
        PinTagDialog(
            titleId = R.string.action_unfreeze_tag,
            tags = HailData.tags,
            onDismiss = { state.showPinUnfreezeTagDialog = false },
            onSelect = { tag ->
                addTagShortcut(context, HailApi.ACTION_UNFREEZE_TAG, tag, R.drawable.ic_round_unfrozen_shortcut)
                state.showPinUnfreezeTagDialog = false
            },
        )
    }
}

@Composable
private fun DeviceOwnerDialog(
    onDismiss: () -> Unit,
    onCopyCommand: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.title_set_owner)) },
        text = { Text(text = stringResource(R.string.msg_set_owner, HPolicy.ADB_COMMAND)) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(android.R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onCopyCommand) {
                Text(text = stringResource(android.R.string.copy))
            }
        },
    )
}

@Composable
private fun RebuildCacheDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.action_rebuild_cache)) },
        text = { Text(text = stringResource(R.string.msg_confirm_rebuild_cache)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(R.string.action_rebuild_cache))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(android.R.string.cancel))
            }
        },
    )
}

@Composable
private fun TerminalInputDialog(
    command: String,
    onCommandChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.action_terminal)) },
        text = {
            OutlinedTextField(
                value = command,
                onValueChange = onCommandChange,
                label = { Text(text = stringResource(R.string.command)) },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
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

@Composable
private fun TerminalResultDialog(
    exitValue: Int,
    msg: String?,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
) {
    val errorText = stringResource(R.string.operation_failed, exitValue.toString())
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            if (!msg.isNullOrBlank() && exitValue != 0) {
                Text(text = errorText)
            }
        },
        text = {
            if (!msg.isNullOrBlank()) {
                Text(text = msg)
            } else if (exitValue != 0) {
                Text(text = errorText)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(android.R.string.ok))
            }
        },
        dismissButton = {
            if (!msg.isNullOrBlank()) {
                TextButton(onClick = onCopy) {
                    Text(text = stringResource(android.R.string.copy))
                }
            }
        },
    )
}

@Composable
private fun PinShortcutDialog(
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    val entries = LocalContext.current.resources.getStringArray(R.array.pin_shortcut_entries)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.action_add_pin_shortcut)) },
        text = {
            Column {
                entries.forEachIndexed { index, label ->
                    TextButton(onClick = { onSelect(index) }) {
                        Text(text = label)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(android.R.string.cancel))
            }
        },
    )
}

@Composable
private fun PinTagDialog(
    @StringRes titleId: Int,
    tags: List<Pair<String, Int>>,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(titleId)) },
        text = {
            Column {
                tags.forEach { (label, _) ->
                    TextButton(onClick = { onSelect(label) }) {
                        Text(text = label)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(android.R.string.cancel))
            }
        },
    )
}

private fun onPinShortcutSelected(
    context: Context,
    state: SettingsDialogState,
    index: Int,
) {
    state.showPinShortcutDialog = false
    when (index) {
        PIN_FREEZE_TAG -> {
            state.showPinFreezeTagDialog = true
        }

        PIN_UNFREEZE_TAG -> {
            state.showPinUnfreezeTagDialog = true
        }

        PIN_FREEZE_ALL -> {
            addPinShortcut(context, R.drawable.ic_round_frozen_shortcut, HailApi.ACTION_FREEZE_ALL, R.string.action_freeze_all, Intent(HailApi.ACTION_FREEZE_ALL))
        }

        PIN_UNFREEZE_ALL -> {
            addPinShortcut(context, R.drawable.ic_round_unfrozen_shortcut, HailApi.ACTION_UNFREEZE_ALL, R.string.action_unfreeze_all, Intent(HailApi.ACTION_UNFREEZE_ALL))
        }

        PIN_FREEZE_UNPINNED -> {
            addPinShortcut(
                context,
                R.drawable.ic_round_frozen_shortcut,
                HailApi.ACTION_FREEZE_NON_WHITELISTED,
                R.string.action_freeze_unpinned,
                Intent(HailApi.ACTION_FREEZE_NON_WHITELISTED),
            )
        }

        PIN_LOCK -> {
            addPinShortcut(context, R.drawable.ic_outline_lock_shortcut, HailApi.ACTION_LOCK, R.string.action_lock, Intent(HailApi.ACTION_LOCK))
        }

        PIN_LOCK_FREEZE -> {
            addPinShortcut(context, R.drawable.ic_outline_lock_shortcut, HailApi.ACTION_LOCK_FREEZE, R.string.action_lock_freeze, Intent(HailApi.ACTION_LOCK_FREEZE))
        }
    }
}

private fun addPinShortcut(
    context: Context,
    @DrawableRes iconRes: Int,
    action: String,
    @StringRes labelRes: Int,
    intent: Intent,
) {
    HShortcuts.addPinShortcut(
        AppCompatResources.getDrawable(context, iconRes)!!,
        action,
        context.getString(labelRes),
        intent,
    )
}

private fun addTagShortcut(
    context: Context,
    action: String,
    tag: String,
    iconRes: Int,
) {
    HShortcuts.addPinShortcut(
        AppCompatResources.getDrawable(context, iconRes)!!,
        action + tag,
        tag,
        HailApi.getIntentForTag(action, tag),
    )
}
