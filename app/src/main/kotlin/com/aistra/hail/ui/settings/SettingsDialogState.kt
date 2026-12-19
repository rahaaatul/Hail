package com.aistra.hail.ui.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

internal class SettingsDialogState {
    var showDeviceOwnerDialog by mutableStateOf(false)
    var showRebuildCacheDialog by mutableStateOf(false)
    var showTerminalDialog by mutableStateOf(false)
    var terminalCommand by mutableStateOf("")
    var terminalResult by mutableStateOf<Pair<Int, String?>?>(null)
    var showPinShortcutDialog by mutableStateOf(false)
    var showPinFreezeTagDialog by mutableStateOf(false)
    var showPinUnfreezeTagDialog by mutableStateOf(false)

    fun openTerminal() {
        terminalCommand = ""
        showTerminalDialog = true
    }
}
